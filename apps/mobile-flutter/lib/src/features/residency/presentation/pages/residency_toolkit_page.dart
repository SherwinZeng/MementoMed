import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/residency_toolkit_service.dart';
import '../../domain/entities/residency_toolkit_snapshot.dart';

/// Residency toolkit page for shift handoff, records, and rotation exams.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ResidencyToolkitPage extends StatefulWidget {
  const ResidencyToolkitPage({super.key});

  @override
  State<ResidencyToolkitPage> createState() => _ResidencyToolkitPageState();
}

class _ResidencyToolkitPageState extends State<ResidencyToolkitPage> {
  final ResidencyToolkitSnapshot _snapshot = const ResidencyToolkitService()
      .loadToolkitWorkspace();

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
                    _ResidencyTopBar(
                      title: l10n.residencyPageTitle,
                      subtitle: l10n.residencyPageSubtitle,
                    ),
                    const SizedBox(height: 18),
                    _ResidencyHeroCard(snapshot: _snapshot),
                    const SizedBox(height: 24),
                    _ResidencySectionHeader(
                      title: l10n.residencyToolkitSectionTitle,
                      actionLabel: l10n.residencyPocketTools,
                    ),
                    const SizedBox(height: 12),
                    _ResidencyToolkitGrid(items: _snapshot.toolkits),
                    const SizedBox(height: 24),
                    _ResidencySectionHeader(
                      title: l10n.residencyChecklistSectionTitle,
                      actionLabel: l10n.todayFirst,
                    ),
                    const SizedBox(height: 12),
                    _ResidencyChecklist(items: _snapshot.shiftChecklist),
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

class _ResidencyTopBar extends StatelessWidget {
  const _ResidencyTopBar({required this.title, required this.subtitle});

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

class _ResidencyHeroCard extends StatelessWidget {
  const _ResidencyHeroCard({required this.snapshot});

  final ResidencyToolkitSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(8),
        color: isDark ? const Color(0xFF143034) : Colors.white,
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                _ResidencyBadge(
                  label: '${snapshot.currentRotation} · ${snapshot.weekLabel}',
                ),
                const SizedBox(height: 16),
                Text(
                  l10n.residencyHeroTitle,
                  style: Theme.of(context).textTheme.headlineMedium,
                ),
                const SizedBox(height: 10),
                Text(
                  l10n.residencyHeroDescription(snapshot.pendingTaskCount),
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
                const SizedBox(height: 18),
                FilledButton.icon(
                  onPressed: () {},
                  icon: const Icon(Icons.checklist_rtl_rounded),
                  label: Text(l10n.residencyOpenChecklist),
                  style: FilledButton.styleFrom(
                    backgroundColor: colorScheme.primary,
                    foregroundColor: colorScheme.onPrimary,
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 12),
          MingmingBrandImage(
            width: 92,
            height: 116,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
          ),
        ],
      ),
    );
  }
}

class _ResidencyToolkitGrid extends StatelessWidget {
  const _ResidencyToolkitGrid({required this.items});

  final List<ResidencyToolkitItem> items;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final width = (constraints.maxWidth - 12) / 2;

        return Wrap(
          spacing: 12,
          runSpacing: 12,
          children: [
            for (final item in items)
              SizedBox(
                width: width,
                child: _ResidencyToolkitCard(item: item),
              ),
          ],
        );
      },
    );
  }
}

class _ResidencyToolkitCard extends StatelessWidget {
  const _ResidencyToolkitCard({required this.item});

  final ResidencyToolkitItem item;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      constraints: const BoxConstraints(minHeight: 176),
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                width: 34,
                height: 34,
                decoration: BoxDecoration(
                  color: colorScheme.primary.withAlpha(18),
                  borderRadius: BorderRadius.circular(10),
                ),
                child: Icon(
                  _ResidencyVisuals.iconFor(item.iconCode),
                  color: colorScheme.primary,
                  size: 21,
                ),
              ),
              const Spacer(),
              _ResidencyBadge(label: item.badgeLabel),
            ],
          ),
          const SizedBox(height: 12),
          Text(item.title, style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 8),
          Text(item.description, style: Theme.of(context).textTheme.bodyMedium),
        ],
      ),
    );
  }
}

class _ResidencyChecklist extends StatelessWidget {
  const _ResidencyChecklist({required this.items});

  final List<ResidencyShiftChecklistItem> items;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final item in items) ...[
          _ResidencyChecklistTile(item: item),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _ResidencyChecklistTile extends StatelessWidget {
  const _ResidencyChecklistTile({required this.item});

  final ResidencyShiftChecklistItem item;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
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
              color: colorScheme.primary.withAlpha(18),
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(
              Icons.assignment_turned_in_outlined,
              color: colorScheme.primary,
              size: 24,
            ),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  item.title,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 6),
                Text(
                  item.description,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
          const SizedBox(width: 10),
          _ResidencyBadge(label: item.statusLabel),
        ],
      ),
    );
  }
}

class _ResidencySectionHeader extends StatelessWidget {
  const _ResidencySectionHeader({
    required this.title,
    required this.actionLabel,
  });

  final String title;
  final String actionLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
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

class _ResidencyBadge extends StatelessWidget {
  const _ResidencyBadge({required this.label});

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

class _ResidencyVisuals {
  const _ResidencyVisuals._();

  static IconData iconFor(String iconCode) {
    return switch (iconCode) {
      'handoff' => Icons.swap_horiz_rounded,
      'medical_record' => Icons.description_outlined,
      'rescue' => Icons.emergency_outlined,
      'exam' => Icons.fact_check_outlined,
      _ => Icons.local_hospital_outlined,
    };
  }
}
