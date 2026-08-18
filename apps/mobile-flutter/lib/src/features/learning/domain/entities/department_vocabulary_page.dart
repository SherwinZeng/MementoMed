/// Paged vocabulary terms for one medical department.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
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

/// Department option returned by the vocabulary catalog boundary.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalVocabularyDepartment {
  const MedicalVocabularyDepartment({
    required this.code,
    required this.displayName,
    required this.englishName,
    required this.displayOrder,
  });

  factory MedicalVocabularyDepartment.fromJson(Map<String, Object?> json) {
    return MedicalVocabularyDepartment(
      code: _readOptionalString(json, 'code') ?? '',
      displayName: _readOptionalString(json, 'displayName') ?? '',
      englishName: _readOptionalString(json, 'englishName') ?? '',
      displayOrder: _readInt(json, 'displayOrder') ?? 0,
    );
  }

  final String code;
  final String displayName;
  final String englishName;
  final int displayOrder;
}

/// Learner-facing vocabulary term row rendered in department libraries.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MedicalVocabularyTerm {
  const MedicalVocabularyTerm({
    required this.termId,
    required this.englishTerm,
    required this.chineseDefinition,
    required this.pronunciation,
    required this.abbreviation,
    required this.difficultyDisplayName,
    required this.compoundTerm,
    this.contextId = 0,
    this.departmentCode = '',
    this.departmentDisplayName = '',
    this.departmentEnglishName = '',
    this.chineseTranslation = '',
    this.medicalSystem = '',
    this.termTypeCode = '',
    this.termTypeDisplayName = '',
    this.differentiation = '',
    this.clinicalExample = '',
    this.clinicalExampleTranslation = '',
    this.keyPoints = '',
    this.clinicalTip = '',
    this.sourceReference = '',
    this.enabled = true,
  });

  final int contextId;
  final int termId;
  final String departmentCode;
  final String departmentDisplayName;
  final String departmentEnglishName;
  final String englishTerm;
  final String chineseTranslation;
  final String chineseDefinition;
  final String pronunciation;
  final String abbreviation;
  final String medicalSystem;
  final String termTypeCode;
  final String termTypeDisplayName;
  final String differentiation;
  final String clinicalExample;
  final String clinicalExampleTranslation;
  final String keyPoints;
  final String clinicalTip;
  final String sourceReference;
  final String difficultyDisplayName;
  final bool compoundTerm;
  final bool enabled;

  String get displayTranslation =>
      chineseTranslation.isEmpty ? chineseDefinition : chineseTranslation;

  factory MedicalVocabularyTerm.fromJson(Map<String, Object?> json) {
    return MedicalVocabularyTerm(
      contextId: _readInt(json, 'contextId') ?? 0,
      termId: _readInt(json, 'termId') ?? 0,
      departmentCode: _readOptionalString(json, 'departmentCode') ?? '',
      departmentDisplayName:
          _readOptionalString(json, 'departmentDisplayName') ?? '',
      departmentEnglishName:
          _readOptionalString(json, 'departmentEnglishName') ?? '',
      englishTerm: _readOptionalString(json, 'englishTerm') ?? '',
      chineseTranslation: _readOptionalString(json, 'chineseTranslation') ?? '',
      chineseDefinition: _readOptionalString(json, 'chineseDefinition') ?? '',
      pronunciation: _readOptionalString(json, 'pronunciation') ?? '',
      abbreviation: _readOptionalString(json, 'abbreviation') ?? '',
      medicalSystem: _readOptionalString(json, 'medicalSystem') ?? '',
      termTypeCode: _readOptionalString(json, 'termTypeCode') ?? '',
      termTypeDisplayName:
          _readOptionalString(json, 'termTypeDisplayName') ?? '',
      differentiation: _readOptionalString(json, 'differentiation') ?? '',
      clinicalExample: _readOptionalString(json, 'clinicalExample') ?? '',
      clinicalExampleTranslation:
          _readOptionalString(json, 'clinicalExampleTranslation') ?? '',
      keyPoints: _readOptionalString(json, 'keyPoints') ?? '',
      clinicalTip: _readOptionalString(json, 'clinicalTip') ?? '',
      sourceReference: _readOptionalString(json, 'sourceReference') ?? '',
      difficultyDisplayName:
          _readOptionalString(json, 'difficultyDisplayName') ?? '',
      compoundTerm: json['compoundTerm'] == true,
      enabled: json['enabled'] != false,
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
