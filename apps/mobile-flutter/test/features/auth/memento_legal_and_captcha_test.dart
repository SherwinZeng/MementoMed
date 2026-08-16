import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';
import 'package:memento_med_app/src/features/auth/application/login_session_service.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/auth/presentation/pages/memento_login_page.dart';

import '../../support/fake_device_identity_service.dart';
import '../../support/fake_identity_auth_api_client.dart';
import '../../support/memory_login_session_storage.dart';

/// Verifies the localized legal reader and branded anti-bot experience.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
void main() {
  testWidgets('opens the in-app service agreement and privacy policy', (
    tester,
  ) async {
    await _setPhoneViewport(tester);
    await tester.pumpWidget(_buildTestApp());
    await tester.pumpAndSettle();

    final termsLink = find.text('用户服务协议');
    await tester.ensureVisible(termsLink);
    await tester.pumpAndSettle();
    await tester.tap(termsLink);
    await tester.pumpAndSettle();

    expect(find.text('用户服务协议'), findsOneWidget);
    expect(find.text('铭铭陪你学习，也帮你守住边界'), findsOneWidget);
    expect(find.text('3. 医学教育服务边界'), findsOneWidget);

    await tester.tap(find.byIcon(Icons.arrow_back_rounded));
    await tester.pumpAndSettle();
    final privacyLink = find.text('隐私政策');
    await tester.ensureVisible(privacyLink);
    await tester.pumpAndSettle();
    await tester.tap(privacyLink);
    await tester.pumpAndSettle();

    expect(find.text('隐私政策'), findsOneWidget);
    expect(find.text('铭铭认真保管你的学习档案'), findsOneWidget);
    expect(find.text('7. 你的个人信息权利'), findsOneWidget);
  });

  testWidgets('refreshes the randomized Mingming security puzzle', (
    tester,
  ) async {
    await _setPhoneViewport(tester, const Size(320, 568));
    await tester.pumpWidget(_buildTestApp());
    await tester.pumpAndSettle();

    await tester.enterText(find.byType(TextField).first, '13800138000');
    await _acceptLegalDocuments(tester);
    final sendCodeAction = find.text('滑动验证后发送');
    await tester.ensureVisible(sendCodeAction);
    await tester.pumpAndSettle();
    await tester.tap(sendCodeAction);
    await _waitForPuzzleImages(tester);

    expect(find.text('铭铭的安全拼图'), findsOneWidget);
    expect(find.text('拖动铭铭拼图，把她送回正确的位置。'), findsOneWidget);
    final beforeRefresh = _masterPuzzleBytes(tester);

    await tester.tap(find.byTooltip('换一张拼图'));
    await _waitForPuzzleImages(tester);
    final afterRefresh = _masterPuzzleBytes(tester);

    expect(afterRefresh, isNot(equals(beforeRefresh)));
    expect(tester.takeException(), isNull);
  });
}

Widget _buildTestApp() {
  final authController = MementoAuthController(
    loginSessionService: LoginSessionService(
      identityAuthApiClient: FakeIdentityAuthApiClient(),
      loginSessionStorage: MemoryLoginSessionStorage(),
      deviceIdentityService: FakeDeviceIdentityService(),
    ),
  );
  return MaterialApp(
    locale: const Locale('zh'),
    localizationsDelegates: const [
      AppLocalizations.delegate,
      GlobalMaterialLocalizations.delegate,
      GlobalWidgetsLocalizations.delegate,
      GlobalCupertinoLocalizations.delegate,
    ],
    supportedLocales: AppLocalizations.supportedLocales,
    home: MementoLoginPage(authController: authController),
  );
}

Future<void> _setPhoneViewport(
  WidgetTester tester, [
  Size size = const Size(430, 932),
]) async {
  await tester.binding.setSurfaceSize(size);
  addTearDown(() => tester.binding.setSurfaceSize(null));
}

Future<void> _acceptLegalDocuments(WidgetTester tester) async {
  final checkbox = find.byType(Checkbox);
  await tester.ensureVisible(checkbox);
  await tester.pumpAndSettle();
  await tester.tap(checkbox);
  await tester.pumpAndSettle();
}

Future<void> _waitForPuzzleImages(WidgetTester tester) async {
  for (var attempt = 0; attempt < 30; attempt++) {
    await tester.runAsync(
      () => Future<void>.delayed(const Duration(milliseconds: 40)),
    );
    await tester.pump(const Duration(milliseconds: 100));
    if (_memoryImages().evaluate().length >= 2) {
      return;
    }
  }
  fail('The randomized Mingming puzzle did not finish rendering.');
}

Uint8List _masterPuzzleBytes(WidgetTester tester) {
  final image = tester.widget<Image>(_memoryImages().first);
  return Uint8List.fromList((image.image as MemoryImage).bytes);
}

Finder _memoryImages() {
  return find.byWidgetPredicate(
    (widget) => widget is Image && widget.image is MemoryImage,
    description: 'captcha memory image',
  );
}
