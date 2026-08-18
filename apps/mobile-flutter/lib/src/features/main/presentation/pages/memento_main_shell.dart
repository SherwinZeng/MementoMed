import 'dart:async';

import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/localization/memento_locale_controller.dart';
import '../../../../core/theme/memento_theme_controller.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../calendar/presentation/pages/calendar_todo_page.dart';
import '../../../dashboard/presentation/pages/memento_home_page.dart';
import '../../../dashboard/presentation/widgets/memento_bottom_navigation.dart';
import '../../../learning/infrastructure/learning_plan_api_client.dart';
import '../../../learning/infrastructure/medical_vocabulary_api_client.dart';
import '../../../learning/infrastructure/memory_algorithm_api_client.dart';
import '../../../learning/infrastructure/secure_study_feedback_outbox.dart';
import '../../../learning/infrastructure/study_session_api_client.dart';
import '../../../learning/presentation/pages/medical_learning_page.dart';
import '../../../notifications/application/meal_reminder_controller.dart';
import '../../../profile/presentation/pages/memento_profile_page.dart';
import '../../../residency/presentation/pages/residency_toolkit_page.dart';

/// Hosts the primary medical learning tabs and shared bottom navigation.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MementoMainShell extends StatefulWidget {
  const MementoMainShell({
    required this.localeController,
    required this.themeController,
    required this.authController,
    required this.mealReminderController,
    super.key,
  });

  final MementoLocaleController localeController;
  final MementoThemeController themeController;
  final MementoAuthController authController;
  final MealReminderController mealReminderController;

  @override
  State<MementoMainShell> createState() => _MementoMainShellState();
}

class _MementoMainShellState extends State<MementoMainShell>
    with WidgetsBindingObserver {
  int _selectedNavigationIndex = 0;
  late final MemoryAlgorithmApiClient _memoryAlgorithmApiClient;
  late final MedicalVocabularyApiClient _medicalVocabularyApiClient;
  late final LearningPlanApiClient _learningPlanApiClient;
  late final StudySessionApiClient _studySessionApiClient;
  late final SecureStudyFeedbackOutbox _studyFeedbackOutbox;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    unawaited(widget.mealReminderController.initialize());
    _memoryAlgorithmApiClient = MemoryAlgorithmApiClient(
      accessTokenProvider: widget.authController.getValidAccessToken,
    );
    _medicalVocabularyApiClient = MedicalVocabularyApiClient(
      accessTokenProvider: widget.authController.getValidAccessToken,
    );
    _learningPlanApiClient = LearningPlanApiClient(
      accessTokenProvider: widget.authController.getValidAccessToken,
    );
    _studySessionApiClient = StudySessionApiClient(
      accessTokenProvider: widget.authController.getValidAccessToken,
    );
    _studyFeedbackOutbox = SecureStudyFeedbackOutbox(
      scopeProvider: () => widget.authController.value.publicUserId,
    );
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      unawaited(widget.mealReminderController.refreshPermission());
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return Scaffold(
      body: IndexedStack(
        index: _selectedNavigationIndex,
        children: [
          MementoHomePage(
            mealReminderController: widget.mealReminderController,
            onNavigateToTab: _selectNavigationIndex,
          ),
          MedicalLearningPage(
            memoryAlgorithmApiClient: _memoryAlgorithmApiClient,
            vocabularyApiClient: _medicalVocabularyApiClient,
            learningPlanApiClient: _learningPlanApiClient,
            studySessionGateway: _studySessionApiClient,
            feedbackOutbox: _studyFeedbackOutbox,
            authController: widget.authController,
          ),
          const CalendarTodoPage(),
          const ResidencyToolkitPage(),
          MementoProfilePage(
            localeController: widget.localeController,
            themeController: widget.themeController,
            authController: widget.authController,
            mealReminderController: widget.mealReminderController,
            onReturnHome: () => _selectNavigationIndex(0),
          ),
        ],
      ),
      bottomNavigationBar: MementoBottomNavigation(
        selectedIndex: _selectedNavigationIndex,
        labels: [
          l10n.navHome,
          l10n.navLearning,
          l10n.navCalendar,
          l10n.navResidency,
          l10n.navProfile,
        ],
        onSelected: (index) {
          setState(() => _selectedNavigationIndex = index);
        },
      ),
    );
  }

  void _selectNavigationIndex(int index) {
    setState(() => _selectedNavigationIndex = index);
  }
}
