/// Notification permission states understood by the application layer.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
enum MealReminderPermissionStatus { unknown, authorized, denied, unavailable }

/// Current permission and interaction state for Mingming meal reminders.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MealReminderState {
  const MealReminderState({
    this.permissionStatus = MealReminderPermissionStatus.unknown,
    this.loading = false,
    this.permissionRequestAttempted = false,
    this.hasError = false,
  });

  final MealReminderPermissionStatus permissionStatus;
  final bool loading;
  final bool permissionRequestAttempted;
  final bool hasError;

  bool get notificationsAllowed =>
      permissionStatus == MealReminderPermissionStatus.authorized;

  MealReminderState copyWith({
    MealReminderPermissionStatus? permissionStatus,
    bool? loading,
    bool? permissionRequestAttempted,
    bool? hasError,
  }) {
    return MealReminderState(
      permissionStatus: permissionStatus ?? this.permissionStatus,
      loading: loading ?? this.loading,
      permissionRequestAttempted:
          permissionRequestAttempted ?? this.permissionRequestAttempted,
      hasError: hasError ?? this.hasError,
    );
  }
}
