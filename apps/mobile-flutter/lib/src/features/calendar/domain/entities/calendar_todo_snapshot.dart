/// Calendar todo data prepared for today's medical learning schedule.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class CalendarTodoSnapshot {
  const CalendarTodoSnapshot({
    required this.todayLabel,
    required this.weekDays,
    required this.todoItems,
    required this.completedCount,
    required this.nextFocusTitle,
    required this.nextFocusDescription,
  });

  final String todayLabel;
  final List<CalendarTodoDay> weekDays;
  final List<CalendarTodoItem> todoItems;
  final int completedCount;
  final String nextFocusTitle;
  final String nextFocusDescription;

  int get totalCount => todoItems.length;

  int get pendingCount => totalCount - completedCount;
}

/// One day shown in the weekly calendar strip.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class CalendarTodoDay {
  const CalendarTodoDay({
    required this.weekdayLabel,
    required this.dateLabel,
    required this.todoCount,
    required this.selected,
  });

  final String weekdayLabel;
  final String dateLabel;
  final int todoCount;
  final bool selected;
}

/// One scheduled medical learning task.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class CalendarTodoItem {
  const CalendarTodoItem({
    required this.title,
    required this.subtitle,
    required this.timeLabel,
    required this.tagLabel,
    required this.iconCode,
    required this.completed,
  });

  final String title;
  final String subtitle;
  final String timeLabel;
  final String tagLabel;
  final String iconCode;
  final bool completed;
}
