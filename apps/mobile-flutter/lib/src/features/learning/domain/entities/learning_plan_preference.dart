/// Learner-level vocabulary plan preference.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LearningPlanPreference {
  LearningPlanPreference({
    required this.dailyNewCards,
    required Iterable<String> departmentCodes,
    this.memoryAlgorithmCode = 'fsrs',
  }) : departmentCodes = List.unmodifiable(departmentCodes);

  final int dailyNewCards;
  final List<String> departmentCodes;
  final String memoryAlgorithmCode;

  bool get hasDepartments => departmentCodes.isNotEmpty;
}
