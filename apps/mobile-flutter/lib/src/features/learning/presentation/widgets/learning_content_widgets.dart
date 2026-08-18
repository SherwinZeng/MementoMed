part of '../pages/medical_learning_page.dart';

// Medical learning workspace content widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _LearningHeroCard extends StatelessWidget {
  const _LearningHeroCard({
    required this.snapshot,
    required this.onStartPressed,
  });

  final LearningWorkspaceSnapshot snapshot;
  final VoidCallback onStartPressed;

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
          const SizedBox(height: 14),
          SizedBox(
            width: double.infinity,
            height: 52,
            child: FilledButton.icon(
              onPressed: onStartPressed,
              icon: const Icon(Icons.play_arrow_rounded),
              label: Text(l10n.learningStartButton),
              style: FilledButton.styleFrom(
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(8),
                ),
                textStyle: const TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.w900,
                ),
              ),
            ),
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

class _LearningClinicalBridgeCard extends StatelessWidget {
  const _LearningClinicalBridgeCard({required this.snapshot});

  final ClinicalTrainingSnapshot snapshot;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF143034) : const Color(0xFFEAF8F6),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.primary.withAlpha(45)),
      ),
      child: Column(
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              MingmingBrandImage(
                width: 72,
                height: 84,
                borderRadius: BorderRadius.circular(8),
                fit: BoxFit.cover,
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _SoftLearningBadge(label: l10n.learningMingmingNote),
                    const SizedBox(height: 10),
                    Text(
                      l10n.learningClinicalBridgeTitle,
                      style: Theme.of(context).textTheme.headlineMedium,
                    ),
                    const SizedBox(height: 8),
                    Text(
                      l10n.learningClinicalBridgeDescription,
                      style: Theme.of(context).textTheme.bodyLarge,
                    ),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          Row(
            children: [
              Expanded(
                child: _LearningClinicalMetric(
                  value: '${snapshot.todayCaseCount}',
                  label: l10n.learningClinicalTodayCases,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _LearningClinicalMetric(
                  value: snapshot.accuracyLabel,
                  label: l10n.learningClinicalAccuracy,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _LearningClinicalMetric(
                  value: '${snapshot.averageReasoningMinutes}',
                  label: l10n.learningClinicalAverageMinutes,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _LearningClinicalMetric extends StatelessWidget {
  const _LearningClinicalMetric({required this.value, required this.label});

  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      constraints: const BoxConstraints(minHeight: 74),
      padding: const EdgeInsets.all(10),
      decoration: BoxDecoration(
        color: isDark ? Colors.white.withAlpha(18) : Colors.white,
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

class _LearningClinicalTrackList extends StatelessWidget {
  const _LearningClinicalTrackList({required this.tracks});

  final List<ClinicalTrainingTrack> tracks;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final track in tracks) ...[
          _LearningClinicalTrackTile(track: track),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _LearningClinicalTrackTile extends StatelessWidget {
  const _LearningClinicalTrackTile({required this.track});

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
            width: 46,
            height: 46,
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(18),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Icon(
              _LearningClinicalVisuals.iconFor(track.iconCode),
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
          _SoftLearningBadge(label: track.metricLabel),
        ],
      ),
    );
  }
}

class _LearningClinicalCaseList extends StatelessWidget {
  const _LearningClinicalCaseList({required this.items});

  final List<ClinicalCaseQueueItem> items;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final item in items) ...[
          _LearningClinicalCaseTile(item: item),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _LearningClinicalCaseTile extends StatelessWidget {
  const _LearningClinicalCaseTile({required this.item});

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
              _SoftLearningBadge(label: item.priorityLabel),
            ],
          ),
          const SizedBox(height: 8),
          Text(item.subtitle, style: Theme.of(context).textTheme.bodyMedium),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final tag in item.tags) _SoftLearningBadge(label: tag),
            ],
          ),
        ],
      ),
    );
  }
}

class _DepartmentStatusList extends StatefulWidget {
  const _DepartmentStatusList({
    required this.departments,
    required this.onDepartmentSelected,
  });

  final List<MedicalDepartmentLearningStatus> departments;
  final ValueChanged<MedicalDepartmentLearningStatus> onDepartmentSelected;

  @override
  State<_DepartmentStatusList> createState() => _DepartmentStatusListState();
}

class _DepartmentStatusListState extends State<_DepartmentStatusList> {
  static const int _collapsedCount = 8;
  bool _expanded = false;

  @override
  Widget build(BuildContext context) {
    final visibleDepartments = _expanded
        ? widget.departments
        : widget.departments.take(_collapsedCount).toList(growable: false);

    return Column(
      children: [
        GridView.builder(
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          itemCount: visibleDepartments.length,
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 10,
            mainAxisSpacing: 10,
            mainAxisExtent: 116,
          ),
          itemBuilder: (context, index) {
            final department = visibleDepartments[index];
            return _DepartmentStatusTile(
              department: department,
              onTap: () => widget.onDepartmentSelected(department),
            );
          },
        ),
        if (widget.departments.length > _collapsedCount) ...[
          const SizedBox(height: 8),
          TextButton.icon(
            onPressed: () {
              setState(() {
                _expanded = !_expanded;
              });
            },
            icon: Icon(
              _expanded
                  ? Icons.keyboard_arrow_up_rounded
                  : Icons.keyboard_arrow_down_rounded,
            ),
            label: Text(
              _expanded
                  ? context.l10n.learningCollapseDepartments
                  : context.l10n.learningShowAllDepartments,
            ),
          ),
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
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              Container(
                width: 36,
                height: 36,
                alignment: Alignment.center,
                decoration: BoxDecoration(
                  color: colorScheme.primary.withAlpha(18),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Icon(
                  Icons.local_hospital_outlined,
                  size: 20,
                  color: colorScheme.primary,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      department.name,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: Theme.of(context).textTheme.titleSmall?.copyWith(
                        fontWeight: FontWeight.w900,
                        height: 1.25,
                      ),
                    ),
                    if (department.englishName.isNotEmpty) ...[
                      const SizedBox(height: 3),
                      Text(
                        department.englishName,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: Theme.of(context).textTheme.bodySmall,
                      ),
                    ],
                    const SizedBox(height: 5),
                    Text(
                      context.l10n.learningDepartmentTerms(
                        department.totalCount,
                      ),
                      style: Theme.of(context).textTheme.labelMedium?.copyWith(
                        color: colorScheme.primary,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                  ],
                ),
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
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      key: ValueKey('vocabulary-preview-${card.term}'),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF132C30) : colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: isDark
            ? null
            : const [
                BoxShadow(
                  color: Color(0x120D3B40),
                  blurRadius: 16,
                  offset: Offset(0, 7),
                ),
              ],
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(7),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Container(
              width: double.infinity,
              padding: const EdgeInsets.fromLTRB(15, 11, 12, 11),
              color: isDark ? const Color(0xFF18383D) : const Color(0xFFF0F8F7),
              child: Row(
                children: [
                  const Icon(
                    Icons.local_hospital_outlined,
                    size: 17,
                    color: MementoMedTheme.clinicalTeal,
                  ),
                  const SizedBox(width: 7),
                  Expanded(
                    child: Text(
                      card.department,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: Theme.of(context).textTheme.labelLarge?.copyWith(
                        color: MementoMedTheme.clinicalTeal,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  _SoftLearningBadge(
                    label: card.isCompound
                        ? context.l10n.learningCompoundTerm
                        : context.l10n.learningSingleTerm,
                  ),
                ],
              ),
            ),
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 15, 16, 16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    card.term,
                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      color: isDark ? Colors.white : MementoMedTheme.ink,
                      fontSize: 23,
                      fontWeight: FontWeight.w900,
                      height: 1.18,
                    ),
                  ),
                  const SizedBox(height: 7),
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Icon(
                        Icons.graphic_eq_rounded,
                        size: 18,
                        color: colorScheme.primary,
                      ),
                      const SizedBox(width: 7),
                      Expanded(
                        child: Text(
                          card.pronunciation,
                          style: Theme.of(context).textTheme.bodyMedium
                              ?.copyWith(
                                color: colorScheme.onSurfaceVariant,
                                fontWeight: FontWeight.w700,
                                height: 1.4,
                              ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 13),
                  Container(
                    width: double.infinity,
                    padding: const EdgeInsets.fromLTRB(13, 11, 13, 12),
                    decoration: BoxDecoration(
                      color: colorScheme.primary.withAlpha(isDark ? 24 : 14),
                      borderRadius: BorderRadius.circular(8),
                      border: Border.all(
                        color: colorScheme.primary.withAlpha(38),
                      ),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          context.l10n.departmentVocabularyTranslation,
                          style: Theme.of(context).textTheme.labelSmall
                              ?.copyWith(
                                color: colorScheme.primary,
                                fontWeight: FontWeight.w900,
                              ),
                        ),
                        const SizedBox(height: 4),
                        Text(
                          card.definition,
                          style: Theme.of(context).textTheme.titleMedium
                              ?.copyWith(
                                color: isDark
                                    ? Colors.white
                                    : MementoMedTheme.ink,
                                fontWeight: FontWeight.w900,
                              ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 12),
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Icon(
                        Icons.description_outlined,
                        size: 18,
                        color: colorScheme.primary,
                      ),
                      const SizedBox(width: 8),
                      Expanded(
                        child: Text(
                          card.description,
                          style: Theme.of(context).textTheme.bodyMedium
                              ?.copyWith(
                                fontWeight: FontWeight.w600,
                                height: 1.5,
                              ),
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            Container(
              width: double.infinity,
              padding: const EdgeInsets.fromLTRB(15, 11, 15, 12),
              decoration: BoxDecoration(
                color: colorScheme.primary.withAlpha(isDark ? 20 : 10),
                border: Border(
                  top: BorderSide(color: colorScheme.outlineVariant),
                ),
              ),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    Icons.lightbulb_outline_rounded,
                    size: 18,
                    color: colorScheme.primary,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text.rich(
                      TextSpan(
                        children: [
                          TextSpan(
                            text: '${context.l10n.learningMingmingNote} · ',
                            style: const TextStyle(fontWeight: FontWeight.w900),
                          ),
                          TextSpan(text: card.mingmingNote),
                        ],
                      ),
                      style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                        fontWeight: FontWeight.w600,
                        height: 1.45,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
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

class _LearningClinicalVisuals {
  const _LearningClinicalVisuals._();

  static IconData iconFor(String iconCode) {
    return switch (iconCode) {
      'case_reasoning' => Icons.account_tree_outlined,
      'lab_imaging' => Icons.biotech_outlined,
      'drug_calculation' => Icons.calculate_outlined,
      _ => Icons.medical_services_outlined,
    };
  }
}
