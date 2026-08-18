import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../domain/entities/study_session_snapshot.dart';

/// Viewport-sized vocabulary surface that isolates each card's layout and paint.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudyFlashCard extends StatelessWidget {
  const StudyFlashCard({
    required this.card,
    required this.departmentName,
    required this.coachMessage,
    this.learningStep = 0,
    this.requiredLearningSteps = 1,
    super.key,
  });

  final StudySessionCard card;
  final String departmentName;
  final String coachMessage;
  final int learningStep;
  final int requiredLearningSteps;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return RepaintBoundary(
      child: SizedBox.expand(
        child: DecoratedBox(
          decoration: BoxDecoration(
            color: isDark ? const Color(0xFF132C30) : Colors.white,
            border: Border.all(
              color: isDark ? const Color(0xFF315056) : const Color(0xFFD5E0E1),
            ),
            borderRadius: BorderRadius.circular(8),
            boxShadow: isDark
                ? null
                : const [
                    BoxShadow(
                      color: Color(0x180D3B40),
                      blurRadius: 20,
                      offset: Offset(0, 9),
                    ),
                  ],
          ),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(7),
            child: Column(
              children: [
                _StudyCardHeader(
                  card: card,
                  departmentName: departmentName,
                  learningStep: learningStep,
                  requiredLearningSteps: requiredLearningSteps,
                ),
                Divider(height: 1, color: colorScheme.outlineVariant),
                Expanded(
                  child: _StudyCardReadingArea(
                    card: card,
                    coachMessage: coachMessage,
                    onPronunciationPressed: () =>
                        _showPronunciationNotice(context),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  void _showPronunciationNotice(BuildContext context) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(context.l10n.studySessionPronunciationComingSoon),
          behavior: SnackBarBehavior.floating,
        ),
      );
  }
}

class _StudyCardHeader extends StatelessWidget {
  const _StudyCardHeader({
    required this.card,
    required this.departmentName,
    required this.learningStep,
    required this.requiredLearningSteps,
  });

  final StudySessionCard card;
  final String departmentName;
  final int learningStep;
  final int requiredLearningSteps;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final effectiveDepartment = card.departmentDisplayName.isEmpty
        ? departmentName
        : card.departmentDisplayName;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.fromLTRB(17, 13, 17, 12),
      color: isDark ? const Color(0xFF18383D) : const Color(0xFFF0F8F7),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Expanded(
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
                        effectiveDepartment,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: Theme.of(context).textTheme.labelLarge?.copyWith(
                          color: MementoMedTheme.clinicalTeal,
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 10),
              _CardStageIndicator(
                reviewCard: card.reviewCard,
                learningStep: learningStep,
                requiredLearningSteps: requiredLearningSteps,
              ),
            ],
          ),
          if (card.departmentEnglishName.isNotEmpty) ...[
            const SizedBox(height: 4),
            Text(
              card.departmentEnglishName,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: Theme.of(context).textTheme.bodySmall,
            ),
          ],
        ],
      ),
    );
  }
}

class _StudyCardReadingArea extends StatelessWidget {
  const _StudyCardReadingArea({
    required this.card,
    required this.coachMessage,
    required this.onPronunciationPressed,
  });

  final StudySessionCard card;
  final String coachMessage;
  final VoidCallback onPronunciationPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final differentiation = card.differentiation.isEmpty
        ? card.termDescription
        : card.differentiation;

    return SingleChildScrollView(
      primary: false,
      physics: const ClampingScrollPhysics(),
      padding: const EdgeInsets.fromLTRB(20, 18, 20, 22),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              _MetadataChip(
                label: '#${card.contextId == 0 ? card.termId : card.contextId}',
              ),
              const SizedBox(width: 7),
              if (card.termTypeDisplayName.isNotEmpty)
                _MetadataChip(label: card.termTypeDisplayName),
              if (card.medicalSystem.isNotEmpty) ...[
                const SizedBox(width: 7),
                Flexible(child: _MetadataChip(label: card.medicalSystem)),
              ],
            ],
          ),
          const SizedBox(height: 14),
          _TermTitle(term: card.englishTerm),
          const SizedBox(height: 11),
          Row(
            children: [
              Expanded(
                child: Text(
                  card.pronunciation.isEmpty ? '\u2014' : card.pronunciation,
                  style: Theme.of(context).textTheme.bodyLarge?.copyWith(
                    color: isDark
                        ? const Color(0xFFB8CDD1)
                        : const Color(0xFF617889),
                    fontWeight: FontWeight.w800,
                    height: 1.4,
                  ),
                ),
              ),
              const SizedBox(width: 11),
              _PronunciationButton(onPressed: onPronunciationPressed),
            ],
          ),
          const SizedBox(height: 18),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.fromLTRB(15, 13, 15, 14),
            decoration: BoxDecoration(
              color: isDark ? const Color(0xFF193A3F) : const Color(0xFFF2F9F8),
              border: Border(
                left: BorderSide(color: colorScheme.primary, width: 4),
              ),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  context.l10n.departmentVocabularyTranslation,
                  style: Theme.of(context).textTheme.labelMedium?.copyWith(
                    color: colorScheme.primary,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 5),
                Text(
                  card.displayTranslation.isEmpty
                      ? context.l10n.departmentVocabularyNoDefinition
                      : card.displayTranslation,
                  style: Theme.of(context).textTheme.titleLarge?.copyWith(
                    color: isDark ? Colors.white : MementoMedTheme.ink,
                    fontSize: 23,
                    fontWeight: FontWeight.w900,
                    height: 1.3,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          _StudyContentSection(
            icon: Icons.notes_rounded,
            label: context.l10n.departmentVocabularyDefinition,
            value: card.chineseDefinition,
          ),
          _StudyContentSection(
            icon: Icons.short_text_rounded,
            label: context.l10n.departmentVocabularyAlias,
            value: card.abbreviation,
          ),
          _StudyContentSection(
            icon: Icons.compare_arrows_rounded,
            label: context.l10n.departmentVocabularyDifferentiation,
            value: differentiation,
          ),
          _StudyContentSection(
            icon: Icons.format_quote_rounded,
            label: context.l10n.departmentVocabularyClinicalExample,
            value: card.clinicalExample,
          ),
          _StudyContentSection(
            icon: Icons.monitor_heart_outlined,
            label: context.l10n.departmentVocabularyKeyPoints,
            value: card.keyPoints,
          ),
          _MingmingClinicalNote(
            coachMessage: coachMessage,
            clinicalTip: card.clinicalTip,
          ),
          const SizedBox(height: 13),
          _StudyContentSection(
            icon: Icons.menu_book_outlined,
            label: context.l10n.departmentVocabularySource,
            value: card.sourceReference,
            showDivider: false,
          ),
        ],
      ),
    );
  }
}

class _TermTitle extends StatelessWidget {
  const _TermTitle({required this.term});

  final String term;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final style = Theme.of(context).textTheme.headlineMedium?.copyWith(
      color: isDark ? Colors.white : MementoMedTheme.ink,
      fontSize: 30,
      fontWeight: FontWeight.w900,
      height: 1.16,
    );

    return SizedBox(
      width: double.infinity,
      height: 44,
      child: Align(
        alignment: Alignment.centerLeft,
        child: FittedBox(
          fit: BoxFit.scaleDown,
          alignment: Alignment.centerLeft,
          child: Text(term, maxLines: 1, softWrap: false, style: style),
        ),
      ),
    );
  }
}

class _StudyContentSection extends StatelessWidget {
  const _StudyContentSection({
    required this.icon,
    required this.label,
    required this.value,
    this.showDivider = true,
  });

  final IconData icon;
  final String label;
  final String value;
  final bool showDivider;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 12),
      decoration: BoxDecoration(
        border: showDivider
            ? Border(bottom: BorderSide(color: colorScheme.outlineVariant))
            : null,
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, size: 18, color: colorScheme.primary),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  label,
                  style: Theme.of(context).textTheme.labelMedium?.copyWith(
                    color: colorScheme.primary,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  value.isEmpty ? '-' : value,
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    height: 1.52,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _MingmingClinicalNote extends StatelessWidget {
  const _MingmingClinicalNote({
    required this.coachMessage,
    required this.clinicalTip,
  });

  final String coachMessage;
  final String clinicalTip;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return Container(
      width: double.infinity,
      margin: const EdgeInsets.only(top: 14),
      padding: const EdgeInsets.all(13),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF263436) : const Color(0xFFFFF3EC),
        border: Border.all(
          color: isDark ? const Color(0xFF45575A) : const Color(0xFFF0D8CC),
        ),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          MingmingBrandImage(
            width: 54,
            height: 66,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
            alignment: Alignment.topCenter,
          ),
          const SizedBox(width: 11),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    const Icon(
                      Icons.lightbulb_outline_rounded,
                      size: 17,
                      color: MementoMedTheme.clinicalTeal,
                    ),
                    const SizedBox(width: 6),
                    Expanded(
                      child: Text(
                        context.l10n.studySessionClinicalLink,
                        style: Theme.of(context).textTheme.labelLarge?.copyWith(
                          color: MementoMedTheme.clinicalTeal,
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 5),
                Text(
                  context.l10n.departmentVocabularyClinicalTip,
                  style: Theme.of(context).textTheme.labelSmall?.copyWith(
                    color: MementoMedTheme.clinicalTeal,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  clinicalTip.isEmpty ? '-' : clinicalTip,
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    color: isDark
                        ? const Color(0xFFD4E1E3)
                        : MementoMedTheme.ink,
                    fontWeight: FontWeight.w700,
                    height: 1.45,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  coachMessage,
                  style: Theme.of(context).textTheme.bodySmall?.copyWith(
                    color: isDark
                        ? const Color(0xFFAFC3C7)
                        : const Color(0xFF6D7F90),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _MetadataChip extends StatelessWidget {
  const _MetadataChip({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 6),
      decoration: BoxDecoration(
        color: colorScheme.primary.withAlpha(16),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
        style: Theme.of(context).textTheme.labelSmall?.copyWith(
          color: colorScheme.primary,
          fontWeight: FontWeight.w900,
        ),
      ),
    );
  }
}

class _CardStageIndicator extends StatelessWidget {
  const _CardStageIndicator({
    required this.reviewCard,
    required this.learningStep,
    required this.requiredLearningSteps,
  });

  final bool reviewCard;
  final int learningStep;
  final int requiredLearningSteps;

  @override
  Widget build(BuildContext context) {
    final accent = reviewCard
        ? const Color(0xFF51769D)
        : const Color(0xFFD56F54);
    final stageLabel = reviewCard
        ? context.l10n.studySessionReviewCard
        : context.l10n.studySessionNewCard;
    final step = learningStep.clamp(0, requiredLearningSteps);

    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          width: 7,
          height: 7,
          decoration: BoxDecoration(color: accent, shape: BoxShape.circle),
        ),
        const SizedBox(width: 6),
        Text(
          requiredLearningSteps > 1
              ? '$stageLabel  $step/$requiredLearningSteps'
              : stageLabel,
          style: Theme.of(context).textTheme.labelMedium?.copyWith(
            color: accent,
            fontWeight: FontWeight.w900,
          ),
        ),
      ],
    );
  }
}

class _PronunciationButton extends StatelessWidget {
  const _PronunciationButton({required this.onPressed});

  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Tooltip(
      message: context.l10n.studySessionPronunciationTooltip,
      child: IconButton.outlined(
        onPressed: onPressed,
        icon: const Icon(Icons.volume_up_rounded),
        color: colorScheme.primary,
        style: IconButton.styleFrom(
          fixedSize: const Size(42, 42),
          side: BorderSide(color: colorScheme.primary.withAlpha(80)),
          backgroundColor: colorScheme.primary.withAlpha(12),
        ),
      ),
    );
  }
}
