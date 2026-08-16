import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/app/memento_med_app.dart';
import 'package:memento_med_app/src/core/localization/memento_locale_controller.dart';
import 'package:memento_med_app/src/core/theme/memento_theme_controller.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/auth/domain/entities/login_session_snapshot.dart';
import 'package:memento_med_app/src/shared/presentation/widgets/memento_account_avatar.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
void main() {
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
    expect(find.text('通过 QQ 登录'), findsOneWidget);
    expect(find.text('手机号登录'), findsOneWidget);
    expect(find.text('账号信息'), findsNothing);
    expect(find.text('安全设置'), findsNothing);
    expect(find.text('公开用户ID'), findsNothing);
    expect(find.text('退出登录'), findsNothing);
  });

  testWidgets('shows the signed-in user avatar in profile settings', (
    tester,
  ) async {
    const avatarUrl = 'https://example.test/profile-avatar.png';
    final authController = MementoAuthController();
    authController.value = LoginSessionSnapshot.unauthenticated().copyWith(
      authenticated: true,
      displayName: 'Medical Learner',
      avatarUrl: avatarUrl,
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

    final accountAvatar = tester.widget<MementoAccountAvatar>(
      find.byType(MementoAccountAvatar),
    );
    expect(accountAvatar.avatarUrl, avatarUrl);
    expect(find.text('Medical Learner'), findsOneWidget);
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
