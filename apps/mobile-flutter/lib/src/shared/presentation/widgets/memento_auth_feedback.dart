import 'dart:math' as math;

import 'package:flutter/material.dart';

import 'mingming_brand_image.dart';

/// Displays a reusable biometric-style feedback overlay for brief app messages.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoAuthFeedback {
  const MementoAuthFeedback._();

  static OverlayEntry? _activeEntry;
  static VoidCallback? _dismissActiveEntry;

  /// Shows a success feedback overlay with a Face ID inspired completion motion.
  ///
  /// @param context build context used to locate the overlay
  /// @param message user-facing feedback message
  static void success(BuildContext context, String message) {
    show(context, message: message, type: MementoAuthFeedbackType.success);
  }

  /// Shows an error feedback overlay.
  ///
  /// @param context build context used to locate the overlay
  /// @param message user-facing feedback message
  static void error(BuildContext context, String message) {
    show(context, message: message, type: MementoAuthFeedbackType.error);
  }

  /// Shows a neutral informational feedback overlay.
  ///
  /// @param context build context used to locate the overlay
  /// @param message user-facing feedback message
  static void info(BuildContext context, String message) {
    show(context, message: message, type: MementoAuthFeedbackType.info);
  }

  /// Shows a biometric-style feedback overlay.
  ///
  /// @param context build context used to locate the overlay
  /// @param message user-facing feedback message
  /// @param type visual feedback type
  static void show(
    BuildContext context, {
    required String message,
    required MementoAuthFeedbackType type,
  }) {
    final overlay = Overlay.of(context);
    _dismissActiveEntry?.call();
    late final OverlayEntry entry;
    var removed = false;
    void dismissEntry() {
      if (removed) {
        return;
      }
      removed = true;
      if (_activeEntry == entry) {
        _activeEntry = null;
        _dismissActiveEntry = null;
      }
      entry.remove();
    }

    entry = OverlayEntry(
      builder: (context) {
        return Positioned.fill(
          child: _MementoAuthFeedbackOverlay(
            message: message,
            type: type,
            onDismissed: dismissEntry,
          ),
        );
      },
    );
    _activeEntry = entry;
    _dismissActiveEntry = dismissEntry;
    overlay.insert(entry);
  }
}

/// Visual type used by the biometric-style feedback overlay.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum MementoAuthFeedbackType { success, error, info }

class _MementoAuthFeedbackOverlay extends StatefulWidget {
  const _MementoAuthFeedbackOverlay({
    required this.message,
    required this.type,
    required this.onDismissed,
  });

  final String message;
  final MementoAuthFeedbackType type;
  final VoidCallback onDismissed;

  @override
  State<_MementoAuthFeedbackOverlay> createState() =>
      _MementoAuthFeedbackOverlayState();
}

/// Owns the biometric feedback overlay animation lifecycle.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoAuthFeedbackOverlayState
    extends State<_MementoAuthFeedbackOverlay>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  late final Animation<double> _scaleAnimation;
  late final Animation<double> _opacityAnimation;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1550),
    );
    _scaleAnimation = TweenSequence<double>([
      TweenSequenceItem(
        tween: Tween<double>(
          begin: 0.86,
          end: 1.04,
        ).chain(CurveTween(curve: Curves.easeOutBack)),
        weight: 34,
      ),
      TweenSequenceItem(
        tween: Tween<double>(
          begin: 1.04,
          end: 1.0,
        ).chain(CurveTween(curve: Curves.easeOutCubic)),
        weight: 18,
      ),
      TweenSequenceItem(tween: ConstantTween<double>(1), weight: 30),
      TweenSequenceItem(
        tween: Tween<double>(
          begin: 1.0,
          end: 0.96,
        ).chain(CurveTween(curve: Curves.easeInCubic)),
        weight: 18,
      ),
    ]).animate(_controller);
    _opacityAnimation = TweenSequence<double>([
      TweenSequenceItem(
        tween: Tween<double>(
          begin: 0,
          end: 1,
        ).chain(CurveTween(curve: Curves.easeOutCubic)),
        weight: 18,
      ),
      TweenSequenceItem(tween: ConstantTween<double>(1), weight: 64),
      TweenSequenceItem(
        tween: Tween<double>(
          begin: 1,
          end: 0,
        ).chain(CurveTween(curve: Curves.easeInCubic)),
        weight: 18,
      ),
    ]).animate(_controller);
    _controller
      ..addStatusListener((status) {
        if (status == AnimationStatus.completed) {
          widget.onDismissed();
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
    final colorScheme = Theme.of(context).colorScheme;
    final maxWidth = math.max(
      174.0,
      math.min(MediaQuery.sizeOf(context).width - 56, 248.0),
    );

    return IgnorePointer(
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, child) {
          return SafeArea(
            child: Align(
              alignment: Alignment.center,
              child: Opacity(
                opacity: _opacityAnimation.value,
                child: Transform.scale(
                  scale: _scaleAnimation.value,
                  child: ConstrainedBox(
                    constraints: BoxConstraints(
                      minWidth: 174,
                      maxWidth: maxWidth,
                    ),
                    child: Container(
                      padding: const EdgeInsets.fromLTRB(22, 18, 22, 16),
                      decoration: BoxDecoration(
                        color: colorScheme.surface.withAlpha(242),
                        borderRadius: BorderRadius.circular(8),
                        border: Border.all(color: colorScheme.outlineVariant),
                        boxShadow: [
                          BoxShadow(
                            color: Colors.black.withAlpha(36),
                            blurRadius: 28,
                            offset: const Offset(0, 16),
                          ),
                        ],
                      ),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          SizedBox(
                            width: 92,
                            height: 92,
                            child: _MingmingAuthFeedbackMark(
                              progress: _controller.value,
                              type: widget.type,
                              colorScheme: colorScheme,
                            ),
                          ),
                          const SizedBox(height: 12),
                          Text(
                            widget.message,
                            textAlign: TextAlign.center,
                            softWrap: true,
                            style: Theme.of(context).textTheme.titleMedium
                                ?.copyWith(
                                  color: colorScheme.onSurface,
                                  fontSize: 15,
                                  height: 1.25,
                                ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ),
          );
        },
      ),
    );
  }
}

/// Combines Mingming's brand avatar with a biometric-style feedback badge.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MingmingAuthFeedbackMark extends StatelessWidget {
  const _MingmingAuthFeedbackMark({
    required this.progress,
    required this.type,
    required this.colorScheme,
  });

  final double progress;
  final MementoAuthFeedbackType type;
  final ColorScheme colorScheme;

  @override
  Widget build(BuildContext context) {
    final scanProgress = Curves.easeInOutCubic.transform(
      (progress / 0.58).clamp(0, 1).toDouble(),
    );
    final symbolProgress = Curves.easeOutBack.transform(
      ((progress - 0.38) / 0.28).clamp(0, 1).toDouble(),
    );

    return Stack(
      clipBehavior: Clip.none,
      children: [
        Positioned.fill(
          child: CustomPaint(
            painter: _MingmingBiometricFramePainter(
              scanProgress: scanProgress,
              type: type,
              colorScheme: colorScheme,
            ),
          ),
        ),
        Align(
          alignment: Alignment.center,
          child: Transform.scale(
            scale: 0.96 + 0.04 * scanProgress,
            child: const MingmingBrandImage(
              width: 64,
              height: 64,
              borderShape: BoxShape.circle,
              padding: EdgeInsets.all(3),
              fit: BoxFit.cover,
              alignment: Alignment.topCenter,
            ),
          ),
        ),
        Positioned(
          right: -2,
          bottom: 4,
          child: Transform.scale(
            scale: symbolProgress.clamp(0, 1).toDouble(),
            child: DecoratedBox(
              decoration: BoxDecoration(
                color: colorScheme.surface,
                shape: BoxShape.circle,
                boxShadow: [
                  BoxShadow(
                    color: Colors.black.withAlpha(32),
                    blurRadius: 12,
                    offset: const Offset(0, 6),
                  ),
                ],
              ),
              child: SizedBox(
                width: 32,
                height: 32,
                child: CustomPaint(
                  painter: _MingmingFeedbackBadgePainter(
                    progress: symbolProgress,
                    type: type,
                    colorScheme: colorScheme,
                  ),
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }
}

/// Paints the Face ID inspired scan frame around Mingming's avatar.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MingmingBiometricFramePainter extends CustomPainter {
  const _MingmingBiometricFramePainter({
    required this.scanProgress,
    required this.type,
    required this.colorScheme,
  });

  final double scanProgress;
  final MementoAuthFeedbackType type;
  final ColorScheme colorScheme;

  @override
  void paint(Canvas canvas, Size size) {
    final center = size.center(Offset.zero);
    final radius = size.shortestSide / 2 - 8;
    final color = _feedbackColor();
    final haloPaint = Paint()
      ..color = color.withAlpha((24 + 32 * scanProgress).round())
      ..style = PaintingStyle.fill;
    canvas.drawCircle(center, radius + 8 * scanProgress, haloPaint);

    final ringPaint = Paint()
      ..color = color.withAlpha(52)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2;
    canvas.drawCircle(center, radius - 5 + 3 * scanProgress, ringPaint);

    _drawCornerFrame(canvas, size, color);
    _drawScanLine(canvas, size, color);
  }

  Color _feedbackColor() {
    return switch (type) {
      MementoAuthFeedbackType.success => colorScheme.primary,
      MementoAuthFeedbackType.error => colorScheme.error,
      MementoAuthFeedbackType.info => colorScheme.secondary,
    };
  }

  void _drawCornerFrame(Canvas canvas, Size size, Color color) {
    final rect = Rect.fromLTWH(9, 9, size.width - 18, size.height - 18);
    const corner = 19.0;
    final framePaint = Paint()
      ..color = color.withAlpha(170)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round;

    final adjusted = rect.deflate(4 * scanProgress);
    final paths = <Path>[
      Path()
        ..moveTo(adjusted.left, adjusted.top + corner)
        ..lineTo(adjusted.left, adjusted.top)
        ..lineTo(adjusted.left + corner, adjusted.top),
      Path()
        ..moveTo(adjusted.right - corner, adjusted.top)
        ..lineTo(adjusted.right, adjusted.top)
        ..lineTo(adjusted.right, adjusted.top + corner),
      Path()
        ..moveTo(adjusted.right, adjusted.bottom - corner)
        ..lineTo(adjusted.right, adjusted.bottom)
        ..lineTo(adjusted.right - corner, adjusted.bottom),
      Path()
        ..moveTo(adjusted.left + corner, adjusted.bottom)
        ..lineTo(adjusted.left, adjusted.bottom)
        ..lineTo(adjusted.left, adjusted.bottom - corner),
    ];

    for (final path in paths) {
      canvas.drawPath(path, framePaint);
    }
  }

  void _drawScanLine(Canvas canvas, Size size, Color color) {
    if (scanProgress >= 1) {
      return;
    }
    final y = 14 + (size.height - 28) * scanProgress;
    final paint = Paint()
      ..shader = LinearGradient(
        colors: [color.withAlpha(0), color.withAlpha(180), color.withAlpha(0)],
      ).createShader(Rect.fromLTWH(15, y - 4, size.width - 30, 8))
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(Offset(15, y), Offset(size.width - 15, y), paint);
  }

  @override
  bool shouldRepaint(covariant _MingmingBiometricFramePainter oldDelegate) {
    return oldDelegate.scanProgress != scanProgress ||
        oldDelegate.type != type ||
        oldDelegate.colorScheme != colorScheme;
  }
}

/// Paints the compact result badge beside Mingming's avatar.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MingmingFeedbackBadgePainter extends CustomPainter {
  const _MingmingFeedbackBadgePainter({
    required this.progress,
    required this.type,
    required this.colorScheme,
  });

  final double progress;
  final MementoAuthFeedbackType type;
  final ColorScheme colorScheme;

  @override
  void paint(Canvas canvas, Size size) {
    final color = _feedbackColor();
    final center = size.center(Offset.zero);
    final backgroundPaint = Paint()
      ..color = color
      ..style = PaintingStyle.fill;
    canvas.drawCircle(center, size.shortestSide / 2 - 2, backgroundPaint);

    switch (type) {
      case MementoAuthFeedbackType.success:
        _drawSuccessCheck(canvas, size, Colors.white);
      case MementoAuthFeedbackType.error:
        _drawErrorMark(canvas, size, Colors.white);
      case MementoAuthFeedbackType.info:
        _drawInfoMark(canvas, size, Colors.white);
    }
  }

  Color _feedbackColor() {
    return switch (type) {
      MementoAuthFeedbackType.success => colorScheme.primary,
      MementoAuthFeedbackType.error => colorScheme.error,
      MementoAuthFeedbackType.info => colorScheme.secondary,
    };
  }

  void _drawSuccessCheck(Canvas canvas, Size size, Color color) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    final path = Path()
      ..moveTo(size.width * 0.28, size.height * 0.54)
      ..lineTo(size.width * 0.43, size.height * 0.68)
      ..lineTo(size.width * 0.74, size.height * 0.34);
    _drawPartialPath(canvas, path, paint, progress);
  }

  void _drawErrorMark(Canvas canvas, Size size, Color color) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round;
    final first = Path()
      ..moveTo(size.width * 0.34, size.height * 0.34)
      ..lineTo(size.width * 0.66, size.height * 0.66);
    final second = Path()
      ..moveTo(size.width * 0.66, size.height * 0.34)
      ..lineTo(size.width * 0.34, size.height * 0.66);
    _drawPartialPath(canvas, first, paint, math.min(progress * 2, 1));
    _drawPartialPath(canvas, second, paint, math.max(progress * 2 - 1, 0));
  }

  void _drawInfoMark(Canvas canvas, Size size, Color color) {
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = 3
      ..strokeCap = StrokeCap.round;
    if (progress > 0.18) {
      final dotPaint = Paint()
        ..color = color
        ..style = PaintingStyle.fill;
      canvas.drawCircle(
        Offset(size.width * 0.5, size.height * 0.32),
        1.8,
        dotPaint,
      );
    }
    final line = Path()
      ..moveTo(size.width * 0.5, size.height * 0.46)
      ..lineTo(size.width * 0.5, size.height * 0.68);
    _drawPartialPath(canvas, line, paint, progress);
  }

  void _drawPartialPath(
    Canvas canvas,
    Path path,
    Paint paint,
    double progress,
  ) {
    if (progress <= 0) {
      return;
    }
    for (final metric in path.computeMetrics()) {
      canvas.drawPath(
        metric.extractPath(0, metric.length * progress.clamp(0, 1).toDouble()),
        paint,
      );
    }
  }

  @override
  bool shouldRepaint(covariant _MingmingFeedbackBadgePainter oldDelegate) {
    return oldDelegate.progress != progress ||
        oldDelegate.type != type ||
        oldDelegate.colorScheme != colorScheme;
  }
}
