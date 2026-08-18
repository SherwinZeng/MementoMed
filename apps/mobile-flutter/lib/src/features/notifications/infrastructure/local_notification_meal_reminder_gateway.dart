import 'package:flutter/foundation.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:flutter_timezone/flutter_timezone.dart';
import 'package:timezone/data/latest.dart' as timezone_data;
import 'package:timezone/timezone.dart' as timezone;

import '../domain/entities/meal_reminder_schedule.dart';
import '../domain/entities/meal_reminder_state.dart';
import '../domain/meal_reminder_gateway.dart';

/// System notification adapter for the three daily meal reminders.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LocalNotificationMealReminderGateway implements MealReminderGateway {
  LocalNotificationMealReminderGateway({
    FlutterLocalNotificationsPlugin? notificationsPlugin,
  }) : _notificationsPlugin =
           notificationsPlugin ?? FlutterLocalNotificationsPlugin();

  static const _channelId = 'mingming_meal_reminders';
  static const _channelName = '铭铭吃饭提醒';
  static const _channelDescription = '每天在三餐时间提醒按时吃饭';

  final FlutterLocalNotificationsPlugin _notificationsPlugin;

  bool get _isSupported =>
      !kIsWeb &&
      (defaultTargetPlatform == TargetPlatform.android ||
          defaultTargetPlatform == TargetPlatform.iOS);

  @override
  Future<void> initialize() async {
    if (!_isSupported) {
      return;
    }

    timezone_data.initializeTimeZones();
    final deviceTimezone = await FlutterTimezone.getLocalTimezone();
    timezone.setLocalLocation(timezone.getLocation(deviceTimezone.identifier));

    const settings = InitializationSettings(
      android: AndroidInitializationSettings('ic_stat_mingming_notification'),
      iOS: DarwinInitializationSettings(
        requestAlertPermission: false,
        requestBadgePermission: false,
        requestSoundPermission: false,
      ),
    );
    await _notificationsPlugin.initialize(settings: settings);
  }

  @override
  Future<MealReminderPermissionStatus> getPermissionStatus() async {
    if (!_isSupported) {
      return MealReminderPermissionStatus.unavailable;
    }

    if (defaultTargetPlatform == TargetPlatform.android) {
      final enabled = await _notificationsPlugin
          .resolvePlatformSpecificImplementation<
            AndroidFlutterLocalNotificationsPlugin
          >()
          ?.areNotificationsEnabled();
      return enabled == true
          ? MealReminderPermissionStatus.authorized
          : MealReminderPermissionStatus.denied;
    }

    final permissions = await _notificationsPlugin
        .resolvePlatformSpecificImplementation<
          IOSFlutterLocalNotificationsPlugin
        >()
        ?.checkPermissions();
    return permissions?.isEnabled == true
        ? MealReminderPermissionStatus.authorized
        : MealReminderPermissionStatus.denied;
  }

  @override
  Future<bool> requestPermission() async {
    if (!_isSupported) {
      return false;
    }

    if (defaultTargetPlatform == TargetPlatform.android) {
      return await _notificationsPlugin
              .resolvePlatformSpecificImplementation<
                AndroidFlutterLocalNotificationsPlugin
              >()
              ?.requestNotificationsPermission() ??
          false;
    }

    return await _notificationsPlugin
            .resolvePlatformSpecificImplementation<
              IOSFlutterLocalNotificationsPlugin
            >()
            ?.requestPermissions(alert: true, badge: true, sound: true) ??
        false;
  }

  @override
  Future<void> scheduleDailyReminders({
    required String title,
    required String body,
  }) async {
    if (!_isSupported) {
      return;
    }

    for (final reminder in MealReminderSchedule.daily) {
      await _notificationsPlugin.cancel(id: reminder.notificationId);
      await _notificationsPlugin.zonedSchedule(
        id: reminder.notificationId,
        title: title,
        body: body,
        scheduledDate: _nextOccurrence(reminder),
        notificationDetails: const NotificationDetails(
          android: AndroidNotificationDetails(
            _channelId,
            _channelName,
            channelDescription: _channelDescription,
            icon: 'ic_stat_mingming_notification',
            importance: Importance.high,
            priority: Priority.high,
          ),
          iOS: DarwinNotificationDetails(
            presentAlert: true,
            presentBadge: true,
            presentSound: true,
          ),
        ),
        androidScheduleMode: AndroidScheduleMode.inexactAllowWhileIdle,
        matchDateTimeComponents: DateTimeComponents.time,
        payload: 'mingming-meal-reminder',
      );
    }
  }

  @override
  Future<void> openNotificationSettings() async {
    if (_isSupported) {
      await _notificationsPlugin.openAppNotificationSettings();
    }
  }

  timezone.TZDateTime _nextOccurrence(MealReminderSchedule reminder) {
    final now = timezone.TZDateTime.now(timezone.local);
    var scheduled = timezone.TZDateTime(
      timezone.local,
      now.year,
      now.month,
      now.day,
      reminder.hour,
      reminder.minute,
    );
    if (!scheduled.isAfter(now)) {
      scheduled = timezone.TZDateTime(
        timezone.local,
        now.year,
        now.month,
        now.day + 1,
        reminder.hour,
        reminder.minute,
      );
    }
    return scheduled;
  }
}
