import 'package:flutter/material.dart';

import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';

/// Prominent daily task card led by Mingming's study guidance.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class DailyFocusCard extends StatelessWidget {
  const DailyFocusCard({
    required this.badgeLabel,
    required this.title,
    required this.description,
    required this.companionLabel,
    required this.startButtonLabel,
    required this.onStartPressed,
    super.key,
  });

  final String badgeLabel;
  final String title;
  final String description;
  final String companionLabel;
  final String startButtonLabel;
  final VoidCallback onStartPressed;

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;

    return Container(
      constraints: const BoxConstraints(minHeight: 302),
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(8),
        gradient: const LinearGradient(
          colors: [Color(0xFF413C38), Color(0xFF173F45), Color(0xFF0F9AA4)],
          stops: [0, 0.58, 1],
        ),
        boxShadow: [
          BoxShadow(
            color: const Color(0xFF0F6F75).withAlpha(38),
            blurRadius: 22,
            offset: const Offset(0, 14),
          ),
        ],
      ),
      child: Stack(
        children: [
          Positioned.fill(
            child: ClipRRect(
              borderRadius: BorderRadius.circular(8),
              child: const _HeroGridOverlay(),
            ),
          ),
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _DailyFocusBadge(label: badgeLabel),
              const SizedBox(height: 34),
              Text(
                title,
                style: textTheme.headlineMedium?.copyWith(
                  color: Colors.white,
                  fontSize: 24,
                  height: 1.08,
                ),
              ),
              const SizedBox(height: 22),
              Row(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          description,
                          style: textTheme.bodyMedium?.copyWith(
                            color: Colors.white.withAlpha(220),
                            fontWeight: FontWeight.w700,
                            height: 1.32,
                          ),
                        ),
                        const SizedBox(height: 22),
                        SizedBox(
                          width: 178,
                          height: 58,
                          child: FilledButton.icon(
                            onPressed: onStartPressed,
                            style: FilledButton.styleFrom(
                              backgroundColor: Colors.white,
                              foregroundColor: MementoMedTheme.clinicalTeal,
                              padding: const EdgeInsets.symmetric(
                                horizontal: 12,
                              ),
                              shape: RoundedRectangleBorder(
                                borderRadius: BorderRadius.circular(8),
                              ),
                            ),
                            icon: const Icon(Icons.play_arrow_rounded),
                            label: FittedBox(
                              fit: BoxFit.scaleDown,
                              child: Text(
                                startButtonLabel,
                                maxLines: 1,
                                softWrap: false,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 18),
                  Transform.rotate(
                    angle: 0.035,
                    child: _DailyFocusPoster(
                      label: companionLabel,
                      width: 132,
                      height: 148,
                    ),
                  ),
                ],
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _DailyFocusBadge extends StatelessWidget {
  const _DailyFocusBadge({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      decoration: BoxDecoration(
        color: const Color(0xFFFFCDBB),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          const Icon(Icons.auto_awesome, size: 18, color: Color(0xFF3F342F)),
          const SizedBox(width: 8),
          Text(
            label,
            style: const TextStyle(
              color: Color(0xFF3F342F),
              fontSize: 14,
              fontWeight: FontWeight.w800,
            ),
          ),
        ],
      ),
    );
  }
}

class _DailyFocusPoster extends StatelessWidget {
  const _DailyFocusPoster({
    required this.label,
    required this.width,
    required this.height,
  });

  final String label;
  final double width;
  final double height;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: width,
      height: height,
      clipBehavior: Clip.antiAlias,
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(8),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(24),
            blurRadius: 16,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Stack(
        children: [
          Positioned.fill(
            child: MingmingBrandImage(
              width: width,
              height: height,
              borderRadius: BorderRadius.circular(8),
              fit: BoxFit.cover,
              alignment: Alignment.topCenter,
            ),
          ),
          Positioned(
            left: 8,
            right: 8,
            bottom: 10,
            child: Container(
              padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 8),
              decoration: BoxDecoration(
                color: const Color(0xFFFFD0BE),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(
                label,
                textAlign: TextAlign.center,
                style: const TextStyle(
                  color: Color(0xFF4B332B),
                  fontSize: 12,
                  fontWeight: FontWeight.w800,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _HeroGridOverlay extends StatelessWidget {
  const _HeroGridOverlay();

  @override
  Widget build(BuildContext context) {
    return CustomPaint(painter: _HeroGridPainter());
  }
}

class _HeroGridPainter extends CustomPainter {
  static const double _gridSize = 30;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = Colors.white.withAlpha(22)
      ..strokeWidth = 1;

    for (double x = 0; x <= size.width; x += _gridSize) {
      canvas.drawLine(Offset(x, 0), Offset(x, size.height), paint);
    }

    for (double y = 0; y <= size.height; y += _gridSize) {
      canvas.drawLine(Offset(0, y), Offset(size.width, y), paint);
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}
