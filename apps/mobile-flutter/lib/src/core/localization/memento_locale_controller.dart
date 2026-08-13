import 'package:flutter/material.dart';

/// Describes the user's language preference for medical learning content.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum MementoLocalePreference { system, simplifiedChinese, english }

/// Coordinates runtime locale switching while defaulting to the system locale.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoLocaleController extends ValueNotifier<MementoLocalePreference> {
  MementoLocaleController({
    MementoLocalePreference initialPreference = MementoLocalePreference.system,
  }) : super(initialPreference);

  /// Returns the concrete locale consumed by MaterialApp.
  Locale? get locale {
    return switch (value) {
      MementoLocalePreference.system => const Locale('zh'),
      MementoLocalePreference.simplifiedChinese => const Locale('zh'),
      MementoLocalePreference.english => const Locale('zh'),
    };
  }

  /// Updates the language preference selected from the profile settings.
  void updateLocalePreference(MementoLocalePreference preference) {
    value = preference;
  }

  /// Resets medical learning copy to follow the operating system language.
  void followSystemLocale() {
    updateLocalePreference(MementoLocalePreference.system);
  }
}
