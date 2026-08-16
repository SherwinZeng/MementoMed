import 'dart:convert';

import 'package:crypto/crypto.dart';
import 'package:sign_in_with_apple/sign_in_with_apple.dart';

/// Native authorization proof returned by Sign in with Apple.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class AppleAuthorizationProof {
  const AppleAuthorizationProof({
    required this.authorizationCode,
    required this.identityToken,
    required this.rawNonce,
    required this.givenName,
    required this.familyName,
  });

  final String authorizationCode;
  final String identityToken;
  final String rawNonce;
  final String? givenName;
  final String? familyName;
}

/// Application-facing port for obtaining native Apple authorization.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
abstract interface class AppleAuthorizationService {
  Future<AppleAuthorizationProof> authorize();
}

/// Sign in with Apple implementation with nonce and state replay protection.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class NativeAppleAuthorizationService implements AppleAuthorizationService {
  @override
  Future<AppleAuthorizationProof> authorize() async {
    try {
      final available = await SignInWithApple.isAvailable();
      if (!available) {
        throw const AppleAuthorizationFailure(
          code: 'APPLE_LOGIN_UNAVAILABLE',
          message: 'Sign in with Apple is not available on this device.',
        );
      }

      final rawNonce = generateNonce();
      final state = generateNonce();
      final hashedNonce = sha256.convert(utf8.encode(rawNonce)).toString();
      final credential = await SignInWithApple.getAppleIDCredential(
        scopes: const [AppleIDAuthorizationScopes.fullName],
        nonce: hashedNonce,
        state: state,
      );
      if (credential.state != state) {
        throw const AppleAuthorizationFailure(
          code: 'APPLE_STATE_INVALID',
          message: 'Apple authorization state did not match the login request.',
        );
      }
      final identityToken = credential.identityToken?.trim() ?? '';
      if (identityToken.isEmpty ||
          credential.authorizationCode.trim().isEmpty) {
        throw const AppleAuthorizationFailure(
          code: 'APPLE_CREDENTIAL_MISSING',
          message: 'Apple did not return the required authorization proof.',
        );
      }
      return AppleAuthorizationProof(
        authorizationCode: credential.authorizationCode.trim(),
        identityToken: identityToken,
        rawNonce: rawNonce,
        givenName: _normalize(credential.givenName),
        familyName: _normalize(credential.familyName),
      );
    } on SignInWithAppleAuthorizationException catch (error) {
      if (error.code == AuthorizationErrorCode.canceled) {
        throw const AppleAuthorizationCancelled();
      }
      throw AppleAuthorizationFailure(
        code: _resolveAuthorizationFailureCode(error.code),
        message: 'Native Apple authorization failed with ${error.code.name}.',
      );
    } on SignInWithAppleNotSupportedException {
      throw const AppleAuthorizationFailure(
        code: 'APPLE_LOGIN_UNAVAILABLE',
        message: 'Sign in with Apple is not supported on this device.',
      );
    } on SignInWithAppleCredentialsException {
      throw const AppleAuthorizationFailure(
        code: 'APPLE_NATIVE_CREDENTIAL_INVALID',
        message: 'Apple returned invalid native credential data.',
      );
    } on UnknownSignInWithAppleException {
      throw const AppleAuthorizationFailure(
        code: 'APPLE_NATIVE_AUTHORIZATION_FAILED',
        message: 'Native Apple authorization failed for an unknown reason.',
      );
    }
  }

  String _resolveAuthorizationFailureCode(AuthorizationErrorCode code) {
    return switch (code) {
      AuthorizationErrorCode.failed => 'APPLE_ACCOUNT_AUTHENTICATION_FAILED',
      AuthorizationErrorCode.invalidResponse => 'APPLE_NATIVE_RESPONSE_INVALID',
      AuthorizationErrorCode.notHandled ||
      AuthorizationErrorCode.notInteractive =>
        'APPLE_NATIVE_REQUEST_NOT_HANDLED',
      AuthorizationErrorCode.credentialImport ||
      AuthorizationErrorCode.credentialExport ||
      AuthorizationErrorCode.matchedExcludedCredential =>
        'APPLE_NATIVE_CREDENTIAL_INVALID',
      AuthorizationErrorCode.unknown => 'APPLE_NATIVE_AUTHORIZATION_FAILED',
      AuthorizationErrorCode.canceled => 'APPLE_AUTHORIZATION_CANCELLED',
    };
  }

  String? _normalize(String? value) {
    final normalized = value?.trim() ?? '';
    return normalized.isEmpty ? null : normalized;
  }
}

/// Native Apple authorization was intentionally cancelled by the learner.
class AppleAuthorizationCancelled implements Exception {
  const AppleAuthorizationCancelled();
}

/// Stable client-side failure raised before credentials reach the identity service.
class AppleAuthorizationFailure implements Exception {
  const AppleAuthorizationFailure({required this.code, required this.message});

  final String code;
  final String message;

  @override
  String toString() => message;
}
