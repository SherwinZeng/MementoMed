import 'package:flutter/material.dart';

import '../../../../core/theme/memento_med_theme.dart';
import '../../domain/entities/home_dashboard_snapshot.dart';

/// Visual mapping for medical dashboard tones and domain icon codes.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class DashboardVisuals {
  const DashboardVisuals._();

  /// Resolves a stable visual style from a medical dashboard tone.
  static DashboardToneStyle styleFor(MedicalDashboardTone tone) {
    return switch (tone) {
      MedicalDashboardTone.mint => const DashboardToneStyle(
        background: Color(0xFFEFFBF8),
        border: Color(0xFF9DDCDC),
        foreground: MementoMedTheme.clinicalTeal,
        softBadge: Color(0xFFE7F8F4),
      ),
      MedicalDashboardTone.blue => const DashboardToneStyle(
        background: Color(0xFFF2F7FF),
        border: Color(0xFFAFCDF6),
        foreground: Color(0xFF147B9A),
        softBadge: Color(0xFFEAF3FF),
      ),
      MedicalDashboardTone.coral => const DashboardToneStyle(
        background: Color(0xFFFFF5F1),
        border: Color(0xFFF3B9A8),
        foreground: Color(0xFF168491),
        softBadge: Color(0xFFFFF8F4),
      ),
      MedicalDashboardTone.amber => const DashboardToneStyle(
        background: Color(0xFFFFFAEA),
        border: Color(0xFFE9C983),
        foreground: Color(0xFF118896),
        softBadge: Color(0xFFFFFCF2),
      ),
    };
  }

  /// Resolves Flutter material icons from medical domain icon codes.
  static IconData iconFor(String iconCode) {
    return switch (iconCode) {
      'learning_center' => Icons.auto_stories_outlined,
      'calendar_todo' => Icons.calendar_month_outlined,
      'neurology' => Icons.psychology_alt_outlined,
      'clinical_question' => Icons.quiz_outlined,
      'residency' => Icons.local_hospital_outlined,
      'graduation' => Icons.school_outlined,
      'book' => Icons.menu_book_rounded,
      'stethoscope' => Icons.medical_services_outlined,
      _ => Icons.auto_awesome_outlined,
    };
  }
}

/// Immutable color contract for one dashboard tone.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class DashboardToneStyle {
  const DashboardToneStyle({
    required this.background,
    required this.border,
    required this.foreground,
    required this.softBadge,
  });

  final Color background;
  final Color border;
  final Color foreground;
  final Color softBadge;
}
