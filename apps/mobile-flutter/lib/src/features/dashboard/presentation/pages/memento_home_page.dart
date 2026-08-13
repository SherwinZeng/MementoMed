import 'package:flutter/material.dart';

import '../../../../core/theme/memento_med_theme.dart';
import '../../../../core/localization/build_context_localizations.dart';
import '../../application/home_dashboard_service.dart';
import '../../domain/entities/home_dashboard_snapshot.dart';
import '../widgets/daily_focus_card.dart';
import '../widgets/dashboard_stat_strip.dart';
import '../widgets/medical_feature_grid.dart';
import '../widgets/medical_grid_background.dart';
import '../widgets/memento_home_header.dart';
import '../widgets/priority_reminder_list.dart';

/// First page for Memento Med's medical learning assistant.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoHomePage extends StatefulWidget {
  const MementoHomePage({required this.onNavigateToTab, super.key});

  final ValueChanged<int> onNavigateToTab;

  @override
  State<MementoHomePage> createState() => _MementoHomePageState();
}

class _MementoHomePageState extends State<MementoHomePage> {
  final HomeDashboardSnapshot _snapshot = const HomeDashboardService()
      .loadTodayHomeDashboard();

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
                    MementoHomeHeader(
                      brandLockup: l10n.brandLockup,
                      headline: l10n.homeHeadline,
                      subtitle: l10n.homeSubtitle,
                      notificationTooltip: l10n.notificationsTooltip,
                      onNotificationPressed: () =>
                          _showMessage(l10n.notificationScheduleMessage),
                    ),
                    const SizedBox(height: 22),
                    DailyFocusCard(
                      badgeLabel: l10n.mingmingOnDuty,
                      title: l10n.dailyFocusTitle,
                      description: l10n.dailyFocusDescription,
                      companionLabel: l10n.dailyFocusCompanion,
                      startButtonLabel: l10n.startTodayTask,
                      onStartPressed: () =>
                          _showMessage(l10n.todayTaskStartedMessage),
                    ),
                    const SizedBox(height: 14),
                    DashboardStatStrip(
                      dueReviewVocabularyCount:
                          _snapshot.dueReviewVocabularyCount,
                      clinicalExerciseCount: _snapshot.clinicalExerciseCount,
                      residencyPendingCount: _snapshot.residencyPendingCount,
                      dueReviewVocabularyLabel: l10n.dueReviewCards,
                      clinicalExerciseLabel: l10n.clinicalPracticeCases,
                      residencyPendingLabel: l10n.residencyTodo,
                    ),
                    const SizedBox(height: 28),
                    _SectionHeader(
                      title: l10n.featureSectionTitle,
                      actionLabel: l10n.more,
                      onActionPressed: () =>
                          _showMessage(l10n.moreFeaturesMessage),
                    ),
                    const SizedBox(height: 14),
                    MedicalFeatureGrid(
                      modules: _snapshot.featureModules,
                      onModuleSelected: _handleModuleSelected,
                    ),
                    const SizedBox(height: 28),
                    _SectionHeader(
                      title: l10n.mingmingReminderTitle,
                      actionLabel: l10n.todayFirst,
                      onActionPressed: () =>
                          _showMessage(l10n.todayPriorityFilteredMessage),
                    ),
                    const SizedBox(height: 14),
                    PriorityReminderList(
                      reminders: _snapshot.priorityReminders,
                      onReminderSelected: _handleReminderSelected,
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }

  void _handleModuleSelected(MedicalFeatureModule module) {
    final tabIndex = switch (module.code) {
      'medical_learning' => 1,
      'clinical_training' => 2,
      'residency_toolkit' => 3,
      'learner_growth' => 4,
      _ => 0,
    };
    widget.onNavigateToTab(tabIndex);
  }

  void _handleReminderSelected(MedicalPriorityReminder reminder) {
    _showMessage(context.l10n.reminderPreparingMessage(reminder.title));
  }

  void _showMessage(String message) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(message),
          behavior: SnackBarBehavior.floating,
          duration: const Duration(milliseconds: 1200),
        ),
      );
  }
}

class _SectionHeader extends StatelessWidget {
  const _SectionHeader({
    required this.title,
    required this.actionLabel,
    required this.onActionPressed,
  });

  final String title;
  final String actionLabel;
  final VoidCallback onActionPressed;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: Text(
            title,
            style: Theme.of(
              context,
            ).textTheme.headlineMedium?.copyWith(fontSize: 22),
          ),
        ),
        TextButton(
          onPressed: onActionPressed,
          style: TextButton.styleFrom(
            foregroundColor: MementoMedTheme.clinicalTeal,
            textStyle: const TextStyle(
              fontSize: 14,
              fontWeight: FontWeight.w800,
            ),
          ),
          child: Text(actionLabel),
        ),
      ],
    );
  }
}
