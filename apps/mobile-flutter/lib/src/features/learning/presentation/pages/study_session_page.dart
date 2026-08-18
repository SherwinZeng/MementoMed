import 'dart:async';

import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/study_session_controller.dart';
import '../../domain/entities/learning_plan_preference.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';
import '../../domain/entities/study_session_snapshot.dart';
import '../../domain/study_feedback_outbox.dart';
import '../../domain/study_session_gateway.dart';
import '../widgets/study_flash_card.dart';

/// Daily vocabulary flow with durable local feedback and Mingming coaching.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class StudySessionPage extends StatefulWidget {
  const StudySessionPage({
    required this.snapshot,
    required this.learningPlanPreference,
    required this.studySessionGateway,
    required this.feedbackOutbox,
    super.key,
  });

  final LearningWorkspaceSnapshot snapshot;
  final LearningPlanPreference learningPlanPreference;
  final StudySessionGateway studySessionGateway;
  final StudyFeedbackOutbox feedbackOutbox;

  @override
  State<StudySessionPage> createState() => _StudySessionPageState();
}

class _StudySessionPageState extends State<StudySessionPage>
    with WidgetsBindingObserver {
  late final StudySessionController _controller;
  late StudySessionLoadState _renderedLoadState;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _controller = StudySessionController(
      gateway: widget.studySessionGateway,
      outbox: widget.feedbackOutbox,
    );
    _renderedLoadState = _controller.loadState;
    _controller.addListener(_handleControllerChanged);
    unawaited(_controller.initialize());
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.inactive ||
        state == AppLifecycleState.paused ||
        state == AppLifecycleState.detached) {
      unawaited(_controller.synchronize(forceStage: true));
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _controller.removeListener(_handleControllerChanged);
    unawaited(_controller.synchronize(forceStage: true));
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      onPopInvokedWithResult: (didPop, result) {
        if (didPop) {
          unawaited(_controller.synchronize(forceStage: true));
        }
      },
      child: Scaffold(
        body: Stack(
          children: [
            const Positioned.fill(child: MedicalGridBackground()),
            SafeArea(
              child: Align(
                alignment: Alignment.topCenter,
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 430),
                  child: SizedBox.expand(
                    key: const ValueKey('study-state-viewport'),
                    child: AnimatedSwitcher(
                      duration: const Duration(milliseconds: 240),
                      layoutBuilder: (currentChild, previousChildren) => Stack(
                        fit: StackFit.expand,
                        alignment: Alignment.topCenter,
                        children: [...previousChildren, ?currentChild],
                      ),
                      child: switch (_renderedLoadState) {
                        StudySessionLoadState.initial ||
                        StudySessionLoadState.loading =>
                          const _StudyLoadingView(
                            key: ValueKey('study-loading'),
                          ),
                        StudySessionLoadState.failed => _StudyErrorView(
                          key: const ValueKey('study-error'),
                          onBack: () => Navigator.of(context).pop(),
                          onRetry: _controller.retry,
                        ),
                        StudySessionLoadState.ready => _StudyReviewView(
                          key: const ValueKey('study-review'),
                          controller: _controller,
                          departmentNameFor: _departmentName,
                          memoryAlgorithmLabel: _memoryAlgorithmLabel,
                          onBack: _leaveSession,
                        ),
                        StudySessionLoadState.complete => _StudyCompleteView(
                          key: const ValueKey('study-complete'),
                          controller: _controller,
                          onBack: _leaveSession,
                        ),
                      },
                    ),
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  String _departmentName(String code) {
    for (final department in widget.snapshot.departments) {
      if (department.code == code) {
        return department.name;
      }
    }
    return code;
  }

  String get _memoryAlgorithmLabel {
    return switch (widget.learningPlanPreference.memoryAlgorithmCode) {
      'sm2' => 'SM-2',
      'ebbinghaus' => 'Ebbinghaus',
      _ => 'FSRS',
    };
  }

  Future<void> _leaveSession() async {
    await _controller.synchronize(forceStage: true);
    if (mounted) {
      Navigator.of(context).pop();
    }
  }

  void _handleControllerChanged() {
    final nextLoadState = _controller.loadState;
    if (!mounted ||
        (nextLoadState == _renderedLoadState &&
            nextLoadState == StudySessionLoadState.ready)) {
      return;
    }
    setState(() => _renderedLoadState = nextLoadState);
  }
}

class _StudyLoadingView extends StatelessWidget {
  const _StudyLoadingView({super.key});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(28),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            MingmingBrandImage(
              width: 148,
              height: 172,
              borderRadius: BorderRadius.circular(8),
              fit: BoxFit.cover,
            ),
            const SizedBox(height: 20),
            Text(
              context.l10n.studySessionLoadingTitle,
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.headlineSmall,
            ),
            const SizedBox(height: 8),
            Text(
              context.l10n.studySessionLoadingDescription,
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.bodyLarge,
            ),
            const SizedBox(height: 20),
            const SizedBox(
              width: 26,
              height: 26,
              child: CircularProgressIndicator(strokeWidth: 3),
            ),
          ],
        ),
      ),
    );
  }
}

class _StudyErrorView extends StatelessWidget {
  const _StudyErrorView({
    required this.onBack,
    required this.onRetry,
    super.key,
  });

  final VoidCallback onBack;
  final Future<void> Function() onRetry;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
      child: Column(
        children: [
          Align(
            alignment: Alignment.centerLeft,
            child: IconButton(
              onPressed: onBack,
              icon: const Icon(Icons.arrow_back_rounded),
              tooltip: MaterialLocalizations.of(context).backButtonTooltip,
            ),
          ),
          const Spacer(),
          const MingmingBrandImage(width: 132, height: 152),
          const SizedBox(height: 18),
          Text(
            context.l10n.studySessionLoadFailedTitle,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.headlineSmall,
          ),
          const SizedBox(height: 8),
          Text(
            context.l10n.studySessionLoadFailedDescription,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodyLarge,
          ),
          const SizedBox(height: 20),
          SizedBox(
            width: double.infinity,
            height: 50,
            child: FilledButton.icon(
              onPressed: onRetry,
              icon: const Icon(Icons.refresh_rounded),
              label: Text(context.l10n.studySessionRetry),
            ),
          ),
          const Spacer(flex: 2),
        ],
      ),
    );
  }
}

class _StudyReviewView extends StatelessWidget {
  const _StudyReviewView({
    required this.controller,
    required this.departmentNameFor,
    required this.memoryAlgorithmLabel,
    required this.onBack,
    super.key,
  });

  final StudySessionController controller;
  final String Function(String code) departmentNameFor;
  final String memoryAlgorithmLabel;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(18, 10, 18, 24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _StudySessionSelector<({int answered, int total})>(
            controller: controller,
            select: (value) =>
                (answered: value.answeredCount, total: value.totalCardCount),
            builder: (context, value) {
              final current = value.total == 0
                  ? 0
                  : value.answered >= value.total
                  ? value.total
                  : value.answered + 1;
              return _StudyPageHeader(
                title: context.l10n.studySessionTodayDeck,
                subtitle: context.l10n.studySessionProgress(
                  current,
                  value.total,
                ),
                onBack: onBack,
              );
            },
          ),
          const SizedBox(height: 12),
          _StudySessionSelector<
            ({
              int answered,
              int total,
              int dailyTarget,
              StudyFeedbackSyncState syncState,
              int queuedCount,
            })
          >(
            controller: controller,
            select: (value) => (
              answered: value.answeredCount,
              total: value.totalCardCount,
              dailyTarget: value.session?.dailyNewWordTarget ?? 0,
              syncState: value.syncState,
              queuedCount: value.queuedAnswerCount,
            ),
            builder: (context, value) => _StudyProgressBand(
              answeredCount: value.answered,
              totalCardCount: value.total,
              dailyNewWordTarget: value.dailyTarget,
              syncState: value.syncState,
              queuedAnswerCount: value.queuedCount,
              memoryAlgorithmLabel: memoryAlgorithmLabel,
              onRetry: controller.retry,
            ),
          ),
          const SizedBox(height: 12),
          Expanded(
            child:
                _StudySessionSelector<
                  ({
                    StudySessionCard? card,
                    String presentationKey,
                    int learningStep,
                    int requiredSteps,
                    StudyCardFeedback? feedback,
                  })
                >(
                  controller: controller,
                  select: (value) => (
                    card: value.currentCard,
                    presentationKey: value.currentPresentationKey,
                    learningStep: value.currentLearningStep,
                    requiredSteps: value.currentRequiredLearningSteps,
                    feedback: value.lastFeedback,
                  ),
                  builder: (context, value) => value.card == null
                      ? const SizedBox.expand()
                      : _StudyCardSlot(
                          card: value.card!,
                          presentationKey: value.presentationKey,
                          learningStep: value.learningStep,
                          requiredLearningSteps: value.requiredSteps,
                          departmentName: departmentNameFor(
                            value.card!.departmentCode,
                          ),
                          coachMessage: _coachMessage(context, value.feedback),
                        ),
                ),
          ),
          const SizedBox(height: 12),
          _StudySessionSelector<bool>(
            controller: controller,
            select: (value) => value.savingAnswer,
            builder: (context, savingAnswer) => _StudyAnswerBar(
              enabled: !savingAnswer,
              onAnswer: controller.answer,
            ),
          ),
        ],
      ),
    );
  }

  String _coachMessage(BuildContext context, StudyCardFeedback? feedback) {
    return switch (feedback) {
      StudyCardFeedback.again => context.l10n.studySessionCoachAgain,
      StudyCardFeedback.hard => context.l10n.studySessionCoachHard,
      StudyCardFeedback.good => context.l10n.studySessionCoachGood,
      null => context.l10n.studySessionReviewMingmingTip,
    };
  }
}

class _StudyProgressBand extends StatelessWidget {
  const _StudyProgressBand({
    required this.answeredCount,
    required this.totalCardCount,
    required this.dailyNewWordTarget,
    required this.syncState,
    required this.queuedAnswerCount,
    required this.memoryAlgorithmLabel,
    required this.onRetry,
  });

  final int answeredCount;
  final int totalCardCount;
  final int dailyNewWordTarget;
  final StudyFeedbackSyncState syncState;
  final int queuedAnswerCount;
  final String memoryAlgorithmLabel;
  final Future<void> Function() onRetry;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final progress = totalCardCount == 0 ? 0.0 : answeredCount / totalCardCount;
    final safeAnsweredCount = answeredCount.clamp(0, totalCardCount);
    return Container(
      padding: const EdgeInsets.fromLTRB(14, 11, 14, 13),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface,
        border: Border.all(color: colorScheme.outlineVariant),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Column(
        children: [
          Row(
            children: [
              Text(
                '$safeAnsweredCount / $totalCardCount',
                style: Theme.of(context).textTheme.titleMedium?.copyWith(
                  color: MementoMedTheme.ink,
                  fontWeight: FontWeight.w900,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Align(
                  alignment: Alignment.centerRight,
                  child: _StudySyncIndicator(
                    state: syncState,
                    queuedCount: queuedAnswerCount,
                    onRetry: onRetry,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 7),
          ClipRRect(
            borderRadius: BorderRadius.circular(4),
            child: LinearProgressIndicator(
              value: progress,
              minHeight: 7,
              backgroundColor: colorScheme.primary.withAlpha(18),
            ),
          ),
          const SizedBox(height: 11),
          Row(
            children: [
              Expanded(
                child: _StudyPlanFact(
                  icon: Icons.psychology_alt_rounded,
                  label: memoryAlgorithmLabel,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: _StudyPlanFact(
                  icon: Icons.style_outlined,
                  label: context.l10n.studySessionSelectedDailyNewCards(
                    dailyNewWordTarget,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _StudyCardSlot extends StatelessWidget {
  const _StudyCardSlot({
    required this.card,
    required this.presentationKey,
    required this.learningStep,
    required this.requiredLearningSteps,
    required this.departmentName,
    required this.coachMessage,
  });

  final StudySessionCard card;
  final String presentationKey;
  final int learningStep;
  final int requiredLearningSteps;
  final String departmentName;
  final String coachMessage;

  @override
  Widget build(BuildContext context) {
    return SizedBox.expand(
      key: const ValueKey('study-card-slot'),
      child: AnimatedSwitcher(
        duration: const Duration(milliseconds: 180),
        switchInCurve: Curves.easeOut,
        switchOutCurve: Curves.easeIn,
        transitionBuilder: (child, animation) =>
            FadeTransition(opacity: animation, child: child),
        layoutBuilder: (currentChild, previousChildren) => Stack(
          fit: StackFit.expand,
          children: [...previousChildren, ?currentChild],
        ),
        child: StudyFlashCard(
          key: ValueKey(presentationKey),
          card: card,
          learningStep: learningStep,
          requiredLearningSteps: requiredLearningSteps,
          departmentName: departmentName,
          coachMessage: coachMessage,
        ),
      ),
    );
  }
}

class _StudyAnswerBar extends StatelessWidget {
  const _StudyAnswerBar({required this.enabled, required this.onAnswer});

  final bool enabled;
  final Future<void> Function(StudyCardFeedback feedback) onAnswer;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _StudyAnswerButton(
            icon: Icons.close_rounded,
            label: context.l10n.studySessionForget,
            color: const Color(0xFFC85252),
            onPressed: enabled ? () => onAnswer(StudyCardFeedback.again) : null,
          ),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: _StudyAnswerButton(
            icon: Icons.question_mark_rounded,
            label: context.l10n.studySessionUnsure,
            color: const Color(0xFFC27A1A),
            onPressed: enabled ? () => onAnswer(StudyCardFeedback.hard) : null,
          ),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: _StudyAnswerButton(
            icon: Icons.check_rounded,
            label: context.l10n.studySessionKnow,
            color: MementoMedTheme.clinicalTeal,
            emphasized: true,
            onPressed: enabled ? () => onAnswer(StudyCardFeedback.good) : null,
          ),
        ),
      ],
    );
  }
}

class _StudyAnswerButton extends StatelessWidget {
  const _StudyAnswerButton({
    required this.icon,
    required this.label,
    required this.color,
    required this.onPressed,
    this.emphasized = false,
  });

  final IconData icon;
  final String label;
  final Color color;
  final VoidCallback? onPressed;
  final bool emphasized;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 54,
      child: OutlinedButton.icon(
        onPressed: onPressed,
        icon: Icon(icon, size: 19),
        label: FittedBox(fit: BoxFit.scaleDown, child: Text(label)),
        style: OutlinedButton.styleFrom(
          foregroundColor: emphasized ? Colors.white : color,
          disabledForegroundColor: Theme.of(
            context,
          ).colorScheme.onSurface.withAlpha(90),
          side: BorderSide(color: emphasized ? color : color.withAlpha(105)),
          backgroundColor: emphasized ? color : color.withAlpha(16),
          disabledBackgroundColor: Theme.of(
            context,
          ).colorScheme.onSurface.withAlpha(8),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
          textStyle: const TextStyle(fontSize: 14, fontWeight: FontWeight.w900),
        ),
      ),
    );
  }
}

class _StudySyncIndicator extends StatelessWidget {
  const _StudySyncIndicator({
    required this.state,
    required this.queuedCount,
    required this.onRetry,
  });

  final StudyFeedbackSyncState state;
  final int queuedCount;
  final Future<void> Function() onRetry;

  @override
  Widget build(BuildContext context) {
    final visual = _visual(context);
    final retryable =
        state == StudyFeedbackSyncState.offline ||
        state == StudyFeedbackSyncState.attention;
    return Semantics(
      button: retryable,
      child: InkWell(
        onTap: retryable ? onRetry : null,
        borderRadius: BorderRadius.circular(8),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 7),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.end,
            children: [
              Icon(visual.icon, size: 17, color: visual.color),
              const SizedBox(width: 6),
              Flexible(
                child: Text(
                  visual.label,
                  maxLines: 2,
                  textAlign: TextAlign.right,
                  overflow: TextOverflow.ellipsis,
                  style: Theme.of(context).textTheme.labelMedium?.copyWith(
                    color: visual.color,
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

  _SyncVisual _visual(BuildContext context) {
    return switch (state) {
      StudyFeedbackSyncState.synced => _SyncVisual(
        Icons.cloud_done_outlined,
        context.l10n.studySessionSyncSynced,
        MementoMedTheme.clinicalTeal,
      ),
      StudyFeedbackSyncState.queued => _SyncVisual(
        Icons.cloud_queue_rounded,
        context.l10n.studySessionSyncQueued(queuedCount),
        const Color(0xFF60758B),
      ),
      StudyFeedbackSyncState.syncing => _SyncVisual(
        Icons.sync_rounded,
        context.l10n.studySessionSyncing,
        Theme.of(context).colorScheme.primary,
      ),
      StudyFeedbackSyncState.processing => _SyncVisual(
        Icons.psychology_alt_rounded,
        context.l10n.studySessionSyncProcessing,
        const Color(0xFF4E6E9D),
      ),
      StudyFeedbackSyncState.offline => _SyncVisual(
        Icons.cloud_off_outlined,
        context.l10n.studySessionSyncOffline,
        const Color(0xFFC27A1A),
      ),
      StudyFeedbackSyncState.attention => _SyncVisual(
        Icons.notifications_active_outlined,
        context.l10n.studySessionSyncAttention,
        Theme.of(context).colorScheme.error,
      ),
    };
  }
}

class _SyncVisual {
  const _SyncVisual(this.icon, this.label, this.color);

  final IconData icon;
  final String label;
  final Color color;
}

class _StudyCompleteView extends StatelessWidget {
  const _StudyCompleteView({
    required this.controller,
    required this.onBack,
    super.key,
  });

  final StudySessionController controller;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
      child: Column(
        children: [
          Align(
            alignment: Alignment.centerLeft,
            child: IconButton(
              onPressed: onBack,
              icon: const Icon(Icons.arrow_back_rounded),
              tooltip: MaterialLocalizations.of(context).backButtonTooltip,
            ),
          ),
          const SizedBox(height: 22),
          MingmingBrandImage(
            width: 176,
            height: 202,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
          ),
          const SizedBox(height: 18),
          Text(
            context.l10n.studySessionFinishedTitle,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.headlineMedium,
          ),
          const SizedBox(height: 8),
          Text(
            context.l10n.studySessionFinishedDescription,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodyLarge,
          ),
          const SizedBox(height: 18),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Theme.of(context).colorScheme.surface,
              border: Border.all(
                color: Theme.of(context).colorScheme.outlineVariant,
              ),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Row(
              children: [
                Expanded(
                  child: _CompleteMetric(
                    value: '${controller.answeredCount}',
                    label: context.l10n.studySessionTodayDeck,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: _StudySyncIndicator(
                    state: controller.syncState,
                    queuedCount: controller.queuedAnswerCount,
                    onRetry: controller.retry,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),
          SizedBox(
            width: double.infinity,
            height: 52,
            child: FilledButton.icon(
              onPressed: onBack,
              icon: const Icon(Icons.arrow_back_rounded),
              label: Text(context.l10n.studySessionReturnToLearning),
            ),
          ),
        ],
      ),
    );
  }
}

class _CompleteMetric extends StatelessWidget {
  const _CompleteMetric({required this.value, required this.label});

  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(value, style: Theme.of(context).textTheme.headlineMedium),
        const SizedBox(height: 2),
        Text(label, style: Theme.of(context).textTheme.bodySmall),
      ],
    );
  }
}

class _StudyPageHeader extends StatelessWidget {
  const _StudyPageHeader({
    required this.title,
    required this.subtitle,
    required this.onBack,
  });

  final String title;
  final String subtitle;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        IconButton(
          onPressed: onBack,
          icon: const Icon(Icons.arrow_back_rounded),
          tooltip: MaterialLocalizations.of(context).backButtonTooltip,
        ),
        const SizedBox(width: 6),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(title, style: Theme.of(context).textTheme.headlineLarge),
              const SizedBox(height: 4),
              Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
            ],
          ),
        ),
      ],
    );
  }
}

class _StudyPlanFact extends StatelessWidget {
  const _StudyPlanFact({required this.label, required this.icon});

  final String label;
  final IconData icon;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Icon(icon, size: 16, color: MementoMedTheme.clinicalTeal),
        const SizedBox(width: 6),
        Expanded(
          child: Text(
            label,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(
              color: MementoMedTheme.mutedInk,
              fontSize: 12,
              fontWeight: FontWeight.w800,
            ),
          ),
        ),
      ],
    );
  }
}

typedef _StudySessionSelectionBuilder<T> =
    Widget Function(BuildContext context, T value);

class _StudySessionSelector<T> extends StatefulWidget {
  const _StudySessionSelector({
    required this.controller,
    required this.select,
    required this.builder,
  });

  final StudySessionController controller;
  final T Function(StudySessionController controller) select;
  final _StudySessionSelectionBuilder<T> builder;

  @override
  State<_StudySessionSelector<T>> createState() =>
      _StudySessionSelectorState<T>();
}

class _StudySessionSelectorState<T> extends State<_StudySessionSelector<T>> {
  late T _value;

  @override
  void initState() {
    super.initState();
    _value = widget.select(widget.controller);
    widget.controller.addListener(_handleControllerChanged);
  }

  @override
  void didUpdateWidget(covariant _StudySessionSelector<T> oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.controller != widget.controller) {
      oldWidget.controller.removeListener(_handleControllerChanged);
      widget.controller.addListener(_handleControllerChanged);
    }
    _value = widget.select(widget.controller);
  }

  @override
  void dispose() {
    widget.controller.removeListener(_handleControllerChanged);
    super.dispose();
  }

  void _handleControllerChanged() {
    final nextValue = widget.select(widget.controller);
    if (nextValue == _value || !mounted) {
      return;
    }
    setState(() => _value = nextValue);
  }

  @override
  Widget build(BuildContext context) => widget.builder(context, _value);
}
