import 'package:flutter_test/flutter_test.dart';
import 'dart:typed_data';
import 'package:memento_med_app/src/features/auth/infrastructure/identity_auth_api_client.dart';

/// Deterministic identity API client used by authentication tests.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class FakeIdentityAuthApiClient extends IdentityAuthApiClient {
  FakeIdentityAuthApiClient() : super(baseUri: Uri.parse('http://localhost'));

  int profileRequestCount = 0;
  int tokenRefreshRequestCount = 0;
  bool rejectTokenRefreshRequests = false;
  bool rejectProfileRequests = false;
  int smsCodeRequestCount = 0;
  int socialPhoneBindingRequestCount = 0;
  int logoutRequestCount = 0;
  bool rejectLogoutRequests = false;
  String? lastLogoutRefreshToken;
  String? lastLogoutAccessToken;
  int avatarUploadRequestCount = 0;
  int profileUpdateRequestCount = 0;
  String? updatedDisplayName;
  String? updatedClinicalTrainingStage;
  String? updatedPrimaryDepartment;
  bool rejectNextProfileUpdateWithSessionRevoked = false;
  bool requirePhoneBindingForDevelopmentSocial = false;
  bool rejectDevelopmentSocialLogin = false;
  bool rejectSocialPhoneBindingWithExpiredTicket = false;
  String? lastDevelopmentSocialProvider;
  String? lastSmsPurpose;
  String? lastSmsBindingTicket;
  int accountSocialAuthorizationRequestCount = 0;
  int accountSocialSmsRequestCount = 0;
  int accountSocialConfirmRequestCount = 0;
  final Set<String> accountBoundProviders = <String>{};
  bool phoneLoginPerformed = false;
  int appleLoginRequestCount = 0;
  String? lastAccountSocialAuthorizationProvider;

  @override
  Future<AccountSocialAuthorizationPayload> authorizeAccountSocialBinding({
    required String accessToken,
    required String provider,
    required String authorizationCode,
    bool developmentSimulation = true,
    String? identityToken,
    String? rawNonce,
    String? givenName,
    String? familyName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(accessToken, isNotEmpty);
    expect(authorizationCode, isNotEmpty);
    lastAccountSocialAuthorizationProvider = provider;
    if (provider == 'APPLE') {
      expect(developmentSimulation, isFalse);
      expect(identityToken, 'apple-identity-token');
      expect(rawNonce, 'apple-raw-nonce');
      expect(givenName, 'Sherwin');
      expect(familyName, 'Zeng');
    } else {
      expect(developmentSimulation, isTrue);
    }
    accountSocialAuthorizationRequestCount += 1;
    return AccountSocialAuthorizationPayload(
      provider: provider,
      operation: accountBoundProviders.contains(provider) ? 'REBIND' : 'BIND',
      bindingTicket: 'account-social-binding-ticket',
      expiresIn: 300,
      maskedPhoneNumber: '138****8000',
    );
  }

  @override
  Future<IdentityLoginPayload> loginWithApple({
    required String authorizationCode,
    required String identityToken,
    required String rawNonce,
    String? givenName,
    String? familyName,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    appleLoginRequestCount += 1;
    expect(authorizationCode, 'apple-authorization-code');
    expect(identityToken, 'apple-identity-token');
    expect(rawNonce, 'apple-raw-nonce');
    expect(deviceId, isNotEmpty);
    return IdentityLoginPayload(
      provider: 'APPLE',
      sandbox: false,
      publicUserId: 'usr_backend_apple',
      providerBound: true,
      newUser: false,
      status: 'APPLICATION_TOKEN_ISSUED',
      statusMessage: 'Memento Med 登录令牌签发成功',
      applicationTokenIssued: true,
      tokenType: 'Bearer',
      accessToken: 'apple-access-token',
      refreshToken: 'apple-refresh-token',
      expiresIn: 7200,
      refreshExpiresIn: 2592000,
      deviceId: 'dev_test_mobile',
      timestamp: DateTime.parse('2026-08-16T03:30:00Z'),
    );
  }

  @override
  Future<PhoneSmsCodePayload> sendAccountSocialBindingSmsCode({
    required String accessToken,
    required String bindingTicket,
    required bool slideVerified,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(accessToken, isNotEmpty);
    expect(bindingTicket, 'account-social-binding-ticket');
    expect(slideVerified, isTrue);
    accountSocialSmsRequestCount += 1;
    return const PhoneSmsCodePayload(
      sent: true,
      expiresIn: 300,
      retryAfter: 60,
      debugCode: '654321',
    );
  }

  @override
  Future<AccountSocialBindingPayload> confirmAccountSocialBinding({
    required String accessToken,
    required String bindingTicket,
    required String verificationCode,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(accessToken, isNotEmpty);
    expect(bindingTicket, 'account-social-binding-ticket');
    expect(verificationCode, '654321');
    accountSocialConfirmRequestCount += 1;
    accountBoundProviders.add('ALIPAY');
    return const AccountSocialBindingPayload(
      provider: 'ALIPAY',
      operation: 'BIND',
      bound: true,
      changed: true,
    );
  }

  @override
  Future<IdentityTokenRefreshPayload> refreshApplicationTokens({
    required String refreshToken,
    String? deviceId,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    tokenRefreshRequestCount += 1;
    expect(refreshToken, isNotEmpty);
    expect(deviceId, 'dev_test_mobile');
    if (rejectTokenRefreshRequests) {
      throw const IdentityAuthApiException(
        'The login session has expired.',
        code: 'REFRESH_TOKEN_EXPIRED',
        statusCode: 401,
      );
    }
    return IdentityTokenRefreshPayload(
      tokenType: 'Bearer',
      accessToken: 'refreshed-access-token',
      refreshToken: 'rotated-refresh-token-$tokenRefreshRequestCount',
      expiresIn: 7200,
      refreshExpiresIn: 2592000,
      deviceId: 'dev_test_mobile',
      timestamp: DateTime.now().toUtc(),
    );
  }

  @override
  Future<IdentityLoginPayload> loginWithAlipaySandboxCode({
    required String authorizationCode,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(authorizationCode, 'sandbox-auth-code');
    expect(clientType, 'APP');

    return IdentityLoginPayload(
      provider: 'ALIPAY',
      sandbox: true,
      publicUserId: 'usr_backend_001',
      providerBound: true,
      newUser: true,
      status: 'APPLICATION_TOKEN_ISSUED',
      statusMessage: 'Memento Med 登录令牌签发成功',
      applicationTokenIssued: true,
      tokenType: 'Bearer',
      accessToken: 'access-token',
      refreshToken: 'refresh-token',
      expiresIn: 7200,
      refreshExpiresIn: 2592000,
      deviceId: 'dev_test_mobile',
      timestamp: DateTime.parse('2026-08-13T02:30:00Z'),
    );
  }

  @override
  Future<IdentityLoginPayload> loginWithDevelopmentAccount({
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(clientType, 'APP');

    return IdentityLoginPayload(
      provider: 'DEV',
      sandbox: true,
      publicUserId: 'usr_dev_mingming',
      providerBound: false,
      newUser: false,
      status: 'APPLICATION_TOKEN_ISSUED',
      statusMessage: 'Memento Med 登录令牌签发成功',
      applicationTokenIssued: true,
      tokenType: 'Bearer',
      accessToken: 'dev-access-token',
      refreshToken: 'dev-refresh-token',
      expiresIn: 7200,
      refreshExpiresIn: 2592000,
      deviceId: 'dev_test_mobile',
      timestamp: DateTime.parse('2026-08-13T03:30:00Z'),
    );
  }

  @override
  Future<IdentityLoginPayload> loginWithDevelopmentSocialAccount({
    required String provider,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    lastDevelopmentSocialProvider = provider;
    if (rejectDevelopmentSocialLogin) {
      throw const IdentityAuthApiException(
        'OAuth provider rejected the authorization request.',
        code: 'ALIPAY_AUTHORIZATION_FAILED',
        statusCode: 401,
      );
    }
    if (requirePhoneBindingForDevelopmentSocial) {
      return IdentityLoginPayload(
        provider: provider,
        sandbox: true,
        publicUserId: '',
        providerBound: false,
        newUser: false,
        status: 'PHONE_BINDING_REQUIRED',
        statusMessage: '首次三方登录需要验证手机号',
        applicationTokenIssued: false,
        tokenType: '',
        accessToken: '',
        refreshToken: '',
        expiresIn: 0,
        refreshExpiresIn: 0,
        deviceId: '',
        bindingTicket: 'social-binding-ticket',
        bindingExpiresIn: 300,
        timestamp: DateTime.parse('2026-08-13T03:30:00Z'),
      );
    }
    return _socialLoginPayload(provider);
  }

  @override
  Future<PhoneSmsCodePayload> sendPhoneSmsCode({
    required String phoneNumber,
    required bool slideVerified,
    String purpose = 'LOGIN',
    String? bindingTicket,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(phoneNumber, '13800138000');
    expect(slideVerified, isTrue);
    lastSmsPurpose = purpose;
    lastSmsBindingTicket = bindingTicket;
    smsCodeRequestCount += 1;
    return const PhoneSmsCodePayload(
      sent: true,
      expiresIn: 300,
      retryAfter: 60,
      debugCode: '123456',
    );
  }

  @override
  Future<IdentityLoginPayload> completeSocialPhoneBinding({
    required String bindingTicket,
    required String phoneNumber,
    required String verificationCode,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    socialPhoneBindingRequestCount += 1;
    expect(bindingTicket, 'social-binding-ticket');
    expect(phoneNumber, '13800138000');
    expect(verificationCode, '123456');
    if (rejectSocialPhoneBindingWithExpiredTicket) {
      throw const IdentityAuthApiException(
        'Social binding ticket is invalid, expired, or already used.',
        code: 'SOCIAL_BINDING_TICKET_INVALID',
        statusCode: 401,
      );
    }
    return _socialLoginPayload(lastDevelopmentSocialProvider ?? 'ALIPAY');
  }

  @override
  Future<IdentityLoginPayload> loginWithPhoneSmsCode({
    required String phoneNumber,
    required String verificationCode,
    String clientType = 'APP',
    String? deviceId,
    String? deviceName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(phoneNumber, '13800138000');
    expect(verificationCode, '123456');
    expect(clientType, 'APP');
    phoneLoginPerformed = true;

    return IdentityLoginPayload(
      provider: 'PHONE',
      sandbox: false,
      publicUserId: 'usr_phone_001',
      providerBound: true,
      newUser: true,
      status: 'APPLICATION_TOKEN_ISSUED',
      statusMessage: 'Memento Med 登录令牌签发成功',
      applicationTokenIssued: true,
      tokenType: 'Bearer',
      accessToken: 'phone-access-token',
      refreshToken: 'phone-refresh-token',
      expiresIn: 7200,
      refreshExpiresIn: 2592000,
      deviceId: 'dev_test_mobile',
      timestamp: DateTime.parse('2026-08-13T04:30:00Z'),
    );
  }

  @override
  Future<IdentityAccountProfilePayload> getCurrentAccountProfile({
    required String accessToken,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(accessToken, isNotEmpty);
    profileRequestCount += 1;
    if (rejectProfileRequests) {
      throw const IdentityAuthApiException('Profile refresh disabled in test.');
    }

    if (accessToken == 'access-token') {
      return IdentityAccountProfilePayload(
        publicUserId: 'usr_backend_001',
        displayName: updatedDisplayName ?? 'Memento Med Learner',
        avatarUrl: '',
        accountStatus: 'ENABLED',
        registrationProvider: 'ALIPAY',
        lastLoginAt: DateTime.parse('2026-08-13T02:30:00Z'),
        phoneBound: true,
        trustedDeviceEnabled: false,
        boundProviders: const ['ALIPAY'],
        clinicalTrainingStage: updatedClinicalTrainingStage ?? '',
        primaryDepartment: updatedPrimaryDepartment ?? '',
      );
    }

    if (accessToken == 'apple-access-token') {
      return IdentityAccountProfilePayload(
        publicUserId: 'usr_backend_apple',
        displayName: updatedDisplayName ?? 'Sherwin Zeng',
        avatarUrl: '',
        accountStatus: 'ENABLED',
        registrationProvider: 'APPLE',
        lastLoginAt: DateTime.parse('2026-08-16T03:30:00Z'),
        phoneBound: true,
        trustedDeviceEnabled: false,
        boundProviders: const ['APPLE'],
        clinicalTrainingStage: updatedClinicalTrainingStage ?? '',
        primaryDepartment: updatedPrimaryDepartment ?? '',
      );
    }

    if (accessToken == 'phone-access-token' ||
        (phoneLoginPerformed && accessToken == 'refreshed-access-token')) {
      return IdentityAccountProfilePayload(
        publicUserId: 'usr_phone_001',
        displayName: updatedDisplayName ?? 'Memento Med Learner',
        avatarUrl: '',
        accountStatus: 'ENABLED',
        registrationProvider: 'PHONE',
        lastLoginAt: DateTime.parse('2026-08-13T04:30:00Z'),
        phoneBound: true,
        trustedDeviceEnabled: false,
        boundProviders: accountBoundProviders.toList(growable: false),
        clinicalTrainingStage: updatedClinicalTrainingStage ?? '',
        primaryDepartment: updatedPrimaryDepartment ?? '',
      );
    }

    return IdentityAccountProfilePayload(
      publicUserId: 'usr_dev_mingming',
      displayName: updatedDisplayName ?? 'Memento Med Dev Learner',
      avatarUrl: '',
      accountStatus: 'ENABLED',
      registrationProvider: 'DEV',
      lastLoginAt: DateTime.parse('2026-08-13T03:30:00Z'),
      phoneBound: false,
      trustedDeviceEnabled: false,
      boundProviders: const [],
      clinicalTrainingStage: updatedClinicalTrainingStage ?? '',
      primaryDepartment: updatedPrimaryDepartment ?? '',
    );
  }

  @override
  Future<IdentityAccountProfilePayload> updateCurrentAccountProfile({
    required String accessToken,
    required String displayName,
    required String clinicalTrainingStage,
    required String primaryDepartment,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(accessToken, isNotEmpty);
    expect(displayName.trim(), isNotEmpty);
    profileUpdateRequestCount += 1;
    if (rejectNextProfileUpdateWithSessionRevoked) {
      rejectNextProfileUpdateWithSessionRevoked = false;
      throw const IdentityAuthApiException(
        'This login session has ended. Sign in again.',
        code: 'SESSION_REVOKED',
        statusCode: 401,
      );
    }
    updatedDisplayName = displayName.trim();
    updatedClinicalTrainingStage = clinicalTrainingStage;
    updatedPrimaryDepartment = primaryDepartment;
    return IdentityAccountProfilePayload(
      publicUserId: 'usr_dev_mingming',
      displayName: updatedDisplayName!,
      avatarUrl: '',
      accountStatus: 'ENABLED',
      registrationProvider: 'DEV',
      lastLoginAt: DateTime.parse('2026-08-13T03:30:00Z'),
      phoneBound: false,
      trustedDeviceEnabled: false,
      boundProviders: const [],
      clinicalTrainingStage: clinicalTrainingStage,
      primaryDepartment: primaryDepartment,
    );
  }

  @override
  Future<IdentityAvatarUploadPayload> uploadCurrentAccountAvatar({
    required String accessToken,
    required Uint8List fileBytes,
    required String fileName,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(accessToken, isNotEmpty);
    expect(fileBytes, isNotEmpty);
    expect(fileName, isNotEmpty);
    avatarUploadRequestCount += 1;
    return const IdentityAvatarUploadPayload(
      avatarUrl: 'https://cdn.mingmingzeng.com/avatar/mobile-user.png',
    );
  }

  @override
  Future<IdentityLogoutPayload> logout({
    required String refreshToken,
    required String accessToken,
    String logoutScope = 'CURRENT_DEVICE',
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    logoutRequestCount += 1;
    lastLogoutRefreshToken = refreshToken;
    lastLogoutAccessToken = accessToken;
    expect(logoutScope, 'CURRENT_DEVICE');
    if (rejectLogoutRequests) {
      throw const IdentityAuthApiException('Logout disabled in test.');
    }
    return const IdentityLogoutPayload(
      logoutAccepted: true,
      refreshTokenRevoked: true,
      logoutScope: 'CURRENT_DEVICE',
    );
  }

  IdentityLoginPayload _socialLoginPayload(String provider) {
    return IdentityLoginPayload(
      provider: provider,
      sandbox: true,
      publicUserId: 'usr_backend_001',
      providerBound: true,
      newUser: false,
      status: 'APPLICATION_TOKEN_ISSUED',
      statusMessage: 'Memento Med 登录令牌签发成功',
      applicationTokenIssued: true,
      tokenType: 'Bearer',
      accessToken: 'access-token',
      refreshToken: 'refresh-token',
      expiresIn: 7200,
      refreshExpiresIn: 2592000,
      deviceId: 'dev_test_mobile',
      timestamp: DateTime.parse('2026-08-13T03:30:00Z'),
    );
  }
}
