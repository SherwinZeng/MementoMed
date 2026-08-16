part of '../pages/medical_learning_page.dart';

// Medical learning workspace content widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _LearningHeroCard extends StatelessWidget {
  const _LearningHeroCard({required this.snapshot});

  final LearningWorkspaceSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final textTheme = Theme.of(context).textTheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF143034) : Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Theme.of(context).colorScheme.outlineVariant),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      l10n.learningHeroTitle(snapshot.todayDueCount),
                      style: textTheme.headlineMedium,
                    ),
                    const SizedBox(height: 10),
                    Text(
                      l10n.learningHeroDescription,
                      style: textTheme.bodyLarge,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 14),
              MingmingBrandImage(
                width: 86,
                height: 96,
                borderRadius: BorderRadius.circular(8),
                fit: BoxFit.cover,
              ),
            ],
          ),
          const SizedBox(height: 16),
          Row(
            children: [
              Expanded(
                child: _LearningHeroMetric(
                  value: '${snapshot.estimatedMinutes}',
                  label: l10n.learningEstimatedMinutes,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _LearningHeroMetric(
                  value: snapshot.memoryAlgorithmLabel,
                  label: l10n.learningCurrentAlgorithm,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _LearningHeroMetric extends StatelessWidget {
  const _LearningHeroMetric({required this.value, required this.label});

  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(12),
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

class _DepartmentStatusList extends StatelessWidget {
  const _DepartmentStatusList({
    required this.departments,
    required this.onDepartmentSelected,
  });

  final List<MedicalDepartmentLearningStatus> departments;
  final ValueChanged<MedicalDepartmentLearningStatus> onDepartmentSelected;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final department in departments) ...[
          _DepartmentStatusTile(
            department: department,
            onTap: () => onDepartmentSelected(department),
          ),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _DepartmentStatusTile extends StatelessWidget {
  const _DepartmentStatusTile({required this.department, required this.onTap});

  final MedicalDepartmentLearningStatus department;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final progressLabel = '${(department.masteryRatio * 100).round()}%';

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        borderRadius: BorderRadius.circular(8),
        onTap: onTap,
        child: Container(
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Expanded(
                    child: Text(
                      department.name,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                  ),
                  _SoftLearningBadge(label: '${department.dueCount} 待复习'),
                  const SizedBox(width: 8),
                  Icon(Icons.chevron_right_rounded, color: colorScheme.primary),
                ],
              ),
              const SizedBox(height: 10),
              ClipRRect(
                borderRadius: BorderRadius.circular(999),
                child: LinearProgressIndicator(
                  value: department.masteryRatio,
                  minHeight: 8,
                  backgroundColor: colorScheme.primary.withAlpha(18),
                ),
              ),
              const SizedBox(height: 8),
              Text(
                '$progressLabel · ${department.masteredCount}/${department.totalCount}',
                style: Theme.of(context).textTheme.bodyMedium,
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _SpecialtyTrackList extends StatelessWidget {
  const _SpecialtyTrackList({required this.tracks});

  final List<MedicalSpecialtyTrack> tracks;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final track in tracks) ...[
          _SpecialtyTrackTile(track: track),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _SpecialtyTrackTile extends StatelessWidget {
  const _SpecialtyTrackTile({required this.track});

  final MedicalSpecialtyTrack track;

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
            width: 46,
            height: 46,
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(20),
              borderRadius: BorderRadius.circular(12),
            ),
            child: Icon(
              Icons.school_outlined,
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
          _SoftLearningBadge(label: track.badgeLabel),
        ],
      ),
    );
  }
}

class _VocabularyPreviewList extends StatelessWidget {
  const _VocabularyPreviewList({required this.cards});

  final List<MedicalVocabularyPreviewCard> cards;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final card in cards) ...[
          _VocabularyPreviewTile(card: card),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _VocabularyPreviewTile extends StatelessWidget {
  const _VocabularyPreviewTile({required this.card});

  final MedicalVocabularyPreviewCard card;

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
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Wrap(
            spacing: 8,
            runSpacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              Text(card.term, style: Theme.of(context).textTheme.titleLarge),
              _SoftLearningBadge(
                label: card.isCompound
                    ? context.l10n.learningCompoundTerm
                    : context.l10n.learningSingleTerm,
              ),
            ],
          ),
          const SizedBox(height: 6),
          Text(
            card.pronunciation,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 10),
          Text(card.definition, style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 6),
          Text(card.description, style: Theme.of(context).textTheme.bodyMedium),
          const SizedBox(height: 12),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(18),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Text(
              '${context.l10n.learningMingmingNote}: ${card.mingmingNote}',
              style: Theme.of(
                context,
              ).textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w800),
            ),
          ),
        ],
      ),
    );
  }
}

class _LearningSectionHeader extends StatelessWidget {
  const _LearningSectionHeader({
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

class _SoftLearningBadge extends StatelessWidget {
  const _SoftLearningBadge({required this.label});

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
