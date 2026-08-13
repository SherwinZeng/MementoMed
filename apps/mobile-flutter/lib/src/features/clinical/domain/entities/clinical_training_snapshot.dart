/// Clinical training data for case reasoning and medical calculations.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ClinicalTrainingSnapshot {
  const ClinicalTrainingSnapshot({
    required this.todayCaseCount,
    required this.accuracyLabel,
    required this.averageReasoningMinutes,
    required this.tracks,
    required this.caseQueue,
  });

  final int todayCaseCount;
  final String accuracyLabel;
  final int averageReasoningMinutes;
  final List<ClinicalTrainingTrack> tracks;
  final List<ClinicalCaseQueueItem> caseQueue;
}

/// Clinical practice track for one reasoning or calculation capability.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ClinicalTrainingTrack {
  const ClinicalTrainingTrack({
    required this.title,
    required this.description,
    required this.metricLabel,
    required this.iconCode,
  });

  final String title;
  final String description;
  final String metricLabel;
  final String iconCode;
}

/// Case queue item prepared for today's clinical reasoning session.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ClinicalCaseQueueItem {
  const ClinicalCaseQueueItem({
    required this.title,
    required this.subtitle,
    required this.tags,
    required this.priorityLabel,
  });

  final String title;
  final String subtitle;
  final List<String> tags;
  final String priorityLabel;
}
