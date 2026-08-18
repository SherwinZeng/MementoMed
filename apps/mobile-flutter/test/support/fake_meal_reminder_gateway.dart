import 'package:memento_med_app/src/features/notifications/domain/entities/meal_reminder_state.dart';
import 'package:memento_med_app/src/features/notifications/domain/meal_reminder_gateway.dart';

/// Controllable notification gateway for application and widget tests.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class FakeMealReminderGateway implements MealReminderGateway {
  FakeMealReminderGateway({
    this.permissionStatus = MealReminderPermissionStatus.denied,
    this.permissionRequestResult = false,
  });

  MealReminderPermissionStatus permissionStatus;
  bool permissionRequestResult;
  int initializeCallCount = 0;
  int scheduleCallCount = 0;
  int openSettingsCallCount = 0;
  String? lastReminderTitle;
  String? lastReminderBody;

  @override
  Future<MealReminderPermissionStatus> getPermissionStatus() async {
    return permissionStatus;
  }

  @override
  Future<void> initialize() async {
    initializeCallCount++;
  }

  @override
  Future<void> openNotificationSettings() async {
    openSettingsCallCount++;
  }

  @override
  Future<bool> requestPermission() async {
    if (permissionRequestResult) {
      permissionStatus = MealReminderPermissionStatus.authorized;
    }
    return permissionRequestResult;
  }

  @override
  Future<void> scheduleDailyReminders({
    required String title,
    required String body,
  }) async {
    scheduleCallCount++;
    lastReminderTitle = title;
    lastReminderBody = body;
  }
}
