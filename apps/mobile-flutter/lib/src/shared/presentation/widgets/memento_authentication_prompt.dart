import 'dart:math' as math;

import 'package:flutter/material.dart';

import 'mingming_brand_image.dart';

/// Guides an unauthenticated learner to sign in after a gateway rejection.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoAuthenticationPrompt extends StatefulWidget {
  const MementoAuthenticationPrompt({
    required this.title,
    required this.description,
    required this.actionLabel,
    required this.onSignIn,
    super.key,
  });

  final String title;
  final String description;
  final String actionLabel;
  final VoidCallback onSignIn;

  @override
  State<MementoAuthenticationPrompt> createState() =>
      _MementoAuthenticationPromptState();
}

class _MementoAuthenticationPromptState
    extends State<MementoAuthenticationPrompt>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _entrance;
  late final Animation<double> _guidance;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1300),
    );
    _entrance = CurvedAnimation(
      parent: _controller,
      curve: const Interval(0, 0.42, curve: Curves.easeOutBack),
    );
    _guidance = CurvedAnimation(
      parent: _controller,
      curve: const Interval(0.24, 1, curve: Curves.easeInOutCubic),
    );
    _controller.forward();
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AnimatedBuilder(
      animation: _controller,
      builder: (context, child) {
        return Container(
          width: double.infinity,
          padding: const EdgeInsets.fromLTRB(18, 18, 18, 16),
          decoration: BoxDecoration(
            color: colorScheme.primary.withAlpha(14),
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.primary.withAlpha(62)),
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              SizedBox(
                width: 112,
                height: 92,
                child: Stack(
                  clipBehavior: Clip.none,
                  children: [
                    Positioned.fill(
                      child: CustomPaint(
                        painter: _AuthenticationGuidePainter(
                          progress: _controller.value,
                          colorScheme: colorScheme,
                        ),
                      ),
                    ),
                    Align(
                      alignment: Alignment.centerLeft,
                      child: Transform.scale(
                        scale: 0.82 + 0.18 * _entrance.value,
                        child: const MingmingBrandImage(
                          width: 72,
                          height: 72,
                          borderShape: BoxShape.circle,
                          padding: EdgeInsets.all(3),
                          fit: BoxFit.cover,
                          alignment: Alignment.topCenter,
                        ),
                      ),
                    ),
                    Positioned(
                      right: 2 + 5 * math.sin(_guidance.value * math.pi),
                      bottom: 5,
                      child: Transform.scale(
                        scale: _guidance.value,
                        child: Container(
                          width: 38,
                          height: 38,
                          decoration: BoxDecoration(
                            color: colorScheme.primary,
                            shape: BoxShape.circle,
                            border: Border.all(
                              color: colorScheme.surface,
                              width: 3,
                            ),
                          ),
                          child: Icon(
                            Icons.login_rounded,
                            color: colorScheme.onPrimary,
                            size: 20,
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 8),
              Text(
                widget.title,
                textAlign: TextAlign.center,
                style: Theme.of(
                  context,
                ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w900),
              ),
              const SizedBox(height: 6),
              Text(
                widget.description,
                textAlign: TextAlign.center,
                style: Theme.of(context).textTheme.bodyMedium,
              ),
              const SizedBox(height: 16),
              SizedBox(
                width: double.infinity,
                child: FilledButton.icon(
                  onPressed: widget.onSignIn,
                  icon: const Icon(Icons.login_rounded),
                  label: Text(widget.actionLabel),
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}

class _AuthenticationGuidePainter extends CustomPainter {
  const _AuthenticationGuidePainter({
    required this.progress,
    required this.colorScheme,
  });

  final double progress;
  final ColorScheme colorScheme;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = colorScheme.primary.withAlpha(54)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.5
      ..strokeCap = StrokeCap.round;
    final path = Path()
      ..moveTo(size.width * 0.56, size.height * 0.42)
      ..cubicTo(
        size.width * 0.72,
        size.height * 0.18,
        size.width * 0.9,
        size.height * 0.32,
        size.width * 0.87,
        size.height * 0.62,
      );

    for (final metric in path.computeMetrics()) {
      canvas.drawPath(
        metric.extractPath(0, metric.length * progress.clamp(0, 1)),
        paint,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _AuthenticationGuidePainter oldDelegate) {
    return oldDelegate.progress != progress ||
        oldDelegate.colorScheme != colorScheme;
  }
}
