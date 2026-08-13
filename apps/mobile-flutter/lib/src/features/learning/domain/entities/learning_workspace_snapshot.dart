/// Learning workspace data for medical vocabulary and review planning.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LearningWorkspaceSnapshot {
  const LearningWorkspaceSnapshot({
    required this.todayDueCount,
    required this.estimatedMinutes,
    required this.memoryAlgorithmLabel,
    required this.departments,
    required this.specialtyTracks,
    required this.sampleCards,
  });

  final int todayDueCount;
  final int estimatedMinutes;
  final String memoryAlgorithmLabel;
  final List<MedicalDepartmentLearningStatus> departments;
  final List<MedicalSpecialtyTrack> specialtyTracks;
  final List<MedicalVocabularyPreviewCard> sampleCards;
}

/// Department-level learning status for medical vocabulary review.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalDepartmentLearningStatus {
  const MedicalDepartmentLearningStatus({
    required this.code,
    required this.name,
    required this.masteredCount,
    required this.totalCount,
    required this.dueCount,
  });

  final String code;
  final String name;
  final int masteredCount;
  final int totalCount;
  final int dueCount;

  /// Percentage of mastered medical terms in this department.
  double get masteryRatio => totalCount == 0 ? 0 : masteredCount / totalCount;
}

/// Specialty vocabulary track shown on the learning page.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalSpecialtyTrack {
  const MedicalSpecialtyTrack({
    required this.title,
    required this.description,
    required this.badgeLabel,
  });

  final String title;
  final String description;
  final String badgeLabel;
}

/// Preview card for one medical vocabulary item.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalVocabularyPreviewCard {
  const MedicalVocabularyPreviewCard({
    required this.term,
    required this.pronunciation,
    required this.definition,
    required this.department,
    required this.description,
    required this.isCompound,
    required this.mingmingNote,
  });

  final String term;
  final String pronunciation;
  final String definition;
  final String department;
  final String description;
  final bool isCompound;
  final String mingmingNote;
}
