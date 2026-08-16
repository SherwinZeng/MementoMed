part of '../pages/memento_profile_page.dart';

// Profile settings sheet and preference controls.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
/// Settings sheet for user-selected theme and language preferences.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoProfileSettingsSheet extends StatelessWidget {
  const MementoProfileSettingsSheet({
    required this.localeController,
    required this.themeController,
    required this.authController,
    required this.onAvatarPressed,
    super.key,
  });

  final MementoLocaleController localeController;
  final MementoThemeController themeController;
  final MementoAuthController authController;
  final VoidCallback onAvatarPressed;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return ValueListenableBuilder<ThemeMode>(
      valueListenable: themeController,
      builder: (context, themeMode, child) {
        final effectiveTheme = _effectiveSettingsTheme(context, themeMode);

        return Theme(
          data: effectiveTheme,
          child: Builder(
            builder: (context) {
              final colorScheme = Theme.of(context).colorScheme;

              return AnimatedContainer(
                duration: const Duration(milliseconds: 180),
                margin: const EdgeInsets.only(top: 48),
                decoration: BoxDecoration(
                  color: colorScheme.surface,
                  borderRadius: const BorderRadius.vertical(
                    top: Radius.circular(28),
                  ),
                ),
                child: Stack(
                  clipBehavior: Clip.none,
                  children: [
                    Positioned(
                      top: -48,
                      left: 0,
                      right: 0,
                      child: ValueListenableBuilder(
                        valueListenable: authController,
                        builder: (context, session, child) {
                          return _FloatingAccountAvatar(
                            avatarUrl: session.authenticated
                                ? session.avatarUrl
                                : '',
                            backgroundColor: colorScheme.surface,
                            onPressed: onAvatarPressed,
                            tooltip: l10n.loginAvatarTooltip,
                          );
                        },
                      ),
                    ),
                    SafeArea(
                      top: false,
                      child: Padding(
                        padding: EdgeInsets.fromLTRB(
                          18,
                          54,
                          18,
                          18 + MediaQuery.of(context).viewInsets.bottom,
                        ),
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            ValueListenableBuilder(
                              valueListenable: authController,
                              builder: (context, session, child) {
                                return _SettingsAccountHeader(
                                  userName: session.authenticated
                                      ? session.displayName
                                      : l10n.loginGuestName,
                                  description: session.authenticated
                                      ? l10n.loginStatusDescription
                                      : l10n.loginSignedOutDescription,
                                );
                              },
                            ),
                            const SizedBox(height: 20),
                            Text(
                              l10n.settingsTitle,
                              style: Theme.of(context).textTheme.titleLarge,
                            ),
                            const SizedBox(height: 8),
                            Text(
                              l10n.settingsDescription,
                              style: Theme.of(context).textTheme.bodyMedium,
                            ),
                            const SizedBox(height: 22),
                            _SettingsSection(
                              title: l10n.themeSettingTitle,
                              child: _PreferenceSegmentedButton<ThemeMode>(
                                selected: themeMode,
                                segments: [
                                  ButtonSegment<ThemeMode>(
                                    value: ThemeMode.system,
                                    icon: const Icon(Icons.devices_outlined),
                                    label: Text(l10n.preferenceSystem),
                                  ),
                                  ButtonSegment<ThemeMode>(
                                    value: ThemeMode.light,
                                    icon: const Icon(Icons.light_mode_outlined),
                                    label: Text(l10n.themeLight),
                                  ),
                                  ButtonSegment<ThemeMode>(
                                    value: ThemeMode.dark,
                                    icon: const Icon(Icons.dark_mode_outlined),
                                    label: Text(l10n.themeDark),
                                  ),
                                ],
                                onSelected: themeController.updateThemeMode,
                              ),
                            ),
                            const SizedBox(height: 18),
                            _SettingsSection(
                              title: l10n.languageSettingTitle,
                              child:
                                  ValueListenableBuilder<
                                    MementoLocalePreference
                                  >(
                                    valueListenable: localeController,
                                    builder:
                                        (context, localePreference, child) {
                                          return _PreferenceSegmentedButton<
                                            MementoLocalePreference
                                          >(
                                            selected: localePreference,
                                            segments: [
                                              ButtonSegment<
                                                MementoLocalePreference
                                              >(
                                                value: MementoLocalePreference
                                                    .system,
                                                icon: const Icon(
                                                  Icons.language_outlined,
                                                ),
                                                label: Text(
                                                  l10n.preferenceSystem,
                                                ),
                                              ),
                                              ButtonSegment<
                                                MementoLocalePreference
                                              >(
                                                value: MementoLocalePreference
                                                    .simplifiedChinese,
                                                icon: const Icon(
                                                  Icons.translate_outlined,
                                                ),
                                                label: Text(
                                                  l10n.languageChinese,
                                                ),
                                              ),
                                              ButtonSegment<
                                                MementoLocalePreference
                                              >(
                                                value: MementoLocalePreference
                                                    .english,
                                                icon: const Icon(
                                                  Icons.abc_outlined,
                                                ),
                                                label: Text(
                                                  l10n.languageEnglish,
                                                ),
                                              ),
                                            ],
                                            onSelected: (preference) {
                                              if (preference ==
                                                  MementoLocalePreference
                                                      .english) {
                                                _showMingmingLearningMessage(
                                                  context,
                                                );
                                                return;
                                              }

                                              localeController
                                                  .updateLocalePreference(
                                                    preference,
                                                  );
                                            },
                                          );
                                        },
                                  ),
                            ),
                            const SizedBox(height: 8),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );
  }

  ThemeData _effectiveSettingsTheme(BuildContext context, ThemeMode themeMode) {
    return switch (themeMode) {
      ThemeMode.light => MementoMedTheme.light(),
      ThemeMode.dark => MementoMedTheme.dark(),
      ThemeMode.system =>
        MediaQuery.platformBrightnessOf(context) == Brightness.dark
            ? MementoMedTheme.dark()
            : MementoMedTheme.light(),
    };
  }

  void _showMingmingLearningMessage(BuildContext context) {
    MementoAuthFeedback.info(
      context,
      context.l10n.languageEnglishPreparingMessage,
    );
  }
}

class _SettingsAccountHeader extends StatelessWidget {
  const _SettingsAccountHeader({
    required this.userName,
    required this.description,
  });

  final String userName;
  final String description;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Column(
        children: [
          Text(userName, style: Theme.of(context).textTheme.titleLarge),
          const SizedBox(height: 6),
          Text(
            description,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
        ],
      ),
    );
  }
}

class _FloatingAccountAvatar extends StatelessWidget {
  const _FloatingAccountAvatar({
    required this.avatarUrl,
    required this.backgroundColor,
    required this.onPressed,
    required this.tooltip,
  });

  final String avatarUrl;
  final Color backgroundColor;
  final VoidCallback onPressed;
  final String tooltip;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Tooltip(
        message: tooltip,
        child: Material(
          color: Colors.transparent,
          shape: const CircleBorder(),
          child: InkWell(
            customBorder: const CircleBorder(),
            onTap: onPressed,
            child: Container(
              width: 96,
              height: 96,
              padding: const EdgeInsets.all(5),
              decoration: BoxDecoration(
                color: backgroundColor,
                shape: BoxShape.circle,
                boxShadow: [
                  BoxShadow(
                    color: Colors.black.withAlpha(34),
                    blurRadius: 18,
                    offset: const Offset(0, 8),
                  ),
                ],
              ),
              child: MementoAccountAvatar(avatarUrl: avatarUrl, size: 86),
            ),
          ),
        ),
      ),
    );
  }
}

class _PreferenceSegmentedButton<T> extends StatelessWidget {
  const _PreferenceSegmentedButton({
    required this.selected,
    required this.segments,
    required this.onSelected,
  });

  final T selected;
  final List<ButtonSegment<T>> segments;
  final ValueChanged<T> onSelected;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final selectedBackground = isDark
        ? const Color(0xFF23484D)
        : const Color(0xFFE5F6F4);

    return SegmentedButton<T>(
      showSelectedIcon: false,
      selected: {selected},
      segments: segments,
      style: ButtonStyle(
        backgroundColor: WidgetStateProperty.resolveWith((states) {
          return states.contains(WidgetState.selected)
              ? selectedBackground
              : colorScheme.surface;
        }),
        foregroundColor: WidgetStateProperty.resolveWith((states) {
          return states.contains(WidgetState.selected)
              ? colorScheme.primary
              : colorScheme.onSurfaceVariant;
        }),
        side: WidgetStatePropertyAll(
          BorderSide(color: colorScheme.outlineVariant),
        ),
        textStyle: const WidgetStatePropertyAll(
          TextStyle(fontWeight: FontWeight.w800),
        ),
      ),
      onSelectionChanged: (selection) {
        onSelected(selection.first);
      },
    );
  }
}

class _SettingsSection extends StatelessWidget {
  const _SettingsSection({required this.title, required this.child});

  final String title;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(title, style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: 10),
        SizedBox(width: double.infinity, child: child),
      ],
    );
  }
}
