import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';
import 'package:memento_med_app/src/features/auth/application/login_session_service.dart';
import 'package:memento_med_app/src/features/auth/application/memento_auth_controller.dart';
import 'package:memento_med_app/src/features/learning/infrastructure/learning_plan_api_client.dart';
import 'package:memento_med_app/src/features/learning/presentation/pages/medical_learning_page.dart';

import '../../support/fake_memory_algorithm_api_client.dart';
import '../../support/fake_medical_vocabulary_api_client.dart';
import '../../support/fake_study_session_gateway.dart';
import '../../support/memory_login_session_storage.dart';
import '../../support/memory_study_feedback_outbox.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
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
            learningPlanApiClient: LearningPlanApiClient(),
            studySessionGateway: FakeStudySessionGateway(),
            feedbackOutbox: MemoryStudyFeedbackOutbox(),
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
            learningPlanApiClient: LearningPlanApiClient(),
            studySessionGateway: FakeStudySessionGateway(),
            feedbackOutbox: MemoryStudyFeedbackOutbox(),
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
              learningPlanApiClient: LearningPlanApiClient(),
              studySessionGateway: FakeStudySessionGateway(),
              feedbackOutbox: MemoryStudyFeedbackOutbox(),
              authController: MementoAuthController(),
            ),
          ),
        ),
      );

      await tester.ensureVisible(find.text('科室词库'));
      await tester.tap(find.text('心血管内科').hitTestable().last);
      await tester.pump();
      await tester.pumpAndSettle();

      expect(find.text('cardio term 001'), findsOneWidget);
      expect(find.text('/cardio-1/'), findsOneWidget);
      expect(find.text('心血管词义 1'), findsOneWidget);
      expect(vocabularyApiClient.requestedPageTokens, ['']);
      expect(vocabularyApiClient.requestedPageSizes, [100]);

      await tester.tap(find.text('cardio term 001'));
      await tester.pumpAndSettle();

      expect(find.text('中文翻译'), findsOneWidget);
      expect(find.text('中文释义'), findsOneWidget);
      expect(find.text('鉴别辨析'), findsOneWidget);
      expect(find.text('Clinical example 1.'), findsOneWidget);
      expect(find.text('例句翻译 1。'), findsOneWidget);
      expect(find.text('关键判读 1'), findsOneWidget);
      expect(find.text('临床提示 1'), findsOneWidget);
      expect(find.text('Test source'), findsOneWidget);

      await tester.ensureVisible(find.text('cardio term 001'));
      await tester.tap(find.text('cardio term 001').hitTestable());
      await tester.pumpAndSettle();
      await tester.fling(
        find.byType(CustomScrollView),
        const Offset(0, -50000),
        18000,
      );
      await tester.pumpAndSettle();

      expect(vocabularyApiClient.requestedPageTokens, ['', '100']);
      await tester.fling(
        find.byType(CustomScrollView),
        const Offset(0, -8000),
        10000,
      );
      await tester.pumpAndSettle();

      expect(find.text('cardio term 125'), findsOneWidget);
      expect(find.text('已加载全部词汇'), findsOneWidget);
    },
  );

  testWidgets('shows compact vocabulary previews with department context', (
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
            learningPlanApiClient: LearningPlanApiClient(),
            studySessionGateway: FakeStudySessionGateway(),
            feedbackOutbox: MemoryStudyFeedbackOutbox(),
            authController: MementoAuthController(),
          ),
        ),
      ),
    );
    await tester.pumpAndSettle();

    final preview = find.byKey(
      const ValueKey('vocabulary-preview-myocardial infarction'),
    );
    expect(preview, findsOneWidget);
    expect(
      find.descendant(of: preview, matching: find.text('心血管')),
      findsOneWidget,
    );
    expect(
      find.descendant(of: preview, matching: find.text('组合词')),
      findsOneWidget,
    );
    expect(
      find.descendant(of: preview, matching: find.text('中文翻译')),
      findsOneWidget,
    );
    expect(
      find.descendant(of: preview, matching: find.text('心肌梗死')),
      findsOneWidget,
    );
    expect(
      find.descendant(of: preview, matching: find.textContaining('铭铭有话说')),
      findsOneWidget,
    );
  });

  testWidgets('sets learning preferences once before daily study starts', (
    tester,
  ) async {
    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));

    final learningPlanApiClient = LearningPlanApiClient();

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
            learningPlanApiClient: learningPlanApiClient,
            studySessionGateway: FakeStudySessionGateway(),
            feedbackOutbox: MemoryStudyFeedbackOutbox(),
            authController: MementoAuthController(),
          ),
        ),
      ),
    );

    await tester.tap(find.text('开始学习'));
    await tester.pumpAndSettle();

    expect(find.text('设置学习计划'), findsOneWidget);
    expect(find.text('选择学习科室'), findsOneWidget);
    expect(find.text('先选学习科室'), findsOneWidget);
    expect(find.text('每天学多少新词'), findsOneWidget);
    expect(find.text('默认 50 个/天'), findsOneWidget);
    expect(find.text('每日新词：50 个'), findsOneWidget);
    expect(find.text('50 个新词/天'), findsOneWidget);
    expect(find.byType(ListWheelScrollView), findsOneWidget);

    await tester.tap(find.text('心血管内科').hitTestable().last);
    await tester.pumpAndSettle();
    await tester.tap(find.text('神经内科').hitTestable().last);
    await tester.pumpAndSettle();

    expect(find.text('已选 2 个科室'), findsOneWidget);
    expect(find.text('保存学习计划'), findsOneWidget);

    await tester.tap(find.text('保存学习计划'));
    await tester.pumpAndSettle();

    expect(find.text('今日词卡'), findsOneWidget);
    expect(find.text('每日新词：50 个'), findsOneWidget);
    expect(find.text('myocardial infarction'), findsOneWidget);
    expect(find.text('认识'), findsOneWidget);
    expect(find.text('模糊'), findsOneWidget);
    expect(find.text('不认识'), findsOneWidget);
    expect(find.text('选择今天的科室'), findsNothing);
    expect(find.text('设置学习计划'), findsNothing);

    await tester.tap(find.byIcon(Icons.arrow_back_rounded).first);
    await tester.pumpAndSettle();

    await tester.tap(find.text('开始学习'));
    await tester.pumpAndSettle();

    expect(find.text('今日词卡'), findsOneWidget);
    expect(find.text('设置学习计划'), findsNothing);
    expect(find.text('选择今天的科室'), findsNothing);
  });
}
