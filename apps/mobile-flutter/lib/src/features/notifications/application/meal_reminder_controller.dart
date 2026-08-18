import 'package:flutter/foundation.dart';

import '../domain/entities/meal_reminder_state.dart';
import '../domain/meal_reminder_gateway.dart';
import '../infrastructure/local_notification_meal_reminder_gateway.dart';

/// Coordinates notification permission and daily Mingming meal reminders.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MealReminderController extends ValueNotifier<MealReminderState> {
  MealReminderController({
    MealReminderGateway? gateway,
    this.reminderTitle = '铭铭提醒您',
    this.reminderBody = '工作再累也要记得吃饭。',
  }) : _gateway = gateway ?? LocalNotificationMealReminderGateway(),
       super(const MealReminderState());

  final MealReminderGateway _gateway;
  final String reminderTitle;
  final String reminderBody;

  bool _initialized = false;
  bool _initializing = false;

  Future<void> initialize() async {
    if (_initialized || _initializing) {
      return;
    }
    _initializing = true;
    value = value.copyWith(loading: true, hasError: false);
    try {
      await _gateway.initialize();
      _initialized = true;
      await _refreshAndSynchronize();
    } catch (_) {
      value = value.copyWith(
        permissionStatus: MealReminderPermissionStatus.unavailable,
        loading: false,
        hasError: true,
      );
    } finally {
      _initializing = false;
    }
  }

  Future<void> refreshPermission() async {
    if (!_initialized) {
      await initialize();
      return;
    }
    await _refreshAndSynchronize();
  }

  Future<bool> requestPermissionAndSchedule() async {
    value = value.copyWith(
      loading: true,
      permissionRequestAttempted: true,
      hasError: false,
    );
    try {
      if (!_initialized) {
        await _gateway.initialize();
        _initialized = true;
      }
      final granted = await _gateway.requestPermission();
      if (granted) {
        await _scheduleReminders();
      }
      value = value.copyWith(
        permissionStatus: granted
            ? MealReminderPermissionStatus.authorized
            : MealReminderPermissionStatus.denied,
        loading: false,
      );
      return granted;
    } catch (_) {
      value = value.copyWith(
        permissionStatus: MealReminderPermissionStatus.unavailable,
        loading: false,
        hasError: true,
      );
      return false;
    }
  }

  Future<void> openNotificationSettings() async {
    try {
      await _gateway.openNotificationSettings();
    } catch (_) {
      value = value.copyWith(hasError: true);
    }
  }

  Future<void> _refreshAndSynchronize() async {
    value = value.copyWith(loading: true, hasError: false);
    try {
      final status = await _gateway.getPermissionStatus();
      if (status == MealReminderPermissionStatus.authorized) {
        await _scheduleReminders();
      }
      value = value.copyWith(permissionStatus: status, loading: false);
    } catch (_) {
      value = value.copyWith(
        permissionStatus: MealReminderPermissionStatus.unavailable,
        loading: false,
        hasError: true,
      );
    }
  }

  Future<void> _scheduleReminders() {
    return _gateway.scheduleDailyReminders(
      title: reminderTitle,
      body: reminderBody,
    );
  }
}
