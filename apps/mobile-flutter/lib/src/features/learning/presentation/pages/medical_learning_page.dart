import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/memento_authentication_prompt.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../auth/presentation/pages/memento_login_page.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/learning_workspace_service.dart';
import '../../domain/entities/memory_algorithm_option.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';
import '../../infrastructure/memory_algorithm_api_client.dart';
import '../../infrastructure/medical_vocabulary_api_client.dart';
import 'department_vocabulary_page.dart';

part '../widgets/memory_algorithm_widgets.dart';
part '../widgets/learning_content_widgets.dart';

/// Medical vocabulary learning page with review, department, and card previews.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalLearningPage extends StatefulWidget {
  const MedicalLearningPage({
    required this.memoryAlgorithmApiClient,
    required this.vocabularyApiClient,
    required this.authController,
    super.key,
  });

  final MemoryAlgorithmApiClient memoryAlgorithmApiClient;
  final MedicalVocabularyApiClient vocabularyApiClient;
  final MementoAuthController authController;

  @override
  State<MedicalLearningPage> createState() => _MedicalLearningPageState();
}

class _MedicalLearningPageState extends State<MedicalLearningPage> {
  final LearningWorkspaceSnapshot _snapshot = const LearningWorkspaceService()
      .loadWorkspace();
  late final MemoryAlgorithmApiClient _memoryAlgorithmApiClient;

  @override
  void initState() {
    super.initState();
    _memoryAlgorithmApiClient = widget.memoryAlgorithmApiClient;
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
                    _LearningHeroCard(snapshot: _snapshot),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningDepartmentSectionTitle,
                      actionLabel: l10n.learningFiveDepartments,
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
}
