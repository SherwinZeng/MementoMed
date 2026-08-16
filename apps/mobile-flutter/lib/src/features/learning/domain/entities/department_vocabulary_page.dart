/// Paged vocabulary terms for one medical department.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class DepartmentVocabularyTermPage {
  const DepartmentVocabularyTermPage({
    required this.items,
    required this.pageSize,
    required this.nextPageToken,
    required this.hasMore,
  });

  final List<MedicalVocabularyTerm> items;
  final int pageSize;
  final String nextPageToken;
  final bool hasMore;

  factory DepartmentVocabularyTermPage.fromJson(Map<String, Object?> json) {
    final rawItems = json['items'];
    return DepartmentVocabularyTermPage(
      items: rawItems is List
          ? rawItems
                .whereType<Map>()
                .map(
                  (item) => MedicalVocabularyTerm.fromJson(
                    Map<String, Object?>.from(item),
                  ),
                )
                .toList(growable: false)
          : const [],
      pageSize: _readInt(json, 'pageSize') ?? 100,
      nextPageToken: _readOptionalString(json, 'nextPageToken') ?? '',
      hasMore: json['hasMore'] == true,
    );
  }
}

/// Learner-facing vocabulary term row rendered in department libraries.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalVocabularyTerm {
  const MedicalVocabularyTerm({
    required this.termId,
    required this.englishTerm,
    required this.chineseDefinition,
    required this.pronunciation,
    required this.abbreviation,
    required this.difficultyDisplayName,
    required this.compoundTerm,
  });

  final int termId;
  final String englishTerm;
  final String chineseDefinition;
  final String pronunciation;
  final String abbreviation;
  final String difficultyDisplayName;
  final bool compoundTerm;

  factory MedicalVocabularyTerm.fromJson(Map<String, Object?> json) {
    return MedicalVocabularyTerm(
      termId: _readInt(json, 'termId') ?? 0,
      englishTerm: _readOptionalString(json, 'englishTerm') ?? '',
      chineseDefinition: _readOptionalString(json, 'chineseDefinition') ?? '',
      pronunciation: _readOptionalString(json, 'pronunciation') ?? '',
      abbreviation: _readOptionalString(json, 'abbreviation') ?? '',
      difficultyDisplayName:
          _readOptionalString(json, 'difficultyDisplayName') ?? '',
      compoundTerm: json['compoundTerm'] == true,
    );
  }
}

String? _readOptionalString(Map<String, Object?> json, String key) {
  final value = json[key];
  return value is String ? value : null;
}

int? _readInt(Map<String, Object?> json, String key) {
  final value = json[key];
  if (value is int) {
    return value;
  }
  if (value is num) {
    return value.toInt();
  }
  return null;
}
