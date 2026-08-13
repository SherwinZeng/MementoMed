import 'package:flutter/material.dart';

/// Displays Mingming with a stable background for light and dark themes.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MingmingBrandImage extends StatelessWidget {
  const MingmingBrandImage({
    required this.width,
    required this.height,
    this.borderRadius = BorderRadius.zero,
    this.borderShape = BoxShape.rectangle,
    this.padding = EdgeInsets.zero,
    this.fit = BoxFit.cover,
    this.alignment = Alignment.topCenter,
    super.key,
  });

  final double width;
  final double height;
  final BorderRadius borderRadius;
  final BoxShape borderShape;
  final EdgeInsetsGeometry padding;
  final BoxFit fit;
  final Alignment alignment;

  @override
  Widget build(BuildContext context) {
    final isCircle = borderShape == BoxShape.circle;

    return Container(
      width: width,
      height: height,
      padding: padding,
      decoration: BoxDecoration(
        shape: borderShape,
        borderRadius: isCircle ? null : borderRadius,
        gradient: const LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [Color(0xFFFFF7EF), Color(0xFFEAF7F8)],
        ),
      ),
      child: ClipRRect(
        borderRadius: isCircle
            ? BorderRadius.circular(width / 2)
            : borderRadius,
        child: ColoredBox(
          color: const Color(0xFFFFF7EF),
          child: Image.asset(
            'assets/brand/mingming_doctor.png',
            fit: fit,
            alignment: alignment,
          ),
        ),
      ),
    );
  }
}
