import 'package:memento_med_app/src/features/learning/domain/entities/memory_algorithm_option.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/memory_algorithm_api_client.dart';

/// Deterministic memory algorithm API client used by learning tests.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class FakeMemoryAlgorithmApiClient extends MemoryAlgorithmApiClient {
  FakeMemoryAlgorithmApiClient()
    : super(
        accessTokenProvider: ({bool forceRefresh = false}) async =>
            'test-access-token',
        baseUri: Uri.parse('http://localhost'),
      );

  @override
  Future<List<MemoryAlgorithmOption>> listSupportedAlgorithms({
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    return const [
      MemoryAlgorithmOption(
        code: 'ebbinghaus',
        messageKey: 'memory.algorithm.ebbinghaus',
        displayName: '艾宾浩斯记忆曲线',
        displayOrder: 1,
      ),
      MemoryAlgorithmOption(
        code: 'sm2',
        messageKey: 'memory.algorithm.sm2',
        displayName: 'SM-2 间隔重复算法',
        displayOrder: 2,
      ),
      MemoryAlgorithmOption(
        code: 'fsrs',
        messageKey: 'memory.algorithm.fsrs',
        displayName: 'FSRS 自由间隔重复算法',
        displayOrder: 3,
      ),
    ];
  }
}

/// Memory algorithm client that simulates a gateway authentication rejection.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class AuthenticationRequiredMemoryAlgorithmApiClient
    extends MemoryAlgorithmApiClient {
  AuthenticationRequiredMemoryAlgorithmApiClient()
    : super(
        accessTokenProvider: ({bool forceRefresh = false}) async =>
            'expired-access-token',
        baseUri: Uri.parse('http://localhost'),
      );

  @override
  Future<List<MemoryAlgorithmOption>> listSupportedAlgorithms({
    LocaleHeader localeHeader = LocaleHeader.simplifiedChinese,
  }) async {
    throw const MemoryAlgorithmApiException(
      'The gateway rejected the current access token.',
      failure: MemoryAlgorithmApiFailure.authenticationRequired,
      statusCode: 401,
    );
  }
}
