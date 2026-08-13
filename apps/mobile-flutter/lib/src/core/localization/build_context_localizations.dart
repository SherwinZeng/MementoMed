import 'package:flutter/widgets.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';

/// Provides a concise accessor for generated Memento Med localizations.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
extension BuildContextLocalizations on BuildContext {
  /// Returns localized copy for the active application locale.
  AppLocalizations get l10n => AppLocalizations.of(this)!;
}
