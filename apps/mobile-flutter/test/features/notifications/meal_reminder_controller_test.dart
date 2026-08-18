import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/features/notifications/application/meal_reminder_controller.dart';
import 'package:memento_med_app/src/features/notifications/domain/entities/meal_reminder_state.dart';

import '../../support/fake_meal_reminder_gateway.dart';

/// Application behavior tests for daily meal reminders.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
void main() {
  test(
    'synchronizes daily reminders when permission is already granted',
    () async {
      final gateway = FakeMealReminderGateway(
        permissionStatus: MealReminderPermissionStatus.authorized,
      );
      final controller = MealReminderController(gateway: gateway);

      await controller.initialize();

      expect(controller.value.notificationsAllowed, isTrue);
      expect(gateway.initializeCallCount, 1);
      expect(gateway.scheduleCallCount, 1);
      expect(gateway.lastReminderTitle, '铭铭提醒您');
      expect(gateway.lastReminderBody, '工作再累也要记得吃饭。');
    },
  );

  test('schedules reminders after the learner grants permission', () async {
    final gateway = FakeMealReminderGateway(permissionRequestResult: true);
    final controller = MealReminderController(gateway: gateway);

    await controller.initialize();
    final granted = await controller.requestPermissionAndSchedule();

    expect(granted, isTrue);
    expect(controller.value.notificationsAllowed, isTrue);
    expect(controller.value.permissionRequestAttempted, isTrue);
    expect(gateway.scheduleCallCount, 1);
  });
}
