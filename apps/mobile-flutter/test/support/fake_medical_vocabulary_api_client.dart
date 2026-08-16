import 'package:memento_med_app/src/features/learning/domain/entities/department_vocabulary_page.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/memory_algorithm_api_client.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/medical_vocabulary_api_client.dart';

/// Deterministic vocabulary API client used by learning tests.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class FakeMedicalVocabularyApiClient extends MedicalVocabularyApiClient {
  FakeMedicalVocabularyApiClient({int termCount = 125})
    : _terms = List.generate(termCount, (index) {
        final number = index + 1;
        return MedicalVocabularyTerm(
          termId: 2000 + number,
          englishTerm: 'cardio term ${number.toString().padLeft(3, '0')}',
          chineseDefinition: '心血管词义 $number',
          pronunciation: '/cardio-$number/',
          abbreviation: number.isEven ? 'C$number' : '',
          difficultyDisplayName: number <= 60 ? '基础' : '临床',
          compoundTerm: number % 3 == 0,
        );
      }),
      super(
        accessTokenProvider: ({bool forceRefresh = false}) async =>
            'test-access-token',
        baseUri: Uri.parse('http://localhost'),
      );

  final List<MedicalVocabularyTerm> _terms;
  final List<String> requestedPageTokens = [];
  final List<int> requestedPageSizes = [];

  @override
  Future<DepartmentVocabularyTermPage> listDepartmentTerms({
    required String departmentCode,
    int pageSize = 100,
    String pageToken = '',
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    requestedPageTokens.add(pageToken);
    requestedPageSizes.add(pageSize);
    final offset = pageToken.isEmpty ? 0 : int.parse(pageToken);
    final pageItems = _terms
        .skip(offset)
        .take(pageSize)
        .toList(growable: false);
    final nextOffset = offset + pageItems.length;
    final hasMore = nextOffset < _terms.length;
    return DepartmentVocabularyTermPage(
      items: pageItems,
      pageSize: pageSize,
      nextPageToken: hasMore ? '$nextOffset' : '',
      hasMore: hasMore,
    );
  }
}

/// Vocabulary client that simulates a gateway authentication rejection.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class AuthenticationRequiredMedicalVocabularyApiClient
    extends MedicalVocabularyApiClient {
  AuthenticationRequiredMedicalVocabularyApiClient()
    : super(
        accessTokenProvider: ({bool forceRefresh = false}) async =>
            'expired-access-token',
        baseUri: Uri.parse('http://localhost'),
      );

  @override
  Future<DepartmentVocabularyTermPage> listDepartmentTerms({
    required String departmentCode,
    int pageSize = 100,
    String pageToken = '',
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    throw const MedicalVocabularyApiException(
      'The gateway rejected the current access token.',
      failure: MedicalVocabularyApiFailure.authenticationRequired,
      statusCode: 401,
    );
  }
}
