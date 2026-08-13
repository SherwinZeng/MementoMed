import 'package:flutter/material.dart';

/// Coordinates runtime theme-mode switching for the mobile client.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoThemeController extends ValueNotifier<ThemeMode> {
  MementoThemeController() : super(ThemeMode.system);

  /// Updates the user-selected theme mode for clinical study sessions.
  void updateThemeMode(ThemeMode mode) {
    value = mode;
  }

  /// Resets the app theme to follow the operating system preference.
  void followSystemTheme() {
    updateThemeMode(ThemeMode.system);
  }

  /// Toggles between light and dark themes from the current effective mode.
  void toggleThemeMode() {
    final platformBrightness =
        WidgetsBinding.instance.platformDispatcher.platformBrightness;
    final isCurrentlyDark =
        value == ThemeMode.dark ||
        (value == ThemeMode.system && platformBrightness == Brightness.dark);

    value = isCurrentlyDark ? ThemeMode.light : ThemeMode.dark;
  }
}
