import '../domain/entities/calendar_todo_snapshot.dart';

/// Provides local calendar todos before backend APIs are connected.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class CalendarTodoService {
  const CalendarTodoService();

  /// Loads today's calendar plan for the current learner.
  CalendarTodoSnapshot loadTodayCalendar() {
    return const CalendarTodoSnapshot(
      todayLabel: '8 月 16 日 · 周日',
      completedCount: 2,
      nextFocusTitle: '先完成词卡，再做心衰病例',
      nextFocusDescription: '铭铭会把任务按学习负荷排好，今天重点是心血管词汇和病例推理。',
      weekDays: [
        CalendarTodoDay(
          weekdayLabel: '一',
          dateLabel: '10',
          todoCount: 3,
          selected: false,
        ),
        CalendarTodoDay(
          weekdayLabel: '二',
          dateLabel: '11',
          todoCount: 2,
          selected: false,
        ),
        CalendarTodoDay(
          weekdayLabel: '三',
          dateLabel: '12',
          todoCount: 4,
          selected: false,
        ),
        CalendarTodoDay(
          weekdayLabel: '四',
          dateLabel: '13',
          todoCount: 1,
          selected: false,
        ),
        CalendarTodoDay(
          weekdayLabel: '五',
          dateLabel: '14',
          todoCount: 5,
          selected: false,
        ),
        CalendarTodoDay(
          weekdayLabel: '六',
          dateLabel: '15',
          todoCount: 2,
          selected: false,
        ),
        CalendarTodoDay(
          weekdayLabel: '日',
          dateLabel: '16',
          todoCount: 5,
          selected: true,
        ),
      ],
      todoItems: [
        CalendarTodoItem(
          title: '复习心血管词卡',
          subtitle: 'myocardial infarction、arrhythmia 等 12 张',
          timeLabel: '08:30',
          tagLabel: '词卡',
          iconCode: 'vocabulary',
          completed: true,
        ),
        CalendarTodoItem(
          title: '完成心衰病例推理',
          subtitle: '从主诉、BNP、用药顺序梳理下一步处理',
          timeLabel: '10:00',
          tagLabel: '临床',
          iconCode: 'clinical',
          completed: false,
        ),
        CalendarTodoItem(
          title: '贫血检验单复盘',
          subtitle: 'Hb、MCV、铁蛋白和网织红细胞一起看',
          timeLabel: '14:30',
          tagLabel: '检验',
          iconCode: 'lab',
          completed: false,
        ),
        CalendarTodoItem(
          title: '夜班交班清单',
          subtitle: '补齐交班要点，确认明早需要追踪的检查',
          timeLabel: '18:00',
          tagLabel: '规培',
          iconCode: 'residency',
          completed: true,
        ),
        CalendarTodoItem(
          title: '睡前 10 分钟错题复盘',
          subtitle: '铭铭只保留今天最值得看的薄弱点',
          timeLabel: '22:20',
          tagLabel: '复盘',
          iconCode: 'review',
          completed: false,
        ),
      ],
    );
  }
}
