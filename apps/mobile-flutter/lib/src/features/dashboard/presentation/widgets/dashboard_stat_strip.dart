import 'package:flutter/material.dart';

import '../../../../core/theme/memento_med_theme.dart';

/// Displays compact daily metrics for review, clinical cases, and residency.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class DashboardStatStrip extends StatelessWidget {
  const DashboardStatStrip({
    required this.dueReviewVocabularyCount,
    required this.clinicalExerciseCount,
    required this.residencyPendingCount,
    required this.dueReviewVocabularyLabel,
    required this.clinicalExerciseLabel,
    required this.residencyPendingLabel,
    super.key,
  });

  final int dueReviewVocabularyCount;
  final int clinicalExerciseCount;
  final int residencyPendingCount;
  final String dueReviewVocabularyLabel;
  final String clinicalExerciseLabel;
  final String residencyPendingLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _DashboardStatCard(
            value: dueReviewVocabularyCount,
            label: dueReviewVocabularyLabel,
            accent: MementoMedTheme.clinicalTeal,
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: _DashboardStatCard(
            value: clinicalExerciseCount,
            label: clinicalExerciseLabel,
            accent: const Color(0xFF4C91D9),
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: _DashboardStatCard(
            value: residencyPendingCount,
            label: residencyPendingLabel,
            accent: const Color(0xFFE95B4D),
          ),
        ),
      ],
    );
  }
}

class _DashboardStatCard extends StatelessWidget {
  const _DashboardStatCard({
    required this.value,
    required this.label,
    required this.accent,
  });

  final int value;
  final String label;
  final Color accent;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      height: 112,
      padding: const EdgeInsets.fromLTRB(12, 13, 12, 10),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(12),
            blurRadius: 12,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            height: 4,
            decoration: BoxDecoration(
              color: accent,
              borderRadius: BorderRadius.circular(8),
            ),
          ),
          const SizedBox(height: 12),
          Text(
            '$value',
            style: Theme.of(
              context,
            ).textTheme.headlineMedium?.copyWith(fontSize: 24),
          ),
          const SizedBox(height: 6),
          Text(
            label,
            maxLines: 2,
            softWrap: true,
            style: Theme.of(
              context,
            ).textTheme.bodyMedium?.copyWith(fontSize: 12, height: 1.2),
          ),
        ],
      ),
    );
  }
}
