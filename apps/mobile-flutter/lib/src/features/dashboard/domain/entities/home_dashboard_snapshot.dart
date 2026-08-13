/// Medical feature card tone used by the dashboard presentation layer.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum MedicalDashboardTone { mint, blue, coral, amber }

/// Home dashboard data prepared for a medical learner's daily study view.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class HomeDashboardSnapshot {
  const HomeDashboardSnapshot({
    required this.dueReviewVocabularyCount,
    required this.clinicalExerciseCount,
    required this.residencyPendingCount,
    required this.featureModules,
    required this.priorityReminders,
  });

  final int dueReviewVocabularyCount;
  final int clinicalExerciseCount;
  final int residencyPendingCount;
  final List<MedicalFeatureModule> featureModules;
  final List<MedicalPriorityReminder> priorityReminders;
}

/// Describes one medical learning capability shown on the first page.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalFeatureModule {
  const MedicalFeatureModule({
    required this.code,
    required this.name,
    required this.description,
    required this.actionLabels,
    required this.iconCode,
    required this.tone,
  });

  final String code;
  final String name;
  final String description;
  final List<String> actionLabels;
  final String iconCode;
  final MedicalDashboardTone tone;
}

/// Represents a high-priority study reminder for the current learner.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalPriorityReminder {
  const MedicalPriorityReminder({
    required this.code,
    required this.title,
    required this.subtitle,
    required this.metric,
    required this.iconCode,
    required this.tone,
  });

  final String code;
  final String title;
  final String subtitle;
  final int metric;
  final String iconCode;
  final MedicalDashboardTone tone;
}
