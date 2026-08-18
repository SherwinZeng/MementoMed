import 'dart:math' as math;

import 'package:flutter/material.dart';

import '../core/localization/build_context_localizations.dart';
import '../core/theme/memento_med_theme.dart';
import '../features/dashboard/presentation/widgets/medical_grid_background.dart';
import '../shared/presentation/widgets/mingming_brand_image.dart';

/// Shows the Mingming launch moment before revealing the main app shell.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MementoLaunchTransition extends StatefulWidget {
  const MementoLaunchTransition({required this.child, super.key});

  final Widget child;

  @override
  State<MementoLaunchTransition> createState() =>
      _MementoLaunchTransitionState();
}

class _MementoLaunchTransitionState extends State<MementoLaunchTransition>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _entrance;
  late final Animation<double> _fadeOut;
  var _finished = false;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1700),
    );
    _entrance = CurvedAnimation(
      parent: _controller,
      curve: const Interval(0, 0.42, curve: Curves.easeOutBack),
    );
    _fadeOut = CurvedAnimation(
      parent: _controller,
      curve: const Interval(0.72, 1, curve: Curves.easeOutCubic),
    );
    _controller
      ..addStatusListener((status) {
        if (status == AnimationStatus.completed && mounted) {
          setState(() => _finished = true);
        }
      })
      ..forward();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Stack(
      children: [
        widget.child,
        if (!_finished)
          Positioned.fill(
            child: AnimatedBuilder(
              animation: _controller,
              builder: (context, child) {
                final entranceValue = _entrance.value;
                final fadeOutValue = _fadeOut.value;
                final progress = math.min(_controller.value / 0.72, 1.0);

                return Opacity(
                  opacity: 1 - fadeOutValue,
                  child: _MingmingLaunchScreen(
                    entranceValue: entranceValue,
                    progress: progress,
                  ),
                );
              },
            ),
          ),
      ],
    );
  }
}

class _MingmingLaunchScreen extends StatelessWidget {
  const _MingmingLaunchScreen({
    required this.entranceValue,
    required this.progress,
  });

  final double entranceValue;
  final double progress;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final l10n = context.l10n;
    final imageScale = 0.9 + entranceValue * 0.1;
    final verticalOffset = (1 - entranceValue) * 18;

    return Material(
      color: isDark ? MementoMedTheme.darkPaper : MementoMedTheme.paper,
      child: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(28, 30, 28, 34),
              child: Column(
                children: [
                  const Spacer(flex: 2),
                  Transform.translate(
                    offset: Offset(0, verticalOffset),
                    child: Transform.scale(
                      scale: imageScale,
                      child: _MingmingLaunchPortrait(colorScheme: colorScheme),
                    ),
                  ),
                  const SizedBox(height: 24),
                  Opacity(
                    opacity: entranceValue.clamp(0, 1).toDouble(),
                    child: Column(
                      children: [
                        Text(
                          l10n.launchMingmingTitle,
                          textAlign: TextAlign.center,
                          style: Theme.of(
                            context,
                          ).textTheme.headlineLarge?.copyWith(fontSize: 30),
                        ),
                        const SizedBox(height: 10),
                        Text(
                          l10n.launchMingmingSubtitle,
                          textAlign: TextAlign.center,
                          style: Theme.of(context).textTheme.bodyLarge,
                        ),
                      ],
                    ),
                  ),
                  const Spacer(flex: 2),
                  _LaunchProgressBar(progress: progress),
                  const SizedBox(height: 12),
                  Text(
                    l10n.launchMingmingLoading,
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _MingmingLaunchPortrait extends StatelessWidget {
  const _MingmingLaunchPortrait({required this.colorScheme});

  final ColorScheme colorScheme;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      label: context.l10n.launchMingmingTitle,
      image: true,
      child: Container(
        padding: const EdgeInsets.all(10),
        decoration: BoxDecoration(
          color: colorScheme.surface,
          borderRadius: BorderRadius.circular(8),
          border: Border.all(color: colorScheme.primary.withAlpha(70)),
          boxShadow: [
            BoxShadow(
              color: colorScheme.primary.withAlpha(24),
              blurRadius: 28,
              offset: const Offset(0, 18),
            ),
          ],
        ),
        child: MingmingBrandImage(
          width: 148,
          height: 170,
          borderRadius: BorderRadius.circular(8),
          fit: BoxFit.cover,
        ),
      ),
    );
  }
}

class _LaunchProgressBar extends StatelessWidget {
  const _LaunchProgressBar({required this.progress});

  final double progress;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return ClipRRect(
      borderRadius: BorderRadius.circular(999),
      child: LinearProgressIndicator(
        value: progress,
        minHeight: 8,
        backgroundColor: colorScheme.primary.withAlpha(24),
        color: colorScheme.primary,
      ),
    );
  }
}
