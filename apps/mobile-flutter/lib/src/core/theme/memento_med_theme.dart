import 'package:flutter/material.dart';

/// Defines visual tokens shared by Memento Med mobile screens.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoMedTheme {
  const MementoMedTheme._();

  static const Color clinicalTeal = Color(0xFF078999);
  static const Color ink = Color(0xFF1B2633);
  static const Color mutedInk = Color(0xFF6D7F90);
  static const Color paper = Color(0xFFFAFFFD);
  static const Color gridLine = Color(0xFFE0F0EF);
  static const Color darkPaper = Color(0xFF102326);
  static const Color darkGridLine = Color(0xFF203C41);

  /// Builds the default light theme for medical learning flows.
  static ThemeData light() {
    final colorScheme = ColorScheme.fromSeed(
      seedColor: clinicalTeal,
      primary: clinicalTeal,
      surface: paper,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: paper,
      fontFamilyFallback: const [
        'PingFang SC',
        'Hiragino Sans GB',
        'Microsoft YaHei',
        'Arial',
      ],
      textTheme: const TextTheme(
        headlineLarge: TextStyle(
          color: ink,
          fontSize: 32,
          fontWeight: FontWeight.w800,
          height: 1.12,
        ),
        headlineMedium: TextStyle(
          color: ink,
          fontSize: 22,
          fontWeight: FontWeight.w800,
          height: 1.2,
        ),
        titleLarge: TextStyle(
          color: ink,
          fontSize: 20,
          fontWeight: FontWeight.w800,
          height: 1.25,
        ),
        titleMedium: TextStyle(
          color: ink,
          fontSize: 16,
          fontWeight: FontWeight.w700,
          height: 1.25,
        ),
        bodyLarge: TextStyle(
          color: mutedInk,
          fontSize: 15,
          fontWeight: FontWeight.w600,
          height: 1.42,
        ),
        bodyMedium: TextStyle(
          color: mutedInk,
          fontSize: 13,
          fontWeight: FontWeight.w600,
          height: 1.35,
        ),
        labelLarge: TextStyle(
          color: clinicalTeal,
          fontSize: 14,
          fontWeight: FontWeight.w800,
        ),
      ),
    );
  }

  /// Builds the default dark theme for late-night medical review.
  static ThemeData dark() {
    final colorScheme = ColorScheme.fromSeed(
      seedColor: clinicalTeal,
      brightness: Brightness.dark,
      primary: const Color(0xFF50D4DE),
      surface: darkPaper,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: darkPaper,
      fontFamilyFallback: const [
        'PingFang SC',
        'Hiragino Sans GB',
        'Microsoft YaHei',
        'Arial',
      ],
      textTheme: const TextTheme(
        headlineLarge: TextStyle(
          color: Colors.white,
          fontSize: 32,
          fontWeight: FontWeight.w800,
          height: 1.12,
        ),
        headlineMedium: TextStyle(
          color: Colors.white,
          fontSize: 22,
          fontWeight: FontWeight.w800,
          height: 1.2,
        ),
        titleLarge: TextStyle(
          color: Colors.white,
          fontSize: 20,
          fontWeight: FontWeight.w800,
          height: 1.25,
        ),
        titleMedium: TextStyle(
          color: Colors.white,
          fontSize: 16,
          fontWeight: FontWeight.w700,
          height: 1.25,
        ),
        bodyLarge: TextStyle(
          color: Color(0xFFB8C9D0),
          fontSize: 15,
          fontWeight: FontWeight.w600,
          height: 1.42,
        ),
        bodyMedium: TextStyle(
          color: Color(0xFFB8C9D0),
          fontSize: 13,
          fontWeight: FontWeight.w600,
          height: 1.35,
        ),
        labelLarge: TextStyle(
          color: Color(0xFF50D4DE),
          fontSize: 14,
          fontWeight: FontWeight.w800,
        ),
      ),
    );
  }
}
