import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/localization/memento_locale_controller.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../core/theme/memento_theme_controller.dart';
import '../../../../shared/presentation/widgets/memento_account_avatar.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../../shared/presentation/widgets/memento_auth_feedback.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../auth/presentation/pages/memento_login_page.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../../notifications/application/meal_reminder_controller.dart';
import '../../../notifications/presentation/widgets/memento_notification_bell.dart';

part '../widgets/profile_settings_sheet.dart';
part '../widgets/profile_overview_widgets.dart';
part '../widgets/profile_growth_widgets.dart';

/// Profile page for residency progress, saved medical content, and settings.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class MementoProfilePage extends StatelessWidget {
  const MementoProfilePage({
    required this.localeController,
    required this.themeController,
    required this.authController,
    required this.mealReminderController,
    required this.onReturnHome,
    super.key,
  });

  final MementoLocaleController localeController;
  final MementoThemeController themeController;
  final MementoAuthController authController;
  final MealReminderController mealReminderController;
  final VoidCallback onReturnHome;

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
                      settingsTooltip: l10n.settingsTooltip,
                      mealReminderController: mealReminderController,
                      onSettingsPressed: () => _openSettings(context),
                    ),
                    const SizedBox(height: 22),
                    ValueListenableBuilder(
                      valueListenable: authController,
                      builder: (context, session, child) {
                        final displayName = session.authenticated
                            ? session.displayName.trim()
                            : '';

                        return _ProfileHeroCard(
                          badgeLabel: l10n.mingmingOnDuty,
                          title: l10n.profileHeroTitle(
                            displayName.isEmpty
                                ? l10n.profileGuestName
                                : displayName,
                          ),
                          description: l10n.profileHeroDescription,
                          buttonLabel: l10n.profileEditStudyArchive,
                          companionLabel: l10n.profileCompanion,
                          onEditPressed: () => _showMessage(
                            context,
                            l10n.profileArchiveUpdatedMessage,
                          ),
                        );
                      },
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
                builder: (context) => MementoLoginPage(
                  authController: authController,
                  onLoggedOut: onReturnHome,
                ),
              ),
            );
          },
        );
      },
    );
  }

  void _showMessage(BuildContext context, String message) {
    MementoAuthFeedback.info(context, message);
  }
}
