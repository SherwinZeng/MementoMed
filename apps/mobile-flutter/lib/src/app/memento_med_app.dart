import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:memento_med_app/l10n/app_localizations.dart';

import '../core/localization/memento_locale_controller.dart';
import '../core/theme/memento_med_theme.dart';
import '../core/theme/memento_theme_controller.dart';
import '../features/main/presentation/pages/memento_main_shell.dart';

/// Root widget for the Memento Med mobile client.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoMedApp extends StatelessWidget {
  MementoMedApp({
    this.locale,
    MementoLocaleController? localeController,
    MementoThemeController? themeController,
    super.key,
  }) : localeController =
           localeController ??
           MementoLocaleController(
             initialPreference: _preferenceFromLocale(locale),
           ),
       themeController = themeController ?? MementoThemeController();

  final Locale? locale;
  final MementoLocaleController localeController;
  final MementoThemeController themeController;

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<ThemeMode>(
      valueListenable: themeController,
      builder: (context, themeMode, child) {
        return ValueListenableBuilder<MementoLocalePreference>(
          valueListenable: localeController,
          builder: (context, localePreference, child) {
            return MaterialApp(
              title: 'Memento Med',
              debugShowCheckedModeBanner: false,
              locale: localeController.locale,
              localizationsDelegates: const [
                AppLocalizations.delegate,
                GlobalMaterialLocalizations.delegate,
                GlobalCupertinoLocalizations.delegate,
                GlobalWidgetsLocalizations.delegate,
              ],
              supportedLocales: AppLocalizations.supportedLocales,
              theme: MementoMedTheme.light(),
              darkTheme: MementoMedTheme.dark(),
              themeMode: themeMode,
              home: MementoMainShell(
                localeController: localeController,
                themeController: themeController,
              ),
            );
          },
        );
      },
    );
  }

  static MementoLocalePreference _preferenceFromLocale(Locale? locale) {
    return switch (locale?.languageCode) {
      'zh' => MementoLocalePreference.simplifiedChinese,
      'en' => MementoLocalePreference.english,
      _ => MementoLocalePreference.system,
    };
  }
}
