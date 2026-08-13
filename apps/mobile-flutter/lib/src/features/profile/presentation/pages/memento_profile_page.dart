import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/localization/memento_locale_controller.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../core/theme/memento_theme_controller.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../auth/presentation/pages/memento_login_page.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';

/// Profile page for residency progress, saved medical content, and settings.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoProfilePage extends StatelessWidget {
  const MementoProfilePage({
    required this.localeController,
    required this.themeController,
    required this.authController,
    super.key,
  });

  final MementoLocaleController localeController;
  final MementoThemeController themeController;
  final MementoAuthController authController;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return Stack(
      children: [
        const Positioned.fill(child: MedicalGridBackground()),
        SafeArea(
          child: Center(
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 430),
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(18, 18, 18, 24),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _ProfileTopBar(
                      title: l10n.profileTitle,
                      notificationTooltip: l10n.notificationsTooltip,
                      settingsTooltip: l10n.settingsTooltip,
                      onNotificationPressed: () => _showMessage(
                        context,
                        l10n.profileNotificationMessage,
                      ),
                      onSettingsPressed: () => _openSettings(context),
                    ),
                    const SizedBox(height: 22),
                    _ProfileHeroCard(
                      badgeLabel: l10n.profileModeBadge,
                      title: l10n.profileHeroTitle,
                      description: l10n.profileHeroDescription,
                      buttonLabel: l10n.profileEditStudyArchive,
                      companionLabel: l10n.profileCompanion,
                      onEditPressed: () => _showMessage(
                        context,
                        l10n.profileArchiveUpdatedMessage,
                      ),
                    ),
                    const SizedBox(height: 14),
                    _ProfileStatStrip(
                      firstValue: '104',
                      firstLabel: l10n.profileCumulativeDays,
                      secondValue: '328',
                      secondLabel: l10n.profileMasteredVocabulary,
                      thirdValue: '42',
                      thirdLabel: l10n.profileMistakeReview,
                    ),
                    const SizedBox(height: 28),
                    _ProfileSectionHeader(
                      title: l10n.rotationProgressTitle,
                      actionLabel: l10n.rotationStageLabel,
                    ),
                    const SizedBox(height: 14),
                    _ResidencyProgressCard(
                      title: l10n.rotationCardTitle,
                      subtitle: l10n.rotationProgressSubtitle,
                      casePracticeLabel: l10n.rotationCasePractice,
                      dutyChecklistLabel: l10n.rotationDutyChecklist,
                      vocabularyMasteryLabel: l10n.rotationVocabularyMastery,
                    ),
                    const SizedBox(height: 28),
                    _ProfileSectionHeader(
                      title: l10n.profileContentTitle,
                      actionLabel: l10n.learningSettlement,
                    ),
                    const SizedBox(height: 14),
                    _ProfileContentList(
                      items: [
                        _ProfileContentItem(
                          icon: Icons.bookmark_border_rounded,
                          title: l10n.favoritesTitle,
                          subtitle: l10n.favoritesSubtitle,
                          badgeLabel: '128',
                          tone: _ProfileContentTone.teal,
                        ),
                        _ProfileContentItem(
                          icon: Icons.error_outline_rounded,
                          title: l10n.mistakeBookTitle,
                          subtitle: l10n.mistakeBookSubtitle,
                          badgeLabel: '42',
                          tone: _ProfileContentTone.coral,
                        ),
                        _ProfileContentItem(
                          icon: Icons.event_note_outlined,
                          title: l10n.reviewPlanTitle,
                          subtitle: l10n.reviewPlanSubtitle,
                          badgeLabel: l10n.today,
                          tone: _ProfileContentTone.blue,
                        ),
                        _ProfileContentItem(
                          icon: Icons.school_outlined,
                          title: l10n.graduationExamRecordTitle,
                          subtitle: l10n.graduationExamRecordSubtitle,
                          badgeLabel: l10n.residency,
                          tone: _ProfileContentTone.gold,
                        ),
                      ],
                      onSelected: (item) => _showMessage(
                        context,
                        l10n.profileItemSelected(item.title),
                      ),
                    ),
                    const SizedBox(height: 28),
                    _ProfileSectionHeader(
                      title: l10n.mingmingAdviceTitle,
                      actionLabel: l10n.nextStep,
                    ),
                    const SizedBox(height: 14),
                    _MingmingAdviceCard(message: l10n.profileAdviceBody),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }

  void _openSettings(BuildContext context) {
    final pageContext = context;

    showModalBottomSheet<void>(
      context: context,
      showDragHandle: false,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return MementoProfileSettingsSheet(
          localeController: localeController,
          themeController: themeController,
          authController: authController,
          onAvatarPressed: () {
            Navigator.of(context).pop();
            Navigator.of(pageContext).push(
              MaterialPageRoute<void>(
                builder: (context) =>
                    MementoLoginPage(authController: authController),
              ),
            );
          },
        );
      },
    );
  }

  void _showMessage(BuildContext context, String message) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(message),
          behavior: SnackBarBehavior.floating,
          duration: const Duration(milliseconds: 1200),
        ),
      );
  }
}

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
                      child: _FloatingAccountAvatar(
                        backgroundColor: colorScheme.surface,
                        onPressed: onAvatarPressed,
                        tooltip: l10n.loginAvatarTooltip,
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
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        const SnackBar(
          content: Text('铭铭学习中...'),
          behavior: SnackBarBehavior.floating,
          duration: Duration(milliseconds: 1200),
        ),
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
    required this.backgroundColor,
    required this.onPressed,
    required this.tooltip,
  });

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
              child: const MingmingBrandImage(
                width: 86,
                height: 86,
                borderShape: BoxShape.circle,
                padding: EdgeInsets.all(4),
                fit: BoxFit.cover,
                alignment: Alignment.topCenter,
              ),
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

class _ProfileTopBar extends StatelessWidget {
  const _ProfileTopBar({
    required this.title,
    required this.notificationTooltip,
    required this.settingsTooltip,
    required this.onNotificationPressed,
    required this.onSettingsPressed,
  });

  final String title;
  final String notificationTooltip;
  final String settingsTooltip;
  final VoidCallback onNotificationPressed;
  final VoidCallback onSettingsPressed;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: Text(title, style: Theme.of(context).textTheme.headlineLarge),
        ),
        _ProfileIconButton(
          tooltip: notificationTooltip,
          icon: Icons.notifications_none_rounded,
          onPressed: onNotificationPressed,
        ),
        const SizedBox(width: 10),
        _ProfileIconButton(
          tooltip: settingsTooltip,
          icon: Icons.settings_outlined,
          onPressed: onSettingsPressed,
        ),
      ],
    );
  }
}

class _ProfileIconButton extends StatelessWidget {
  const _ProfileIconButton({
    required this.tooltip,
    required this.icon,
    required this.onPressed,
  });

  final String tooltip;
  final IconData icon;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return IconButton(
      tooltip: tooltip,
      onPressed: onPressed,
      style: IconButton.styleFrom(
        backgroundColor: Theme.of(context).colorScheme.surface,
        foregroundColor: isDark
            ? const Color(0xFFEBD0C5)
            : const Color(0xFF5B4138),
        fixedSize: const Size(52, 52),
        side: BorderSide(color: Theme.of(context).colorScheme.outlineVariant),
        elevation: 4,
        shadowColor: Colors.black.withAlpha(isDark ? 42 : 24),
      ),
      icon: Icon(icon, size: 24),
    );
  }
}

class _ProfileHeroCard extends StatelessWidget {
  const _ProfileHeroCard({
    required this.badgeLabel,
    required this.title,
    required this.description,
    required this.buttonLabel,
    required this.companionLabel,
    required this.onEditPressed,
  });

  final String badgeLabel;
  final String title;
  final String description;
  final String buttonLabel;
  final String companionLabel;
  final VoidCallback onEditPressed;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        return Container(
          constraints: const BoxConstraints(minHeight: 320),
          padding: const EdgeInsets.all(18),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            gradient: const LinearGradient(
              colors: [Color(0xFF4A3A34), Color(0xFF214B52), Color(0xFF0F9AA4)],
              stops: [0, 0.62, 1],
            ),
            boxShadow: [
              BoxShadow(
                color: const Color(0xFF0F6F75).withAlpha(34),
                blurRadius: 22,
                offset: const Offset(0, 14),
              ),
            ],
          ),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(8),
            child: Stack(
              children: [
                const Positioned.fill(child: _ProfileHeroGridOverlay()),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _HeroBadge(label: badgeLabel),
                    const SizedBox(height: 34),
                    Row(
                      crossAxisAlignment: CrossAxisAlignment.end,
                      children: [
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                title,
                                style: Theme.of(context)
                                    .textTheme
                                    .headlineMedium
                                    ?.copyWith(
                                      color: Colors.white,
                                      fontSize: 27,
                                      height: 1.08,
                                    ),
                              ),
                              const SizedBox(height: 16),
                              Text(
                                description,
                                style: Theme.of(context).textTheme.bodyMedium
                                    ?.copyWith(
                                      color: Colors.white.withAlpha(220),
                                      fontWeight: FontWeight.w700,
                                    ),
                              ),
                              const SizedBox(height: 22),
                              SizedBox(
                                width: 164,
                                height: 58,
                                child: FilledButton.icon(
                                  onPressed: onEditPressed,
                                  style: FilledButton.styleFrom(
                                    backgroundColor: Colors.white,
                                    foregroundColor:
                                        MementoMedTheme.clinicalTeal,
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 12,
                                    ),
                                    shape: RoundedRectangleBorder(
                                      borderRadius: BorderRadius.circular(8),
                                    ),
                                  ),
                                  icon: const Icon(
                                    Icons.edit_outlined,
                                    size: 20,
                                  ),
                                  label: FittedBox(
                                    fit: BoxFit.scaleDown,
                                    child: Text(
                                      buttonLabel,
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
                          child: _MingmingMiniPoster(
                            width: 124,
                            label: companionLabel,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _HeroBadge extends StatelessWidget {
  const _HeroBadge({required this.label});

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
          const Icon(
            Icons.verified_outlined,
            size: 18,
            color: Color(0xFF3F342F),
          ),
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

class _MingmingMiniPoster extends StatelessWidget {
  const _MingmingMiniPoster({required this.width, required this.label});

  final double width;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: width,
      height: 176,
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
              height: 176,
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

class _ProfileStatStrip extends StatelessWidget {
  const _ProfileStatStrip({
    required this.firstValue,
    required this.firstLabel,
    required this.secondValue,
    required this.secondLabel,
    required this.thirdValue,
    required this.thirdLabel,
  });

  final String firstValue;
  final String firstLabel;
  final String secondValue;
  final String secondLabel;
  final String thirdValue;
  final String thirdLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _ProfileStatCard(
            value: firstValue,
            label: firstLabel,
            accent: const Color(0xFF5B4138),
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: _ProfileStatCard(
            value: secondValue,
            label: secondLabel,
            accent: MementoMedTheme.clinicalTeal,
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: _ProfileStatCard(
            value: thirdValue,
            label: thirdLabel,
            accent: const Color(0xFFE95B4D),
          ),
        ),
      ],
    );
  }
}

class _ProfileStatCard extends StatelessWidget {
  const _ProfileStatCard({
    required this.value,
    required this.label,
    required this.accent,
  });

  final String value;
  final String label;
  final Color accent;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      height: 108,
      padding: const EdgeInsets.fromLTRB(12, 13, 12, 10),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(12),
            blurRadius: 12,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Stack(
        children: [
          Positioned(
            left: 0,
            top: 0,
            right: 0,
            child: Container(
              height: 4,
              decoration: BoxDecoration(
                color: accent,
                borderRadius: BorderRadius.circular(8),
              ),
            ),
          ),
          Positioned.fill(
            top: 8,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Text(
                  value,
                  style: Theme.of(
                    context,
                  ).textTheme.headlineMedium?.copyWith(fontSize: 24),
                ),
                const SizedBox(height: 8),
                Text(
                  label,
                  maxLines: 2,
                  softWrap: true,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _ProfileSectionHeader extends StatelessWidget {
  const _ProfileSectionHeader({required this.title, required this.actionLabel});

  final String title;
  final String actionLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: Text(
            title,
            style: Theme.of(
              context,
            ).textTheme.headlineMedium?.copyWith(fontSize: 22),
          ),
        ),
        Text(
          actionLabel,
          style: Theme.of(context).textTheme.labelLarge?.copyWith(fontSize: 14),
        ),
      ],
    );
  }
}

class _ResidencyProgressCard extends StatelessWidget {
  const _ResidencyProgressCard({
    required this.title,
    required this.subtitle,
    required this.casePracticeLabel,
    required this.dutyChecklistLabel,
    required this.vocabularyMasteryLabel,
  });

  final String title;
  final String subtitle;
  final String casePracticeLabel;
  final String dutyChecklistLabel;
  final String vocabularyMasteryLabel;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final metricBackground = isDark
        ? Colors.white.withAlpha(20)
        : const Color(0xFFEAF9F5);

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(10),
            blurRadius: 12,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Expanded(
                child: Text(
                  title,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
              ),
              _SoftBadge(label: '66%', tone: _ProfileContentTone.blue),
            ],
          ),
          const SizedBox(height: 10),
          Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
          const SizedBox(height: 20),
          SizedBox(
            height: 9,
            child: ClipRRect(
              borderRadius: BorderRadius.circular(99),
              child: LinearProgressIndicator(
                value: 0.66,
                backgroundColor: isDark
                    ? Colors.white.withAlpha(24)
                    : const Color(0xFFEAF7F3),
                valueColor: AlwaysStoppedAnimation<Color>(
                  Theme.of(context).colorScheme.primary,
                ),
              ),
            ),
          ),
          const SizedBox(height: 18),
          Row(
            children: [
              Expanded(
                child: _ProgressMetric(
                  value: '18',
                  label: casePracticeLabel,
                  backgroundColor: metricBackground,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _ProgressMetric(
                  value: '7',
                  label: dutyChecklistLabel,
                  backgroundColor: metricBackground,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _ProgressMetric(
                  value: '86%',
                  label: vocabularyMasteryLabel,
                  backgroundColor: metricBackground,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _ProgressMetric extends StatelessWidget {
  const _ProgressMetric({
    required this.value,
    required this.label,
    required this.backgroundColor,
  });

  final String value;
  final String label;
  final Color backgroundColor;

  @override
  Widget build(BuildContext context) {
    return Container(
      constraints: const BoxConstraints(minHeight: 82),
      padding: const EdgeInsets.all(10),
      decoration: BoxDecoration(
        color: backgroundColor,
        borderRadius: BorderRadius.circular(8),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text(
            value,
            style: Theme.of(
              context,
            ).textTheme.titleLarge?.copyWith(fontSize: 20),
          ),
          const SizedBox(height: 8),
          Text(
            label,
            maxLines: 2,
            softWrap: true,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
        ],
      ),
    );
  }
}

class _ProfileContentList extends StatelessWidget {
  const _ProfileContentList({required this.items, required this.onSelected});

  final List<_ProfileContentItem> items;
  final ValueChanged<_ProfileContentItem> onSelected;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final item in items) ...[
          _ProfileContentTile(item: item, onTap: () => onSelected(item)),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _ProfileContentTile extends StatelessWidget {
  const _ProfileContentTile({required this.item, required this.onTap});

  final _ProfileContentItem item;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          constraints: const BoxConstraints(minHeight: 94),
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withAlpha(10),
                blurRadius: 12,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: Row(
            children: [
              _ToneIcon(icon: item.icon, tone: item.tone),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      item.title,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 6),
                    Text(
                      item.subtitle,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              _SoftBadge(label: item.badgeLabel, tone: item.tone),
            ],
          ),
        ),
      ),
    );
  }
}

class _MingmingAdviceCard extends StatelessWidget {
  const _MingmingAdviceCard({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF1A3236) : Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Theme.of(context).colorScheme.outlineVariant),
      ),
      child: Row(
        children: [
          MingmingBrandImage(
            width: 58,
            height: 58,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
            alignment: Alignment.topCenter,
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Text(
              message,
              style: Theme.of(
                context,
              ).textTheme.titleMedium?.copyWith(fontSize: 17),
            ),
          ),
        ],
      ),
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

class _ToneIcon extends StatelessWidget {
  const _ToneIcon({required this.icon, required this.tone});

  final IconData icon;
  final _ProfileContentTone tone;

  @override
  Widget build(BuildContext context) {
    final toneStyle = _toneStyle(context, tone);

    return Container(
      width: 54,
      height: 54,
      decoration: BoxDecoration(
        color: toneStyle.background,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Icon(icon, color: toneStyle.foreground, size: 25),
    );
  }
}

class _SoftBadge extends StatelessWidget {
  const _SoftBadge({required this.label, required this.tone});

  final String label;
  final _ProfileContentTone tone;

  @override
  Widget build(BuildContext context) {
    final toneStyle = _toneStyle(context, tone);

    return Container(
      constraints: const BoxConstraints(minWidth: 46, minHeight: 38),
      alignment: Alignment.center,
      padding: const EdgeInsets.symmetric(horizontal: 10),
      decoration: BoxDecoration(
        color: toneStyle.background,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Text(
        label,
        textAlign: TextAlign.center,
        style: TextStyle(
          color: toneStyle.foreground,
          fontSize: 15,
          fontWeight: FontWeight.w800,
        ),
      ),
    );
  }
}

class _ProfileHeroGridOverlay extends StatelessWidget {
  const _ProfileHeroGridOverlay();

  @override
  Widget build(BuildContext context) {
    return CustomPaint(painter: _ProfileHeroGridPainter());
  }
}

class _ProfileHeroGridPainter extends CustomPainter {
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

class _ProfileContentItem {
  const _ProfileContentItem({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.badgeLabel,
    required this.tone,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final String badgeLabel;
  final _ProfileContentTone tone;
}

enum _ProfileContentTone { teal, coral, blue, gold }

({Color background, Color foreground}) _toneStyle(
  BuildContext context,
  _ProfileContentTone tone,
) {
  final isDark = Theme.of(context).brightness == Brightness.dark;

  return switch (tone) {
    _ProfileContentTone.teal => (
      background: isDark ? const Color(0xFF173E42) : const Color(0xFFE6F8F4),
      foreground: isDark
          ? const Color(0xFF66DFE6)
          : MementoMedTheme.clinicalTeal,
    ),
    _ProfileContentTone.coral => (
      background: isDark ? const Color(0xFF3F2728) : const Color(0xFFFFEEE9),
      foreground: isDark ? const Color(0xFFFFB8A8) : const Color(0xFFE95B4D),
    ),
    _ProfileContentTone.blue => (
      background: isDark ? const Color(0xFF1D334E) : const Color(0xFFECF5FF),
      foreground: isDark ? const Color(0xFFA8CBFF) : const Color(0xFF4C91D9),
    ),
    _ProfileContentTone.gold => (
      background: isDark ? const Color(0xFF3D3320) : const Color(0xFFFFF5DD),
      foreground: isDark ? const Color(0xFFFFD98B) : const Color(0xFFC28A1A),
    ),
  };
}
