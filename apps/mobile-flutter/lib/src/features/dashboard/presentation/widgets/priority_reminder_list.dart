import 'package:flutter/material.dart';

import '../../domain/entities/home_dashboard_snapshot.dart';
import 'dashboard_visuals.dart';

/// Lists today's priority review and clinical practice reminders.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class PriorityReminderList extends StatelessWidget {
  const PriorityReminderList({
    required this.reminders,
    required this.onReminderSelected,
    super.key,
  });

  final List<MedicalPriorityReminder> reminders;
  final ValueChanged<MedicalPriorityReminder> onReminderSelected;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final reminder in reminders) ...[
          _PriorityReminderTile(
            reminder: reminder,
            onTap: () => onReminderSelected(reminder),
          ),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _PriorityReminderTile extends StatelessWidget {
  const _PriorityReminderTile({required this.reminder, required this.onTap});

  final MedicalPriorityReminder reminder;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final style = DashboardVisuals.styleFor(reminder.tone);
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final badgeColor = isDark ? Colors.white.withAlpha(28) : style.softBadge;

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          constraints: const BoxConstraints(minHeight: 92),
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withAlpha(10),
                blurRadius: 12,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: Row(
            children: [
              Container(
                width: 54,
                height: 54,
                decoration: BoxDecoration(
                  color: badgeColor,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Icon(
                  DashboardVisuals.iconFor(reminder.iconCode),
                  color: style.foreground.withAlpha(170),
                  size: 26,
                ),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      reminder.title,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 6),
                    Text(
                      reminder.subtitle,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              Container(
                width: 46,
                height: 38,
                alignment: Alignment.center,
                decoration: BoxDecoration(
                  color: badgeColor,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Text(
                  '${reminder.metric}',
                  style: TextStyle(
                    color: style.foreground.withAlpha(190),
                    fontSize: 15,
                    fontWeight: FontWeight.w800,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
