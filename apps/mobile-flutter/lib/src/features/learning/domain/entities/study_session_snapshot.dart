/// One of the three learner feedback levels accepted by the memory service.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum StudyCardFeedback {
  again('AGAIN'),
  hard('HARD'),
  good('GOOD');

  const StudyCardFeedback(this.apiValue);

  final String apiValue;
}

/// A persisted daily vocabulary session returned by the education service.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class DailyStudySession {
  DailyStudySession({
    required this.sessionId,
    required this.sessionVersion,
    required this.status,
    required this.dailyNewWordTarget,
    required this.dueReviewCount,
    required this.reviewItemCount,
    required this.newItemCount,
    required this.completedItemCount,
    required Iterable<StudySessionCard> cards,
    this.cardPageSize = 10,
    this.nextCardPosition,
    this.hasMoreCards = false,
  }) : cards = List.unmodifiable(cards);

  factory DailyStudySession.fromJson(Map<String, Object?> json) {
    final rawCards = json['cards'];
    return DailyStudySession(
      sessionId: _readString(json, 'sessionId'),
      sessionVersion: _readInt(json, 'sessionVersion'),
      status: _readString(json, 'status'),
      dailyNewWordTarget: _readInt(json, 'dailyNewWordTarget'),
      dueReviewCount: _readInt(json, 'dueReviewCount'),
      reviewItemCount: _readInt(json, 'reviewItemCount'),
      newItemCount: _readInt(json, 'newItemCount'),
      completedItemCount: _readInt(json, 'completedItemCount'),
      cardPageSize: _readInt(json, 'cardPageSize'),
      nextCardPosition: _readNullableInt(json, 'nextCardPosition'),
      hasMoreCards: json['hasMoreCards'] == true,
      cards: rawCards is List
          ? rawCards.whereType<Map>().map(
              (card) =>
                  StudySessionCard.fromJson(Map<String, Object?>.from(card)),
            )
          : const <StudySessionCard>[],
    );
  }

  final String sessionId;
  final int sessionVersion;
  final String status;
  final int dailyNewWordTarget;
  final int dueReviewCount;
  final int reviewItemCount;
  final int newItemCount;
  final int completedItemCount;
  final List<StudySessionCard> cards;
  final int cardPageSize;
  final int? nextCardPosition;
  final bool hasMoreCards;

  int get totalItemCount => reviewItemCount + newItemCount;
}

/// A cursor page of cards belonging to an existing daily session.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudySessionCardPage {
  StudySessionCardPage({
    required this.sessionId,
    required this.pageSize,
    required this.afterPosition,
    required this.nextCardPosition,
    required this.hasMore,
    required Iterable<StudySessionCard> cards,
  }) : cards = List.unmodifiable(cards);

  factory StudySessionCardPage.fromJson(Map<String, Object?> json) {
    final rawCards = json['cards'];
    return StudySessionCardPage(
      sessionId: _readString(json, 'sessionId'),
      pageSize: _readInt(json, 'pageSize'),
      afterPosition: _readInt(json, 'afterPosition'),
      nextCardPosition: _readNullableInt(json, 'nextCardPosition'),
      hasMore: json['hasMore'] == true,
      cards: rawCards is List
          ? rawCards.whereType<Map>().map(
              (card) =>
                  StudySessionCard.fromJson(Map<String, Object?>.from(card)),
            )
          : const <StudySessionCard>[],
    );
  }

  final String sessionId;
  final int pageSize;
  final int afterPosition;
  final int? nextCardPosition;
  final bool hasMore;
  final List<StudySessionCard> cards;
}

/// One vocabulary card in the deterministic daily session.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudySessionCard {
  const StudySessionCard({
    required this.itemId,
    required this.position,
    required this.source,
    required this.status,
    this.presentationCount = 0,
    this.learningStep = 0,
    required this.termId,
    required this.englishTerm,
    required this.pronunciation,
    required this.chineseDefinition,
    required this.termDescription,
    required this.clinicalExample,
    required this.departmentCode,
    required this.difficultyCode,
    required this.compoundTerm,
    this.contextId = 0,
    this.departmentDisplayName = '',
    this.departmentEnglishName = '',
    this.abbreviation = '',
    this.chineseTranslation = '',
    this.medicalSystem = '',
    this.termTypeCode = '',
    this.termTypeDisplayName = '',
    this.differentiation = '',
    this.clinicalExampleTranslation = '',
    this.keyPoints = '',
    this.clinicalTip = '',
    this.sourceReference = '',
  });

  factory StudySessionCard.fromJson(Map<String, Object?> json) {
    return StudySessionCard(
      itemId: _readString(json, 'itemId'),
      position: _readInt(json, 'position'),
      source: _readString(json, 'source'),
      status: _readString(json, 'status'),
      presentationCount: _readInt(json, 'presentationCount'),
      learningStep: _readInt(json, 'learningStep'),
      contextId: _readInt(json, 'contextId'),
      termId: _readInt(json, 'termId'),
      departmentDisplayName: _readString(json, 'departmentDisplayName'),
      departmentEnglishName: _readString(json, 'departmentEnglishName'),
      englishTerm: _readString(json, 'englishTerm'),
      abbreviation: _readString(json, 'abbreviation'),
      chineseTranslation: _readString(json, 'chineseTranslation'),
      pronunciation: _readString(json, 'pronunciation'),
      chineseDefinition: _readString(json, 'chineseDefinition'),
      termDescription: _readString(json, 'differentiation').isEmpty
          ? _readString(json, 'termDescription')
          : _readString(json, 'differentiation'),
      medicalSystem: _readString(json, 'medicalSystem'),
      termTypeCode: _readString(json, 'termTypeCode'),
      termTypeDisplayName: _readString(json, 'termTypeDisplayName'),
      differentiation: _readString(json, 'differentiation'),
      clinicalExample: _readString(json, 'clinicalExample'),
      clinicalExampleTranslation: _readString(
        json,
        'clinicalExampleTranslation',
      ),
      keyPoints: _readString(json, 'keyPoints'),
      clinicalTip: _readString(json, 'clinicalTip'),
      sourceReference: _readString(json, 'sourceReference'),
      departmentCode: _readString(json, 'departmentCode'),
      difficultyCode: _readString(json, 'difficultyCode'),
      compoundTerm: json['compoundTerm'] == true,
    );
  }

  final String itemId;
  final int position;
  final String source;
  final String status;
  final int presentationCount;
  final int learningStep;
  final int contextId;
  final int termId;
  final String departmentDisplayName;
  final String departmentEnglishName;
  final String englishTerm;
  final String abbreviation;
  final String chineseTranslation;
  final String pronunciation;
  final String chineseDefinition;
  final String termDescription;
  final String medicalSystem;
  final String termTypeCode;
  final String termTypeDisplayName;
  final String differentiation;
  final String clinicalExample;
  final String clinicalExampleTranslation;
  final String keyPoints;
  final String clinicalTip;
  final String sourceReference;
  final String departmentCode;
  final String difficultyCode;
  final bool compoundTerm;

  bool get completed => status == 'COMPLETED';
  bool get reviewCard => source == 'REVIEW';
  String get displayTranslation =>
      chineseTranslation.isEmpty ? chineseDefinition : chineseTranslation;
}

String _readString(Map<String, Object?> json, String key) {
  final value = json[key];
  return value is String ? value : '';
}

int _readInt(Map<String, Object?> json, String key) {
  final value = json[key];
  return value is num ? value.toInt() : 0;
}

int? _readNullableInt(Map<String, Object?> json, String key) {
  final value = json[key];
  return value is num ? value.toInt() : null;
}
