import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';
import 'package:memento_med_app/src/app/memento_med_app.dart';
import 'package:memento_med_app/src/core/localization/memento_locale_controller.dart';
import 'package:memento_med_app/src/core/theme/memento_theme_controller.dart';
import 'package:memento_med_app/src/features/auth/application/login_session_service.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/auth/domain/entities/login_session_snapshot.dart';
import 'package:memento_med_app/src/features/auth/domain/login_session_storage.dart';
import 'package:memento_med_app/src/features/auth/infrastructure/identity_auth_api_client.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/memory_algorithm_option.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/memory_algorithm_api_client.dart';
import 'package:memento_med_app/src/features/learning/presentation/pages/medical_learning_page.dart';

void main() {
  testWidgets('renders Mingming home dashboard', (tester) async {
    await tester.pumpWidget(MementoMedApp(locale: const Locale('zh')));

    expect(find.text('MementoMed · 铭铭'), findsOneWidget);
    expect(find.text('医学成长助手'), findsOneWidget);
    expect(find.text('开始今日任务'), findsOneWidget);
    expect(find.text('学习模块'), findsOneWidget);
    expect(find.text('铭铭提醒'), findsOneWidget);
  });

  testWidgets('opens primary medical workspaces from home modules', (
    tester,
  ) async {
    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(MementoMedApp(locale: const Locale('zh')));

    await tester.ensureVisible(find.text('学习模块'));
    await tester.tap(find.text('学习模块'));
    await tester.pumpAndSettle();
    expect(find.text('今天 12 个词卡到期'), findsOneWidget);
    expect(find.text('科室词库'), findsOneWidget);

    await tester.tap(find.text('首页'));
    await tester.pumpAndSettle();
    await tester.ensureVisible(find.text('临床训练'));
    await tester.tap(find.text('临床训练'));
    await tester.pumpAndSettle();
    expect(find.text('病例推理'), findsOneWidget);
    expect(find.text('今日病例'), findsOneWidget);

    await tester.tap(find.text('首页'));
    await tester.pumpAndSettle();
    await tester.ensureVisible(find.text('规培工具'));
    await tester.tap(find.text('规培工具'));
    await tester.pumpAndSettle();
    expect(find.text('交班模板'), findsOneWidget);
    expect(find.text('值班清单'), findsOneWidget);
  });

  testWidgets('shows available memory algorithms when FSRS is tapped', (
    tester,
  ) async {
    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(
      MaterialApp(
        locale: const Locale('zh'),
        localizationsDelegates: const [
          AppLocalizations.delegate,
          GlobalMaterialLocalizations.delegate,
          GlobalCupertinoLocalizations.delegate,
          GlobalWidgetsLocalizations.delegate,
        ],
        supportedLocales: AppLocalizations.supportedLocales,
        home: Scaffold(
          body: MedicalLearningPage(
            memoryAlgorithmApiClient: _FakeMemoryAlgorithmApiClient(),
          ),
        ),
      ),
    );

    await tester.tap(find.text('FSRS').first);
    await tester.pump();
    await tester.pumpAndSettle();

    expect(find.text('当前支持的记忆算法'), findsOneWidget);
    expect(find.text('艾宾浩斯记忆曲线'), findsOneWidget);
    expect(find.text('SM-2 间隔重复算法'), findsOneWidget);
    expect(find.text('FSRS 自由间隔重复算法'), findsOneWidget);
  });

  testWidgets('keeps theme and language settings under profile', (
    tester,
  ) async {
    final localeController = MementoLocaleController(
      initialPreference: MementoLocalePreference.simplifiedChinese,
    );
    final themeController = MementoThemeController();

    await tester.pumpWidget(
      MementoMedApp(
        localeController: localeController,
        themeController: themeController,
      ),
    );

    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();

    expect(find.text('主任模式'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();

    expect(themeController.value, ThemeMode.system);
    expect(find.text('未登录'), findsOneWidget);
    expect(find.text('设置'), findsOneWidget);
    expect(find.text('主题'), findsOneWidget);
    expect(find.text('语言'), findsOneWidget);
    expect(find.text('跟随系统'), findsAtLeastNWidgets(1));
  });

  testWidgets('opens account security from the profile avatar', (tester) async {
    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(MementoMedApp(locale: const Locale('zh')));
    await tester.pumpAndSettle();

    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('查看账号与安全'));
    await tester.pumpAndSettle();

    expect(find.text('登录 Memento Med'), findsOneWidget);
    expect(find.text('选择登录方式'), findsOneWidget);
    expect(find.text('通过 Apple 登录'), findsOneWidget);
    expect(find.text('通过微信登录'), findsOneWidget);
    expect(find.text('通过支付宝登录'), findsOneWidget);
    expect(find.text('手机号登录'), findsOneWidget);
    expect(find.text('账号信息'), findsNothing);
    expect(find.text('安全设置'), findsNothing);
    expect(find.text('公开用户ID'), findsNothing);
    expect(find.text('退出登录'), findsNothing);
  });

  testWidgets('logs in with Alipay and then shows account security', (
    tester,
  ) async {
    final loginSessionStorage = _MemoryLoginSessionStorage();
    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        identityAuthApiClient: _FakeIdentityAuthApiClient(),
        loginSessionStorage: loginSessionStorage,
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

    await tester.tap(find.text('通过支付宝登录'));
    await tester.pumpAndSettle();

    expect(find.text('账号与安全'), findsOneWidget);
    expect(find.text('账号信息'), findsOneWidget);
    expect(find.text('安全设置'), findsOneWidget);
    expect(find.text('正常'), findsOneWidget);
    await tester.drag(find.byType(CustomScrollView), const Offset(0, -520));
    await tester.pumpAndSettle();
    expect(find.text('退出登录'), findsOneWidget);
    expect(authController.value.authenticated, isTrue);
    expect(authController.value.provider, '支付宝');
    expect(authController.value.publicUserId, 'usr_dev_mingming');
    expect(loginSessionStorage.cachedSession?.publicUserId, 'usr_dev_mingming');
  });

  test('logout revokes backend refresh token and clears local cache', () async {
    final identityAuthApiClient = _FakeIdentityAuthApiClient();
    final loginSessionStorage = _MemoryLoginSessionStorage();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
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

  test('logout clears local cache when backend logout fails', () async {
    final identityAuthApiClient = _FakeIdentityAuthApiClient()
      ..rejectLogoutRequests = true;
    final loginSessionStorage = _MemoryLoginSessionStorage();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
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
    final identityAuthApiClient = _FakeIdentityAuthApiClient();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: _MemoryLoginSessionStorage(),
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
    final identityAuthApiClient = _FakeIdentityAuthApiClient();
    final loginSessionStorage = _MemoryLoginSessionStorage();
    final loginSessionService = LoginSessionService(
      identityAuthApiClient: identityAuthApiClient,
      loginSessionStorage: loginSessionStorage,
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
    ).loadCurrentSession();

    expect(restoredSession.authenticated, isTrue);
    expect(restoredSession.publicUserId, 'usr_dev_mingming');
    expect(restoredSession.provider, '支付宝');
    expect(identityAuthApiClient.profileRequestCount, 0);
  });

  testWidgets('keeps English disabled while Mingming is learning', (
    tester,
  ) async {
    final localeController = MementoLocaleController(
      initialPreference: MementoLocalePreference.simplifiedChinese,
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(MementoMedApp(localeController: localeController));
    await tester.pumpAndSettle();

    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();
    await tester.tap(find.text('English'));
    await tester.pump();

    expect(localeController.value, MementoLocalePreference.simplifiedChinese);
    expect(find.text('铭铭正在学习英文界面，先用中文继续。'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });
}

class _MemoryLoginSessionStorage implements LoginSessionStorage {
  LoginSessionSnapshot? cachedSession;

  @override
  Future<LoginSessionSnapshot?> read() async {
    return cachedSession;
  }

  @override
  Future<void> write(LoginSessionSnapshot session) async {
    cachedSession = session;
  }

  @override
  Future<void> clear() async {
    cachedSession = null;
  }
}

class _FakeMemoryAlgorithmApiClient extends MemoryAlgorithmApiClient {
  _FakeMemoryAlgorithmApiClient()
    : super(baseUri: Uri.parse('http://localhost'));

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

class _FakeIdentityAuthApiClient extends IdentityAuthApiClient {
  _FakeIdentityAuthApiClient() : super(baseUri: Uri.parse('http://localhost'));

  int profileRequestCount = 0;
  bool rejectProfileRequests = false;
  int smsCodeRequestCount = 0;
  int logoutRequestCount = 0;
  bool rejectLogoutRequests = false;
  String? lastLogoutRefreshToken;
  String? lastLogoutAccessToken;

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
      timestamp: DateTime.parse('2026-08-13T03:30:00Z'),
    );
  }

  @override
  Future<PhoneSmsCodePayload> sendPhoneSmsCode({
    required String phoneNumber,
    required bool slideVerified,
    IdentityLocaleHeader localeHeader = IdentityLocaleHeader.simplifiedChinese,
  }) async {
    expect(phoneNumber, '13800138000');
    expect(slideVerified, isTrue);
    smsCodeRequestCount += 1;
    return const PhoneSmsCodePayload(
      sent: true,
      expiresIn: 300,
      retryAfter: 60,
      debugCode: '123456',
    );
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
        displayName: 'Memento Med Learner',
        avatarUrl: '',
        accountStatus: 'ENABLED',
        registrationProvider: 'ALIPAY',
        lastLoginAt: DateTime.parse('2026-08-13T02:30:00Z'),
        phoneBound: false,
        trustedDeviceEnabled: false,
        boundProviders: const ['ALIPAY'],
      );
    }

    if (accessToken == 'phone-access-token') {
      return IdentityAccountProfilePayload(
        publicUserId: 'usr_phone_001',
        displayName: 'Memento Med Learner',
        avatarUrl: '',
        accountStatus: 'ENABLED',
        registrationProvider: 'PHONE',
        lastLoginAt: DateTime.parse('2026-08-13T04:30:00Z'),
        phoneBound: true,
        trustedDeviceEnabled: false,
        boundProviders: const [],
      );
    }

    return IdentityAccountProfilePayload(
      publicUserId: 'usr_dev_mingming',
      displayName: 'Memento Med Dev Learner',
      avatarUrl: '',
      accountStatus: 'ENABLED',
      registrationProvider: 'DEV',
      lastLoginAt: DateTime.parse('2026-08-13T03:30:00Z'),
      phoneBound: false,
      trustedDeviceEnabled: false,
      boundProviders: const [],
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
}
