import 'entities/meal_reminder_state.dart';

/// Port for operating-system notification permissions and daily reminders.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
abstract interface class MealReminderGateway {
  Future<void> initialize();

  Future<MealReminderPermissionStatus> getPermissionStatus();

  Future<bool> requestPermission();

  Future<void> scheduleDailyReminders({
    required String title,
    required String body,
  });

  Future<void> openNotificationSettings();
}
