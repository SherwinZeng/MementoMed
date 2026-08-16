import 'package:memento_med_app/src/features/auth/infrastructure/apple_authorization_service.dart';

/// Deterministic native Apple authorization used by Flutter authentication tests.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class FakeAppleAuthorizationService implements AppleAuthorizationService {
  const FakeAppleAuthorizationService({this.failure});

  final Object? failure;

  @override
  Future<AppleAuthorizationProof> authorize() async {
    if (failure case final error?) {
      throw error;
    }
    return const AppleAuthorizationProof(
      authorizationCode: 'apple-authorization-code',
      identityToken: 'apple-identity-token',
      rawNonce: 'apple-raw-nonce',
      givenName: 'Sherwin',
      familyName: 'Zeng',
    );
  }
}
