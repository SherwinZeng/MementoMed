import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../application/meal_reminder_controller.dart';
import '../../domain/entities/meal_reminder_schedule.dart';
import '../../domain/entities/meal_reminder_state.dart';

/// Permission-aware notification bell and Mingming reminder setup sheet.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MementoNotificationBell extends StatelessWidget {
  const MementoNotificationBell({
    required this.controller,
    this.size = 44,
    super.key,
  });

  final MealReminderController controller;
  final double size;

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<MealReminderState>(
      valueListenable: controller,
      builder: (context, state, child) {
        final colorScheme = Theme.of(context).colorScheme;
        final isDark = Theme.of(context).brightness == Brightness.dark;
        final disabledColor = colorScheme.error;
        final enabledColor = isDark
            ? const Color(0xFFEBD0C5)
            : const Color(0xFF5B4138);

        return Stack(
          clipBehavior: Clip.none,
          children: [
            IconButton(
              key: const ValueKey('notification-permission-bell'),
              tooltip: state.notificationsAllowed
                  ? context.l10n.notificationAllowedTooltip
                  : context.l10n.notificationDeniedTooltip,
              onPressed: () => showMealReminderPermissionSheet(
                context: context,
                controller: controller,
              ),
              style: IconButton.styleFrom(
                backgroundColor: colorScheme.surface,
                foregroundColor: state.notificationsAllowed
                    ? enabledColor
                    : disabledColor,
                fixedSize: Size(size, size),
                side: BorderSide(
                  color: state.notificationsAllowed
                      ? colorScheme.outlineVariant
                      : disabledColor.withAlpha(100),
                ),
                elevation: 4,
                shadowColor: Colors.black.withAlpha(isDark ? 42 : 24),
              ),
              icon: Icon(
                state.notificationsAllowed
                    ? Icons.notifications_active_outlined
                    : Icons.notifications_none_rounded,
                size: size >= 50 ? 24 : 22,
              ),
            ),
            if (!state.notificationsAllowed)
              Positioned(
                right: 3,
                top: 3,
                child: DecoratedBox(
                  key: const ValueKey('notification-disabled-indicator'),
                  decoration: BoxDecoration(
                    color: disabledColor,
                    shape: BoxShape.circle,
                    border: Border.all(color: colorScheme.surface, width: 2),
                  ),
                  child: const SizedBox(width: 10, height: 10),
                ),
              ),
          ],
        );
      },
    );
  }
}

Future<void> showMealReminderPermissionSheet({
  required BuildContext context,
  required MealReminderController controller,
}) {
  return showModalBottomSheet<void>(
    context: context,
    isScrollControlled: true,
    useSafeArea: true,
    showDragHandle: true,
    constraints: const BoxConstraints(maxWidth: 430),
    builder: (context) => _MealReminderPermissionSheet(controller: controller),
  );
}

class _MealReminderPermissionSheet extends StatelessWidget {
  const _MealReminderPermissionSheet({required this.controller});

  final MealReminderController controller;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final colorScheme = Theme.of(context).colorScheme;

    return ValueListenableBuilder<MealReminderState>(
      valueListenable: controller,
      builder: (context, state, child) {
        final enabled = state.notificationsAllowed;
        final needsSettings =
            !enabled && state.permissionRequestAttempted && !state.loading;
        final statusColor = enabled
            ? const Color(0xFF078A91)
            : colorScheme.error;

        return SingleChildScrollView(
          padding: EdgeInsets.fromLTRB(
            22,
            4,
            22,
            22 + MediaQuery.viewInsetsOf(context).bottom,
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const MingmingBrandImage(
                    width: 76,
                    height: 76,
                    borderRadius: BorderRadius.all(Radius.circular(8)),
                    fit: BoxFit.cover,
                  ),
                  const SizedBox(width: 16),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Icon(
                              enabled
                                  ? Icons.notifications_active_outlined
                                  : Icons.notifications_off_outlined,
                              size: 20,
                              color: statusColor,
                            ),
                            const SizedBox(width: 7),
                            Expanded(
                              child: Text(
                                enabled
                                    ? l10n.notificationSheetEnabledTitle
                                    : needsSettings
                                    ? l10n.notificationPermissionDeniedTitle
                                    : l10n.notificationSheetDisabledTitle,
                                style: Theme.of(context).textTheme.titleLarge
                                    ?.copyWith(
                                      fontWeight: FontWeight.w800,
                                      color: colorScheme.onSurface,
                                    ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Text(
                          enabled
                              ? l10n.notificationSheetEnabledDescription
                              : l10n.notificationSheetDisabledDescription,
                          style: Theme.of(context).textTheme.bodyMedium,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 24),
              Text(
                l10n.notificationScheduleTitle,
                style: Theme.of(
                  context,
                ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w800),
              ),
              const SizedBox(height: 10),
              Row(
                children: [
                  for (
                    var index = 0;
                    index < MealReminderSchedule.daily.length;
                    index++
                  ) ...[
                    if (index > 0) const SizedBox(width: 8),
                    Expanded(
                      child: Container(
                        height: 52,
                        alignment: Alignment.center,
                        decoration: BoxDecoration(
                          color: const Color(0xFFE8F6F6),
                          borderRadius: BorderRadius.circular(8),
                          border: Border.all(color: const Color(0xFFB9DEDF)),
                        ),
                        child: Text(
                          MealReminderSchedule.daily[index].formattedTime,
                          style: Theme.of(context).textTheme.titleMedium
                              ?.copyWith(
                                color: const Color(0xFF087F86),
                                fontWeight: FontWeight.w800,
                              ),
                        ),
                      ),
                    ),
                  ],
                ],
              ),
              const SizedBox(height: 16),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(14),
                decoration: BoxDecoration(
                  color: colorScheme.surfaceContainerHighest,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Icon(
                      Icons.chat_bubble_outline_rounded,
                      color: Color(0xFF078A91),
                      size: 21,
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: Text(
                        '${l10n.notificationMealReminderTitle}，'
                        '${l10n.notificationMealReminderBody}',
                        style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              if (state.hasError) ...[
                const SizedBox(height: 10),
                Text(
                  l10n.notificationPermissionErrorMessage,
                  style: Theme.of(
                    context,
                  ).textTheme.bodySmall?.copyWith(color: colorScheme.error),
                ),
              ],
              const SizedBox(height: 20),
              SizedBox(
                width: double.infinity,
                height: 52,
                child: FilledButton(
                  onPressed: state.loading
                      ? null
                      : () => _handleAction(
                          context,
                          state,
                          needsSettings: needsSettings,
                        ),
                  child: state.loading
                      ? const SizedBox.square(
                          dimension: 20,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        )
                      : Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(
                              enabled
                                  ? Icons.check_rounded
                                  : needsSettings
                                  ? Icons.settings_outlined
                                  : Icons.notifications_active_outlined,
                            ),
                            const SizedBox(width: 8),
                            Text(
                              enabled
                                  ? l10n.notificationDoneAction
                                  : needsSettings
                                  ? l10n.notificationOpenSettingsAction
                                  : l10n.notificationAllowAction,
                            ),
                          ],
                        ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  Future<void> _handleAction(
    BuildContext context,
    MealReminderState state, {
    required bool needsSettings,
  }) async {
    final l10n = context.l10n;
    final messenger = ScaffoldMessenger.of(context);
    if (state.notificationsAllowed) {
      Navigator.of(context).pop();
      return;
    }
    if (needsSettings) {
      await controller.openNotificationSettings();
      if (context.mounted) {
        Navigator.of(context).pop();
      }
      return;
    }

    final granted = await controller.requestPermissionAndSchedule();
    if (!context.mounted || !granted) {
      return;
    }
    Navigator.of(context).pop();
    messenger.showSnackBar(
      SnackBar(content: Text(l10n.notificationPermissionGrantedMessage)),
    );
  }
}
