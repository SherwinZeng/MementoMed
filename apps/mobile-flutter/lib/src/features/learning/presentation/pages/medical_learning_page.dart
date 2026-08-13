import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/learning_workspace_service.dart';
import '../../domain/entities/memory_algorithm_option.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';
import '../../infrastructure/memory_algorithm_api_client.dart';

/// Medical vocabulary learning page with review, department, and card previews.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalLearningPage extends StatefulWidget {
  const MedicalLearningPage({this.memoryAlgorithmApiClient, super.key});

  final MemoryAlgorithmApiClient? memoryAlgorithmApiClient;

  @override
  State<MedicalLearningPage> createState() => _MedicalLearningPageState();
}

class _MedicalLearningPageState extends State<MedicalLearningPage> {
  final LearningWorkspaceSnapshot _snapshot = const LearningWorkspaceService()
      .loadWorkspace();
  late final MemoryAlgorithmApiClient _memoryAlgorithmApiClient;

  @override
  void initState() {
    super.initState();
    _memoryAlgorithmApiClient =
        widget.memoryAlgorithmApiClient ?? MemoryAlgorithmApiClient();
  }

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
                    _LearningTopBar(
                      title: l10n.learningPageTitle,
                      subtitle: l10n.learningPageSubtitle,
                      algorithmLabel: _snapshot.memoryAlgorithmLabel,
                      onAlgorithmPressed: _openMemoryAlgorithmSheet,
                    ),
                    const SizedBox(height: 18),
                    _LearningHeroCard(snapshot: _snapshot),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningDepartmentSectionTitle,
                      actionLabel: l10n.learningFiveDepartments,
                    ),
                    const SizedBox(height: 12),
                    _DepartmentStatusList(departments: _snapshot.departments),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningSpecialtySectionTitle,
                      actionLabel: l10n.learningMemoryCurve,
                    ),
                    const SizedBox(height: 12),
                    _SpecialtyTrackList(tracks: _snapshot.specialtyTracks),
                    const SizedBox(height: 24),
                    _LearningSectionHeader(
                      title: l10n.learningCardPreviewSectionTitle,
                      actionLabel: l10n.learningMingmingNote,
                    ),
                    const SizedBox(height: 12),
                    _VocabularyPreviewList(cards: _snapshot.sampleCards),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }

  void _openMemoryAlgorithmSheet() {
    final algorithmsFuture = _memoryAlgorithmApiClient
        .listSupportedAlgorithms();
    showModalBottomSheet<void>(
      context: context,
      showDragHandle: true,
      builder: (context) {
        return _MemoryAlgorithmSheet(algorithmsFuture: algorithmsFuture);
      },
    );
  }
}

class _LearningTopBar extends StatelessWidget {
  const _LearningTopBar({
    required this.title,
    required this.subtitle,
    required this.algorithmLabel,
    required this.onAlgorithmPressed,
  });

  final String title;
  final String subtitle;
  final String algorithmLabel;
  final VoidCallback onAlgorithmPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(title, style: Theme.of(context).textTheme.headlineLarge),
              const SizedBox(height: 8),
              Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
            ],
          ),
        ),
        const SizedBox(width: 12),
        Tooltip(
          message: context.l10n.learningAlgorithmTooltip,
          child: Material(
            color: colorScheme.surface,
            borderRadius: BorderRadius.circular(8),
            child: InkWell(
              onTap: onAlgorithmPressed,
              borderRadius: BorderRadius.circular(8),
              child: Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 12,
                  vertical: 10,
                ),
                decoration: BoxDecoration(
                  borderRadius: BorderRadius.circular(8),
                  border: Border.all(color: colorScheme.outlineVariant),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(
                      Icons.timeline_rounded,
                      size: 18,
                      color: colorScheme.primary,
                    ),
                    const SizedBox(width: 6),
                    Text(
                      algorithmLabel,
                      style: TextStyle(
                        color: colorScheme.primary,
                        fontSize: 14,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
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

class _MemoryAlgorithmSheet extends StatelessWidget {
  const _MemoryAlgorithmSheet({required this.algorithmsFuture});

  final Future<List<MemoryAlgorithmOption>> algorithmsFuture;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(18, 4, 18, 20),
        child: FutureBuilder<List<MemoryAlgorithmOption>>(
          future: algorithmsFuture,
          builder: (context, snapshot) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  context.l10n.learningAlgorithmSheetTitle,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                const SizedBox(height: 8),
                Text(
                  context.l10n.learningAlgorithmSheetDescription,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
                const SizedBox(height: 18),
                if (snapshot.connectionState != ConnectionState.done)
                  _MemoryAlgorithmLoadingTile()
                else if (snapshot.hasError)
                  _MemoryAlgorithmErrorTile(errorColor: colorScheme.error)
                else
                  _MemoryAlgorithmOptionList(
                    algorithms: snapshot.data ?? const [],
                  ),
              ],
            );
          },
        ),
      ),
    );
  }
}

class _MemoryAlgorithmOptionList extends StatelessWidget {
  const _MemoryAlgorithmOptionList({required this.algorithms});

  final List<MemoryAlgorithmOption> algorithms;

  @override
  Widget build(BuildContext context) {
    if (algorithms.isEmpty) {
      return _MemoryAlgorithmErrorTile(
        errorColor: Theme.of(context).colorScheme.error,
      );
    }

    return Column(
      children: [
        for (final algorithm in algorithms) ...[
          _MemoryAlgorithmOptionTile(algorithm: algorithm),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _MemoryAlgorithmOptionTile extends StatelessWidget {
  const _MemoryAlgorithmOptionTile({required this.algorithm});

  final MemoryAlgorithmOption algorithm;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isCurrentAlgorithm = algorithm.code == 'fsrs';

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: isCurrentAlgorithm
            ? colorScheme.primary.withAlpha(18)
            : colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(
          color: isCurrentAlgorithm
              ? colorScheme.primary.withAlpha(90)
              : colorScheme.outlineVariant,
        ),
      ),
      child: Row(
        children: [
          Icon(
            isCurrentAlgorithm
                ? Icons.check_circle_rounded
                : Icons.radio_button_unchecked_rounded,
            color: isCurrentAlgorithm
                ? colorScheme.primary
                : Theme.of(context).textTheme.bodyMedium?.color,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  algorithm.displayName,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 4),
                Text(
                  algorithm.code.toUpperCase(),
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

class _MemoryAlgorithmLoadingTile extends StatelessWidget {
  const _MemoryAlgorithmLoadingTile();

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.primary.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        children: [
          const SizedBox(
            width: 20,
            height: 20,
            child: CircularProgressIndicator(strokeWidth: 2.4),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              context.l10n.learningAlgorithmLoading,
              style: Theme.of(context).textTheme.bodyMedium,
            ),
          ),
        ],
      ),
    );
  }
}

class _MemoryAlgorithmErrorTile extends StatelessWidget {
  const _MemoryAlgorithmErrorTile({required this.errorColor});

  final Color errorColor;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: errorColor.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.info_outline_rounded, color: errorColor, size: 22),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              context.l10n.learningAlgorithmBackendUnavailable,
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
  const _DepartmentStatusList({required this.departments});

  final List<MedicalDepartmentLearningStatus> departments;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final department in departments) ...[
          _DepartmentStatusTile(department: department),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _DepartmentStatusTile extends StatelessWidget {
  const _DepartmentStatusTile({required this.department});

  final MedicalDepartmentLearningStatus department;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final progressLabel = '${(department.masteryRatio * 100).round()}%';

    return Container(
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
            children: [
              Expanded(
                child: Text(
                  department.name,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
              _SoftLearningBadge(label: '${department.dueCount} 待复习'),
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
