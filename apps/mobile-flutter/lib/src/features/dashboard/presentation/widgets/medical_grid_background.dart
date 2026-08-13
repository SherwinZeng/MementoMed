import 'package:flutter/material.dart';

import '../../../../core/theme/memento_med_theme.dart';

/// Draws the light clinical notebook grid used by the first page.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalGridBackground extends StatelessWidget {
  const MedicalGridBackground({super.key});

  @override
  Widget build(BuildContext context) {
    return CustomPaint(
      painter: _MedicalGridPainter(
        lineColor: Theme.of(context).brightness == Brightness.dark
            ? MementoMedTheme.darkGridLine
            : MementoMedTheme.gridLine,
      ),
      child: const SizedBox.expand(),
    );
  }
}

class _MedicalGridPainter extends CustomPainter {
  const _MedicalGridPainter({required this.lineColor});

  static const double _gridSize = 34;

  final Color lineColor;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = lineColor
      ..strokeWidth = 1;

    for (double x = 0; x <= size.width; x += _gridSize) {
      canvas.drawLine(Offset(x, 0), Offset(x, size.height), paint);
    }

    for (double y = 0; y <= size.height; y += _gridSize) {
      canvas.drawLine(Offset(0, y), Offset(size.width, y), paint);
    }
  }

  @override
  bool shouldRepaint(covariant _MedicalGridPainter oldDelegate) {
    return oldDelegate.lineColor != lineColor;
  }
}
