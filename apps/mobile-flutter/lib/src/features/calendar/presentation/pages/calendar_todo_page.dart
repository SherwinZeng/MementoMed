import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/calendar_todo_service.dart';
import '../../domain/entities/calendar_todo_snapshot.dart';

/// Calendar and todo page for learning reminders.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class CalendarTodoPage extends StatefulWidget {
  const CalendarTodoPage({super.key});

  @override
  State<CalendarTodoPage> createState() => _CalendarTodoPageState();
}

class _CalendarTodoPageState extends State<CalendarTodoPage> {
  final CalendarTodoSnapshot _snapshot = const CalendarTodoService()
      .loadTodayCalendar();

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return Stack(
      children: [
        const Positioned.fill(child: MedicalGridBackground()),
        SafeArea(
          child: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 430),
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(18, 18, 18, 24),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _CalendarTopBar(
                      title: l10n.calendarPageTitle,
                      subtitle: l10n.calendarPageSubtitle,
                    ),
                    const SizedBox(height: 18),
                    _CalendarHeroCard(snapshot: _snapshot),
                    const SizedBox(height: 18),
                    _CalendarWeekStrip(days: _snapshot.weekDays),
                    const SizedBox(height: 24),
                    _CalendarSectionHeader(
                      title: l10n.calendarTodoSectionTitle,
                      actionLabel: _snapshot.todayLabel,
                    ),
                    const SizedBox(height: 12),
                    _CalendarTodoList(items: _snapshot.todoItems),
                    const SizedBox(height: 24),
                    _MingmingFocusCard(snapshot: _snapshot),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }
}

class _CalendarTopBar extends StatelessWidget {
  const _CalendarTopBar({required this.title, required this.subtitle});

  final String title;
  final String subtitle;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(title, style: Theme.of(context).textTheme.headlineLarge),
        const SizedBox(height: 8),
        Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
      ],
    );
  }
}

class _CalendarHeroCard extends StatelessWidget {
  const _CalendarHeroCard({required this.snapshot});

  final CalendarTodoSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF143034) : Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _CalendarBadge(label: l10n.calendarMingmingBadge),
                    const SizedBox(height: 14),
                    Text(
                      l10n.calendarHeroTitle(snapshot.pendingCount),
                      style: Theme.of(context).textTheme.headlineMedium,
                    ),
                    const SizedBox(height: 10),
                    Text(
                      l10n.calendarHeroDescription,
                      style: Theme.of(context).textTheme.bodyLarge,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 14),
              MingmingBrandImage(
                width: 86,
                height: 104,
                borderRadius: BorderRadius.circular(8),
                fit: BoxFit.cover,
              ),
            ],
          ),
          const SizedBox(height: 16),
          Row(
            children: [
              Expanded(
                child: _CalendarMetric(
                  value: '${snapshot.totalCount}',
                  label: l10n.calendarTodayTotal,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _CalendarMetric(
                  value: '${snapshot.completedCount}',
                  label: l10n.calendarCompleted,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _CalendarMetric(
                  value: '${snapshot.pendingCount}',
                  label: l10n.calendarPending,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _CalendarMetric extends StatelessWidget {
  const _CalendarMetric({required this.value, required this.label});

  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      constraints: const BoxConstraints(minHeight: 74),
      padding: const EdgeInsets.all(10),
      decoration: BoxDecoration(
        color: isDark ? Colors.white.withAlpha(18) : const Color(0xFFEAF8F6),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(value, style: Theme.of(context).textTheme.titleLarge),
          const SizedBox(height: 4),
          Text(label, style: Theme.of(context).textTheme.bodyMedium),
        ],
      ),
    );
  }
}

class _CalendarWeekStrip extends StatelessWidget {
  const _CalendarWeekStrip({required this.days});

  final List<CalendarTodoDay> days;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        for (final day in days) ...[
          Expanded(child: _CalendarDayTile(day: day)),
          if (day != days.last) const SizedBox(width: 7),
        ],
      ],
    );
  }
}

class _CalendarDayTile extends StatelessWidget {
  const _CalendarDayTile({required this.day});

  final CalendarTodoDay day;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final selected = day.selected;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      constraints: const BoxConstraints(minHeight: 86),
      padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 10),
      decoration: BoxDecoration(
        color: selected
            ? colorScheme.primary.withAlpha(24)
            : isDark
            ? const Color(0xFF143034)
            : Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(
          color: selected
              ? colorScheme.primary.withAlpha(140)
              : colorScheme.outlineVariant,
        ),
      ),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text(day.weekdayLabel, style: Theme.of(context).textTheme.bodyMedium),
          const SizedBox(height: 5),
          Text(
            day.dateLabel,
            style: Theme.of(context).textTheme.titleMedium?.copyWith(
              color: selected ? colorScheme.primary : null,
            ),
          ),
          const SizedBox(height: 6),
          Container(
            width: 7,
            height: 7,
            decoration: BoxDecoration(
              color: day.todoCount == 0
                  ? colorScheme.outlineVariant
                  : colorScheme.primary,
              shape: BoxShape.circle,
            ),
          ),
        ],
      ),
    );
  }
}

class _CalendarTodoList extends StatelessWidget {
  const _CalendarTodoList({required this.items});

  final List<CalendarTodoItem> items;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final item in items) ...[
          _CalendarTodoTile(item: item),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _CalendarTodoTile extends StatelessWidget {
  const _CalendarTodoTile({required this.item});

  final CalendarTodoItem item;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 46,
            height: 46,
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(item.completed ? 32 : 18),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Icon(
              item.completed
                  ? Icons.check_circle_rounded
                  : _CalendarVisuals.iconFor(item.iconCode),
              color: colorScheme.primary,
              size: 24,
            ),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Expanded(
                      child: Text(
                        item.title,
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                    ),
                    const SizedBox(width: 8),
                    _CalendarBadge(label: item.timeLabel),
                  ],
                ),
                const SizedBox(height: 6),
                Text(
                  item.subtitle,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
                const SizedBox(height: 10),
                _CalendarBadge(label: item.tagLabel),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _MingmingFocusCard extends StatelessWidget {
  const _MingmingFocusCard({required this.snapshot});

  final CalendarTodoSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF143034) : const Color(0xFFEAF8F6),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.primary.withAlpha(45)),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          MingmingBrandImage(
            width: 62,
            height: 72,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  context.l10n.calendarMingmingFocusTitle,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 6),
                Text(
                  snapshot.nextFocusTitle,
                  style: Theme.of(context).textTheme.bodyLarge?.copyWith(
                    color: isDark ? Colors.white : MementoMedTheme.ink,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  snapshot.nextFocusDescription,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _CalendarSectionHeader extends StatelessWidget {
  const _CalendarSectionHeader({
    required this.title,
    required this.actionLabel,
  });

  final String title;
  final String actionLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.center,
      children: [
        Expanded(
          child: Text(
            title,
            style: Theme.of(
              context,
            ).textTheme.headlineMedium?.copyWith(fontSize: 22),
          ),
        ),
        const SizedBox(width: 12),
        Text(
          actionLabel,
          textAlign: TextAlign.right,
          style: const TextStyle(
            color: MementoMedTheme.clinicalTeal,
            fontSize: 14,
            fontWeight: FontWeight.w900,
          ),
        ),
      ],
    );
  }
}

class _CalendarBadge extends StatelessWidget {
  const _CalendarBadge({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 7),
      decoration: BoxDecoration(
        color: colorScheme.primary.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        style: TextStyle(
          color: colorScheme.primary,
          fontSize: 12,
          fontWeight: FontWeight.w900,
        ),
      ),
    );
  }
}

class _CalendarVisuals {
  const _CalendarVisuals._();

  static IconData iconFor(String iconCode) {
    return switch (iconCode) {
      'vocabulary' => Icons.style_outlined,
      'clinical' => Icons.account_tree_outlined,
      'lab' => Icons.biotech_outlined,
      'residency' => Icons.assignment_outlined,
      'review' => Icons.rate_review_outlined,
      _ => Icons.event_note_outlined,
    };
  }
}
