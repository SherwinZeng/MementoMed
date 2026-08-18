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
          _MeaningPanel(
            translation: card.displayTranslation,
            definition: card.chineseDefinition,
          ),
          if (card.clinicalExample.isNotEmpty ||
              card.clinicalExampleTranslation.isNotEmpty) ...[
            const SizedBox(height: 14),
            _BilingualClinicalExample(
              clinicalExample: card.clinicalExample,
              translation: card.clinicalExampleTranslation,
            ),
          ],
          if (differentiation.isNotEmpty || card.keyPoints.isNotEmpty) ...[
            const SizedBox(height: 14),
            _ClinicalReasoningPanel(
              differentiation: differentiation,
              keyPoints: card.keyPoints,
            ),
          ],
          _MingmingClinicalNote(
            coachMessage: coachMessage,
            clinicalTip: card.clinicalTip,
          ),
          if (card.abbreviation.isNotEmpty || card.sourceReference.isNotEmpty)
            _SupportingDetails(
              abbreviation: card.abbreviation,
              sourceReference: card.sourceReference,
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

class _MeaningPanel extends StatelessWidget {
  const _MeaningPanel({required this.translation, required this.definition});

  final String translation;
  final String definition;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final effectiveTranslation = translation.isEmpty
        ? context.l10n.departmentVocabularyNoDefinition
        : translation;
    final showDefinition =
        definition.isNotEmpty &&
        definition.trim() != effectiveTranslation.trim();

    return Container(
      key: const ValueKey('study-meaning-panel'),
      width: double.infinity,
      padding: const EdgeInsets.fromLTRB(16, 14, 16, 15),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF193A3F) : const Color(0xFFF2F9F8),
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: colorScheme.primary.withAlpha(48)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Icon(
                Icons.translate_rounded,
                size: 17,
                color: colorScheme.primary,
              ),
              const SizedBox(width: 7),
              Text(
                context.l10n.departmentVocabularyTranslation,
                style: Theme.of(context).textTheme.labelMedium?.copyWith(
                  color: colorScheme.primary,
                  fontWeight: FontWeight.w900,
                ),
              ),
            ],
          ),
          const SizedBox(height: 7),
          Text(
            effectiveTranslation,
            style: Theme.of(context).textTheme.titleLarge?.copyWith(
              color: isDark ? Colors.white : MementoMedTheme.ink,
              fontSize: 23,
              fontWeight: FontWeight.w900,
              height: 1.3,
            ),
          ),
          if (showDefinition) ...[
            const SizedBox(height: 10),
            Container(
              width: double.infinity,
              padding: const EdgeInsets.only(top: 10),
              decoration: BoxDecoration(
                border: Border(
                  top: BorderSide(color: colorScheme.primary.withAlpha(42)),
                ),
              ),
              child: Text(
                definition,
                style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                  color: isDark
                      ? const Color(0xFFD4E1E3)
                      : MementoMedTheme.mutedInk,
                  fontWeight: FontWeight.w600,
                  height: 1.5,
                ),
              ),
            ),
          ],
        ],
      ),
    );
  }
}

class _BilingualClinicalExample extends StatelessWidget {
  const _BilingualClinicalExample({
    required this.clinicalExample,
    required this.translation,
  });

  final String clinicalExample;
  final String translation;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return Container(
      key: const ValueKey('study-bilingual-example'),
      width: double.infinity,
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF152F33) : Colors.white,
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(14, 13, 14, 0),
            child: Row(
              children: [
                Icon(
                  Icons.format_quote_rounded,
                  size: 18,
                  color: colorScheme.primary,
                ),
                const SizedBox(width: 7),
                Text(
                  context.l10n.departmentVocabularyClinicalExample,
                  style: Theme.of(context).textTheme.labelMedium?.copyWith(
                    color: colorScheme.primary,
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ],
            ),
          ),
          if (clinicalExample.isNotEmpty)
            Padding(
              padding: const EdgeInsets.fromLTRB(14, 8, 14, 13),
              child: Text(
                clinicalExample,
                style: Theme.of(context).textTheme.bodyLarge?.copyWith(
                  color: isDark ? Colors.white : MementoMedTheme.ink,
                  fontWeight: FontWeight.w700,
                  fontStyle: FontStyle.italic,
                  height: 1.48,
                ),
              ),
            ),
          if (translation.isNotEmpty)
            Container(
              width: double.infinity,
              padding: const EdgeInsets.fromLTRB(14, 11, 14, 12),
              decoration: BoxDecoration(
                color: colorScheme.primary.withAlpha(isDark ? 22 : 12),
                borderRadius: const BorderRadius.vertical(
                  bottom: Radius.circular(9),
                ),
                border: Border(
                  top: BorderSide(color: colorScheme.outlineVariant),
                ),
              ),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    Icons.g_translate_rounded,
                    size: 16,
                    color: colorScheme.primary,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      translation,
                      style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                        fontWeight: FontWeight.w600,
                        height: 1.5,
                      ),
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

class _ClinicalReasoningPanel extends StatelessWidget {
  const _ClinicalReasoningPanel({
    required this.differentiation,
    required this.keyPoints,
  });

  final String differentiation;
  final String keyPoints;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      key: const ValueKey('study-clinical-reasoning'),
      width: double.infinity,
      padding: const EdgeInsets.fromLTRB(14, 3, 14, 3),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF172D31) : const Color(0xFFF7F9FA),
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        children: [
          if (differentiation.isNotEmpty)
            _ClinicalReasoningItem(
              icon: Icons.compare_arrows_rounded,
              label: context.l10n.departmentVocabularyDifferentiation,
              value: differentiation,
              showDivider: keyPoints.isNotEmpty,
            ),
          if (keyPoints.isNotEmpty)
            _ClinicalReasoningItem(
              icon: Icons.monitor_heart_outlined,
              label: context.l10n.departmentVocabularyKeyPoints,
              value: keyPoints,
            ),
        ],
      ),
    );
  }
}

class _ClinicalReasoningItem extends StatelessWidget {
  const _ClinicalReasoningItem({
    required this.icon,
    required this.label,
    required this.value,
    this.showDivider = false,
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
      padding: const EdgeInsets.symmetric(vertical: 11),
      decoration: BoxDecoration(
        border: showDivider
            ? Border(bottom: BorderSide(color: colorScheme.outlineVariant))
            : null,
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 30,
            height: 30,
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(16),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Icon(icon, size: 17, color: colorScheme.primary),
          ),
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
                const SizedBox(height: 3),
                Text(
                  value,
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    fontWeight: FontWeight.w600,
                    height: 1.48,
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

class _SupportingDetails extends StatelessWidget {
  const _SupportingDetails({
    required this.abbreviation,
    required this.sourceReference,
  });

  final String abbreviation;
  final String sourceReference;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      key: const ValueKey('study-supporting-details'),
      width: double.infinity,
      margin: const EdgeInsets.only(top: 13),
      padding: const EdgeInsets.fromLTRB(12, 9, 12, 9),
      decoration: BoxDecoration(
        color: colorScheme.surfaceContainerHighest.withAlpha(70),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Column(
        children: [
          if (abbreviation.isNotEmpty)
            _SupportingDetailRow(
              icon: Icons.short_text_rounded,
              label: context.l10n.departmentVocabularyAlias,
              value: abbreviation,
            ),
          if (abbreviation.isNotEmpty && sourceReference.isNotEmpty)
            const SizedBox(height: 7),
          if (sourceReference.isNotEmpty)
            _SupportingDetailRow(
              icon: Icons.menu_book_outlined,
              label: context.l10n.departmentVocabularySource,
              value: sourceReference,
            ),
        ],
      ),
    );
  }
}

class _SupportingDetailRow extends StatelessWidget {
  const _SupportingDetailRow({
    required this.icon,
    required this.label,
    required this.value,
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, size: 15, color: colorScheme.onSurfaceVariant),
        const SizedBox(width: 7),
        Text(
          '$label · ',
          style: Theme.of(context).textTheme.labelSmall?.copyWith(
            color: colorScheme.onSurfaceVariant,
            fontWeight: FontWeight.w800,
          ),
        ),
        Expanded(
          child: Text(
            value,
            style: Theme.of(context).textTheme.bodySmall?.copyWith(
              color: colorScheme.onSurfaceVariant,
              fontWeight: FontWeight.w600,
              height: 1.35,
            ),
          ),
        ),
      ],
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
