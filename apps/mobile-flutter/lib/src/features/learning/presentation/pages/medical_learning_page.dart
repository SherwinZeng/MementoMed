import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/memento_authentication_prompt.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../auth/presentation/pages/memento_login_page.dart';
import '../../../clinical/application/clinical_training_service.dart';
import '../../../clinical/domain/entities/clinical_training_snapshot.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/learning_workspace_service.dart';
import '../../domain/entities/memory_algorithm_option.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';
import '../../domain/entities/learning_plan_preference.dart';
import '../../domain/study_feedback_outbox.dart';
import '../../domain/study_session_gateway.dart';
import '../../infrastructure/learning_plan_api_client.dart';
import '../../infrastructure/memory_algorithm_api_client.dart';
import '../../infrastructure/medical_vocabulary_api_client.dart';
import 'department_vocabulary_page.dart';
import 'learning_plan_setup_page.dart';
import 'study_session_page.dart';

part '../widgets/memory_algorithm_widgets.dart';
part '../widgets/learning_content_widgets.dart';

/// Medical vocabulary learning page with review, department, and card previews.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalLearningPage extends StatefulWidget {
  const MedicalLearningPage({
    required this.memoryAlgorithmApiClient,
    required this.vocabularyApiClient,
    required this.learningPlanApiClient,
    required this.studySessionGateway,
    required this.feedbackOutbox,
    required this.authController,
    super.key,
  });

  final MemoryAlgorithmApiClient memoryAlgorithmApiClient;
  final MedicalVocabularyApiClient vocabularyApiClient;
  final LearningPlanApiClient learningPlanApiClient;
  final StudySessionGateway studySessionGateway;
  final StudyFeedbackOutbox feedbackOutbox;
  final MementoAuthController authController;

  @override
  State<MedicalLearningPage> createState() => _MedicalLearningPageState();
}

class _MedicalLearningPageState extends State<MedicalLearningPage> {
  late LearningWorkspaceSnapshot _snapshot;
  final ClinicalTrainingSnapshot _clinicalSnapshot =
      const ClinicalTrainingService().loadTrainingWorkspace();
  late final MemoryAlgorithmApiClient _memoryAlgorithmApiClient;
  late final LearningPlanApiClient _learningPlanApiClient;
  LearningPlanPreference? _learningPlanPreference;

  @override
  void initState() {
    super.initState();
    _snapshot = const LearningWorkspaceService().loadWorkspace();
    _memoryAlgorithmApiClient = widget.memoryAlgorithmApiClient;
    _learningPlanApiClient = widget.learningPlanApiClient;
    _loadDepartmentCatalog();
  }

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return Stack(
      children: [
        const Positioned.fill(child: MedicalGridBackground()),
        SafeArea(
          child: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 430),
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(18, 18, 18, 24),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _LearningTopBar(
                      title: l10n.learningPageTitle,
                      subtitle: l10n.learningPageSubtitle,
                      algorithmLabel: _snapshot.memoryAlgorithmLabel,
                      onAlgorithmPressed: _openMemoryAlgorithmSheet,
                    ),
                    const SizedBox(height: 18),
                    _LearningHeroCard(
                      snapshot: _snapshot,
                      onStartPressed: _openStudySessionPage,
                    ),
                    const SizedBox(height: 18),
                    _LearningClinicalBridgeCard(snapshot: _clinicalSnapshot),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningClinicalSectionTitle,
                      actionLabel: l10n.learningClinicalActionLabel,
                    ),
                    const SizedBox(height: 12),
                    _LearningClinicalTrackList(
                      tracks: _clinicalSnapshot.tracks,
                    ),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningClinicalCaseQueueTitle,
                      actionLabel: l10n.todayFirst,
                    ),
                    const SizedBox(height: 12),
                    _LearningClinicalCaseList(
                      items: _clinicalSnapshot.caseQueue,
                    ),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningDepartmentSectionTitle,
                      actionLabel: l10n.learningDepartmentCount(
                        _snapshot.departments.length,
                      ),
                    ),
                    const SizedBox(height: 12),
                    _DepartmentStatusList(
                      departments: _snapshot.departments,
                      onDepartmentSelected: _openDepartmentVocabularyPage,
                    ),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningSpecialtySectionTitle,
                      actionLabel: l10n.learningMemoryCurve,
                    ),
                    const SizedBox(height: 12),
                    _SpecialtyTrackList(tracks: _snapshot.specialtyTracks),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningCardPreviewSectionTitle,
                      actionLabel: l10n.learningMingmingNote,
                    ),
                    const SizedBox(height: 12),
                    _VocabularyPreviewList(cards: _snapshot.sampleCards),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }

  void _openMemoryAlgorithmSheet() {
    showModalBottomSheet<void>(
      context: context,
      showDragHandle: true,
      builder: (context) {
        return _MemoryAlgorithmSheet(
          algorithmsLoader: _memoryAlgorithmApiClient.listSupportedAlgorithms,
          onSignIn: _openLoginPage,
        );
      },
    );
  }

  Future<void> _loadDepartmentCatalog() async {
    try {
      final catalog = await widget.vocabularyApiClient.listDepartments();
      if (!mounted || catalog.isEmpty) {
        return;
      }
      final existingByCode = {
        for (final department in _snapshot.departments)
          department.code: department,
      };
      setState(() {
        _snapshot = _snapshot.copyWith(
          departments: catalog
              .map((department) {
                final existing = existingByCode[department.code];
                return MedicalDepartmentLearningStatus(
                  code: department.code,
                  name: department.displayName,
                  englishName: department.englishName,
                  masteredCount: existing?.masteredCount ?? 0,
                  totalCount: existing?.totalCount ?? 300,
                  dueCount: existing?.dueCount ?? 0,
                );
              })
              .toList(growable: false),
        );
      });
    } catch (_) {
      // The complete offline catalog remains available when the gateway is unavailable.
    }
  }

  Future<void> _openLoginPage() async {
    Navigator.of(context).pop();
    await widget.authController.invalidateSession();
    if (!mounted) {
      return;
    }
    await Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (context) =>
            MementoLoginPage(authController: widget.authController),
      ),
    );
  }

  Future<void> _openDepartmentVocabularyPage(
    MedicalDepartmentLearningStatus department,
  ) async {
    await Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (context) => DepartmentVocabularyPage(
          department: department,
          vocabularyApiClient: widget.vocabularyApiClient,
          authController: widget.authController,
        ),
      ),
    );
  }

  Future<void> _openStudySessionPage() async {
    if (_learningPlanApiClient.accessTokenProvider != null &&
        !widget.authController.value.authenticated) {
      await _openLearningLoginPage();
      if (!mounted || !widget.authController.value.authenticated) {
        return;
      }
    }

    LearningPlanPreference? learningPlanPreference;
    try {
      learningPlanPreference =
          _learningPlanPreference ??
          await _learningPlanApiClient.loadLearningPlan();
    } on LearningPlanApiException catch (error) {
      if (error.authenticationRequired) {
        await _openLearningLoginPage();
      } else if (mounted) {
        _showLearningFailure(error.message);
      }
      return;
    }
    if (!mounted) {
      return;
    }

    final effectiveLearningPlan =
        _needsLearningPlanSetup(learningPlanPreference)
        ? await _openLearningPlanSetupPage(learningPlanPreference)
        : learningPlanPreference;
    if (effectiveLearningPlan == null || !mounted) {
      return;
    }

    _learningPlanPreference = effectiveLearningPlan;

    await Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (context) => StudySessionPage(
          snapshot: _snapshot,
          learningPlanPreference: effectiveLearningPlan,
          studySessionGateway: widget.studySessionGateway,
          feedbackOutbox: widget.feedbackOutbox,
        ),
      ),
    );
  }

  bool _needsLearningPlanSetup(LearningPlanPreference? preference) {
    return preference == null || !preference.hasDepartments;
  }

  Future<LearningPlanPreference?> _openLearningPlanSetupPage(
    LearningPlanPreference? currentPreference,
  ) async {
    final selectedPlan = await Navigator.of(context)
        .push<LearningPlanPreference>(
          MaterialPageRoute<LearningPlanPreference>(
            builder: (context) => LearningPlanSetupPage(
              dailyNewCardsPlan: _snapshot.dailyNewCardsPlan,
              departments: _snapshot.departments,
              initialDailyNewCards: currentPreference?.dailyNewCards,
              initialDepartmentCodes:
                  currentPreference?.departmentCodes ?? const [],
            ),
          ),
        );
    if (selectedPlan == null) {
      return null;
    }
    try {
      return await _learningPlanApiClient.saveLearningPlan(
        dailyNewCards: selectedPlan.dailyNewCards,
        departmentCodes: selectedPlan.departmentCodes,
      );
    } on LearningPlanApiException catch (error) {
      if (error.authenticationRequired) {
        await _openLearningLoginPage();
      } else if (mounted) {
        _showLearningFailure(error.message);
      }
      return null;
    }
  }

  Future<void> _openLearningLoginPage() async {
    await widget.authController.invalidateSession();
    if (!mounted) {
      return;
    }
    await Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (context) =>
            MementoLoginPage(authController: widget.authController),
      ),
    );
  }

  void _showLearningFailure(String message) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(content: Text(message), behavior: SnackBarBehavior.floating),
      );
  }
}
