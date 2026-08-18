import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/learning_plan_preference.dart';
import 'package:memento_med_app/src/features/learning/domain/entities/study_session_snapshot.dart';
import 'package:memento_med_app/src/features/learning/presentation/pages/study_session_page.dart';
import 'package:memento_med_app/src/features/learning/application/learning_workspace_service.dart';
import 'package:memento_med_app/src/features/learning/presentation/widgets/study_flash_card.dart';

import '../../support/fake_study_session_gateway.dart';
import '../../support/memory_study_feedback_outbox.dart';

/// Widget behavior tests for Mingming's durable daily study experience.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  testWidgets('Mingming coaches each answer and completes the real session', (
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
        home: StudySessionPage(
          snapshot: const LearningWorkspaceService().loadWorkspace(),
          learningPlanPreference: LearningPlanPreference(
            dailyNewCards: 50,
            departmentCodes: const ['cardiology'],
          ),
          studySessionGateway: FakeStudySessionGateway(),
          feedbackOutbox: MemoryStudyFeedbackOutbox(),
        ),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('myocardial infarction'), findsOneWidget);
    final termText = tester.widget<Text>(find.text('myocardial infarction'));
    expect(termText.maxLines, 1);
    expect(termText.softWrap, isFalse);
    expect(termText.overflow, isNull);
    expect(
      find.ancestor(
        of: find.text('myocardial infarction'),
        matching: find.byType(FittedBox),
      ),
      findsOneWidget,
    );
    expect(find.text('铭铭临床联想'), findsOneWidget);
    final bilingualExample = find.byKey(
      const ValueKey('study-bilingual-example'),
    );
    expect(bilingualExample, findsOneWidget);
    expect(
      find.descendant(
        of: bilingualExample,
        matching: find.text('Used during bedside assessment.'),
      ),
      findsOneWidget,
    );
    expect(
      find.descendant(of: bilingualExample, matching: find.text('用于床旁评估。')),
      findsOneWidget,
    );
    expect(
      find.byKey(const ValueKey('study-clinical-reasoning')),
      findsOneWidget,
    );
    expect(
      find.byKey(const ValueKey('study-supporting-details')),
      findsOneWidget,
    );
    expect(find.text('进度已保存'), findsOneWidget);
    expect(find.text('每日新词：50 个'), findsOneWidget);
    final firstCardSize = tester.getSize(find.byType(StudyFlashCard));
    expect(firstCardSize.width, 394);
    expect(firstCardSize.height, greaterThan(500));
    final answerButton = find.widgetWithText(OutlinedButton, '认识');
    expect(932 - tester.getRect(answerButton).bottom, lessThanOrEqualTo(25));

    await tester.tap(find.text('不认识'));
    await tester.pumpAndSettle();

    expect(find.textContaining('铭铭会让这个词早点回来'), findsOneWidget);
    expect(find.text('cardiac output 1'), findsOneWidget);
    expect(tester.getSize(find.byType(StudyFlashCard)), firstCardSize);

    await tester.tap(find.text('模糊'));
    await tester.pumpAndSettle();

    for (var recall = 0; recall < 6; recall++) {
      await tester.tap(find.text('认识'));
      await tester.pumpAndSettle();
    }

    expect(find.text('今天这组完成了'), findsOneWidget);
    expect(find.text('返回学习台'), findsOneWidget);
    expect(find.text('进度已保存'), findsOneWidget);
  });

  testWidgets(
    'fills the viewport while long medical content scrolls inside the card',
    (tester) async {
      await tester.binding.setSurfaceSize(const Size(375, 812));
      addTearDown(() => tester.binding.setSurfaceSize(null));
      final longDescription = List.filled(
        12,
        'A detailed clinical explanation that must remain readable.',
      ).join(' ');
      final session = DailyStudySession(
        sessionId: 'long-card-session',
        sessionVersion: 1,
        status: 'ACTIVE',
        dailyNewWordTarget: 50,
        dueReviewCount: 0,
        reviewItemCount: 0,
        newItemCount: 1,
        completedItemCount: 0,
        cards: [
          StudySessionCard(
            itemId: 'long-card',
            position: 0,
            source: 'NEW',
            status: 'PENDING',
            termId: 100,
            englishTerm: 'decompensated pulmonary hypertension',
            pronunciation: '',
            chineseDefinition: '脑电图描记相关地',
            termDescription: longDescription,
            clinicalExample: longDescription,
            departmentCode: 'cardiology',
            difficultyCode: 'CLINICAL',
            compoundTerm: true,
          ),
        ],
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
          home: StudySessionPage(
            snapshot: const LearningWorkspaceService().loadWorkspace(),
            learningPlanPreference: LearningPlanPreference(
              dailyNewCards: 50,
              departmentCodes: const ['cardiology'],
            ),
            studySessionGateway: FakeStudySessionGateway(session: session),
            feedbackOutbox: MemoryStudyFeedbackOutbox(),
          ),
        ),
      );
      await tester.pumpAndSettle();

      final cardSize = tester.getSize(find.byType(StudyFlashCard));
      expect(cardSize.width, 339);
      expect(cardSize.height, greaterThan(380));
      expect(find.text('decompensated pulmonary hypertension'), findsOneWidget);
      expect(find.text('\u2014'), findsOneWidget);
      final pronunciationPlaceholder = tester.getRect(find.text('\u2014'));
      final pronunciationButton = tester.getRect(find.byTooltip('朗读音标'));
      expect(
        pronunciationPlaceholder.center.dx,
        lessThan(pronunciationButton.center.dx),
      );
      final answerButton = find.widgetWithText(OutlinedButton, '认识');
      expect(812 - tester.getRect(answerButton).bottom, lessThanOrEqualTo(25));
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets('keeps the viewport stable when reopening a completed session', (
    tester,
  ) async {
    await tester.binding.setSurfaceSize(const Size(430, 932));
    addTearDown(() => tester.binding.setSurfaceSize(null));
    final completedSession = DailyStudySession(
      sessionId: 'completed-session',
      sessionVersion: 8,
      status: 'COMPLETED',
      dailyNewWordTarget: 50,
      dueReviewCount: 20,
      reviewItemCount: 20,
      newItemCount: 50,
      completedItemCount: 70,
      cards: const [],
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
        home: StudySessionPage(
          snapshot: const LearningWorkspaceService().loadWorkspace(),
          learningPlanPreference: LearningPlanPreference(
            dailyNewCards: 50,
            departmentCodes: const ['cardiology'],
          ),
          studySessionGateway: FakeStudySessionGateway(
            session: completedSession,
            createDelay: const Duration(milliseconds: 120),
          ),
          feedbackOutbox: MemoryStudyFeedbackOutbox(),
        ),
      ),
    );
    await tester.pump();

    final viewportFinder = find.byKey(const ValueKey('study-state-viewport'));
    final loadingViewport = tester.getRect(viewportFinder);
    expect(find.text('铭铭正在整理今日词卡'), findsOneWidget);

    await tester.pump(const Duration(milliseconds: 120));
    await tester.pumpAndSettle();

    expect(find.text('今天这组完成了'), findsOneWidget);
    expect(tester.getRect(viewportFinder), loadingViewport);
    expect(find.text('70'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });
}
