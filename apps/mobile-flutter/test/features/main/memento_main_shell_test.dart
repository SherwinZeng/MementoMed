import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/app/memento_med_app.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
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
}
