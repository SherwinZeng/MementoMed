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
  String get launchMingmingTitle => 'Mingming is here';

  @override
  String get launchMingmingSubtitle =>
      'Preparing today\'s cards, department focus, and review rhythm.';

  @override
  String get launchMingmingLoading => 'Mingming is organizing today\'s deck';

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
  String get navCalendar => 'Calendar';

  @override
  String get navClinical => 'Clinical';

  @override
  String get navResidency => 'Residency';

  @override
  String get navProfile => 'Profile';

  @override
  String get learningPageTitle => 'Learning Center';

  @override
  String get learningPageSubtitle =>
      'Flashcards, department libraries, case reasoning, and medical calculations share one training path.';

  @override
  String learningHeroTitle(int count) {
    return '$count cards due today';
  }

  @override
  String get learningHeroDescription =>
      'Mingming schedules reviews by memory curve and puts terms back into clinical context.';

  @override
  String get learningStartButton => 'Start Learning';

  @override
  String get learningEstimatedMinutes => 'Est. minutes';

  @override
  String get learningCurrentAlgorithm => 'Algorithm';

  @override
  String get learningClinicalBridgeTitle =>
      'Mingming connects cards with clinical practice';

  @override
  String get learningClinicalBridgeDescription =>
      'Learn the terms first, then use them in cases and lab reports so study stays connected.';

  @override
  String get learningClinicalTodayCases => 'Cases';

  @override
  String get learningClinicalAccuracy => 'Accuracy';

  @override
  String get learningClinicalAverageMinutes => 'Avg. min';

  @override
  String get learningClinicalSectionTitle => 'Clinical Training';

  @override
  String get learningClinicalActionLabel => 'Learning Center';

  @override
  String get learningClinicalCaseQueueTitle => 'Today\'s Cases';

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
  String departmentVocabularyLoadedCount(int count) {
    return '$count terms loaded';
  }

  @override
  String get departmentVocabularyTotal => 'Total';

  @override
  String get departmentVocabularyLoaded => 'Loaded';

  @override
  String get departmentVocabularyBatch => 'Per batch';

  @override
  String get departmentVocabularyDue => 'Due';

  @override
  String get departmentVocabularyMastery => 'Mastery';

  @override
  String get departmentVocabularyLoadFailed =>
      'Vocabulary is temporarily unavailable. Try again later.';

  @override
  String get departmentVocabularyEmpty =>
      'No vocabulary is available for this department yet.';

  @override
  String get departmentVocabularyLoadingMore => 'Loading more terms';

  @override
  String get departmentVocabularyNoMore => 'All terms loaded';

  @override
  String get departmentVocabularyNoPronunciation => 'No pronunciation yet';

  @override
  String get departmentVocabularyNoDefinition => 'No definition yet';

  @override
  String get departmentVocabularyEntryNumber => 'Entry number';

  @override
  String get departmentVocabularyTranslation => 'Chinese translation';

  @override
  String get departmentVocabularyDefinition => 'Chinese definition';

  @override
  String get departmentVocabularyAlias => 'Abbreviation / aliases';

  @override
  String get departmentVocabularyPronunciation => 'Pronunciation';

  @override
  String get departmentVocabularyDepartment => 'Department';

  @override
  String get departmentVocabularyDepartmentEnglish => 'Department (English)';

  @override
  String get departmentVocabularySystem => 'System';

  @override
  String get departmentVocabularyType => 'Type';

  @override
  String get departmentVocabularyDifferentiation => 'Differentiation';

  @override
  String get departmentVocabularyClinicalExample => 'Clinical example';

  @override
  String get departmentVocabularyClinicalExampleTranslation =>
      'Example translation';

  @override
  String get departmentVocabularyKeyPoints => 'Key values / interpretation';

  @override
  String get departmentVocabularyClinicalTip => 'Clinical tip';

  @override
  String get departmentVocabularySource => 'Source';

  @override
  String get departmentVocabularyExpand => 'Show complete entry';

  @override
  String get departmentVocabularyCollapse => 'Hide complete entry';

  @override
  String learningDepartmentCount(int count) {
    return '$count departments';
  }

  @override
  String get learningShowAllDepartments => 'View all departments';

  @override
  String get learningCollapseDepartments => 'Collapse departments';

  @override
  String learningDepartmentTerms(int count) {
    return '$count terms';
  }

  @override
  String get learningPlanSetupTitle => 'Set Study Plan';

  @override
  String get learningPlanSetupSubtitle =>
      'Set departments and daily new terms once. Mingming will reuse them for future study.';

  @override
  String get learningPlanSetupMingmingTip =>
      'Choose your long-term departments and daily new-term count. Later the backend will generate tasks from this plan.';

  @override
  String get learningPlanDepartmentTitle => 'Choose departments';

  @override
  String get learningPlanDepartmentDescription =>
      'These departments become your long-term study range. Later you can adjust them in your doctor profile.';

  @override
  String get learningPlanSelectDepartmentBeforeSave =>
      'Choose departments first';

  @override
  String get learningPlanDailyNewCardsTitle => 'New terms per day';

  @override
  String get learningPlanDailyNewCardsDescription =>
      'Scroll like a vocabulary app to choose the amount. The default is 50 new terms per day.';

  @override
  String get learningPlanSetupSaveButton => 'Save Study Plan';

  @override
  String get studySessionTitle => 'Today\'s Study';

  @override
  String get studySessionSubtitle =>
      'Mingming builds today\'s deck from your study plan.';

  @override
  String studySessionSelectedDepartmentCount(int count) {
    return '$count departments selected';
  }

  @override
  String studySessionSelectedDailyNewCards(int count) {
    return 'Daily new terms: $count';
  }

  @override
  String studySessionPlanNewCards(int count) {
    return '$count new terms/day';
  }

  @override
  String studySessionDailyNewCardsDefault(int count) {
    return 'Default $count/day';
  }

  @override
  String get studySessionDailyNewCardsPickerHint =>
      'Scroll to choose the daily new-term count';

  @override
  String studySessionPickerNewCardsItem(int count) {
    return '$count';
  }

  @override
  String studySessionEstimatedStudyMinutes(int count) {
    return 'About $count min';
  }

  @override
  String get studySessionTodayDeck => 'Today\'s deck';

  @override
  String get studySessionReviewMingmingTip =>
      'Listen first, notice the English structure, then anchor it with the Chinese meaning.';

  @override
  String get studySessionLoadingTitle => 'Mingming is preparing today\'s deck';

  @override
  String get studySessionLoadingDescription =>
      'Reviews, new terms, and department weights are coming together for this session.';

  @override
  String get studySessionLoadFailedTitle => 'Mingming could not load the deck';

  @override
  String get studySessionLoadFailedDescription =>
      'Your study records are safe. Check the network and try again.';

  @override
  String get studySessionRetry => 'Reconnect';

  @override
  String get studySessionSyncSynced => 'Progress saved';

  @override
  String studySessionSyncQueued(int count) {
    return '$count saved locally';
  }

  @override
  String get studySessionSyncing => 'Syncing';

  @override
  String get studySessionSyncProcessing => 'Mingming is scheduling reviews';

  @override
  String get studySessionSyncOffline => 'Offline, answers are safe';

  @override
  String get studySessionSyncAttention =>
      'Answers are safe, waiting for service';

  @override
  String get studySessionCoachAgain =>
      'That\'s okay. Mingming will bring this term back sooner.';

  @override
  String get studySessionCoachHard =>
      'A little familiarity is progress. Mingming will reinforce it again.';

  @override
  String get studySessionCoachGood =>
      'Got it. Mingming added it to your memory curve.';

  @override
  String get studySessionReviewCard => 'Due review';

  @override
  String get studySessionNewCard => 'New today';

  @override
  String get studySessionClinicalLink => 'Mingming\'s clinical link';

  @override
  String get studySessionPronunciationTooltip => 'Play pronunciation';

  @override
  String get studySessionPronunciationComingSoon =>
      'Pronunciation is coming soon';

  @override
  String studySessionProgress(int current, int total) {
    return 'Card $current of $total';
  }

  @override
  String get studySessionKnow => 'Know';

  @override
  String get studySessionUnsure => 'Unsure';

  @override
  String get studySessionForget => 'Forgot';

  @override
  String get studySessionFinishedTitle => 'This set is done';

  @override
  String get studySessionFinishedDescription =>
      'Your answers are with Mingming while the memory curve finishes in the background.';

  @override
  String get studySessionReturnToLearning => 'Back to Learning';

  @override
  String get studySessionRestartSelection => 'Practice again';

  @override
  String get authenticationRequiredTitle => 'Mingming does not know you yet';

  @override
  String get authenticationRequiredDescription =>
      'Sign in so Mingming can load protected learning content and sync your progress.';

  @override
  String get authenticationRequiredAction => 'Sign in';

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
  String get calendarPageTitle => 'Calendar Todos';

  @override
  String get calendarPageSubtitle =>
      'Flashcards, clinical cases, residency checklists, and review reminders sit in today\'s rhythm.';

  @override
  String get calendarMingmingBadge => 'Mingming Schedule';

  @override
  String calendarHeroTitle(int count) {
    return '$count tasks left today';
  }

  @override
  String get calendarHeroDescription =>
      'Mingming sorts reminders by load and priority so the most important work comes first.';

  @override
  String get calendarTodayTotal => 'Total';

  @override
  String get calendarCompleted => 'Done';

  @override
  String get calendarPending => 'Pending';

  @override
  String get calendarTodoSectionTitle => 'Today\'s Todos';

  @override
  String get calendarMingmingFocusTitle => 'Mingming Suggests';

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
  String get profileGuestName => 'Learner';

  @override
  String profileHeroTitle(String displayName) {
    return '$displayName,\nkeep your rhythm today';
  }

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
  String get avatarChangeTooltip => 'Change avatar';

  @override
  String get avatarPageTitle => 'Change Avatar';

  @override
  String get avatarPageDescription =>
      'Choose a clear, recognizable photo for your learning profile.';

  @override
  String get avatarMingmingMessage =>
      'Choose a photo and Mingming will upload it. Your account security page updates automatically.';

  @override
  String get avatarPreviewTitle => 'Your New Avatar';

  @override
  String get avatarGalleryButton => 'Choose Photo';

  @override
  String get avatarCameraButton => 'Take Photo';

  @override
  String get avatarUploadButton => 'Save Avatar';

  @override
  String get avatarUploading => 'Uploading';

  @override
  String get avatarFormatHint => 'JPG, PNG, or WEBP up to 5 MB';

  @override
  String get avatarTooLargeMessage =>
      'This image is larger than 5 MB. Choose another one.';

  @override
  String get avatarSelectionFailedMessage =>
      'The image could not be read. Check photo or camera permissions.';

  @override
  String get avatarUploadSucceededMessage => 'Your new avatar has been saved.';

  @override
  String get avatarUploadFailedMessage =>
      'The avatar could not be uploaded. Try again later.';

  @override
  String get mingmingAccountCompanionTitle => 'Mingming Is Here';

  @override
  String get mingmingLoginMessage =>
      'Choose a convenient sign-in method to securely sync flashcards, clinical practice, and residency progress.';

  @override
  String get mingmingAccountSecurityMessage =>
      'Manage your avatar and linked sign-in methods here. Mingming will keep your learning profile together.';

  @override
  String get accountSecurityPageTitle => 'Account Security';

  @override
  String get accountSecurityPageDescription =>
      'Manage your login method, phone number, and current device.';

  @override
  String get personalProfileSectionTitle => 'Personal Profile';

  @override
  String get personalProfileSectionDescription =>
      'Nickname, clinical training stage, and primary department';

  @override
  String get personalProfileIncomplete => 'Not completed';

  @override
  String get personalProfileEditAction => 'Edit profile';

  @override
  String get personalProfilePageTitle => 'Edit Personal Profile';

  @override
  String get personalProfilePageDescription =>
      'This information helps Mingming tailor flashcards, clinical cases, and review guidance.';

  @override
  String get personalProfileMingmingTitle =>
      'Mingming Learns Your Study Rhythm';

  @override
  String get personalProfileMingmingMessage =>
      'Choose your current stage and primary department so future content can match your medical learning direction.';

  @override
  String get personalProfileNicknameLabel => 'Nickname';

  @override
  String get personalProfileNicknameHint => 'How should Mingming address you?';

  @override
  String get personalProfileNicknameRequired => 'Enter a nickname';

  @override
  String get personalProfileNicknameTooLong =>
      'The nickname cannot exceed 40 characters';

  @override
  String get personalProfileTrainingStageLabel => 'Clinical training stage';

  @override
  String get personalProfileDepartmentLabel => 'Primary medical department';

  @override
  String get personalProfileSelectionHint => 'Choose an option';

  @override
  String get personalProfileSelectionRequired => 'Choose an option';

  @override
  String get personalProfilePrivacyNote =>
      'Used only to personalize learning. We do not collect your legal name, birthday, gender, or hospital.';

  @override
  String get personalProfileSaveButton => 'Save Personal Profile';

  @override
  String get personalProfileSaving => 'Saving';

  @override
  String get personalProfileSaveSuccess =>
      'Your personal profile has been updated.';

  @override
  String get personalProfileSaveFailed =>
      'Your personal profile could not be saved. Try again later.';

  @override
  String get clinicalTrainingStageMedicalStudent => 'Medical student';

  @override
  String get clinicalTrainingStageClinicalIntern => 'Clinical intern';

  @override
  String get clinicalTrainingStageResidentPhysician => 'Resident physician';

  @override
  String get clinicalTrainingStagePracticingClinician => 'Practicing clinician';

  @override
  String get medicalDepartmentCardiovascularMedicine =>
      'Cardiovascular medicine';

  @override
  String get medicalDepartmentNeurology => 'Neurology';

  @override
  String get medicalDepartmentLaboratoryMedicine => 'Laboratory medicine';

  @override
  String get medicalDepartmentMedicalImaging => 'Medical imaging';

  @override
  String get medicalDepartmentObstetricsGynecology =>
      'Obstetrics and gynecology';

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
  String get loginQqProviderName => 'QQ';

  @override
  String get loginAppleButton => 'Continue with Apple';

  @override
  String get loginWechatButton => 'Continue with WeChat';

  @override
  String get loginAlipayButton => 'Continue with Alipay';

  @override
  String get loginQqButton => 'Continue with QQ';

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
  String get loginCompletePhoneBindingButton => 'Verify and link phone';

  @override
  String loginPhoneBindingRequiredMessage(String provider) {
    return 'Verify your phone before using $provider for the first time.';
  }

  @override
  String loginPhoneBindingBanner(String provider) {
    return 'Linking $provider. Verification will connect it to your Memento Med account.';
  }

  @override
  String get socialPhoneBindingPageTitle => 'Link phone number';

  @override
  String socialPhoneBindingPageDescription(String provider) {
    return '$provider verification is complete. Verify your phone to continue to your Memento Med account.';
  }

  @override
  String get socialPhoneBindingCompanionTitle => 'Mingming keeps one account';

  @override
  String socialPhoneBindingCompanionMessage(String provider) {
    return 'Your phone confirms account ownership. After verification, $provider becomes another sign-in method for this account.';
  }

  @override
  String socialPhoneBindingVerifiedProvider(String provider) {
    return '$provider identity verified';
  }

  @override
  String socialPhoneBindingExpiresIn(int minutes) {
    return 'Complete phone verification within $minutes minutes.';
  }

  @override
  String get socialPhoneBindingSubmitting => 'Linking';

  @override
  String socialPhoneBindingExpiredMessage(String provider) {
    return 'Your $provider authorization expired. Sign in again before linking your phone.';
  }

  @override
  String get loginPhoneRequired => 'Enter your phone number first.';

  @override
  String get loginPhoneInvalidMessage =>
      'Check the phone number and enter it again.';

  @override
  String get loginVerificationCodeRequired =>
      'Enter the verification code first.';

  @override
  String get loginVerificationCodeInvalidMessage =>
      'The verification code is incorrect or expired. Request a new code.';

  @override
  String get loginVerificationCodeSent => 'Verification code sent.';

  @override
  String get loginSmsTooFrequentMessage =>
      'Too many verification codes were requested. Try again shortly.';

  @override
  String get loginServiceUnavailableMessage =>
      'Sign-in is temporarily unavailable. Try again later.';

  @override
  String get appleAccountAuthenticationFailedMessage =>
      'Apple could not verify the account. Check the Apple ID, password, or two-factor authentication and try again.';

  @override
  String get appleAuthorizationResponseInvalidMessage =>
      'Apple returned invalid sign-in information. Start Apple sign-in again.';

  @override
  String get appleAuthorizationSystemFailedMessage =>
      'The system did not complete Apple sign-in. Return and try again.';

  @override
  String get appleAuthorizationServiceUnavailableMessage =>
      'Apple sign-in is temporarily unavailable. Try again later.';

  @override
  String get appleAuthorizationExpiredMessage =>
      'The Apple sign-in credential expired. Authorize again.';

  @override
  String get loginAccountConflictMessage =>
      'This sign-in method belongs to another account. Use a different method or contact support.';

  @override
  String oauthLoginFailedMessage(String provider) {
    return '$provider sign-in did not complete. Try again.';
  }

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
  String get loginBindingSectionTitle => 'Linked Accounts';

  @override
  String get loginBindingSectionDescription =>
      'Link more sign-in methods so account recovery stays easy when devices or phone numbers change.';

  @override
  String get loginBoundStatus => 'Linked';

  @override
  String get loginBindAction => 'Link';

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
      'Review signed-in devices and sign out devices you no longer use.';

  @override
  String get deviceManagementTitle => 'Login Devices';

  @override
  String get deviceManagementDescription =>
      'Only a trusted device can view and manage account login devices.';

  @override
  String get deviceManagementMingmingTitle =>
      'Mingming protects your learning profile';

  @override
  String get deviceManagementMingmingMessage =>
      'Only device names and activity times are shown. Sign out any device you do not recognize.';

  @override
  String get deviceTrustPromptTitle => 'Verify this device first';

  @override
  String get deviceTrustPromptMessage =>
      'This device is not trusted yet. Mingming needs to verify the phone linked to your account before opening device management.';

  @override
  String get deviceTrustPromptAction => 'Verify now';

  @override
  String get deviceTrustLater => 'Not now';

  @override
  String get deviceTrustPageTitle => 'Verify Current Device';

  @override
  String get deviceTrustMingmingTitle => 'Mingming guides the security check';

  @override
  String get deviceTrustMingmingMessage =>
      'Complete the slide challenge and a code will be sent to your linked phone. Mingming does not read hardware serial numbers.';

  @override
  String get deviceTrustCodeLabel => 'SMS verification code';

  @override
  String get deviceTrustSendCode => 'Slide to verify and send';

  @override
  String get deviceTrustVerifyAction => 'Verify and trust this device';

  @override
  String deviceTrustCodeSent(String maskedPhone) {
    return 'A verification code was sent to $maskedPhone';
  }

  @override
  String deviceTrustDebugCode(String code) {
    return 'Development code: $code';
  }

  @override
  String get deviceTrustSuccess => 'This device is now trusted.';

  @override
  String get deviceTrustFailure =>
      'Device verification did not complete. Try again later.';

  @override
  String get deviceListCurrent => 'Current device';

  @override
  String get deviceListTrusted => 'Trusted';

  @override
  String get deviceListUntrusted => 'Not trusted';

  @override
  String deviceLastActive(String dateTime) {
    return 'Last active: $dateTime';
  }

  @override
  String deviceFirstSeen(String dateTime) {
    return 'First login: $dateTime';
  }

  @override
  String get deviceRemoteLogout => 'Sign out device';

  @override
  String get deviceRemoteLogoutTitle => 'Sign out this device?';

  @override
  String deviceRemoteLogoutMessage(String deviceName) {
    return 'Access and refresh tokens for $deviceName will stop working immediately. It must verify again before becoming trusted after its next login.';
  }

  @override
  String get deviceCancel => 'Cancel';

  @override
  String get deviceConfirm => 'Sign out';

  @override
  String get deviceRemoteLogoutSuccess => 'The device has been signed out.';

  @override
  String get deviceLoadFailed =>
      'Login devices could not be loaded. Try again later.';

  @override
  String get deviceEmpty => 'There are no other active devices.';

  @override
  String get deviceSessionEnded =>
      'This device\'s login session has ended. Sign in again.';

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
  String get notificationAllowedTooltip => 'Notifications enabled';

  @override
  String get notificationDeniedTooltip => 'Notifications disabled';

  @override
  String get notificationSheetEnabledTitle => 'Mingming reminders are on';

  @override
  String get notificationSheetEnabledDescription =>
      'Mingming will remind you to eat every day at 07:30, 11:30, and 17:30.';

  @override
  String get notificationSheetDisabledTitle => 'Let Mingming remind you to eat';

  @override
  String get notificationSheetDisabledDescription =>
      'Enable notifications for reminders at each mealtime. You can turn them off in system settings at any time.';

  @override
  String get notificationPermissionDeniedTitle => 'Notifications are still off';

  @override
  String get notificationMealReminderTitle => 'A reminder from Mingming';

  @override
  String get notificationMealReminderBody =>
      'Even on a busy day, remember to eat.';

  @override
  String get notificationScheduleTitle => 'Daily reminder times';

  @override
  String get notificationAllowAction => 'Allow notifications';

  @override
  String get notificationOpenSettingsAction => 'Open system settings';

  @override
  String get notificationDoneAction => 'Done';

  @override
  String get notificationPermissionGrantedMessage =>
      'Notifications are on. Mingming will remind you at mealtimes.';

  @override
  String get notificationPermissionErrorMessage =>
      'Notification settings are temporarily unavailable. Please try again later.';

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

  @override
  String accountSocialBindTitle(String providerName) {
    return 'Bind $providerName';
  }

  @override
  String accountSocialRebindTitle(String providerName) {
    return 'Replace $providerName';
  }

  @override
  String get accountSocialMingmingTitle => 'Mingming protects your account';

  @override
  String accountSocialMingmingBindMessage(String providerName) {
    return 'Authorize $providerName, then verify your current phone. It will become a new sign-in method for this Memento Med account.';
  }

  @override
  String accountSocialMingmingRebindMessage(String providerName) {
    return 'Authorize the new $providerName account, then verify your current phone. Your existing sign-in method stays unchanged until verification succeeds.';
  }

  @override
  String get accountSocialAuthorizationStep => 'Authorization';

  @override
  String get accountSocialPhoneVerificationStep => 'Phone verification';

  @override
  String get accountSocialAuthorizationTitle => 'Authorize provider account';

  @override
  String accountSocialAuthorizationDescription(String providerName) {
    return 'OAuth2 authorization with $providerName does not change your binding until phone verification succeeds.';
  }

  @override
  String accountSocialAuthorizationCompleted(String providerName) {
    return '$providerName authorization is complete. Verify your current phone to continue.';
  }

  @override
  String accountSocialAuthorizeAction(String providerName) {
    return 'Authorize $providerName';
  }

  @override
  String accountSocialAuthorizeAnotherAction(String providerName) {
    return 'Authorize another $providerName account';
  }

  @override
  String get accountSocialPhoneVerificationTitle => 'Verify current phone';

  @override
  String get accountSocialPhoneVerificationDescription =>
      'The code will be sent to the phone already bound to this account to confirm that you requested this change.';

  @override
  String accountSocialCurrentPhone(String maskedPhoneNumber) {
    return 'Current phone  $maskedPhoneNumber';
  }

  @override
  String get accountSocialConfirmBindAction => 'Verify and bind';

  @override
  String get accountSocialConfirmRebindAction => 'Verify and replace';

  @override
  String get accountSocialAuthorizationSuccess =>
      'Authorization completed. Continue with phone verification.';

  @override
  String get accountSocialAuthorizationFailed =>
      'Authorization did not complete. Please try again.';

  @override
  String get accountSocialPhoneAndCodeRequired =>
      'Enter the SMS verification code.';

  @override
  String get accountSocialBindingSuccess => 'The new sign-in method is bound.';

  @override
  String get accountSocialBindingFailed =>
      'Binding did not complete. Check the verification code, then try again.';

  @override
  String get legalDocumentsSectionTitle => 'Agreements & Privacy';

  @override
  String get legalDocumentsSectionDescription =>
      'Review Memento Med\'s service boundaries, information practices, and your privacy rights.';

  @override
  String get userServiceAgreementTitle => 'Terms of Service';

  @override
  String get privacyPolicyTitle => 'Privacy Policy';

  @override
  String get legalEffectiveDate => 'Effective: August 16, 2026';

  @override
  String get legalLastUpdated => 'Last updated: August 16, 2026';

  @override
  String get legalSummaryTitle => 'Key points';

  @override
  String get privacyMingmingTitle =>
      'Mingming takes care of your learning profile';

  @override
  String get privacyMingmingMessage =>
      'We process necessary information for account security, learning sync, and personalized review. We do not read contacts or receive passwords from identity providers.';

  @override
  String get privacySummary =>
      'You may access, correct, or request deletion of personal information and withdraw optional consent. Learning material may be sensitive, so never upload information that identifies a real patient.';

  @override
  String get privacySectionInformationTitle => '1. Information we process';

  @override
  String get privacySectionInformationBody =>
      'Account and sign-in data: encrypted or hashed phone data, provider identifiers, sign-in method, account status, and token status.\nProfile data: nickname, avatar, medical training stage, and primary department.\nLearning data: cards, exercises, review plans, memory algorithm choice, performance, and progress.\nDevice and security data: a random app installation identifier, device model, operating system, app version, sign-in time, network address, and security logs. We do not read hardware serial numbers.';

  @override
  String get privacySectionPurposeTitle => '2. Why we use information';

  @override
  String get privacySectionPurposeBody =>
      'We use this information to create and secure accounts, synchronize learning across devices, personalize review schedules by training stage and department, detect suspicious sign-ins, respond to support requests, and meet legal obligations. We do not use it for unrelated advertising profiles.';

  @override
  String get privacySectionPermissionsTitle => '3. Device permissions';

  @override
  String get privacySectionPermissionsBody =>
      'Photo library or camera access is requested only when you choose to upload an avatar. Refusing those permissions does not affect core learning and practice features. If a future feature needs location, contacts, microphone, or another permission, we will explain the purpose before requesting access.';

  @override
  String get privacySectionPartnersTitle => '4. Providers and processors';

  @override
  String get privacySectionPartnersBody =>
      'Apple, Alipay, WeChat, or QQ completes identity authorization when selected; Memento Med does not receive your provider password. Alibaba Cloud may process SMS verification and object storage. We disclose only information needed for the selected function and restrict use through configuration, access controls, and contractual requirements.';

  @override
  String get privacySectionAiTitle => '5. AI and medical learning content';

  @override
  String get privacySectionAiBody =>
      'When you actively use AI learning or condition-analysis features, relevant input may be sent to a disclosed model provider. Before launch, we will provide a separate notice and request separate consent where required. Remove names, identification numbers, patient IDs, contact details, facial images, and other patient identifiers first. AI output is for learning only and is not a diagnosis, prescription, or clinical decision.';

  @override
  String get privacySectionStorageTitle =>
      '6. Storage, retention, and security';

  @override
  String get privacySectionStorageBody =>
      'Information is retained for the shortest period needed for its purpose. Verification codes expire quickly and login tokens expire under security policies. After account deletion, unnecessary data is deleted or anonymized, except security logs retained by law. We use transport encryption, field encryption or hashing, access controls, trusted devices, and audit logging to reduce risk.';

  @override
  String get privacySectionRightsTitle => '7. Your privacy rights';

  @override
  String get privacySectionRightsBody =>
      'In Me - Account & Security, you can review and correct profile data and manage sign-in methods and devices. You may also request access, a copy, correction, completion, deletion, withdrawal of consent, or account cancellation. For requests without an in-app entry, contact us by email; we will verify identity and respond within a reasonable period.';

  @override
  String get privacySectionMinorsTitle => '8. Children and minors';

  @override
  String get privacySectionMinorsBody =>
      'Memento Med is primarily for medical students, residents, and healthcare learners and is not directed to children. Users under 14 must use it with guardian consent and guidance. Contact us if a child\'s information was processed without guardian consent.';

  @override
  String get privacySectionChangesTitle => '9. Updates and contact';

  @override
  String get privacySectionChangesBody =>
      'Material changes to purpose, data categories, or recipients will be announced prominently in the app, and renewed consent will be requested where required. For privacy, complaints, or account cancellation, email zengxiangruiit@gmail.com or visit mingmingzeng.com. Operator and registered-address details will be updated to match actual registration before public release.';

  @override
  String get termsMingmingTitle =>
      'Mingming supports learning and keeps the boundaries clear';

  @override
  String get termsMingmingMessage =>
      'Memento Med is a medical learning tool and does not replace professional clinical judgment. Follow your institution\'s policies and professional standards for real patients.';

  @override
  String get termsSummary =>
      'Using the service means you agree to these terms. One individual should maintain one Memento Med account while linking multiple sign-in methods they lawfully control.';

  @override
  String get termsSectionScopeTitle => '1. Service scope';

  @override
  String get termsSectionScopeBody =>
      'Memento Med provides medical English vocabulary, spaced review, clinical and medication-calculation exercises, residency tools, and planned AI learning assistance. Available features are those shown in the current app; test and development functions may change, pause, or be removed.';

  @override
  String get termsSectionAccountTitle => '2. Account registration and security';

  @override
  String get termsSectionAccountBody =>
      'Use a phone number or provider account you lawfully control and protect codes, devices, and credentials. One person may link Apple, Alipay, WeChat, QQ, and other methods to one system account, but must not create duplicate accounts through separate methods or transfer an account. Sign out unknown devices and contact us after suspicious activity.';

  @override
  String get termsSectionMedicalTitle => '3. Medical education boundaries';

  @override
  String get termsSectionMedicalBody =>
      'Definitions, formulas, questions, review suggestions, and case analyses are educational and may contain omissions or errors. They are not diagnoses, treatment advice, prescriptions, laboratory interpretations, or imaging conclusions. Qualified professionals must independently verify clinical use against guidelines, medicine labels, institutional procedures, and the patient\'s condition.';

  @override
  String get termsSectionAiTitle => '4. AI-assisted features';

  @override
  String get termsSectionAiBody =>
      'AI can produce inaccurate, outdated, or incomplete content. Do not use it for emergency care or as the sole basis for a clinical decision, and do not enter identifiable patient data, state secrets, or data you lack authority to process. A professional must review high-risk conclusions.';

  @override
  String get termsSectionConductTitle =>
      '5. Acceptable use and patient privacy';

  @override
  String get termsSectionConductBody =>
      'Do not use the service for illegal acts, attacks, bypassing security checks, bulk scraping, impersonation, or intellectual-property infringement. Obtain authority and fully de-identify cases or images before entry. A person who unlawfully uploads, distributes, or uses patient information is responsible under applicable law.';

  @override
  String get termsSectionIntellectualPropertyTitle =>
      '6. Intellectual property';

  @override
  String get termsSectionIntellectualPropertyBody =>
      'Rights in Memento Med, the Mingming character, interface design, software, and original learning content belong to their lawful owners. Users retain lawful rights in uploaded content and grant only the processing permissions necessary to provide, synchronize, and secure the service.';

  @override
  String get termsSectionAvailabilityTitle =>
      '7. Changes, fees, and availability';

  @override
  String get termsSectionAvailabilityBody =>
      'We reasonably maintain the service, but networks, providers, maintenance, or force majeure may interrupt it. New paid features will clearly disclose price, duration, and refund terms before purchase; these terms alone do not create undisclosed charges.';

  @override
  String get termsSectionTerminationTitle =>
      '8. Suspension, termination, and cancellation';

  @override
  String get termsSectionTerminationBody =>
      'For legal, contractual, account, or system-security violations, we may issue a notice, restrict features, sign out devices, suspend, or terminate an account as necessary. You may request account cancellation; after identity verification and required retention, data is handled under the Privacy Policy.';

  @override
  String get termsSectionLiabilityTitle => '9. Responsibility and disputes';

  @override
  String get termsSectionLiabilityBody =>
      'We do not improperly exclude liability required by law, including for intentional or grossly negligent conduct or unlawful personal-information processing. Risks from making clinical decisions based on unverified learning or AI content remain with the actual decision-maker under law and professional standards. Disputes should first be discussed in good faith and otherwise handled under PRC law by a court with jurisdiction.';

  @override
  String get termsSectionChangesTitle => '10. Updates and contact';

  @override
  String get termsSectionChangesBody =>
      'Material changes will be announced prominently in the app, and renewed agreement will be requested when required. For service, complaint, or account questions, email zengxiangruiit@gmail.com or visit mingmingzeng.com.';

  @override
  String get loginAgreementLead => 'I have read and agree to the';

  @override
  String get loginAgreementAnd => 'and';

  @override
  String get loginAgreementConsentRequired =>
      'Read and agree to the Terms of Service and Privacy Policy first.';

  @override
  String get slideCaptchaMingmingTitle => 'Mingming\'s security puzzle';

  @override
  String get slideCaptchaInstruction =>
      'Drag Mingming\'s puzzle piece back to the matching space.';

  @override
  String get slideCaptchaDragHint => 'Hold Mingming and slide right';

  @override
  String get slideCaptchaRetryMessage =>
      'Almost there. Mingming moved to a new position.';

  @override
  String get slideCaptchaRefreshTooltip => 'Load another puzzle';

  @override
  String get slideCaptchaAccessibilityLabel =>
      'Drag Mingming\'s puzzle piece to complete security verification';
}
