import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/clinical_training_service.dart';
import '../../domain/entities/clinical_training_snapshot.dart';

/// Clinical training page for case reasoning, reports, and calculations.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ClinicalTrainingPage extends StatefulWidget {
  const ClinicalTrainingPage({super.key});

  @override
  State<ClinicalTrainingPage> createState() => _ClinicalTrainingPageState();
}

class _ClinicalTrainingPageState extends State<ClinicalTrainingPage> {
  final ClinicalTrainingSnapshot _snapshot = const ClinicalTrainingService()
      .loadTrainingWorkspace();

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
                    _ClinicalTopBar(
                      title: l10n.clinicalPageTitle,
                      subtitle: l10n.clinicalPageSubtitle,
                    ),
                    const SizedBox(height: 18),
                    _ClinicalHeroCard(snapshot: _snapshot),
                    const SizedBox(height: 24),
                    _ClinicalSectionHeader(
                      title: l10n.clinicalTrackSectionTitle,
                      actionLabel: l10n.clinicalReasoningMap,
                    ),
                    const SizedBox(height: 12),
                    _ClinicalTrackList(tracks: _snapshot.tracks),
                    const SizedBox(height: 24),
                    _ClinicalSectionHeader(
                      title: l10n.clinicalCaseQueueSectionTitle,
                      actionLabel: l10n.todayFirst,
                    ),
                    const SizedBox(height: 12),
                    _ClinicalCaseQueue(items: _snapshot.caseQueue),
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

class _ClinicalTopBar extends StatelessWidget {
  const _ClinicalTopBar({required this.title, required this.subtitle});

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

class _ClinicalHeroCard extends StatelessWidget {
  const _ClinicalHeroCard({required this.snapshot});

  final ClinicalTrainingSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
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
                    _ClinicalBadge(label: l10n.clinicalHeroBadge),
                    const SizedBox(height: 16),
                    Text(
                      l10n.clinicalHeroTitle,
                      style: Theme.of(context).textTheme.headlineMedium,
                    ),
                    const SizedBox(height: 10),
                    Text(
                      l10n.clinicalHeroDescription,
                      style: Theme.of(context).textTheme.bodyLarge,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              MingmingBrandImage(
                width: 92,
                height: 108,
                borderRadius: BorderRadius.circular(8),
                fit: BoxFit.cover,
              ),
            ],
          ),
          const SizedBox(height: 18),
          Row(
            children: [
              Expanded(
                child: _ClinicalMetric(
                  value: '${snapshot.todayCaseCount}',
                  label: l10n.clinicalTodayCases,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _ClinicalMetric(
                  value: snapshot.accuracyLabel,
                  label: l10n.clinicalAccuracy,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _ClinicalMetric(
                  value: '${snapshot.averageReasoningMinutes}',
                  label: l10n.clinicalAverageMinutes,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _ClinicalMetric extends StatelessWidget {
  const _ClinicalMetric({required this.value, required this.label});

  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      constraints: const BoxConstraints(minHeight: 80),
      padding: const EdgeInsets.all(10),
      decoration: BoxDecoration(
        color: isDark ? Colors.white.withAlpha(18) : const Color(0xFFF2F7FF),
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

class _ClinicalTrackList extends StatelessWidget {
  const _ClinicalTrackList({required this.tracks});

  final List<ClinicalTrainingTrack> tracks;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final track in tracks) ...[
          _ClinicalTrackTile(track: track),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _ClinicalTrackTile extends StatelessWidget {
  const _ClinicalTrackTile({required this.track});

  final ClinicalTrainingTrack track;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 50,
            height: 50,
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(18),
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(
              _ClinicalVisuals.iconFor(track.iconCode),
              color: colorScheme.primary,
              size: 26,
            ),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  track.title,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 6),
                Text(
                  track.description,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
          const SizedBox(width: 10),
          _ClinicalBadge(label: track.metricLabel),
        ],
      ),
    );
  }
}

class _ClinicalCaseQueue extends StatelessWidget {
  const _ClinicalCaseQueue({required this.items});

  final List<ClinicalCaseQueueItem> items;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final item in items) ...[
          _ClinicalCaseTile(item: item),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _ClinicalCaseTile extends StatelessWidget {
  const _ClinicalCaseTile({required this.item});

  final ClinicalCaseQueueItem item;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(16),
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
              Expanded(
                child: Text(
                  item.title,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
              const SizedBox(width: 10),
              _ClinicalBadge(label: item.priorityLabel),
            ],
          ),
          const SizedBox(height: 8),
          Text(item.subtitle, style: Theme.of(context).textTheme.bodyMedium),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [for (final tag in item.tags) _ClinicalTag(label: tag)],
          ),
        ],
      ),
    );
  }
}

class _ClinicalSectionHeader extends StatelessWidget {
  const _ClinicalSectionHeader({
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

class _ClinicalBadge extends StatelessWidget {
  const _ClinicalBadge({required this.label});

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

class _ClinicalTag extends StatelessWidget {
  const _ClinicalTag({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 7),
      decoration: BoxDecoration(
        color: isDark ? Colors.white.withAlpha(18) : const Color(0xFFF2F7FF),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(label, style: Theme.of(context).textTheme.bodyMedium),
    );
  }
}

class _ClinicalVisuals {
  const _ClinicalVisuals._();

  static IconData iconFor(String iconCode) {
    return switch (iconCode) {
      'case_reasoning' => Icons.account_tree_outlined,
      'lab_imaging' => Icons.biotech_outlined,
      'drug_calculation' => Icons.calculate_outlined,
      _ => Icons.medical_services_outlined,
    };
  }
}
