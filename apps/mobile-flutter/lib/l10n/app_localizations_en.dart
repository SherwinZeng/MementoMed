// ignore: unused_import
import 'package:intl/intl.dart' as intl;
import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for English (`en`).
class AppLocalizationsEn extends AppLocalizations {
  AppLocalizationsEn([String locale = 'en']) : super(locale);

  @override
  String get appTitle => 'Memento Med';

  @override
  String get brandLockup => 'MementoMed · Mingming';

  @override
  String get homeHeadline => 'Medical Growth Assistant';

  @override
  String get homeSubtitle => 'Medical English, cases, and residency tools';

  @override
  String get notificationsTooltip => 'Notifications';

  @override
  String get mingmingOnDuty => 'Mingming on duty';

  @override
  String get dailyFocusTitle => 'Break clinical study into steps';

  @override
  String get dailyFocusDescription =>
      'Flashcards, clinical cases, and residency tasks stay in clear modules. Home shows only today\'s priorities.';

  @override
  String get dailyFocusCompanion => 'Clinical buddy';

  @override
  String get startTodayTask => 'Start Today';

  @override
  String get dueReviewCards => 'Review cards';

  @override
  String get clinicalPracticeCases => 'Clinical cases';

  @override
  String get residencyTodo => 'Residency tasks';

  @override
  String get featureSectionTitle => 'Features';

  @override
  String get more => 'More';

  @override
  String get mingmingReminderTitle => 'Mingming Reminders';

  @override
  String get todayFirst => 'Today First';

  @override
  String get navHome => 'Home';

  @override
  String get navLearning => 'Learning';

  @override
  String get navClinical => 'Clinical';

  @override
  String get navResidency => 'Residency';

  @override
  String get navProfile => 'Profile';

  @override
  String get learningPageTitle => 'Learning';

  @override
  String get learningPageSubtitle =>
      'Medical English flashcards, department libraries, abbreviations, and compound terms.';

  @override
  String learningHeroTitle(int count) {
    return '$count cards due today';
  }

  @override
  String get learningHeroDescription =>
      'Mingming schedules reviews by memory curve and puts terms back into clinical context.';

  @override
  String get learningEstimatedMinutes => 'Est. minutes';

  @override
  String get learningCurrentAlgorithm => 'Algorithm';

  @override
  String get learningDepartmentSectionTitle => 'Department Libraries';

  @override
  String get learningFiveDepartments => 'Five departments';

  @override
  String get learningSpecialtySectionTitle => 'Specialty Tracks';

  @override
  String get learningMemoryCurve => 'Memory Curve';

  @override
  String get learningCardPreviewSectionTitle => 'Card Preview';

  @override
  String get learningMingmingNote => 'Mingming Says';

  @override
  String get learningCompoundTerm => 'Compound';

  @override
  String get learningSingleTerm => 'Single term';

  @override
  String get learningAlgorithmTooltip => 'View available memory algorithms';

  @override
  String get learningAlgorithmSheetTitle => 'Available memory algorithms';

  @override
  String get learningAlgorithmSheetDescription =>
      'Choose from the review scheduling policies currently supported by the medical education service.';

  @override
  String get learningAlgorithmLoading => 'Preparing memory algorithms';

  @override
  String get learningAlgorithmBackendUnavailable =>
      'Memory algorithms are temporarily unavailable. Try again later.';

  @override
  String get clinicalPageTitle => 'Clinical';

  @override
  String get clinicalPageSubtitle =>
      'Case reasoning, lab imaging, and drug calculations sit on one training path.';

  @override
  String get clinicalHeroBadge => 'Clinical reasoning';

  @override
  String get clinicalHeroTitle =>
      'Judge severity first, then choose the next step';

  @override
  String get clinicalHeroDescription =>
      'Finished cases flow into the mistake book and recommend linked flashcards.';

  @override
  String get clinicalTodayCases => 'Cases';

  @override
  String get clinicalAccuracy => 'Accuracy';

  @override
  String get clinicalAverageMinutes => 'Avg. min';

  @override
  String get clinicalTrackSectionTitle => 'Training Tracks';

  @override
  String get clinicalReasoningMap => 'Reasoning Map';

  @override
  String get clinicalCaseQueueSectionTitle => 'Today\'s Cases';

  @override
  String get residencyPageTitle => 'Residency';

  @override
  String get residencyPageSubtitle =>
      'Handoff, records, rescue flows, and rotation exams become reusable tools.';

  @override
  String get residencyHeroTitle => 'Make today\'s duty work clear';

  @override
  String residencyHeroDescription(int count) {
    return '$count residency tasks remain. Mingming prioritizes handoff and exam review.';
  }

  @override
  String get residencyOpenChecklist => 'Open Checklist';

  @override
  String get residencyToolkitSectionTitle => 'Residency Tools';

  @override
  String get residencyPocketTools => 'Pocket Tools';

  @override
  String get residencyChecklistSectionTitle => 'Duty Checklist';

  @override
  String get themeTooltip => 'Switch theme';

  @override
  String get settingsTooltip => 'Settings';

  @override
  String get profileTitle => 'Profile';

  @override
  String get profileModeBadge => 'Chief Mode';

  @override
  String get profileHeroTitle => 'Lin, keep your rhythm today';

  @override
  String get profileHeroDescription =>
      'Week 3 of internal medicine rotation. Today\'s reviews, clinical cases, and handoff tasks are ready.';

  @override
  String get profileEditStudyArchive => 'Edit Profile';

  @override
  String get profileCompanion => 'Residency buddy';

  @override
  String get profileCumulativeDays => 'Total days';

  @override
  String get profileMasteredVocabulary => 'Terms mastered';

  @override
  String get profileMistakeReview => 'Mistake review';

  @override
  String get rotationProgressTitle => 'Rotation Progress';

  @override
  String get rotationStageLabel => 'Internal Medicine · Week 3';

  @override
  String get rotationCardTitle => 'Internal Medicine Residency Stage';

  @override
  String get rotationProgressSubtitle =>
      'This stage is 66% complete. Remaining focus: medical records, discharge exam bank, and night-shift handoff.';

  @override
  String get rotationCasePractice => 'Case writing';

  @override
  String get rotationDutyChecklist => 'Duty checklist';

  @override
  String get rotationVocabularyMastery => 'Term mastery';

  @override
  String get profileContentTitle => 'My Content';

  @override
  String get learningSettlement => 'Learning Archive';

  @override
  String get favoritesTitle => 'Favorites';

  @override
  String get favoritesSubtitle =>
      'Flashcards, clinical cases, emergency pocket cards';

  @override
  String get mistakeBookTitle => 'Mistake Book';

  @override
  String get mistakeBookSubtitle =>
      'Weak points in clinical cases and medical English';

  @override
  String get reviewPlanTitle => 'Review Plan';

  @override
  String get reviewPlanSubtitle =>
      'FSRS schedule, daily reminders, weak departments first';

  @override
  String get graduationExamRecordTitle => 'Rotation Exam Records';

  @override
  String get graduationExamRecordSubtitle =>
      'Question bank progress, score trends, mentor feedback';

  @override
  String get today => 'Today';

  @override
  String get residency => 'Residency';

  @override
  String get mingmingAdviceTitle => 'Mingming Advice';

  @override
  String get nextStep => 'Next';

  @override
  String get profileAdviceBody =>
      'Finish the handoff checklist first tonight, then review 6 missed questions';

  @override
  String get settingsTitle => 'Settings';

  @override
  String get loginUserName => 'Chief Mingming';

  @override
  String get loginStatusDescription =>
      'Signed in. Study data will sync to your medical growth profile.';

  @override
  String get loginGuestName => 'Signed out';

  @override
  String get loginSignedOutDescription =>
      'Sign in to sync flashcards, clinical practice, and residency progress.';

  @override
  String get loginAvatarTooltip => 'View account security';

  @override
  String get accountSecurityPageTitle => 'Account Security';

  @override
  String get accountSecurityPageDescription =>
      'Manage your login method, phone number, and current device.';

  @override
  String get loginSignInPageTitle => 'Sign In To Memento Med';

  @override
  String get loginSignInPageDescription =>
      'Sync flashcards, clinical practice, and residency progress after signing in.';

  @override
  String get loginPageTitle => 'Login Information';

  @override
  String get loginPageDescription =>
      'View the current account, provider binding, tokens, and device session.';

  @override
  String loginSignedInWithProvider(String provider) {
    return 'Signed in with $provider';
  }

  @override
  String get loginAccountSectionTitle => 'Account Information';

  @override
  String get loginAccountStatusLabel => 'Account status';

  @override
  String get loginAccountNormal => 'Normal';

  @override
  String get loginRecentLoginLabel => 'Recent login';

  @override
  String get loginNotSignedIn => 'Signed out';

  @override
  String get loginNotAvailable => 'Not available';

  @override
  String get loginMethodPanelTitle => 'Choose a login method';

  @override
  String get loginMethodPanelSubtitle =>
      'Mingming will sync study records, security settings, and multi-device progress to your account.';

  @override
  String get loginAppleProviderName => 'Apple';

  @override
  String get loginWechatProviderName => 'WeChat';

  @override
  String get loginAlipayProviderName => 'Alipay';

  @override
  String get loginPhoneProviderName => 'Phone';

  @override
  String get loginAppleButton => 'Continue with Apple';

  @override
  String get loginWechatButton => 'Continue with WeChat';

  @override
  String get loginAlipayButton => 'Continue with Alipay';

  @override
  String get loginPhoneCodeSectionTitle => 'Phone verification';

  @override
  String get loginPhoneNumberLabel => 'Phone number';

  @override
  String get loginVerificationCodeLabel => 'Verification code';

  @override
  String get loginSendCodeButton => 'Send code';

  @override
  String get loginSlideVerifyTitle => 'Slide verification';

  @override
  String get loginSlideVerifySubtitle =>
      'Drag the slider to verify, then Mingming will send an SMS code.';

  @override
  String get loginSlideVerifyButton => 'Slide to send code';

  @override
  String get loginSlideVerificationFailed =>
      'Complete slide verification first.';

  @override
  String loginSmsCodeDebugHint(String code) {
    return 'Verification code sent. Development code: $code';
  }

  @override
  String get loginPhoneLoginButton => 'Sign in with phone';

  @override
  String get loginPhoneRequired => 'Enter your phone number first.';

  @override
  String get loginVerificationCodeRequired =>
      'Enter the verification code first.';

  @override
  String get loginVerificationCodeSent => 'Verification code sent.';

  @override
  String get loginAgreementText =>
      'By signing in, you agree to the Terms of Service and Privacy Policy.';

  @override
  String get loginLoggingIn => 'Signing in';

  @override
  String get loginSucceeded => 'Signed in.';

  @override
  String get loginFailedMessage =>
      'Sign-in did not complete. Check your connection and try again.';

  @override
  String get loginCodeSendFailedMessage =>
      'The verification code could not be sent. Try again later.';

  @override
  String get loginProviderSectionTitle => 'Provider Login';

  @override
  String get loginProviderLabel => 'Provider';

  @override
  String get loginEnvironmentLabel => 'Environment';

  @override
  String get loginProviderBoundLabel => 'Binding';

  @override
  String get loginEnabled => 'Enabled';

  @override
  String get loginDisabled => 'Disabled';

  @override
  String get loginPhoneNotBound => 'Not bound';

  @override
  String get loginSecuritySectionTitle => 'Security Settings';

  @override
  String get loginCurrentDeviceLabel => 'Login device';

  @override
  String get loginCurrentDeviceValue => 'Current device';

  @override
  String get loginBindPhoneActionTitle => 'Bind phone number';

  @override
  String get loginBindPhoneActionSubtitle =>
      'Used for SMS login, account recovery, and security verification.';

  @override
  String get loginManageDevicesActionTitle => 'Manage login devices';

  @override
  String get loginManageDevicesActionSubtitle =>
      'View the current device. Forced logout and trusted devices will come later.';

  @override
  String get loginDeveloperSectionTitle => 'Developer Information';

  @override
  String get loginDeveloperSectionDescription =>
      'Only shown in debug mode for login API integration.';

  @override
  String get loginSecurityFeaturePreparingMessage =>
      'This security feature is being prepared.';

  @override
  String get loginTokenSectionTitle => 'Token Status';

  @override
  String get loginTokenTypeLabel => 'Token type';

  @override
  String get loginAccessTokenLabel => 'Access token';

  @override
  String get loginAccessTokenExpireLabel => 'Access expires';

  @override
  String get loginRefreshTokenLabel => 'Refresh token';

  @override
  String get loginRefreshTokenExpireLabel => 'Refresh expires';

  @override
  String get loginDeviceSectionTitle => 'Device Session';

  @override
  String get loginClientTypeLabel => 'Client';

  @override
  String get loginDeviceNameLabel => 'Device name';

  @override
  String get loginDeviceIdLabel => 'Device ID';

  @override
  String get loginTrustedDeviceLabel => 'Trusted device';

  @override
  String get loginPrivacySectionTitle => 'Privacy Boundary';

  @override
  String get loginPhoneBoundLabel => 'Phone';

  @override
  String get loginPublicUserIdLabel => 'Public user ID';

  @override
  String get loginBackendEndpointLabel => 'API source';

  @override
  String get loginLogoutButton => 'Log Out';

  @override
  String get loginLogoutPreparingMessage => 'Signing out.';

  @override
  String get loginLogoutSucceededMessage => 'Signed out.';

  @override
  String get loginAuthenticated => 'Signed in';

  @override
  String get loginUnauthenticated => 'Signed out';

  @override
  String loginLastLoginLabel(String dateTime) {
    return 'Last login $dateTime';
  }

  @override
  String get settingsDescription =>
      'Theme and language follow the system by default, and you can pin them here for your study habits.';

  @override
  String get themeSettingTitle => 'Theme';

  @override
  String get preferenceSystem => 'System';

  @override
  String get themeLight => 'Light';

  @override
  String get themeDark => 'Dark';

  @override
  String get languageSettingTitle => 'Language';

  @override
  String get languageChinese => '中文';

  @override
  String get languageEnglish => 'English';

  @override
  String get languageEnglishPreparingMessage =>
      'Mingming is still learning the English interface. Please continue in Chinese for now.';

  @override
  String get notificationScheduleMessage =>
      'Today\'s reminders are being organized.';

  @override
  String get profileNotificationMessage =>
      'Today\'s review reminders will appear here.';

  @override
  String get todayTaskStartedMessage => 'Today\'s study task is ready.';

  @override
  String get profileArchiveUpdatedMessage =>
      'Study profile editing is being prepared.';

  @override
  String get moreFeaturesMessage => 'More study tools are being prepared.';

  @override
  String get todayPriorityFilteredMessage =>
      'Today\'s priorities are filtered.';

  @override
  String moduleComingSoonMessage(String moduleName) {
    return '$moduleName is being prepared.';
  }

  @override
  String reminderPreparingMessage(String reminderTitle) {
    return '$reminderTitle has been noted.';
  }

  @override
  String navigationComingSoonMessage(String moduleName) {
    return '$moduleName is being prepared.';
  }

  @override
  String profileItemSelected(String itemTitle) {
    return '$itemTitle is being prepared.';
  }
}
