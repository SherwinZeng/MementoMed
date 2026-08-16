import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';
import 'package:memento_med_app/src/features/auth/application/login_session_service.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/learning/presentation/pages/medical_learning_page.dart';

import '../../support/fake_memory_algorithm_api_client.dart';
import '../../support/fake_medical_vocabulary_api_client.dart';
import '../../support/memory_login_session_storage.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
void main() {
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
            memoryAlgorithmApiClient: FakeMemoryAlgorithmApiClient(),
            vocabularyApiClient: FakeMedicalVocabularyApiClient(),
            authController: MementoAuthController(),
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

  testWidgets('guides the learner to sign in after gateway rejection', (
    tester,
  ) async {
    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    final authController = MementoAuthController(
      loginSessionService: LoginSessionService(
        loginSessionStorage: MemoryLoginSessionStorage(),
      ),
    );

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
            memoryAlgorithmApiClient:
                AuthenticationRequiredMemoryAlgorithmApiClient(),
            vocabularyApiClient: FakeMedicalVocabularyApiClient(),
            authController: authController,
          ),
        ),
      ),
    );

    await tester.tap(find.text('FSRS').first);
    await tester.pump();
    await tester.pumpAndSettle();

    expect(find.text('铭铭还认不出你'), findsOneWidget);
    expect(find.text('去登录'), findsOneWidget);
    expect(find.text('记忆算法暂时加载不了，请稍后再试。'), findsNothing);

    await tester.tap(find.text('去登录'));
    await tester.pumpAndSettle();

    expect(find.text('登录 Memento Med'), findsOneWidget);
    expect(find.text('选择登录方式'), findsOneWidget);
  });

  testWidgets(
    'opens a department vocabulary page and loads terms by hundreds',
    (tester) async {
      await tester.binding.setSurfaceSize(const Size(430, 932));
      addTearDown(() => tester.binding.setSurfaceSize(null));

      final vocabularyApiClient = FakeMedicalVocabularyApiClient(
        termCount: 125,
      );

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
              memoryAlgorithmApiClient: FakeMemoryAlgorithmApiClient(),
              vocabularyApiClient: vocabularyApiClient,
              authController: MementoAuthController(),
            ),
          ),
        ),
      );

      await tester.tap(find.text('心血管'));
      await tester.pump();
      await tester.pumpAndSettle();

      expect(find.text('cardio term 001'), findsOneWidget);
      expect(find.text('/cardio-1/'), findsOneWidget);
      expect(find.text('心血管词义 1'), findsOneWidget);
      expect(vocabularyApiClient.requestedPageTokens, ['']);
      expect(vocabularyApiClient.requestedPageSizes, [100]);

      await tester.scrollUntilVisible(
        find.text('cardio term 100'),
        420,
        scrollable: find.byType(Scrollable).last,
      );
      await tester.pumpAndSettle();

      expect(vocabularyApiClient.requestedPageTokens, ['', '100']);
      await tester.scrollUntilVisible(
        find.text('cardio term 125'),
        420,
        scrollable: find.byType(Scrollable).last,
      );
      await tester.pumpAndSettle();

      expect(find.text('cardio term 125'), findsOneWidget);
      expect(find.text('已加载全部词汇'), findsOneWidget);
    },
  );
}
