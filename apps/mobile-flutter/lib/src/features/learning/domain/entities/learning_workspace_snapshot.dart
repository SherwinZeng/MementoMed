/// Learning workspace data for medical vocabulary and review planning.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LearningWorkspaceSnapshot {
  const LearningWorkspaceSnapshot({
    required this.todayDueCount,
    required this.estimatedMinutes,
    required this.memoryAlgorithmLabel,
    required this.departments,
    required this.dailyNewCardsPlan,
    required this.specialtyTracks,
    required this.sampleCards,
  });

  final int todayDueCount;
  final int estimatedMinutes;
  final String memoryAlgorithmLabel;
  final List<MedicalDepartmentLearningStatus> departments;
  final MedicalDailyNewCardsPlan dailyNewCardsPlan;
  final List<MedicalSpecialtyTrack> specialtyTracks;
  final List<MedicalVocabularyPreviewCard> sampleCards;

  LearningWorkspaceSnapshot copyWith({
    List<MedicalDepartmentLearningStatus>? departments,
  }) {
    return LearningWorkspaceSnapshot(
      todayDueCount: todayDueCount,
      estimatedMinutes: estimatedMinutes,
      memoryAlgorithmLabel: memoryAlgorithmLabel,
      departments: departments ?? this.departments,
      dailyNewCardsPlan: dailyNewCardsPlan,
      specialtyTracks: specialtyTracks,
      sampleCards: sampleCards,
    );
  }
}

/// Department-level learning status for medical vocabulary review.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalDepartmentLearningStatus {
  const MedicalDepartmentLearningStatus({
    required this.code,
    required this.name,
    this.englishName = '',
    required this.masteredCount,
    required this.totalCount,
    required this.dueCount,
  });

  final String code;
  final String name;
  final String englishName;
  final int masteredCount;
  final int totalCount;
  final int dueCount;

  /// Percentage of mastered medical terms in this department.
  double get masteryRatio => totalCount == 0 ? 0 : masteredCount / totalCount;
}

/// Daily new-card range chosen before a learner starts a vocabulary session.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalDailyNewCardsPlan {
  const MedicalDailyNewCardsPlan({
    required this.minDailyNewCards,
    required this.maxDailyNewCards,
    required this.step,
    required this.defaultDailyNewCards,
    required this.estimatedMinutesPerTenCards,
  });

  final int minDailyNewCards;
  final int maxDailyNewCards;
  final int step;
  final int defaultDailyNewCards;
  final int estimatedMinutesPerTenCards;

  List<int> get selectableDailyNewCards {
    final values = <int>[];
    for (
      var value = minDailyNewCards;
      value <= maxDailyNewCards;
      value += step
    ) {
      values.add(value);
    }
    return List.unmodifiable(values);
  }

  int estimatedMinutesFor(int dailyNewCards) {
    final estimatedMinutes = (dailyNewCards * estimatedMinutesPerTenCards / 10)
        .round();
    return estimatedMinutes < 1 ? 1 : estimatedMinutes;
  }
}

/// Specialty vocabulary track shown on the learning page.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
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
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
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
