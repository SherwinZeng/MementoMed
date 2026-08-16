import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';
import 'package:memento_med_app/src/app/memento_med_app.dart';
import 'package:memento_med_app/src/features/auth/application/login_session_service.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/auth/infrastructure/apple_authorization_service.dart';
import 'package:memento_med_app/src/features/auth/infrastructure/identity_auth_api_client.dart';
import 'package:memento_med_app/src/features/auth/presentation/pages/memento_login_page.dart';

import '../../support/fake_identity_auth_api_client.dart';
import '../../support/fake_device_identity_service.dart';
import '../../support/fake_apple_authorization_service.dart';
import '../../support/memory_login_session_storage.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
void main() {
  test(
    'native Apple authorization creates and caches a Memento session',
    () async {
      final identityAuthApiClient = FakeIdentityAuthApiClient();
      final loginSessionStorage = MemoryLoginSessionStorage();
      final loginSessionService = LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: loginSessionStorage,
        deviceIdentityService: FakeDeviceIdentityService(),
        appleAuthorizationService: FakeAppleAuthorizationService(),
      );

      final session = await loginSessionService.loginWithApple(
        displayProvider: 'Apple',
      );

      expect(identityAuthApiClient.appleLoginRequestCount, 1);
      expect(session.authenticated, isTrue);
      expect(session.provider, 'Apple');
      expect(session.publicUserId, 'usr_backend_apple');
      expect(session.accessToken, 'apple-access-token');
      expect(
        loginSessionStorage.cachedSession?.refreshToken,
        'apple-refresh-token',
      );
    },
  );

  test(
    'Apple account binding forwards native proof instead of a simulated code',
    () async {
      final identityAuthApiClient = FakeIdentityAuthApiClient();
      final loginSessionService = LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
        appleAuthorizationService: FakeAppleAuthorizationService(),
      );

      final result = await loginSessionService.authorizeAccountSocialBinding(
        accessToken: 'memento-access-token',
        provider: 'APPLE',
      );

      expect(identityAuthApiClient.accountSocialAuthorizationRequestCount, 1);
      expect(
        identityAuthApiClient.lastAccountSocialAuthorizationProvider,
        'APPLE',
      );
      expect(result.provider, 'APPLE');
      expect(result.bindingTicket, 'account-social-binding-ticket');
    },
  );

  testWidgets('explains a failed Apple account verification to the learner', (
    tester,
  ) async {
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: FakeIdentityAuthApiClient(),
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
        appleAuthorizationService: const FakeAppleAuthorizationService(
          failure: AppleAuthorizationFailure(
            code: 'APPLE_ACCOUNT_AUTHENTICATION_FAILED',
            message: 'Native Apple authorization failed.',
          ),
        ),
      ),
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    await _acceptLegalDocuments(tester);

    await tester.tap(find.text('通过 Apple 登录'));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 450));

    expect(find.text('Apple 账户验证失败，请检查 Apple ID、密码或双重认证后重试。'), findsOneWidget);
    expect(find.text('登录服务暂时不可用，请稍后再试。'), findsNothing);
    expect(authController.value.authenticated, isFalse);
  });

  testWidgets('logs in with Alipay and then shows account security', (
    tester,
  ) async {
    final loginSessionStorage = MemoryLoginSessionStorage();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: FakeIdentityAuthApiClient(),
        loginSessionStorage: loginSessionStorage,
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    await _acceptLegalDocuments(tester);

    await tester.tap(find.text('通过支付宝登录'));
    await tester.pumpAndSettle();

    expect(find.text('账号与安全'), findsOneWidget);

    final avatarAction = find.byTooltip('更换头像');
    await tester.ensureVisible(avatarAction);
    await tester.pumpAndSettle();
    await tester.tap(avatarAction);
    await tester.pumpAndSettle();
    expect(find.text('更换头像'), findsOneWidget);
    expect(find.text('你的新头像'), findsOneWidget);
    expect(find.text('从相册选择'), findsOneWidget);
    expect(find.text('铭铭在这里'), findsOneWidget);
    await tester.tap(find.byIcon(Icons.arrow_back_rounded));
    await tester.pumpAndSettle();

    final accountScrollView = find.byType(Scrollable).last;
    await tester.scrollUntilVisible(
      find.text('账号绑定'),
      260,
      scrollable: accountScrollView,
    );
    expect(find.text('绑定'), findsWidgets);
    await tester.scrollUntilVisible(
      find.text('账号信息'),
      260,
      scrollable: accountScrollView,
    );
    expect(find.text('正常'), findsOneWidget);
    await tester.scrollUntilVisible(
      find.text('安全设置'),
      260,
      scrollable: accountScrollView,
    );
    await tester.scrollUntilVisible(
      find.text('退出登录'),
      260,
      scrollable: accountScrollView,
    );
    await tester.pumpAndSettle();
    expect(find.text('退出登录'), findsOneWidget);
    expect(authController.value.authenticated, isTrue);
    expect(authController.value.provider, '支付宝');
    expect(authController.value.publicUserId, 'usr_backend_001');
    expect(loginSessionStorage.cachedSession?.publicUserId, 'usr_backend_001');
  });

  testWidgets('edits the medical learner profile above account bindings', (
    tester,
  ) async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final loginSessionStorage = MemoryLoginSessionStorage();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: loginSessionStorage,
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );
    await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();

    final accountScrollView = find.byType(Scrollable).last;
    await tester.scrollUntilVisible(
      find.text('个人资料'),
      260,
      scrollable: accountScrollView,
    );
    expect(
      tester.getTopLeft(find.text('个人资料')).dy,
      lessThan(tester.getTopLeft(find.text('账号绑定')).dy),
    );
    await tester.tap(find.text('个人资料'));
    await tester.pumpAndSettle();

    expect(find.text('编辑个人资料'), findsOneWidget);
    expect(find.text('铭铭更懂你的学习节奏'), findsOneWidget);
    await tester.enterText(find.byType(TextFormField), 'Sherwin');

    final profileDropdowns = find.byType(DropdownButtonFormField<String>);
    expect(profileDropdowns, findsNWidgets(2));
    await tester.tap(profileDropdowns.at(0));
    await tester.pumpAndSettle();
    await tester.tap(find.text('住院医师（规培）').last);
    await tester.pumpAndSettle();
    await tester.tap(profileDropdowns.at(1));
    await tester.pumpAndSettle();
    await tester.tap(find.text('神经内科').last);
    await tester.pumpAndSettle();
    await tester.ensureVisible(find.text('保存个人资料'));
    await tester.tap(find.text('保存个人资料'));
    await tester.pumpAndSettle();

    expect(identityAuthApiClient.profileUpdateRequestCount, 1);
    expect(identityAuthApiClient.updatedDisplayName, 'Sherwin');
    expect(
      identityAuthApiClient.updatedClinicalTrainingStage,
      'resident_physician',
    );
    expect(identityAuthApiClient.updatedPrimaryDepartment, 'neurology');
    expect(authController.value.displayName, 'Sherwin');
    expect(authController.value.clinicalTrainingStage, 'resident_physician');
    expect(authController.value.primaryDepartment, 'neurology');
    expect(loginSessionStorage.cachedSession?.displayName, 'Sherwin');
    expect(find.text('编辑个人资料'), findsNothing);
  });

  testWidgets(
    'saves a Chinese medical learner nickname from the profile editor',
    (tester) async {
      final identityAuthApiClient = FakeIdentityAuthApiClient();
      final loginSessionStorage = MemoryLoginSessionStorage();
      final authController = MementoAuthController(
        loginSessionService: LoginSessionService(
          identityAuthApiClient: identityAuthApiClient,
          loginSessionStorage: loginSessionStorage,
          deviceIdentityService: FakeDeviceIdentityService(),
        ),
      );
      await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');

      await tester.binding.setSurfaceSize(const Size(430, 932));
      addTearDown(() => tester.binding.setSurfaceSize(null));
      await tester.pumpWidget(
        MementoMedApp(
          locale: const Locale('zh'),
          authController: authController,
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('我的'));
      await tester.pumpAndSettle();
      await tester.tap(find.byIcon(Icons.settings_outlined));
      await tester.pumpAndSettle();
      await tester.tap(find.byTooltip('查看账号与安全'));
      await tester.pumpAndSettle();

      final accountScrollView = find.byType(Scrollable).last;
      await tester.scrollUntilVisible(
        find.text('个人资料'),
        260,
        scrollable: accountScrollView,
      );
      await tester.tap(find.text('个人资料'));
      await tester.pumpAndSettle();

      await tester.enterText(find.byType(TextFormField), '二进制小瑞');
      final profileDropdowns = find.byType(DropdownButtonFormField<String>);
      await tester.tap(profileDropdowns.at(0));
      await tester.pumpAndSettle();
      await tester.tap(find.text('住院医师（规培）').last);
      await tester.pumpAndSettle();
      await tester.tap(profileDropdowns.at(1));
      await tester.pumpAndSettle();
      await tester.tap(find.text('神经内科').last);
      await tester.pumpAndSettle();
      await tester.ensureVisible(find.text('保存个人资料'));
      await tester.tap(find.text('保存个人资料'));
      await tester.pumpAndSettle();

      expect(identityAuthApiClient.profileUpdateRequestCount, 1);
      expect(identityAuthApiClient.updatedDisplayName, '二进制小瑞');
      expect(authController.value.displayName, '二进制小瑞');
      expect(loginSessionStorage.cachedSession?.displayName, '二进制小瑞');
      expect(find.text('二进制小瑞'), findsOneWidget);
    },
  );

  test(
    'profile update refreshes once after gateway session state is lost',
    () async {
      final identityAuthApiClient = FakeIdentityAuthApiClient()
        ..rejectNextProfileUpdateWithSessionRevoked = true;
      final loginSessionStorage = MemoryLoginSessionStorage();
      final authController = MementoAuthController(
        loginSessionService: LoginSessionService(
          identityAuthApiClient: identityAuthApiClient,
          loginSessionStorage: loginSessionStorage,
          deviceIdentityService: FakeDeviceIdentityService(),
        ),
      );
      await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');
      authController.value = authController.value.copyWith(
        accessTokenExpiresAt: DateTime.now().add(const Duration(hours: 1)),
        refreshTokenExpiresAt: DateTime.now().add(const Duration(days: 30)),
      );

      await authController.updateCurrentProfile(
        displayName: 'Sherwin',
        clinicalTrainingStage: 'resident_physician',
        primaryDepartment: 'neurology',
      );

      expect(identityAuthApiClient.profileUpdateRequestCount, 2);
      expect(identityAuthApiClient.tokenRefreshRequestCount, 1);
      expect(authController.value.accessToken, 'refreshed-access-token');
      expect(authController.value.displayName, 'Sherwin');
      expect(authController.value.clinicalTrainingStage, 'resident_physician');
      expect(authController.value.primaryDepartment, 'neurology');
      expect(
        loginSessionStorage.cachedSession?.accessToken,
        'refreshed-access-token',
      );
    },
  );

  testWidgets(
    'renders the personal profile editor in English without overflow',
    (tester) async {
      final authController = MementoAuthController(
        loginSessionService: LoginSessionService(
          identityAuthApiClient: FakeIdentityAuthApiClient(),
          loginSessionStorage: MemoryLoginSessionStorage(),
          deviceIdentityService: FakeDeviceIdentityService(),
        ),
      );
      await authController.loginWithDevelopmentAccount(
        displayProvider: 'Alipay',
      );

      await tester.binding.setSurfaceSize(const Size(390, 844));
      addTearDown(() => tester.binding.setSurfaceSize(null));
      await tester.pumpWidget(
        MaterialApp(
          locale: const Locale('en'),
          localizationsDelegates: const [
            AppLocalizations.delegate,
            GlobalMaterialLocalizations.delegate,
            GlobalCupertinoLocalizations.delegate,
            GlobalWidgetsLocalizations.delegate,
          ],
          supportedLocales: AppLocalizations.supportedLocales,
          home: MementoLoginPage(authController: authController),
        ),
      );
      await tester.pumpAndSettle();
      await tester.scrollUntilVisible(
        find.text('Personal Profile'),
        240,
        scrollable: find.byType(Scrollable).last,
      );
      await tester.tap(find.text('Personal Profile'));
      await tester.pumpAndSettle();

      expect(find.text('Edit Personal Profile'), findsOneWidget);
      expect(find.text('Clinical training stage'), findsOneWidget);
      expect(find.text('Primary medical department'), findsOneWidget);
      expect(find.text('Save Personal Profile'), findsOneWidget);
    },
  );

  testWidgets('requires phone binding for a first QQ development login', (
    tester,
  ) async {
    final identityAuthApiClient = FakeIdentityAuthApiClient()
      ..requirePhoneBindingForDevelopmentSocial = true;
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    await _acceptLegalDocuments(tester);

    await tester.tap(find.text('通过 QQ 登录'));
    await tester.pumpAndSettle();
    expect(find.text('绑定手机号'), findsOneWidget);
    expect(find.textContaining('QQ认证已完成'), findsOneWidget);
    expect(find.text('手机号登录'), findsNothing);
    expect(authController.value.authenticated, isFalse);

    await tester.enterText(find.byType(TextField).first, '13800138000');
    await tester.enterText(find.byType(TextField).last, '123456');
    await authController.sendPhoneSmsCode(
      '13800138000',
      socialBindingTicket: 'social-binding-ticket',
    );
    await tester.ensureVisible(find.text('验证并绑定手机号'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('验证并绑定手机号'));
    await tester.pumpAndSettle();

    expect(identityAuthApiClient.lastDevelopmentSocialProvider, 'QQ');
    expect(identityAuthApiClient.lastSmsPurpose, 'BIND_PHONE');
    expect(identityAuthApiClient.lastSmsBindingTicket, 'social-binding-ticket');
    expect(authController.value.authenticated, isTrue);
    expect(authController.value.publicUserId, 'usr_backend_001');
  });

  testWidgets('returns to login and explains an OAuth2 failure', (
    tester,
  ) async {
    final identityAuthApiClient = FakeIdentityAuthApiClient()
      ..rejectDevelopmentSocialLogin = true;
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    await _acceptLegalDocuments(tester);

    await tester.tap(find.text('通过支付宝登录'));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 100));

    expect(find.text('登录 Memento Med'), findsOneWidget);
    expect(find.text('绑定手机号'), findsNothing);
    expect(find.text('支付宝登录没有完成，请重新尝试。'), findsOneWidget);
    expect(authController.value.authenticated, isFalse);
  });

  testWidgets('returns to login when the social binding ticket expires', (
    tester,
  ) async {
    final identityAuthApiClient = FakeIdentityAuthApiClient()
      ..requirePhoneBindingForDevelopmentSocial = true
      ..rejectSocialPhoneBindingWithExpiredTicket = true;
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    await _acceptLegalDocuments(tester);
    await tester.tap(find.text('通过支付宝登录'));
    await tester.pumpAndSettle();

    await tester.enterText(find.byType(TextField).first, '13800138000');
    await tester.enterText(find.byType(TextField).last, '123456');
    await tester.ensureVisible(find.text('验证并绑定手机号'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('验证并绑定手机号'));
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 450));

    expect(identityAuthApiClient.socialPhoneBindingRequestCount, 1);
    expect(find.text('支付宝授权已过期，请重新登录后再绑定手机号。'), findsOneWidget);
    expect(
      find.text('Social binding ticket is invalid, expired, or already used.'),
      findsNothing,
    );
    await tester.pumpAndSettle();
    expect(find.text('登录 Memento Med'), findsOneWidget);
    expect(find.text('绑定手机号'), findsNothing);
    expect(authController.value.authenticated, isFalse);
  });

  test('logout revokes backend refresh token and clears local cache', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final loginSessionStorage = MemoryLoginSessionStorage();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
      deviceIdentityService: FakeDeviceIdentityService(),
    );
    final authController = MementoAuthController(
      loginSessionService: loginSessionService,
    );
    await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');

    await authController.logout();

    expect(identityAuthApiClient.logoutRequestCount, 1);
    expect(identityAuthApiClient.lastLogoutRefreshToken, 'dev-refresh-token');
    expect(identityAuthApiClient.lastLogoutAccessToken, 'dev-access-token');
    expect(authController.value.authenticated, isFalse);
    expect(loginSessionStorage.cachedSession, isNull);
  });

  test('avatar upload updates and persists the local login session', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final loginSessionStorage = MemoryLoginSessionStorage();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: loginSessionStorage,
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );
    await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');

    await authController.uploadCurrentAvatar(
      fileBytes: Uint8List.fromList(const [0xFF, 0xD8, 0xFF, 0x01]),
      fileName: 'avatar.jpg',
    );

    expect(identityAuthApiClient.avatarUploadRequestCount, 1);
    expect(
      authController.value.avatarUrl,
      'https://cdn.mingmingzeng.com/avatar/mobile-user.png',
    );
    expect(
      loginSessionStorage.cachedSession?.avatarUrl,
      authController.value.avatarUrl,
    );
  });

  testWidgets('shows phone as linked after phone verification login', (
    tester,
  ) async {
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: FakeIdentityAuthApiClient(),
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );
    await authController.loginWithPhoneSmsCode(
      phoneNumber: '13800138000',
      verificationCode: '123456',
      displayProvider: '手机号',
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    final accountScrollView = find.byType(Scrollable).last;
    await tester.scrollUntilVisible(
      find.text('账号绑定'),
      260,
      scrollable: accountScrollView,
    );
    await tester.scrollUntilVisible(
      find.text('支付宝'),
      120,
      scrollable: accountScrollView,
    );

    expect(find.text('已绑定'), findsOneWidget);
    expect(authController.value.phoneBound, isTrue);

    await tester.scrollUntilVisible(
      find.text('退出登录'),
      260,
      scrollable: find.byType(Scrollable).last,
    );
    await tester.tap(find.text('退出登录'));
    await tester.pumpAndSettle();

    expect(authController.value.authenticated, isFalse);
    expect(find.text('医学成长助手'), findsOneWidget);
  });

  testWidgets('binds and reopens Alipay as a phone-verified rebind flow', (
    tester,
  ) async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );
    await authController.loginWithPhoneSmsCode(
      phoneNumber: '13800138000',
      verificationCode: '123456',
      displayProvider: '手机号',
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), authController: authController),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();
    final bindingScrollView = find.byType(Scrollable).last;
    await tester.scrollUntilVisible(
      find.text('账号绑定'),
      260,
      scrollable: bindingScrollView,
    );
    await tester.drag(bindingScrollView, const Offset(0, -180));
    await tester.pumpAndSettle();
    await tester.ensureVisible(find.text('支付宝'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('支付宝'));
    await tester.pumpAndSettle();

    expect(find.text('绑定支付宝'), findsOneWidget);
    expect(find.text('铭铭陪你守好账号'), findsOneWidget);
    await tester.tap(find.text('授权支付宝账号'));
    await tester.pumpAndSettle();
    expect(find.text('验证当前手机号'), findsWidgets);

    final smsCode = await authController.sendAccountSocialBindingSmsCode(
      bindingTicket: 'account-social-binding-ticket',
    );
    expect(find.textContaining('138****8000'), findsOneWidget);
    await tester.enterText(find.byType(TextField).last, smsCode.debugCode);
    await tester.tap(find.text('验证并完成绑定'));
    await tester.pumpAndSettle();

    expect(identityAuthApiClient.accountSocialAuthorizationRequestCount, 1);
    expect(identityAuthApiClient.accountSocialSmsRequestCount, 1);
    expect(identityAuthApiClient.accountSocialConfirmRequestCount, 1);
    expect(authController.value.boundProviders, contains('ALIPAY'));
    expect(find.text('已绑定'), findsNWidgets(2));

    await tester.ensureVisible(find.text('支付宝'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('支付宝'));
    await tester.pumpAndSettle();
    expect(find.text('换绑支付宝'), findsOneWidget);
    expect(find.text('验证并完成换绑'), findsNothing);
  });

  test('logout clears local cache when backend logout fails', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient()
      ..rejectLogoutRequests = true;
    final loginSessionStorage = MemoryLoginSessionStorage();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
      deviceIdentityService: FakeDeviceIdentityService(),
    );
    final authController = MementoAuthController(
      loginSessionService: loginSessionService,
    );
    await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');

    await authController.logout();

    expect(identityAuthApiClient.logoutRequestCount, 1);
    expect(authController.value.authenticated, isFalse);
    expect(loginSessionStorage.cachedSession, isNull);
  });

  test('logs in with phone verification service flow', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: MemoryLoginSessionStorage(),
      deviceIdentityService: FakeDeviceIdentityService(),
    );

    final smsCodePayload = await loginSessionService.sendPhoneSmsCode(
      '13800138000',
    );
    final session = await loginSessionService.loginWithPhoneSmsCode(
      phoneNumber: '13800138000',
      verificationCode: smsCodePayload.debugCode,
      displayProvider: '手机号',
    );

    expect(identityAuthApiClient.smsCodeRequestCount, 1);
    expect(session.authenticated, isTrue);
    expect(session.provider, '手机号');
    expect(session.publicUserId, 'usr_phone_001');
    expect(session.phoneBound, isTrue);
  });

  test('restores cached session without requesting account profile', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final loginSessionStorage = MemoryLoginSessionStorage();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
      deviceIdentityService: FakeDeviceIdentityService(),
    );

    final signedInSession = await loginSessionService
        .loginWithDevelopmentAccount(displayProvider: '支付宝');
    expect(signedInSession.authenticated, isTrue);
    expect(identityAuthApiClient.profileRequestCount, 1);

    identityAuthApiClient.rejectProfileRequests = true;
    identityAuthApiClient.profileRequestCount = 0;
    final restoredSession = await LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
      deviceIdentityService: FakeDeviceIdentityService(),
    ).loadCurrentSession();

    expect(restoredSession.authenticated, isTrue);
    expect(restoredSession.publicUserId, 'usr_dev_mingming');
    expect(restoredSession.provider, '支付宝');
    expect(identityAuthApiClient.profileRequestCount, 0);
  });

  test(
    'restores the updated medical learner profile from secure cache',
    () async {
      final identityAuthApiClient = FakeIdentityAuthApiClient();
      final loginSessionStorage = MemoryLoginSessionStorage();
      final authController = MementoAuthController(
        loginSessionService: LoginSessionService(
          identityAuthApiClient: identityAuthApiClient,
          loginSessionStorage: loginSessionStorage,
          deviceIdentityService: FakeDeviceIdentityService(),
        ),
      );
      await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');

      await authController.updateCurrentProfile(
        displayName: 'Sherwin',
        clinicalTrainingStage: 'resident_physician',
        primaryDepartment: 'neurology',
      );
      identityAuthApiClient.rejectProfileRequests = true;
      identityAuthApiClient.profileRequestCount = 0;

      final restoredSession = await LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: loginSessionStorage,
        deviceIdentityService: FakeDeviceIdentityService(),
      ).loadCurrentSession();

      expect(restoredSession.displayName, 'Sherwin');
      expect(restoredSession.clinicalTrainingStage, 'resident_physician');
      expect(restoredSession.primaryDepartment, 'neurology');
      expect(identityAuthApiClient.profileRequestCount, 0);
    },
  );

  test(
    'rotates an expired access token and persists both new tokens',
    () async {
      final identityAuthApiClient = FakeIdentityAuthApiClient();
      final loginSessionStorage = MemoryLoginSessionStorage();
      final authController = MementoAuthController(
        loginSessionService: LoginSessionService(
          identityAuthApiClient: identityAuthApiClient,
          loginSessionStorage: loginSessionStorage,
          deviceIdentityService: FakeDeviceIdentityService(),
        ),
      );
      await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');
      authController.value = authController.value.copyWith(
        accessTokenExpiresAt: DateTime.now().subtract(
          const Duration(minutes: 1),
        ),
      );

      final accessToken = await authController.getValidAccessToken();

      expect(accessToken, 'refreshed-access-token');
      expect(identityAuthApiClient.tokenRefreshRequestCount, 1);
      expect(authController.value.refreshToken, 'rotated-refresh-token-1');
      expect(
        loginSessionStorage.cachedSession?.refreshToken,
        'rotated-refresh-token-1',
      );
    },
  );

  test('coalesces concurrent access token refresh requests', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: MemoryLoginSessionStorage(),
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );
    await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');
    authController.value = authController.value.copyWith(
      accessTokenExpiresAt: DateTime.now().subtract(const Duration(minutes: 1)),
    );

    final tokens = await Future.wait([
      authController.getValidAccessToken(),
      authController.getValidAccessToken(),
    ]);

    expect(tokens, everyElement('refreshed-access-token'));
    expect(identityAuthApiClient.tokenRefreshRequestCount, 1);
  });

  test('clears the local session when refresh is rejected', () async {
    final identityAuthApiClient = FakeIdentityAuthApiClient()
      ..rejectTokenRefreshRequests = true;
    final loginSessionStorage = MemoryLoginSessionStorage();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: identityAuthApiClient,
        loginSessionStorage: loginSessionStorage,
        deviceIdentityService: FakeDeviceIdentityService(),
      ),
    );
    await authController.loginWithDevelopmentAccount(displayProvider: '支付宝');
    authController.value = authController.value.copyWith(
      accessTokenExpiresAt: DateTime.now().subtract(const Duration(minutes: 1)),
    );

    await expectLater(
      authController.getValidAccessToken(),
      throwsA(isA<IdentityAuthApiException>()),
    );

    expect(authController.value.authenticated, isFalse);
    expect(loginSessionStorage.cachedSession, isNull);
  });
}

/// Accepts the service agreement and privacy policy on the login page.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
Future<void> _acceptLegalDocuments(WidgetTester tester) async {
  final consentCheckbox = find.byType(Checkbox);
  expect(consentCheckbox, findsOneWidget);
  await tester.ensureVisible(consentCheckbox);
  await tester.pumpAndSettle();
  await tester.tap(consentCheckbox);
  await tester.pumpAndSettle();
}
