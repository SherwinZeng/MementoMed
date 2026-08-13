import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:intl/intl.dart' as intl;

import 'app_localizations_en.dart';
import 'app_localizations_zh.dart';

// ignore_for_file: type=lint

/// Callers can lookup localized strings with an instance of AppLocalizations
/// returned by `AppLocalizations.of(context)`.
///
/// Applications need to include `AppLocalizations.delegate()` in their app's
/// `localizationDelegates` list, and the locales they support in the app's
/// `supportedLocales` list. For example:
///
/// ```dart
/// import 'l10n/app_localizations.dart';
///
/// return MaterialApp(
///   localizationsDelegates: AppLocalizations.localizationsDelegates,
///   supportedLocales: AppLocalizations.supportedLocales,
///   home: MyApplicationHome(),
/// );
/// ```
///
/// ## Update pubspec.yaml
///
/// Please make sure to update your pubspec.yaml to include the following
/// packages:
///
/// ```yaml
/// dependencies:
///   # Internationalization support.
///   flutter_localizations:
///     sdk: flutter
///   intl: any # Use the pinned version from flutter_localizations
///
///   # Rest of dependencies
/// ```
///
/// ## iOS Applications
///
/// iOS applications define key application metadata, including supported
/// locales, in an Info.plist file that is built into the application bundle.
/// To configure the locales supported by your app, you’ll need to edit this
/// file.
///
/// First, open your project’s ios/Runner.xcworkspace Xcode workspace file.
/// Then, in the Project Navigator, open the Info.plist file under the Runner
/// project’s Runner folder.
///
/// Next, select the Information Property List item, select Add Item from the
/// Editor menu, then select Localizations from the pop-up menu.
///
/// Select and expand the newly-created Localizations item then, for each
/// locale your application supports, add a new item and select the locale
/// you wish to add from the pop-up menu in the Value field. This list should
/// be consistent with the languages listed in the AppLocalizations.supportedLocales
/// property.
abstract class AppLocalizations {
  AppLocalizations(String locale)
    : localeName = intl.Intl.canonicalizedLocale(locale.toString());

  final String localeName;

  static AppLocalizations? of(BuildContext context) {
    return Localizations.of<AppLocalizations>(context, AppLocalizations);
  }

  static const LocalizationsDelegate<AppLocalizations> delegate =
      _AppLocalizationsDelegate();

  /// A list of this localizations delegate along with the default localizations
  /// delegates.
  ///
  /// Returns a list of localizations delegates containing this delegate along with
  /// GlobalMaterialLocalizations.delegate, GlobalCupertinoLocalizations.delegate,
  /// and GlobalWidgetsLocalizations.delegate.
  ///
  /// Additional delegates can be added by appending to this list in
  /// MaterialApp. This list does not have to be used at all if a custom list
  /// of delegates is preferred or required.
  static const List<LocalizationsDelegate<dynamic>> localizationsDelegates =
      <LocalizationsDelegate<dynamic>>[
        delegate,
        GlobalMaterialLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
      ];

  /// A list of this localizations delegate's supported locales.
  static const List<Locale> supportedLocales = <Locale>[
    Locale('en'),
    Locale('zh'),
  ];

  /// No description provided for @appTitle.
  ///
  /// In zh, this message translates to:
  /// **'Memento Med'**
  String get appTitle;

  /// No description provided for @brandLockup.
  ///
  /// In zh, this message translates to:
  /// **'MementoMed · 铭铭'**
  String get brandLockup;

  /// No description provided for @homeHeadline.
  ///
  /// In zh, this message translates to:
  /// **'医学成长助手'**
  String get homeHeadline;

  /// No description provided for @homeSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'医学英语、临床应用题、规培工具箱'**
  String get homeSubtitle;

  /// No description provided for @notificationsTooltip.
  ///
  /// In zh, this message translates to:
  /// **'通知'**
  String get notificationsTooltip;

  /// No description provided for @mingmingOnDuty.
  ///
  /// In zh, this message translates to:
  /// **'铭铭值班中'**
  String get mingmingOnDuty;

  /// No description provided for @dailyFocusTitle.
  ///
  /// In zh, this message translates to:
  /// **'把难背、难用、难规培的事拆小'**
  String get dailyFocusTitle;

  /// No description provided for @dailyFocusDescription.
  ///
  /// In zh, this message translates to:
  /// **'铭铭会把词卡、临床题和规培工具放到不同模块里，首页只提醒今天该做什么。'**
  String get dailyFocusDescription;

  /// No description provided for @dailyFocusCompanion.
  ///
  /// In zh, this message translates to:
  /// **'你的临床学习搭子'**
  String get dailyFocusCompanion;

  /// No description provided for @startTodayTask.
  ///
  /// In zh, this message translates to:
  /// **'开始今日任务'**
  String get startTodayTask;

  /// No description provided for @dueReviewCards.
  ///
  /// In zh, this message translates to:
  /// **'待复习词卡'**
  String get dueReviewCards;

  /// No description provided for @clinicalPracticeCases.
  ///
  /// In zh, this message translates to:
  /// **'临床应用题'**
  String get clinicalPracticeCases;

  /// No description provided for @residencyTodo.
  ///
  /// In zh, this message translates to:
  /// **'规培待办'**
  String get residencyTodo;

  /// No description provided for @featureSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'功能分区'**
  String get featureSectionTitle;

  /// No description provided for @more.
  ///
  /// In zh, this message translates to:
  /// **'更多'**
  String get more;

  /// No description provided for @mingmingReminderTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭提醒'**
  String get mingmingReminderTitle;

  /// No description provided for @todayFirst.
  ///
  /// In zh, this message translates to:
  /// **'今天优先'**
  String get todayFirst;

  /// No description provided for @navHome.
  ///
  /// In zh, this message translates to:
  /// **'首页'**
  String get navHome;

  /// No description provided for @navLearning.
  ///
  /// In zh, this message translates to:
  /// **'学习'**
  String get navLearning;

  /// No description provided for @navClinical.
  ///
  /// In zh, this message translates to:
  /// **'临床'**
  String get navClinical;

  /// No description provided for @navResidency.
  ///
  /// In zh, this message translates to:
  /// **'规培'**
  String get navResidency;

  /// No description provided for @navProfile.
  ///
  /// In zh, this message translates to:
  /// **'我的'**
  String get navProfile;

  /// No description provided for @learningPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'学习'**
  String get learningPageTitle;

  /// No description provided for @learningPageSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'医学英语词卡、科室词库、缩写和组合词专项。'**
  String get learningPageSubtitle;

  /// No description provided for @learningHeroTitle.
  ///
  /// In zh, this message translates to:
  /// **'今天 {count} 个词卡到期'**
  String learningHeroTitle(int count);

  /// No description provided for @learningHeroDescription.
  ///
  /// In zh, this message translates to:
  /// **'铭铭会按记忆曲线安排复习，再把词汇放回临床语境里。'**
  String get learningHeroDescription;

  /// No description provided for @learningEstimatedMinutes.
  ///
  /// In zh, this message translates to:
  /// **'预计分钟'**
  String get learningEstimatedMinutes;

  /// No description provided for @learningCurrentAlgorithm.
  ///
  /// In zh, this message translates to:
  /// **'当前算法'**
  String get learningCurrentAlgorithm;

  /// No description provided for @learningDepartmentSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'科室词库'**
  String get learningDepartmentSectionTitle;

  /// No description provided for @learningFiveDepartments.
  ///
  /// In zh, this message translates to:
  /// **'五个科室'**
  String get learningFiveDepartments;

  /// No description provided for @learningSpecialtySectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'专项学习'**
  String get learningSpecialtySectionTitle;

  /// No description provided for @learningMemoryCurve.
  ///
  /// In zh, this message translates to:
  /// **'记忆曲线'**
  String get learningMemoryCurve;

  /// No description provided for @learningCardPreviewSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'词卡预览'**
  String get learningCardPreviewSectionTitle;

  /// No description provided for @learningMingmingNote.
  ///
  /// In zh, this message translates to:
  /// **'铭铭有话说'**
  String get learningMingmingNote;

  /// No description provided for @learningCompoundTerm.
  ///
  /// In zh, this message translates to:
  /// **'组合词'**
  String get learningCompoundTerm;

  /// No description provided for @learningSingleTerm.
  ///
  /// In zh, this message translates to:
  /// **'单词'**
  String get learningSingleTerm;

  /// No description provided for @learningAlgorithmTooltip.
  ///
  /// In zh, this message translates to:
  /// **'查看当前支持的记忆算法'**
  String get learningAlgorithmTooltip;

  /// No description provided for @learningAlgorithmSheetTitle.
  ///
  /// In zh, this message translates to:
  /// **'当前支持的记忆算法'**
  String get learningAlgorithmSheetTitle;

  /// No description provided for @learningAlgorithmSheetDescription.
  ///
  /// In zh, this message translates to:
  /// **'这里展示医学教育服务当前可选择的复习排程策略。'**
  String get learningAlgorithmSheetDescription;

  /// No description provided for @learningAlgorithmLoading.
  ///
  /// In zh, this message translates to:
  /// **'正在整理记忆算法'**
  String get learningAlgorithmLoading;

  /// No description provided for @learningAlgorithmBackendUnavailable.
  ///
  /// In zh, this message translates to:
  /// **'记忆算法暂时加载不了，请稍后再试。'**
  String get learningAlgorithmBackendUnavailable;

  /// No description provided for @clinicalPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'临床'**
  String get clinicalPageTitle;

  /// No description provided for @clinicalPageSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'病例推理、检验影像和药物计算放在同一条训练线上。'**
  String get clinicalPageSubtitle;

  /// No description provided for @clinicalHeroBadge.
  ///
  /// In zh, this message translates to:
  /// **'临床思维训练'**
  String get clinicalHeroBadge;

  /// No description provided for @clinicalHeroTitle.
  ///
  /// In zh, this message translates to:
  /// **'先判断病情，再选择下一步'**
  String get clinicalHeroTitle;

  /// No description provided for @clinicalHeroDescription.
  ///
  /// In zh, this message translates to:
  /// **'题目做完会回流到错题本，并推荐关联词卡继续复习。'**
  String get clinicalHeroDescription;

  /// No description provided for @clinicalTodayCases.
  ///
  /// In zh, this message translates to:
  /// **'今日题量'**
  String get clinicalTodayCases;

  /// No description provided for @clinicalAccuracy.
  ///
  /// In zh, this message translates to:
  /// **'正确率'**
  String get clinicalAccuracy;

  /// No description provided for @clinicalAverageMinutes.
  ///
  /// In zh, this message translates to:
  /// **'平均分钟'**
  String get clinicalAverageMinutes;

  /// No description provided for @clinicalTrackSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'训练专项'**
  String get clinicalTrackSectionTitle;

  /// No description provided for @clinicalReasoningMap.
  ///
  /// In zh, this message translates to:
  /// **'推理路径'**
  String get clinicalReasoningMap;

  /// No description provided for @clinicalCaseQueueSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'今日病例'**
  String get clinicalCaseQueueSectionTitle;

  /// No description provided for @residencyPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'规培'**
  String get residencyPageTitle;

  /// No description provided for @residencyPageSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'交班、病历、抢救流程和出科考试变成可复用工具。'**
  String get residencyPageSubtitle;

  /// No description provided for @residencyHeroTitle.
  ///
  /// In zh, this message translates to:
  /// **'把今天值班要做的事列清楚'**
  String get residencyHeroTitle;

  /// No description provided for @residencyHeroDescription.
  ///
  /// In zh, this message translates to:
  /// **'还有 {count} 个规培待办，铭铭会优先提醒交班和出科复盘。'**
  String residencyHeroDescription(int count);

  /// No description provided for @residencyOpenChecklist.
  ///
  /// In zh, this message translates to:
  /// **'打开清单'**
  String get residencyOpenChecklist;

  /// No description provided for @residencyToolkitSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'规培工具'**
  String get residencyToolkitSectionTitle;

  /// No description provided for @residencyPocketTools.
  ///
  /// In zh, this message translates to:
  /// **'口袋工具'**
  String get residencyPocketTools;

  /// No description provided for @residencyChecklistSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'值班清单'**
  String get residencyChecklistSectionTitle;

  /// No description provided for @themeTooltip.
  ///
  /// In zh, this message translates to:
  /// **'切换主题'**
  String get themeTooltip;

  /// No description provided for @settingsTooltip.
  ///
  /// In zh, this message translates to:
  /// **'设置'**
  String get settingsTooltip;

  /// No description provided for @profileTitle.
  ///
  /// In zh, this message translates to:
  /// **'我的'**
  String get profileTitle;

  /// No description provided for @profileModeBadge.
  ///
  /// In zh, this message translates to:
  /// **'主任模式'**
  String get profileModeBadge;

  /// No description provided for @profileHeroTitle.
  ///
  /// In zh, this message translates to:
  /// **'林同学，今天也稳住节奏'**
  String get profileHeroTitle;

  /// No description provided for @profileHeroDescription.
  ///
  /// In zh, this message translates to:
  /// **'内科轮转第 3 周，铭铭已帮你整理今日复习、临床题和交班待办。'**
  String get profileHeroDescription;

  /// No description provided for @profileEditStudyArchive.
  ///
  /// In zh, this message translates to:
  /// **'编辑学习档案'**
  String get profileEditStudyArchive;

  /// No description provided for @profileCompanion.
  ///
  /// In zh, this message translates to:
  /// **'铭铭陪你规培'**
  String get profileCompanion;

  /// No description provided for @profileCumulativeDays.
  ///
  /// In zh, this message translates to:
  /// **'累计天数'**
  String get profileCumulativeDays;

  /// No description provided for @profileMasteredVocabulary.
  ///
  /// In zh, this message translates to:
  /// **'掌握词汇'**
  String get profileMasteredVocabulary;

  /// No description provided for @profileMistakeReview.
  ///
  /// In zh, this message translates to:
  /// **'错题复盘'**
  String get profileMistakeReview;

  /// No description provided for @rotationProgressTitle.
  ///
  /// In zh, this message translates to:
  /// **'轮转进度'**
  String get rotationProgressTitle;

  /// No description provided for @rotationStageLabel.
  ///
  /// In zh, this message translates to:
  /// **'内科 · 第 3 周'**
  String get rotationStageLabel;

  /// No description provided for @rotationCardTitle.
  ///
  /// In zh, this message translates to:
  /// **'内科规培阶段'**
  String get rotationCardTitle;

  /// No description provided for @rotationProgressSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'本阶段目标完成 66%，剩余重点：病历书写、出科题库、夜班交接。'**
  String get rotationProgressSubtitle;

  /// No description provided for @rotationCasePractice.
  ///
  /// In zh, this message translates to:
  /// **'病历练习'**
  String get rotationCasePractice;

  /// No description provided for @rotationDutyChecklist.
  ///
  /// In zh, this message translates to:
  /// **'值班清单'**
  String get rotationDutyChecklist;

  /// No description provided for @rotationVocabularyMastery.
  ///
  /// In zh, this message translates to:
  /// **'词汇掌握'**
  String get rotationVocabularyMastery;

  /// No description provided for @profileContentTitle.
  ///
  /// In zh, this message translates to:
  /// **'我的内容'**
  String get profileContentTitle;

  /// No description provided for @learningSettlement.
  ///
  /// In zh, this message translates to:
  /// **'学习沉淀'**
  String get learningSettlement;

  /// No description provided for @favoritesTitle.
  ///
  /// In zh, this message translates to:
  /// **'我的收藏'**
  String get favoritesTitle;

  /// No description provided for @favoritesSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'词卡、病例题、抢救流程口袋卡'**
  String get favoritesSubtitle;

  /// No description provided for @mistakeBookTitle.
  ///
  /// In zh, this message translates to:
  /// **'错题本'**
  String get mistakeBookTitle;

  /// No description provided for @mistakeBookSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'临床应用题和医学英语薄弱项'**
  String get mistakeBookSubtitle;

  /// No description provided for @reviewPlanTitle.
  ///
  /// In zh, this message translates to:
  /// **'复习计划'**
  String get reviewPlanTitle;

  /// No description provided for @reviewPlanSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'FSRS 排程、每日提醒、薄弱科室优先'**
  String get reviewPlanSubtitle;

  /// No description provided for @graduationExamRecordTitle.
  ///
  /// In zh, this message translates to:
  /// **'出科考试记录'**
  String get graduationExamRecordTitle;

  /// No description provided for @graduationExamRecordSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'题库进度、分数趋势、带教反馈'**
  String get graduationExamRecordSubtitle;

  /// No description provided for @today.
  ///
  /// In zh, this message translates to:
  /// **'今日'**
  String get today;

  /// No description provided for @residency.
  ///
  /// In zh, this message translates to:
  /// **'规培'**
  String get residency;

  /// No description provided for @mingmingAdviceTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭建议'**
  String get mingmingAdviceTitle;

  /// No description provided for @nextStep.
  ///
  /// In zh, this message translates to:
  /// **'下一步'**
  String get nextStep;

  /// No description provided for @profileAdviceBody.
  ///
  /// In zh, this message translates to:
  /// **'今晚先补交班清单，再复盘 6 道错题'**
  String get profileAdviceBody;

  /// No description provided for @settingsTitle.
  ///
  /// In zh, this message translates to:
  /// **'设置'**
  String get settingsTitle;

  /// No description provided for @loginUserName.
  ///
  /// In zh, this message translates to:
  /// **'铭铭主任'**
  String get loginUserName;

  /// No description provided for @loginStatusDescription.
  ///
  /// In zh, this message translates to:
  /// **'已登录，学习数据会同步到你的医学成长档案。'**
  String get loginStatusDescription;

  /// No description provided for @loginGuestName.
  ///
  /// In zh, this message translates to:
  /// **'未登录'**
  String get loginGuestName;

  /// No description provided for @loginSignedOutDescription.
  ///
  /// In zh, this message translates to:
  /// **'登录后会同步词卡复习、临床练习和规培进度。'**
  String get loginSignedOutDescription;

  /// No description provided for @loginAvatarTooltip.
  ///
  /// In zh, this message translates to:
  /// **'查看账号与安全'**
  String get loginAvatarTooltip;

  /// No description provided for @accountSecurityPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'账号与安全'**
  String get accountSecurityPageTitle;

  /// No description provided for @accountSecurityPageDescription.
  ///
  /// In zh, this message translates to:
  /// **'管理你的登录方式、手机号和当前设备。'**
  String get accountSecurityPageDescription;

  /// No description provided for @loginSignInPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'登录 Memento Med'**
  String get loginSignInPageTitle;

  /// No description provided for @loginSignInPageDescription.
  ///
  /// In zh, this message translates to:
  /// **'登录后同步词卡复习、临床练习和规培进度。'**
  String get loginSignInPageDescription;

  /// No description provided for @loginPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'登录信息'**
  String get loginPageTitle;

  /// No description provided for @loginPageDescription.
  ///
  /// In zh, this message translates to:
  /// **'这里展示当前账号、三方绑定、令牌和设备会话状态。'**
  String get loginPageDescription;

  /// No description provided for @loginSignedInWithProvider.
  ///
  /// In zh, this message translates to:
  /// **'已通过 {provider} 登录'**
  String loginSignedInWithProvider(String provider);

  /// No description provided for @loginAccountSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'账号信息'**
  String get loginAccountSectionTitle;

  /// No description provided for @loginAccountStatusLabel.
  ///
  /// In zh, this message translates to:
  /// **'账号状态'**
  String get loginAccountStatusLabel;

  /// No description provided for @loginAccountNormal.
  ///
  /// In zh, this message translates to:
  /// **'正常'**
  String get loginAccountNormal;

  /// No description provided for @loginRecentLoginLabel.
  ///
  /// In zh, this message translates to:
  /// **'最近登录'**
  String get loginRecentLoginLabel;

  /// No description provided for @loginNotSignedIn.
  ///
  /// In zh, this message translates to:
  /// **'未登录'**
  String get loginNotSignedIn;

  /// No description provided for @loginNotAvailable.
  ///
  /// In zh, this message translates to:
  /// **'暂无'**
  String get loginNotAvailable;

  /// No description provided for @loginMethodPanelTitle.
  ///
  /// In zh, this message translates to:
  /// **'选择登录方式'**
  String get loginMethodPanelTitle;

  /// No description provided for @loginMethodPanelSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭会把学习记录、安全设置和多端进度同步到你的账号。'**
  String get loginMethodPanelSubtitle;

  /// No description provided for @loginAppleProviderName.
  ///
  /// In zh, this message translates to:
  /// **'Apple'**
  String get loginAppleProviderName;

  /// No description provided for @loginWechatProviderName.
  ///
  /// In zh, this message translates to:
  /// **'微信'**
  String get loginWechatProviderName;

  /// No description provided for @loginAlipayProviderName.
  ///
  /// In zh, this message translates to:
  /// **'支付宝'**
  String get loginAlipayProviderName;

  /// No description provided for @loginPhoneProviderName.
  ///
  /// In zh, this message translates to:
  /// **'手机号'**
  String get loginPhoneProviderName;

  /// No description provided for @loginAppleButton.
  ///
  /// In zh, this message translates to:
  /// **'通过 Apple 登录'**
  String get loginAppleButton;

  /// No description provided for @loginWechatButton.
  ///
  /// In zh, this message translates to:
  /// **'通过微信登录'**
  String get loginWechatButton;

  /// No description provided for @loginAlipayButton.
  ///
  /// In zh, this message translates to:
  /// **'通过支付宝登录'**
  String get loginAlipayButton;

  /// No description provided for @loginPhoneCodeSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'手机号验证码'**
  String get loginPhoneCodeSectionTitle;

  /// No description provided for @loginPhoneNumberLabel.
  ///
  /// In zh, this message translates to:
  /// **'手机号'**
  String get loginPhoneNumberLabel;

  /// No description provided for @loginVerificationCodeLabel.
  ///
  /// In zh, this message translates to:
  /// **'验证码'**
  String get loginVerificationCodeLabel;

  /// No description provided for @loginSendCodeButton.
  ///
  /// In zh, this message translates to:
  /// **'获取验证码'**
  String get loginSendCodeButton;

  /// No description provided for @loginSlideVerifyTitle.
  ///
  /// In zh, this message translates to:
  /// **'滑块验证'**
  String get loginSlideVerifyTitle;

  /// No description provided for @loginSlideVerifySubtitle.
  ///
  /// In zh, this message translates to:
  /// **'拖动滑块完成验证，成功后铭铭会发送短信验证码。'**
  String get loginSlideVerifySubtitle;

  /// No description provided for @loginSlideVerifyButton.
  ///
  /// In zh, this message translates to:
  /// **'滑动验证后发送'**
  String get loginSlideVerifyButton;

  /// No description provided for @loginSlideVerificationFailed.
  ///
  /// In zh, this message translates to:
  /// **'请先完成滑块验证。'**
  String get loginSlideVerificationFailed;

  /// No description provided for @loginSmsCodeDebugHint.
  ///
  /// In zh, this message translates to:
  /// **'验证码已发送，开发验证码：{code}'**
  String loginSmsCodeDebugHint(String code);

  /// No description provided for @loginPhoneLoginButton.
  ///
  /// In zh, this message translates to:
  /// **'手机号登录'**
  String get loginPhoneLoginButton;

  /// No description provided for @loginPhoneRequired.
  ///
  /// In zh, this message translates to:
  /// **'请先填写手机号。'**
  String get loginPhoneRequired;

  /// No description provided for @loginVerificationCodeRequired.
  ///
  /// In zh, this message translates to:
  /// **'请先填写验证码。'**
  String get loginVerificationCodeRequired;

  /// No description provided for @loginVerificationCodeSent.
  ///
  /// In zh, this message translates to:
  /// **'验证码已发送。'**
  String get loginVerificationCodeSent;

  /// No description provided for @loginAgreementText.
  ///
  /// In zh, this message translates to:
  /// **'登录即表示你同意服务协议和隐私政策。'**
  String get loginAgreementText;

  /// No description provided for @loginLoggingIn.
  ///
  /// In zh, this message translates to:
  /// **'正在登录'**
  String get loginLoggingIn;

  /// No description provided for @loginSucceeded.
  ///
  /// In zh, this message translates to:
  /// **'登录成功。'**
  String get loginSucceeded;

  /// No description provided for @loginFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'登录没有成功，请检查网络后再试。'**
  String get loginFailedMessage;

  /// No description provided for @loginCodeSendFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'验证码暂时没有发出去，请稍后再试。'**
  String get loginCodeSendFailedMessage;

  /// No description provided for @loginProviderSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'三方登录'**
  String get loginProviderSectionTitle;

  /// No description provided for @loginProviderLabel.
  ///
  /// In zh, this message translates to:
  /// **'登录方式'**
  String get loginProviderLabel;

  /// No description provided for @loginEnvironmentLabel.
  ///
  /// In zh, this message translates to:
  /// **'环境'**
  String get loginEnvironmentLabel;

  /// No description provided for @loginProviderBoundLabel.
  ///
  /// In zh, this message translates to:
  /// **'绑定状态'**
  String get loginProviderBoundLabel;

  /// No description provided for @loginEnabled.
  ///
  /// In zh, this message translates to:
  /// **'已开启'**
  String get loginEnabled;

  /// No description provided for @loginDisabled.
  ///
  /// In zh, this message translates to:
  /// **'未开启'**
  String get loginDisabled;

  /// No description provided for @loginPhoneNotBound.
  ///
  /// In zh, this message translates to:
  /// **'未绑定'**
  String get loginPhoneNotBound;

  /// No description provided for @loginSecuritySectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'安全设置'**
  String get loginSecuritySectionTitle;

  /// No description provided for @loginCurrentDeviceLabel.
  ///
  /// In zh, this message translates to:
  /// **'登录设备'**
  String get loginCurrentDeviceLabel;

  /// No description provided for @loginCurrentDeviceValue.
  ///
  /// In zh, this message translates to:
  /// **'当前设备'**
  String get loginCurrentDeviceValue;

  /// No description provided for @loginBindPhoneActionTitle.
  ///
  /// In zh, this message translates to:
  /// **'绑定手机号'**
  String get loginBindPhoneActionTitle;

  /// No description provided for @loginBindPhoneActionSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'用于验证码登录、账号找回和安全验证。'**
  String get loginBindPhoneActionSubtitle;

  /// No description provided for @loginManageDevicesActionTitle.
  ///
  /// In zh, this message translates to:
  /// **'管理登录设备'**
  String get loginManageDevicesActionTitle;

  /// No description provided for @loginManageDevicesActionSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'查看当前设备，后面会支持互踢和可信设备。'**
  String get loginManageDevicesActionSubtitle;

  /// No description provided for @loginDeveloperSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'开发者信息'**
  String get loginDeveloperSectionTitle;

  /// No description provided for @loginDeveloperSectionDescription.
  ///
  /// In zh, this message translates to:
  /// **'仅调试模式显示，用于联调登录接口。'**
  String get loginDeveloperSectionDescription;

  /// No description provided for @loginSecurityFeaturePreparingMessage.
  ///
  /// In zh, this message translates to:
  /// **'这个安全功能正在准备中。'**
  String get loginSecurityFeaturePreparingMessage;

  /// No description provided for @loginTokenSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'令牌状态'**
  String get loginTokenSectionTitle;

  /// No description provided for @loginTokenTypeLabel.
  ///
  /// In zh, this message translates to:
  /// **'令牌类型'**
  String get loginTokenTypeLabel;

  /// No description provided for @loginAccessTokenLabel.
  ///
  /// In zh, this message translates to:
  /// **'访问令牌'**
  String get loginAccessTokenLabel;

  /// No description provided for @loginAccessTokenExpireLabel.
  ///
  /// In zh, this message translates to:
  /// **'访问过期'**
  String get loginAccessTokenExpireLabel;

  /// No description provided for @loginRefreshTokenLabel.
  ///
  /// In zh, this message translates to:
  /// **'刷新令牌'**
  String get loginRefreshTokenLabel;

  /// No description provided for @loginRefreshTokenExpireLabel.
  ///
  /// In zh, this message translates to:
  /// **'刷新过期'**
  String get loginRefreshTokenExpireLabel;

  /// No description provided for @loginDeviceSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'设备会话'**
  String get loginDeviceSectionTitle;

  /// No description provided for @loginClientTypeLabel.
  ///
  /// In zh, this message translates to:
  /// **'客户端'**
  String get loginClientTypeLabel;

  /// No description provided for @loginDeviceNameLabel.
  ///
  /// In zh, this message translates to:
  /// **'设备名称'**
  String get loginDeviceNameLabel;

  /// No description provided for @loginDeviceIdLabel.
  ///
  /// In zh, this message translates to:
  /// **'设备标识'**
  String get loginDeviceIdLabel;

  /// No description provided for @loginTrustedDeviceLabel.
  ///
  /// In zh, this message translates to:
  /// **'可信设备'**
  String get loginTrustedDeviceLabel;

  /// No description provided for @loginPrivacySectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'隐私边界'**
  String get loginPrivacySectionTitle;

  /// No description provided for @loginPhoneBoundLabel.
  ///
  /// In zh, this message translates to:
  /// **'手机号'**
  String get loginPhoneBoundLabel;

  /// No description provided for @loginPublicUserIdLabel.
  ///
  /// In zh, this message translates to:
  /// **'公开用户ID'**
  String get loginPublicUserIdLabel;

  /// No description provided for @loginBackendEndpointLabel.
  ///
  /// In zh, this message translates to:
  /// **'接口来源'**
  String get loginBackendEndpointLabel;

  /// No description provided for @loginLogoutButton.
  ///
  /// In zh, this message translates to:
  /// **'退出登录'**
  String get loginLogoutButton;

  /// No description provided for @loginLogoutPreparingMessage.
  ///
  /// In zh, this message translates to:
  /// **'正在退出登录。'**
  String get loginLogoutPreparingMessage;

  /// No description provided for @loginLogoutSucceededMessage.
  ///
  /// In zh, this message translates to:
  /// **'已退出登录。'**
  String get loginLogoutSucceededMessage;

  /// No description provided for @loginAuthenticated.
  ///
  /// In zh, this message translates to:
  /// **'已登录'**
  String get loginAuthenticated;

  /// No description provided for @loginUnauthenticated.
  ///
  /// In zh, this message translates to:
  /// **'未登录'**
  String get loginUnauthenticated;

  /// No description provided for @loginLastLoginLabel.
  ///
  /// In zh, this message translates to:
  /// **'最近登录 {dateTime}'**
  String loginLastLoginLabel(String dateTime);

  /// No description provided for @settingsDescription.
  ///
  /// In zh, this message translates to:
  /// **'主题和语言默认跟随系统，也可以在这里固定为你的学习习惯。'**
  String get settingsDescription;

  /// No description provided for @themeSettingTitle.
  ///
  /// In zh, this message translates to:
  /// **'主题'**
  String get themeSettingTitle;

  /// No description provided for @preferenceSystem.
  ///
  /// In zh, this message translates to:
  /// **'跟随系统'**
  String get preferenceSystem;

  /// No description provided for @themeLight.
  ///
  /// In zh, this message translates to:
  /// **'浅色'**
  String get themeLight;

  /// No description provided for @themeDark.
  ///
  /// In zh, this message translates to:
  /// **'深色'**
  String get themeDark;

  /// No description provided for @languageSettingTitle.
  ///
  /// In zh, this message translates to:
  /// **'语言'**
  String get languageSettingTitle;

  /// No description provided for @languageChinese.
  ///
  /// In zh, this message translates to:
  /// **'中文'**
  String get languageChinese;

  /// No description provided for @languageEnglish.
  ///
  /// In zh, this message translates to:
  /// **'English'**
  String get languageEnglish;

  /// No description provided for @languageEnglishPreparingMessage.
  ///
  /// In zh, this message translates to:
  /// **'铭铭正在学习英文界面，先用中文继续。'**
  String get languageEnglishPreparingMessage;

  /// No description provided for @notificationScheduleMessage.
  ///
  /// In zh, this message translates to:
  /// **'今日提醒正在整理中。'**
  String get notificationScheduleMessage;

  /// No description provided for @profileNotificationMessage.
  ///
  /// In zh, this message translates to:
  /// **'今日复习提醒会在这里通知你。'**
  String get profileNotificationMessage;

  /// No description provided for @todayTaskStartedMessage.
  ///
  /// In zh, this message translates to:
  /// **'已进入今日学习任务。'**
  String get todayTaskStartedMessage;

  /// No description provided for @profileArchiveUpdatedMessage.
  ///
  /// In zh, this message translates to:
  /// **'学习档案编辑正在准备中。'**
  String get profileArchiveUpdatedMessage;

  /// No description provided for @moreFeaturesMessage.
  ///
  /// In zh, this message translates to:
  /// **'更多学习工具正在准备中。'**
  String get moreFeaturesMessage;

  /// No description provided for @todayPriorityFilteredMessage.
  ///
  /// In zh, this message translates to:
  /// **'已筛选今天优先事项。'**
  String get todayPriorityFilteredMessage;

  /// No description provided for @moduleComingSoonMessage.
  ///
  /// In zh, this message translates to:
  /// **'“{moduleName}”正在准备中。'**
  String moduleComingSoonMessage(String moduleName);

  /// No description provided for @reminderPreparingMessage.
  ///
  /// In zh, this message translates to:
  /// **'已记下“{reminderTitle}”。'**
  String reminderPreparingMessage(String reminderTitle);

  /// No description provided for @navigationComingSoonMessage.
  ///
  /// In zh, this message translates to:
  /// **'“{moduleName}”正在准备中。'**
  String navigationComingSoonMessage(String moduleName);

  /// No description provided for @profileItemSelected.
  ///
  /// In zh, this message translates to:
  /// **'“{itemTitle}”正在准备中。'**
  String profileItemSelected(String itemTitle);
}

class _AppLocalizationsDelegate
    extends LocalizationsDelegate<AppLocalizations> {
  const _AppLocalizationsDelegate();

  @override
  Future<AppLocalizations> load(Locale locale) {
    return SynchronousFuture<AppLocalizations>(lookupAppLocalizations(locale));
  }

  @override
  bool isSupported(Locale locale) =>
      <String>['en', 'zh'].contains(locale.languageCode);

  @override
  bool shouldReload(_AppLocalizationsDelegate old) => false;
}

AppLocalizations lookupAppLocalizations(Locale locale) {
  // Lookup logic when only language code is specified.
  switch (locale.languageCode) {
    case 'en':
      return AppLocalizationsEn();
    case 'zh':
      return AppLocalizationsZh();
  }

  throw FlutterError(
    'AppLocalizations.delegate failed to load unsupported locale "$locale". This is likely '
    'an issue with the localizations generation tool. Please file an issue '
    'on GitHub with a reproducible sample app and the gen-l10n configuration '
    'that was used.',
  );
}
