/// A daily meal reminder owned by the notification domain.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MealReminderSchedule {
  const MealReminderSchedule({
    required this.notificationId,
    required this.hour,
    required this.minute,
  });

  final int notificationId;
  final int hour;
  final int minute;

  String get formattedTime =>
      '${hour.toString().padLeft(2, '0')}:'
      '${minute.toString().padLeft(2, '0')}';

  static const daily = [
    MealReminderSchedule(notificationId: 730, hour: 7, minute: 30),
    MealReminderSchedule(notificationId: 1130, hour: 11, minute: 30),
    MealReminderSchedule(notificationId: 1730, hour: 17, minute: 30),
  ];
}
