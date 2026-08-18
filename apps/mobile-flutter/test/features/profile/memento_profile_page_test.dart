import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/app/memento_med_app.dart';
import 'package:memento_med_app/src/core/localization/memento_locale_controller.dart';
import 'package:memento_med_app/src/core/theme/memento_theme_controller.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/auth/domain/entities/login_session_snapshot.dart';
import 'package:memento_med_app/src/features/notifications/application/meal_reminder_controller.dart';
import 'package:memento_med_app/src/shared/presentation/widgets/memento_account_avatar.dart';

import '../../support/fake_meal_reminder_gateway.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  testWidgets('enables Mingming meal reminders from the red profile bell', (
    tester,
  ) async {
    final gateway = FakeMealReminderGateway(permissionRequestResult: true);
    final reminderController = MealReminderController(gateway: gateway);

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(
        locale: const Locale('zh'),
        mealReminderController: reminderController,
        showLaunchTransition: false,
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();

    expect(find.byTooltip('通知未开启'), findsOneWidget);
    expect(
      find.byKey(const ValueKey('notification-disabled-indicator')),
      findsOneWidget,
    );

    await tester.tap(find.byTooltip('通知未开启'));
    await tester.pumpAndSettle();

    expect(find.text('允许铭铭提醒你吃饭'), findsOneWidget);
    expect(find.text('07:30'), findsOneWidget);
    expect(find.text('11:30'), findsOneWidget);
    expect(find.text('17:30'), findsOneWidget);
    expect(find.text('铭铭提醒您，工作再累也要记得吃饭。'), findsOneWidget);

    await tester.tap(find.text('允许通知'));
    await tester.pumpAndSettle();

    expect(gateway.scheduleCallCount, 1);
    expect(find.byTooltip('通知已开启'), findsOneWidget);
    expect(
      find.byKey(const ValueKey('notification-disabled-indicator')),
      findsNothing,
    );
  });

  testWidgets('opens system settings after notification permission is denied', (
    tester,
  ) async {
    final gateway = FakeMealReminderGateway();
    final reminderController = MealReminderController(gateway: gateway);

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    await tester.pumpWidget(
      MementoMedApp(
        locale: const Locale('zh'),
        mealReminderController: reminderController,
        showLaunchTransition: false,
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();
    await tester.tap(find.byTooltip('通知未开启'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('允许通知'));
    await tester.pumpAndSettle();

    expect(find.text('通知还没有开启'), findsOneWidget);
    expect(find.text('前往系统设置'), findsOneWidget);

    await tester.tap(find.text('前往系统设置'));
    await tester.pumpAndSettle();

    expect(gateway.openSettingsCallCount, 1);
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
        showLaunchTransition: false,
      ),
    );

    await tester.tap(find.text('我的'));
    await tester.pumpAndSettle();

    expect(find.text('铭铭值班中'), findsOneWidget);
    expect(find.text('同学，\n今天也稳住节奏'), findsOneWidget);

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

    await tester.pumpWidget(
      MementoMedApp(locale: const Locale('zh'), showLaunchTransition: false),
    );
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

    expect(find.text('Medical Learner，\n今天也稳住节奏'), findsOneWidget);
    expect(find.text('主任模式'), findsNothing);
    expect(find.text('铭铭值班中'), findsOneWidget);

    authController.value = authController.value.copyWith(displayName: '二进制小瑞');
    await tester.pump();

    final updatedHeroTitle = find.text('二进制小瑞，\n今天也稳住节奏');
    expect(updatedHeroTitle, findsOneWidget);
    expect(tester.getSize(updatedHeroTitle).height, lessThanOrEqualTo(60));
    expect(find.text('Medical Learner，\n今天也稳住节奏'), findsNothing);

    await tester.tap(find.byIcon(Icons.settings_outlined));
    await tester.pumpAndSettle();

    final accountAvatar = tester.widget<MementoAccountAvatar>(
      find.byType(MementoAccountAvatar),
    );
    expect(accountAvatar.avatarUrl, avatarUrl);
    expect(find.text('二进制小瑞'), findsOneWidget);
  });

  testWidgets('keeps English disabled while Mingming is learning', (
    tester,
  ) async {
    final localeController = MementoLocaleController(
      initialPreference: MementoLocalePreference.simplifiedChinese,
    );

    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    await tester.pumpWidget(
      MementoMedApp(
        localeController: localeController,
        showLaunchTransition: false,
      ),
    );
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
