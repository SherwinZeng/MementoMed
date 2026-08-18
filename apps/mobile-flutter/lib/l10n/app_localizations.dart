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

  /// No description provided for @launchMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭来了'**
  String get launchMingmingTitle;

  /// No description provided for @launchMingmingSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'先把今日词卡、科室重点和复习节奏整理好。'**
  String get launchMingmingSubtitle;

  /// No description provided for @launchMingmingLoading.
  ///
  /// In zh, this message translates to:
  /// **'铭铭正在整理今日词卡'**
  String get launchMingmingLoading;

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

  /// No description provided for @navCalendar.
  ///
  /// In zh, this message translates to:
  /// **'日历'**
  String get navCalendar;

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
  /// **'学习中心'**
  String get learningPageTitle;

  /// No description provided for @learningPageSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'词卡、科室词库、病例推理和医学计算放在同一条训练线上。'**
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

  /// No description provided for @learningStartButton.
  ///
  /// In zh, this message translates to:
  /// **'开始学习'**
  String get learningStartButton;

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

  /// No description provided for @learningClinicalBridgeTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭把词卡和临床题串起来'**
  String get learningClinicalBridgeTitle;

  /// No description provided for @learningClinicalBridgeDescription.
  ///
  /// In zh, this message translates to:
  /// **'先背会医学词，再放回病例和检验单里用，学习不会断成两截。'**
  String get learningClinicalBridgeDescription;

  /// No description provided for @learningClinicalTodayCases.
  ///
  /// In zh, this message translates to:
  /// **'临床题'**
  String get learningClinicalTodayCases;

  /// No description provided for @learningClinicalAccuracy.
  ///
  /// In zh, this message translates to:
  /// **'正确率'**
  String get learningClinicalAccuracy;

  /// No description provided for @learningClinicalAverageMinutes.
  ///
  /// In zh, this message translates to:
  /// **'平均分钟'**
  String get learningClinicalAverageMinutes;

  /// No description provided for @learningClinicalSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'临床训练'**
  String get learningClinicalSectionTitle;

  /// No description provided for @learningClinicalActionLabel.
  ///
  /// In zh, this message translates to:
  /// **'学习中心'**
  String get learningClinicalActionLabel;

  /// No description provided for @learningClinicalCaseQueueTitle.
  ///
  /// In zh, this message translates to:
  /// **'今日病例'**
  String get learningClinicalCaseQueueTitle;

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

  /// No description provided for @departmentVocabularyLoadedCount.
  ///
  /// In zh, this message translates to:
  /// **'已加载 {count} 个词汇'**
  String departmentVocabularyLoadedCount(int count);

  /// No description provided for @departmentVocabularyTotal.
  ///
  /// In zh, this message translates to:
  /// **'总词汇'**
  String get departmentVocabularyTotal;

  /// No description provided for @departmentVocabularyLoaded.
  ///
  /// In zh, this message translates to:
  /// **'已加载'**
  String get departmentVocabularyLoaded;

  /// No description provided for @departmentVocabularyBatch.
  ///
  /// In zh, this message translates to:
  /// **'每批'**
  String get departmentVocabularyBatch;

  /// No description provided for @departmentVocabularyDue.
  ///
  /// In zh, this message translates to:
  /// **'待复习'**
  String get departmentVocabularyDue;

  /// No description provided for @departmentVocabularyMastery.
  ///
  /// In zh, this message translates to:
  /// **'掌握'**
  String get departmentVocabularyMastery;

  /// No description provided for @departmentVocabularyLoadFailed.
  ///
  /// In zh, this message translates to:
  /// **'词汇暂时加载不了，请稍后再试。'**
  String get departmentVocabularyLoadFailed;

  /// No description provided for @departmentVocabularyEmpty.
  ///
  /// In zh, this message translates to:
  /// **'这个科室暂时没有词汇。'**
  String get departmentVocabularyEmpty;

  /// No description provided for @departmentVocabularyLoadingMore.
  ///
  /// In zh, this message translates to:
  /// **'正在加载更多词汇'**
  String get departmentVocabularyLoadingMore;

  /// No description provided for @departmentVocabularyNoMore.
  ///
  /// In zh, this message translates to:
  /// **'已加载全部词汇'**
  String get departmentVocabularyNoMore;

  /// No description provided for @departmentVocabularyNoPronunciation.
  ///
  /// In zh, this message translates to:
  /// **'暂无音标'**
  String get departmentVocabularyNoPronunciation;

  /// No description provided for @departmentVocabularyNoDefinition.
  ///
  /// In zh, this message translates to:
  /// **'暂无释义'**
  String get departmentVocabularyNoDefinition;

  /// No description provided for @departmentVocabularyEntryNumber.
  ///
  /// In zh, this message translates to:
  /// **'词条编号'**
  String get departmentVocabularyEntryNumber;

  /// No description provided for @departmentVocabularyTranslation.
  ///
  /// In zh, this message translates to:
  /// **'中文翻译'**
  String get departmentVocabularyTranslation;

  /// No description provided for @departmentVocabularyDefinition.
  ///
  /// In zh, this message translates to:
  /// **'中文释义'**
  String get departmentVocabularyDefinition;

  /// No description provided for @departmentVocabularyAlias.
  ///
  /// In zh, this message translates to:
  /// **'缩写 / 别名'**
  String get departmentVocabularyAlias;

  /// No description provided for @departmentVocabularyPronunciation.
  ///
  /// In zh, this message translates to:
  /// **'音标'**
  String get departmentVocabularyPronunciation;

  /// No description provided for @departmentVocabularyDepartment.
  ///
  /// In zh, this message translates to:
  /// **'科室'**
  String get departmentVocabularyDepartment;

  /// No description provided for @departmentVocabularyDepartmentEnglish.
  ///
  /// In zh, this message translates to:
  /// **'科室英文'**
  String get departmentVocabularyDepartmentEnglish;

  /// No description provided for @departmentVocabularySystem.
  ///
  /// In zh, this message translates to:
  /// **'系统'**
  String get departmentVocabularySystem;

  /// No description provided for @departmentVocabularyType.
  ///
  /// In zh, this message translates to:
  /// **'类型'**
  String get departmentVocabularyType;

  /// No description provided for @departmentVocabularyDifferentiation.
  ///
  /// In zh, this message translates to:
  /// **'鉴别辨析'**
  String get departmentVocabularyDifferentiation;

  /// No description provided for @departmentVocabularyClinicalExample.
  ///
  /// In zh, this message translates to:
  /// **'临床例句'**
  String get departmentVocabularyClinicalExample;

  /// No description provided for @departmentVocabularyClinicalExampleTranslation.
  ///
  /// In zh, this message translates to:
  /// **'例句翻译'**
  String get departmentVocabularyClinicalExampleTranslation;

  /// No description provided for @departmentVocabularyKeyPoints.
  ///
  /// In zh, this message translates to:
  /// **'关键数值 / 判读'**
  String get departmentVocabularyKeyPoints;

  /// No description provided for @departmentVocabularyClinicalTip.
  ///
  /// In zh, this message translates to:
  /// **'临床提示'**
  String get departmentVocabularyClinicalTip;

  /// No description provided for @departmentVocabularySource.
  ///
  /// In zh, this message translates to:
  /// **'来源'**
  String get departmentVocabularySource;

  /// No description provided for @departmentVocabularyExpand.
  ///
  /// In zh, this message translates to:
  /// **'展开完整词条'**
  String get departmentVocabularyExpand;

  /// No description provided for @departmentVocabularyCollapse.
  ///
  /// In zh, this message translates to:
  /// **'收起完整词条'**
  String get departmentVocabularyCollapse;

  /// No description provided for @learningDepartmentCount.
  ///
  /// In zh, this message translates to:
  /// **'{count} 个科室'**
  String learningDepartmentCount(int count);

  /// No description provided for @learningShowAllDepartments.
  ///
  /// In zh, this message translates to:
  /// **'查看全部科室'**
  String get learningShowAllDepartments;

  /// No description provided for @learningCollapseDepartments.
  ///
  /// In zh, this message translates to:
  /// **'收起科室'**
  String get learningCollapseDepartments;

  /// No description provided for @learningDepartmentTerms.
  ///
  /// In zh, this message translates to:
  /// **'{count} 词'**
  String learningDepartmentTerms(int count);

  /// No description provided for @learningPlanSetupTitle.
  ///
  /// In zh, this message translates to:
  /// **'设置学习计划'**
  String get learningPlanSetupTitle;

  /// No description provided for @learningPlanSetupSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'科室范围和每日新词只需要设置一次，之后每天沿用。'**
  String get learningPlanSetupSubtitle;

  /// No description provided for @learningPlanSetupMingmingTip.
  ///
  /// In zh, this message translates to:
  /// **'先定长期学习科室和每天新增词数，后面铭铭会让后端按这个计划生成你的学习任务。'**
  String get learningPlanSetupMingmingTip;

  /// No description provided for @learningPlanDepartmentTitle.
  ///
  /// In zh, this message translates to:
  /// **'选择学习科室'**
  String get learningPlanDepartmentTitle;

  /// No description provided for @learningPlanDepartmentDescription.
  ///
  /// In zh, this message translates to:
  /// **'这些科室会作为你的长期学习范围，后面可以在医生档案里调整。'**
  String get learningPlanDepartmentDescription;

  /// No description provided for @learningPlanSelectDepartmentBeforeSave.
  ///
  /// In zh, this message translates to:
  /// **'先选学习科室'**
  String get learningPlanSelectDepartmentBeforeSave;

  /// No description provided for @learningPlanDailyNewCardsTitle.
  ///
  /// In zh, this message translates to:
  /// **'每天学多少新词'**
  String get learningPlanDailyNewCardsTitle;

  /// No description provided for @learningPlanDailyNewCardsDescription.
  ///
  /// In zh, this message translates to:
  /// **'像背单词软件一样上下滚动选择，默认每天 50 个新词。'**
  String get learningPlanDailyNewCardsDescription;

  /// No description provided for @learningPlanSetupSaveButton.
  ///
  /// In zh, this message translates to:
  /// **'保存学习计划'**
  String get learningPlanSetupSaveButton;

  /// No description provided for @studySessionTitle.
  ///
  /// In zh, this message translates to:
  /// **'今日学习'**
  String get studySessionTitle;

  /// No description provided for @studySessionSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭按你的学习计划生成今日词卡。'**
  String get studySessionSubtitle;

  /// No description provided for @studySessionSelectedDepartmentCount.
  ///
  /// In zh, this message translates to:
  /// **'已选 {count} 个科室'**
  String studySessionSelectedDepartmentCount(int count);

  /// No description provided for @studySessionSelectedDailyNewCards.
  ///
  /// In zh, this message translates to:
  /// **'每日新词：{count} 个'**
  String studySessionSelectedDailyNewCards(int count);

  /// No description provided for @studySessionPlanNewCards.
  ///
  /// In zh, this message translates to:
  /// **'{count} 个新词/天'**
  String studySessionPlanNewCards(int count);

  /// No description provided for @studySessionDailyNewCardsDefault.
  ///
  /// In zh, this message translates to:
  /// **'默认 {count} 个/天'**
  String studySessionDailyNewCardsDefault(int count);

  /// No description provided for @studySessionDailyNewCardsPickerHint.
  ///
  /// In zh, this message translates to:
  /// **'上下滚动选择每日新增词数'**
  String get studySessionDailyNewCardsPickerHint;

  /// No description provided for @studySessionPickerNewCardsItem.
  ///
  /// In zh, this message translates to:
  /// **'{count} 个'**
  String studySessionPickerNewCardsItem(int count);

  /// No description provided for @studySessionEstimatedStudyMinutes.
  ///
  /// In zh, this message translates to:
  /// **'预计 {count} 分钟'**
  String studySessionEstimatedStudyMinutes(int count);

  /// No description provided for @studySessionTodayDeck.
  ///
  /// In zh, this message translates to:
  /// **'今日词卡'**
  String get studySessionTodayDeck;

  /// No description provided for @studySessionReviewMingmingTip.
  ///
  /// In zh, this message translates to:
  /// **'先听发音，再看英文结构，最后用中文释义校准记忆。'**
  String get studySessionReviewMingmingTip;

  /// No description provided for @studySessionLoadingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭正在整理今日词卡'**
  String get studySessionLoadingTitle;

  /// No description provided for @studySessionLoadingDescription.
  ///
  /// In zh, this message translates to:
  /// **'复习词、新词和科室权重正在汇成今天这一组。'**
  String get studySessionLoadingDescription;

  /// No description provided for @studySessionLoadFailedTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭暂时没拿到词卡'**
  String get studySessionLoadFailedTitle;

  /// No description provided for @studySessionLoadFailedDescription.
  ///
  /// In zh, this message translates to:
  /// **'你的学习记录没有丢失，检查网络后再试一次。'**
  String get studySessionLoadFailedDescription;

  /// No description provided for @studySessionRetry.
  ///
  /// In zh, this message translates to:
  /// **'重新连接'**
  String get studySessionRetry;

  /// No description provided for @studySessionSyncSynced.
  ///
  /// In zh, this message translates to:
  /// **'进度已保存'**
  String get studySessionSyncSynced;

  /// No description provided for @studySessionSyncQueued.
  ///
  /// In zh, this message translates to:
  /// **'本地已保存 {count} 条'**
  String studySessionSyncQueued(int count);

  /// No description provided for @studySessionSyncing.
  ///
  /// In zh, this message translates to:
  /// **'正在同步'**
  String get studySessionSyncing;

  /// No description provided for @studySessionSyncProcessing.
  ///
  /// In zh, this message translates to:
  /// **'铭铭正在排复习时间'**
  String get studySessionSyncProcessing;

  /// No description provided for @studySessionSyncOffline.
  ///
  /// In zh, this message translates to:
  /// **'网络离线，答案已保管'**
  String get studySessionSyncOffline;

  /// No description provided for @studySessionSyncAttention.
  ///
  /// In zh, this message translates to:
  /// **'答案已保管，等待服务恢复'**
  String get studySessionSyncAttention;

  /// No description provided for @studySessionCoachAgain.
  ///
  /// In zh, this message translates to:
  /// **'没关系，铭铭会让这个词早点回来。'**
  String get studySessionCoachAgain;

  /// No description provided for @studySessionCoachHard.
  ///
  /// In zh, this message translates to:
  /// **'有印象就很好，铭铭再陪你巩固一次。'**
  String get studySessionCoachHard;

  /// No description provided for @studySessionCoachGood.
  ///
  /// In zh, this message translates to:
  /// **'记住啦，铭铭把它放进你的记忆曲线。'**
  String get studySessionCoachGood;

  /// No description provided for @studySessionReviewCard.
  ///
  /// In zh, this message translates to:
  /// **'到期复习'**
  String get studySessionReviewCard;

  /// No description provided for @studySessionNewCard.
  ///
  /// In zh, this message translates to:
  /// **'今日新词'**
  String get studySessionNewCard;

  /// No description provided for @studySessionClinicalLink.
  ///
  /// In zh, this message translates to:
  /// **'铭铭临床联想'**
  String get studySessionClinicalLink;

  /// No description provided for @studySessionPronunciationTooltip.
  ///
  /// In zh, this message translates to:
  /// **'朗读音标'**
  String get studySessionPronunciationTooltip;

  /// No description provided for @studySessionPronunciationComingSoon.
  ///
  /// In zh, this message translates to:
  /// **'朗读功能马上接入'**
  String get studySessionPronunciationComingSoon;

  /// No description provided for @studySessionProgress.
  ///
  /// In zh, this message translates to:
  /// **'第 {current}/{total} 张'**
  String studySessionProgress(int current, int total);

  /// No description provided for @studySessionKnow.
  ///
  /// In zh, this message translates to:
  /// **'认识'**
  String get studySessionKnow;

  /// No description provided for @studySessionUnsure.
  ///
  /// In zh, this message translates to:
  /// **'模糊'**
  String get studySessionUnsure;

  /// No description provided for @studySessionForget.
  ///
  /// In zh, this message translates to:
  /// **'不认识'**
  String get studySessionForget;

  /// No description provided for @studySessionFinishedTitle.
  ///
  /// In zh, this message translates to:
  /// **'今天这组完成了'**
  String get studySessionFinishedTitle;

  /// No description provided for @studySessionFinishedDescription.
  ///
  /// In zh, this message translates to:
  /// **'答案已经交给铭铭，记忆曲线会在后台继续整理。'**
  String get studySessionFinishedDescription;

  /// No description provided for @studySessionReturnToLearning.
  ///
  /// In zh, this message translates to:
  /// **'返回学习台'**
  String get studySessionReturnToLearning;

  /// No description provided for @studySessionRestartSelection.
  ///
  /// In zh, this message translates to:
  /// **'再练一遍'**
  String get studySessionRestartSelection;

  /// No description provided for @authenticationRequiredTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭还认不出你'**
  String get authenticationRequiredTitle;

  /// No description provided for @authenticationRequiredDescription.
  ///
  /// In zh, this message translates to:
  /// **'登录后，铭铭才能读取受保护的学习内容并同步你的学习进度。'**
  String get authenticationRequiredDescription;

  /// No description provided for @authenticationRequiredAction.
  ///
  /// In zh, this message translates to:
  /// **'去登录'**
  String get authenticationRequiredAction;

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

  /// No description provided for @calendarPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'日历待办'**
  String get calendarPageTitle;

  /// No description provided for @calendarPageSubtitle.
  ///
  /// In zh, this message translates to:
  /// **'词卡、临床题、规培清单和复盘提醒都放在今天的节奏里。'**
  String get calendarPageSubtitle;

  /// No description provided for @calendarMingmingBadge.
  ///
  /// In zh, this message translates to:
  /// **'铭铭排班'**
  String get calendarMingmingBadge;

  /// No description provided for @calendarHeroTitle.
  ///
  /// In zh, this message translates to:
  /// **'今天还有 {count} 件事'**
  String calendarHeroTitle(int count);

  /// No description provided for @calendarHeroDescription.
  ///
  /// In zh, this message translates to:
  /// **'铭铭会按学习负荷和优先级整理提醒，先做最影响进度的任务。'**
  String get calendarHeroDescription;

  /// No description provided for @calendarTodayTotal.
  ///
  /// In zh, this message translates to:
  /// **'今日总数'**
  String get calendarTodayTotal;

  /// No description provided for @calendarCompleted.
  ///
  /// In zh, this message translates to:
  /// **'已完成'**
  String get calendarCompleted;

  /// No description provided for @calendarPending.
  ///
  /// In zh, this message translates to:
  /// **'待处理'**
  String get calendarPending;

  /// No description provided for @calendarTodoSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'今日待办'**
  String get calendarTodoSectionTitle;

  /// No description provided for @calendarMingmingFocusTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭建议'**
  String get calendarMingmingFocusTitle;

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

  /// No description provided for @profileGuestName.
  ///
  /// In zh, this message translates to:
  /// **'同学'**
  String get profileGuestName;

  /// No description provided for @profileHeroTitle.
  ///
  /// In zh, this message translates to:
  /// **'{displayName}，\n今天也稳住节奏'**
  String profileHeroTitle(String displayName);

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

  /// No description provided for @avatarChangeTooltip.
  ///
  /// In zh, this message translates to:
  /// **'更换头像'**
  String get avatarChangeTooltip;

  /// No description provided for @avatarPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'更换头像'**
  String get avatarPageTitle;

  /// No description provided for @avatarPageDescription.
  ///
  /// In zh, this message translates to:
  /// **'选择一张清晰、容易辨认的照片，作为你的学习档案头像。'**
  String get avatarPageDescription;

  /// No description provided for @avatarMingmingMessage.
  ///
  /// In zh, this message translates to:
  /// **'选好照片后交给铭铭，上传成功会自动同步到账号与安全页面。'**
  String get avatarMingmingMessage;

  /// No description provided for @avatarPreviewTitle.
  ///
  /// In zh, this message translates to:
  /// **'你的新头像'**
  String get avatarPreviewTitle;

  /// No description provided for @avatarGalleryButton.
  ///
  /// In zh, this message translates to:
  /// **'从相册选择'**
  String get avatarGalleryButton;

  /// No description provided for @avatarCameraButton.
  ///
  /// In zh, this message translates to:
  /// **'拍摄头像'**
  String get avatarCameraButton;

  /// No description provided for @avatarUploadButton.
  ///
  /// In zh, this message translates to:
  /// **'保存新头像'**
  String get avatarUploadButton;

  /// No description provided for @avatarUploading.
  ///
  /// In zh, this message translates to:
  /// **'正在上传'**
  String get avatarUploading;

  /// No description provided for @avatarFormatHint.
  ///
  /// In zh, this message translates to:
  /// **'支持 JPG、PNG、WEBP，图片不超过 5 MB'**
  String get avatarFormatHint;

  /// No description provided for @avatarTooLargeMessage.
  ///
  /// In zh, this message translates to:
  /// **'这张图片超过 5 MB，请重新选择。'**
  String get avatarTooLargeMessage;

  /// No description provided for @avatarSelectionFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'没有读取到图片，请检查相册或相机权限。'**
  String get avatarSelectionFailedMessage;

  /// No description provided for @avatarUploadSucceededMessage.
  ///
  /// In zh, this message translates to:
  /// **'新头像已经保存。'**
  String get avatarUploadSucceededMessage;

  /// No description provided for @avatarUploadFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'头像没有上传成功，请稍后再试。'**
  String get avatarUploadFailedMessage;

  /// No description provided for @mingmingAccountCompanionTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭在这里'**
  String get mingmingAccountCompanionTitle;

  /// No description provided for @mingmingLoginMessage.
  ///
  /// In zh, this message translates to:
  /// **'选一种方便的方式登录，词卡、临床练习和规培进度就能安全同步。'**
  String get mingmingLoginMessage;

  /// No description provided for @mingmingAccountSecurityMessage.
  ///
  /// In zh, this message translates to:
  /// **'头像和绑定方式都可以在这里管理，铭铭会帮你守住学习档案。'**
  String get mingmingAccountSecurityMessage;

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

  /// No description provided for @personalProfileSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'个人资料'**
  String get personalProfileSectionTitle;

  /// No description provided for @personalProfileSectionDescription.
  ///
  /// In zh, this message translates to:
  /// **'昵称、医学学习阶段和主攻科室'**
  String get personalProfileSectionDescription;

  /// No description provided for @personalProfileIncomplete.
  ///
  /// In zh, this message translates to:
  /// **'待完善'**
  String get personalProfileIncomplete;

  /// No description provided for @personalProfileEditAction.
  ///
  /// In zh, this message translates to:
  /// **'编辑资料'**
  String get personalProfileEditAction;

  /// No description provided for @personalProfilePageTitle.
  ///
  /// In zh, this message translates to:
  /// **'编辑个人资料'**
  String get personalProfilePageTitle;

  /// No description provided for @personalProfilePageDescription.
  ///
  /// In zh, this message translates to:
  /// **'这些信息会帮助铭铭调整词卡、病例题和复习建议。'**
  String get personalProfilePageDescription;

  /// No description provided for @personalProfileMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭更懂你的学习节奏'**
  String get personalProfileMingmingTitle;

  /// No description provided for @personalProfileMingmingMessage.
  ///
  /// In zh, this message translates to:
  /// **'选择当前阶段和主攻科室后，后续内容会优先贴近你的医学学习方向。'**
  String get personalProfileMingmingMessage;

  /// No description provided for @personalProfileNicknameLabel.
  ///
  /// In zh, this message translates to:
  /// **'昵称'**
  String get personalProfileNicknameLabel;

  /// No description provided for @personalProfileNicknameHint.
  ///
  /// In zh, this message translates to:
  /// **'你希望铭铭怎么称呼你'**
  String get personalProfileNicknameHint;

  /// No description provided for @personalProfileNicknameRequired.
  ///
  /// In zh, this message translates to:
  /// **'请输入昵称'**
  String get personalProfileNicknameRequired;

  /// No description provided for @personalProfileNicknameTooLong.
  ///
  /// In zh, this message translates to:
  /// **'昵称不能超过 40 个字符'**
  String get personalProfileNicknameTooLong;

  /// No description provided for @personalProfileTrainingStageLabel.
  ///
  /// In zh, this message translates to:
  /// **'医学学习阶段'**
  String get personalProfileTrainingStageLabel;

  /// No description provided for @personalProfileDepartmentLabel.
  ///
  /// In zh, this message translates to:
  /// **'主攻科室'**
  String get personalProfileDepartmentLabel;

  /// No description provided for @personalProfileSelectionHint.
  ///
  /// In zh, this message translates to:
  /// **'请选择'**
  String get personalProfileSelectionHint;

  /// No description provided for @personalProfileSelectionRequired.
  ///
  /// In zh, this message translates to:
  /// **'请选择一项'**
  String get personalProfileSelectionRequired;

  /// No description provided for @personalProfilePrivacyNote.
  ///
  /// In zh, this message translates to:
  /// **'仅用于个性化学习内容，不收集真实姓名、生日、性别或所在医院。'**
  String get personalProfilePrivacyNote;

  /// No description provided for @personalProfileSaveButton.
  ///
  /// In zh, this message translates to:
  /// **'保存个人资料'**
  String get personalProfileSaveButton;

  /// No description provided for @personalProfileSaving.
  ///
  /// In zh, this message translates to:
  /// **'正在保存'**
  String get personalProfileSaving;

  /// No description provided for @personalProfileSaveSuccess.
  ///
  /// In zh, this message translates to:
  /// **'个人资料已经更新。'**
  String get personalProfileSaveSuccess;

  /// No description provided for @personalProfileSaveFailed.
  ///
  /// In zh, this message translates to:
  /// **'个人资料没有保存成功，请稍后再试。'**
  String get personalProfileSaveFailed;

  /// No description provided for @clinicalTrainingStageMedicalStudent.
  ///
  /// In zh, this message translates to:
  /// **'医学生'**
  String get clinicalTrainingStageMedicalStudent;

  /// No description provided for @clinicalTrainingStageClinicalIntern.
  ///
  /// In zh, this message translates to:
  /// **'临床实习生'**
  String get clinicalTrainingStageClinicalIntern;

  /// No description provided for @clinicalTrainingStageResidentPhysician.
  ///
  /// In zh, this message translates to:
  /// **'住院医师（规培）'**
  String get clinicalTrainingStageResidentPhysician;

  /// No description provided for @clinicalTrainingStagePracticingClinician.
  ///
  /// In zh, this message translates to:
  /// **'临床从业者'**
  String get clinicalTrainingStagePracticingClinician;

  /// No description provided for @medicalDepartmentCardiovascularMedicine.
  ///
  /// In zh, this message translates to:
  /// **'心血管内科'**
  String get medicalDepartmentCardiovascularMedicine;

  /// No description provided for @medicalDepartmentNeurology.
  ///
  /// In zh, this message translates to:
  /// **'神经内科'**
  String get medicalDepartmentNeurology;

  /// No description provided for @medicalDepartmentLaboratoryMedicine.
  ///
  /// In zh, this message translates to:
  /// **'检验医学'**
  String get medicalDepartmentLaboratoryMedicine;

  /// No description provided for @medicalDepartmentMedicalImaging.
  ///
  /// In zh, this message translates to:
  /// **'医学影像'**
  String get medicalDepartmentMedicalImaging;

  /// No description provided for @medicalDepartmentObstetricsGynecology.
  ///
  /// In zh, this message translates to:
  /// **'妇产科'**
  String get medicalDepartmentObstetricsGynecology;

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

  /// No description provided for @loginQqProviderName.
  ///
  /// In zh, this message translates to:
  /// **'QQ'**
  String get loginQqProviderName;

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

  /// No description provided for @loginQqButton.
  ///
  /// In zh, this message translates to:
  /// **'通过 QQ 登录'**
  String get loginQqButton;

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

  /// No description provided for @loginCompletePhoneBindingButton.
  ///
  /// In zh, this message translates to:
  /// **'验证并绑定手机号'**
  String get loginCompletePhoneBindingButton;

  /// No description provided for @loginPhoneBindingRequiredMessage.
  ///
  /// In zh, this message translates to:
  /// **'首次使用{provider}登录，请先验证手机号。'**
  String loginPhoneBindingRequiredMessage(String provider);

  /// No description provided for @loginPhoneBindingBanner.
  ///
  /// In zh, this message translates to:
  /// **'正在绑定{provider}，验证后将进入同一个 Memento Med 账号。'**
  String loginPhoneBindingBanner(String provider);

  /// No description provided for @socialPhoneBindingPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'绑定手机号'**
  String get socialPhoneBindingPageTitle;

  /// No description provided for @socialPhoneBindingPageDescription.
  ///
  /// In zh, this message translates to:
  /// **'{provider}认证已完成，再验证手机号即可进入你的 Memento Med 账号。'**
  String socialPhoneBindingPageDescription(String provider);

  /// No description provided for @socialPhoneBindingCompanionTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭帮你合并账号'**
  String get socialPhoneBindingCompanionTitle;

  /// No description provided for @socialPhoneBindingCompanionMessage.
  ///
  /// In zh, this message translates to:
  /// **'手机号只用于确认这是同一个人，验证后{provider}会成为这个账号的新登录方式。'**
  String socialPhoneBindingCompanionMessage(String provider);

  /// No description provided for @socialPhoneBindingVerifiedProvider.
  ///
  /// In zh, this message translates to:
  /// **'{provider}身份已验证'**
  String socialPhoneBindingVerifiedProvider(String provider);

  /// No description provided for @socialPhoneBindingExpiresIn.
  ///
  /// In zh, this message translates to:
  /// **'请在 {minutes} 分钟内完成手机号验证。'**
  String socialPhoneBindingExpiresIn(int minutes);

  /// No description provided for @socialPhoneBindingSubmitting.
  ///
  /// In zh, this message translates to:
  /// **'正在绑定'**
  String get socialPhoneBindingSubmitting;

  /// No description provided for @socialPhoneBindingExpiredMessage.
  ///
  /// In zh, this message translates to:
  /// **'{provider}授权已过期，请重新登录后再绑定手机号。'**
  String socialPhoneBindingExpiredMessage(String provider);

  /// No description provided for @loginPhoneRequired.
  ///
  /// In zh, this message translates to:
  /// **'请先填写手机号。'**
  String get loginPhoneRequired;

  /// No description provided for @loginPhoneInvalidMessage.
  ///
  /// In zh, this message translates to:
  /// **'手机号格式不正确，请检查后重新填写。'**
  String get loginPhoneInvalidMessage;

  /// No description provided for @loginVerificationCodeRequired.
  ///
  /// In zh, this message translates to:
  /// **'请先填写验证码。'**
  String get loginVerificationCodeRequired;

  /// No description provided for @loginVerificationCodeInvalidMessage.
  ///
  /// In zh, this message translates to:
  /// **'验证码不正确或已过期，请重新获取。'**
  String get loginVerificationCodeInvalidMessage;

  /// No description provided for @loginVerificationCodeSent.
  ///
  /// In zh, this message translates to:
  /// **'验证码已发送。'**
  String get loginVerificationCodeSent;

  /// No description provided for @loginSmsTooFrequentMessage.
  ///
  /// In zh, this message translates to:
  /// **'验证码发送得太频繁，请稍后再试。'**
  String get loginSmsTooFrequentMessage;

  /// No description provided for @loginServiceUnavailableMessage.
  ///
  /// In zh, this message translates to:
  /// **'登录服务暂时不可用，请稍后再试。'**
  String get loginServiceUnavailableMessage;

  /// No description provided for @appleAccountAuthenticationFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'Apple 账户验证失败，请检查 Apple ID、密码或双重认证后重试。'**
  String get appleAccountAuthenticationFailedMessage;

  /// No description provided for @appleAuthorizationResponseInvalidMessage.
  ///
  /// In zh, this message translates to:
  /// **'Apple 返回的登录信息无效，请重新发起登录。'**
  String get appleAuthorizationResponseInvalidMessage;

  /// No description provided for @appleAuthorizationSystemFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'系统没有完成 Apple 登录，请返回后重新尝试。'**
  String get appleAuthorizationSystemFailedMessage;

  /// No description provided for @appleAuthorizationServiceUnavailableMessage.
  ///
  /// In zh, this message translates to:
  /// **'暂时无法连接 Apple 登录服务，请稍后再试。'**
  String get appleAuthorizationServiceUnavailableMessage;

  /// No description provided for @appleAuthorizationExpiredMessage.
  ///
  /// In zh, this message translates to:
  /// **'Apple 登录凭证已失效，请重新授权。'**
  String get appleAuthorizationExpiredMessage;

  /// No description provided for @loginAccountConflictMessage.
  ///
  /// In zh, this message translates to:
  /// **'这个登录方式已绑定到其他账号，请更换登录方式或联系客服。'**
  String get loginAccountConflictMessage;

  /// No description provided for @oauthLoginFailedMessage.
  ///
  /// In zh, this message translates to:
  /// **'{provider}登录没有完成，请重新尝试。'**
  String oauthLoginFailedMessage(String provider);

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

  /// No description provided for @loginBindingSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'账号绑定'**
  String get loginBindingSectionTitle;

  /// No description provided for @loginBindingSectionDescription.
  ///
  /// In zh, this message translates to:
  /// **'绑定多个登录方式，换设备或更换手机号时更容易找回账号。'**
  String get loginBindingSectionDescription;

  /// No description provided for @loginBoundStatus.
  ///
  /// In zh, this message translates to:
  /// **'已绑定'**
  String get loginBoundStatus;

  /// No description provided for @loginBindAction.
  ///
  /// In zh, this message translates to:
  /// **'绑定'**
  String get loginBindAction;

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
  /// **'查看登录设备，并让不再使用的设备退出登录。'**
  String get loginManageDevicesActionSubtitle;

  /// No description provided for @deviceManagementTitle.
  ///
  /// In zh, this message translates to:
  /// **'登录设备'**
  String get deviceManagementTitle;

  /// No description provided for @deviceManagementDescription.
  ///
  /// In zh, this message translates to:
  /// **'只有可信设备可以查看和管理账号的登录设备。'**
  String get deviceManagementDescription;

  /// No description provided for @deviceManagementMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭守着你的学习档案'**
  String get deviceManagementMingmingTitle;

  /// No description provided for @deviceManagementMingmingMessage.
  ///
  /// In zh, this message translates to:
  /// **'这里只展示设备名称和活跃时间。发现陌生设备时，可以立即让它退出登录。'**
  String get deviceManagementMingmingMessage;

  /// No description provided for @deviceTrustPromptTitle.
  ///
  /// In zh, this message translates to:
  /// **'先验证这台设备'**
  String get deviceTrustPromptTitle;

  /// No description provided for @deviceTrustPromptMessage.
  ///
  /// In zh, this message translates to:
  /// **'当前设备还不是可信设备。铭铭需要通过已绑定手机号确认是你本人，验证后才能打开设备管理。'**
  String get deviceTrustPromptMessage;

  /// No description provided for @deviceTrustPromptAction.
  ///
  /// In zh, this message translates to:
  /// **'去验证'**
  String get deviceTrustPromptAction;

  /// No description provided for @deviceTrustLater.
  ///
  /// In zh, this message translates to:
  /// **'暂不验证'**
  String get deviceTrustLater;

  /// No description provided for @deviceTrustPageTitle.
  ///
  /// In zh, this message translates to:
  /// **'验证当前设备'**
  String get deviceTrustPageTitle;

  /// No description provided for @deviceTrustMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭陪你完成安全验证'**
  String get deviceTrustMingmingTitle;

  /// No description provided for @deviceTrustMingmingMessage.
  ///
  /// In zh, this message translates to:
  /// **'完成滑块后，验证码会发送到账号已绑定的手机号。铭铭不会读取设备序列号。'**
  String get deviceTrustMingmingMessage;

  /// No description provided for @deviceTrustCodeLabel.
  ///
  /// In zh, this message translates to:
  /// **'短信验证码'**
  String get deviceTrustCodeLabel;

  /// No description provided for @deviceTrustSendCode.
  ///
  /// In zh, this message translates to:
  /// **'滑动验证后发送'**
  String get deviceTrustSendCode;

  /// No description provided for @deviceTrustVerifyAction.
  ///
  /// In zh, this message translates to:
  /// **'验证并设为可信设备'**
  String get deviceTrustVerifyAction;

  /// No description provided for @deviceTrustCodeSent.
  ///
  /// In zh, this message translates to:
  /// **'验证码已发送到 {maskedPhone}'**
  String deviceTrustCodeSent(String maskedPhone);

  /// No description provided for @deviceTrustDebugCode.
  ///
  /// In zh, this message translates to:
  /// **'开发验证码：{code}'**
  String deviceTrustDebugCode(String code);

  /// No description provided for @deviceTrustSuccess.
  ///
  /// In zh, this message translates to:
  /// **'当前设备已设为可信设备。'**
  String get deviceTrustSuccess;

  /// No description provided for @deviceTrustFailure.
  ///
  /// In zh, this message translates to:
  /// **'设备验证没有完成，请稍后再试。'**
  String get deviceTrustFailure;

  /// No description provided for @deviceListCurrent.
  ///
  /// In zh, this message translates to:
  /// **'当前设备'**
  String get deviceListCurrent;

  /// No description provided for @deviceListTrusted.
  ///
  /// In zh, this message translates to:
  /// **'可信'**
  String get deviceListTrusted;

  /// No description provided for @deviceListUntrusted.
  ///
  /// In zh, this message translates to:
  /// **'未可信'**
  String get deviceListUntrusted;

  /// No description provided for @deviceLastActive.
  ///
  /// In zh, this message translates to:
  /// **'最近活跃：{dateTime}'**
  String deviceLastActive(String dateTime);

  /// No description provided for @deviceFirstSeen.
  ///
  /// In zh, this message translates to:
  /// **'首次登录：{dateTime}'**
  String deviceFirstSeen(String dateTime);

  /// No description provided for @deviceRemoteLogout.
  ///
  /// In zh, this message translates to:
  /// **'退出该设备'**
  String get deviceRemoteLogout;

  /// No description provided for @deviceRemoteLogoutTitle.
  ///
  /// In zh, this message translates to:
  /// **'让这台设备退出登录？'**
  String get deviceRemoteLogoutTitle;

  /// No description provided for @deviceRemoteLogoutMessage.
  ///
  /// In zh, this message translates to:
  /// **'{deviceName} 的访问令牌和刷新令牌会立即失效。再次登录后，它仍然需要重新验证才能成为可信设备。'**
  String deviceRemoteLogoutMessage(String deviceName);

  /// No description provided for @deviceCancel.
  ///
  /// In zh, this message translates to:
  /// **'取消'**
  String get deviceCancel;

  /// No description provided for @deviceConfirm.
  ///
  /// In zh, this message translates to:
  /// **'确认退出'**
  String get deviceConfirm;

  /// No description provided for @deviceRemoteLogoutSuccess.
  ///
  /// In zh, this message translates to:
  /// **'该设备已退出登录。'**
  String get deviceRemoteLogoutSuccess;

  /// No description provided for @deviceLoadFailed.
  ///
  /// In zh, this message translates to:
  /// **'设备列表暂时没有加载出来，请稍后重试。'**
  String get deviceLoadFailed;

  /// No description provided for @deviceEmpty.
  ///
  /// In zh, this message translates to:
  /// **'目前没有其他活跃设备。'**
  String get deviceEmpty;

  /// No description provided for @deviceSessionEnded.
  ///
  /// In zh, this message translates to:
  /// **'这台设备的登录状态已结束，请重新登录。'**
  String get deviceSessionEnded;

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

  /// No description provided for @notificationAllowedTooltip.
  ///
  /// In zh, this message translates to:
  /// **'通知已开启'**
  String get notificationAllowedTooltip;

  /// No description provided for @notificationDeniedTooltip.
  ///
  /// In zh, this message translates to:
  /// **'通知未开启'**
  String get notificationDeniedTooltip;

  /// No description provided for @notificationSheetEnabledTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭提醒已开启'**
  String get notificationSheetEnabledTitle;

  /// No description provided for @notificationSheetEnabledDescription.
  ///
  /// In zh, this message translates to:
  /// **'每天 07:30、11:30、17:30，铭铭会提醒你按时吃饭。'**
  String get notificationSheetEnabledDescription;

  /// No description provided for @notificationSheetDisabledTitle.
  ///
  /// In zh, this message translates to:
  /// **'允许铭铭提醒你吃饭'**
  String get notificationSheetDisabledTitle;

  /// No description provided for @notificationSheetDisabledDescription.
  ///
  /// In zh, this message translates to:
  /// **'开启通知后，铭铭会在三餐时间提醒你。你可以随时在系统设置中关闭。'**
  String get notificationSheetDisabledDescription;

  /// No description provided for @notificationPermissionDeniedTitle.
  ///
  /// In zh, this message translates to:
  /// **'通知还没有开启'**
  String get notificationPermissionDeniedTitle;

  /// No description provided for @notificationMealReminderTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭提醒您'**
  String get notificationMealReminderTitle;

  /// No description provided for @notificationMealReminderBody.
  ///
  /// In zh, this message translates to:
  /// **'工作再累也要记得吃饭。'**
  String get notificationMealReminderBody;

  /// No description provided for @notificationScheduleTitle.
  ///
  /// In zh, this message translates to:
  /// **'每日提醒时间'**
  String get notificationScheduleTitle;

  /// No description provided for @notificationAllowAction.
  ///
  /// In zh, this message translates to:
  /// **'允许通知'**
  String get notificationAllowAction;

  /// No description provided for @notificationOpenSettingsAction.
  ///
  /// In zh, this message translates to:
  /// **'前往系统设置'**
  String get notificationOpenSettingsAction;

  /// No description provided for @notificationDoneAction.
  ///
  /// In zh, this message translates to:
  /// **'知道了'**
  String get notificationDoneAction;

  /// No description provided for @notificationPermissionGrantedMessage.
  ///
  /// In zh, this message translates to:
  /// **'通知已开启，铭铭会按三餐时间提醒你。'**
  String get notificationPermissionGrantedMessage;

  /// No description provided for @notificationPermissionErrorMessage.
  ///
  /// In zh, this message translates to:
  /// **'通知设置暂时不可用，请稍后再试。'**
  String get notificationPermissionErrorMessage;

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

  /// No description provided for @accountSocialBindTitle.
  ///
  /// In zh, this message translates to:
  /// **'绑定{providerName}'**
  String accountSocialBindTitle(String providerName);

  /// No description provided for @accountSocialRebindTitle.
  ///
  /// In zh, this message translates to:
  /// **'换绑{providerName}'**
  String accountSocialRebindTitle(String providerName);

  /// No description provided for @accountSocialMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭陪你守好账号'**
  String get accountSocialMingmingTitle;

  /// No description provided for @accountSocialMingmingBindMessage.
  ///
  /// In zh, this message translates to:
  /// **'先授权{providerName}，再验证当前手机号。完成后，它会成为这个 Memento Med 账号的新登录方式。'**
  String accountSocialMingmingBindMessage(String providerName);

  /// No description provided for @accountSocialMingmingRebindMessage.
  ///
  /// In zh, this message translates to:
  /// **'先授权新的{providerName}账号，再验证当前手机号。验证完成前，原来的登录方式不会改变。'**
  String accountSocialMingmingRebindMessage(String providerName);

  /// No description provided for @accountSocialAuthorizationStep.
  ///
  /// In zh, this message translates to:
  /// **'账号授权'**
  String get accountSocialAuthorizationStep;

  /// No description provided for @accountSocialPhoneVerificationStep.
  ///
  /// In zh, this message translates to:
  /// **'手机验证'**
  String get accountSocialPhoneVerificationStep;

  /// No description provided for @accountSocialAuthorizationTitle.
  ///
  /// In zh, this message translates to:
  /// **'授权第三方账号'**
  String get accountSocialAuthorizationTitle;

  /// No description provided for @accountSocialAuthorizationDescription.
  ///
  /// In zh, this message translates to:
  /// **'将打开{providerName}完成 OAuth2 授权，授权本身不会立即修改账号绑定。'**
  String accountSocialAuthorizationDescription(String providerName);

  /// No description provided for @accountSocialAuthorizationCompleted.
  ///
  /// In zh, this message translates to:
  /// **'{providerName}授权已完成，请继续验证当前手机号。'**
  String accountSocialAuthorizationCompleted(String providerName);

  /// No description provided for @accountSocialAuthorizeAction.
  ///
  /// In zh, this message translates to:
  /// **'授权{providerName}账号'**
  String accountSocialAuthorizeAction(String providerName);

  /// No description provided for @accountSocialAuthorizeAnotherAction.
  ///
  /// In zh, this message translates to:
  /// **'重新授权{providerName}账号'**
  String accountSocialAuthorizeAnotherAction(String providerName);

  /// No description provided for @accountSocialPhoneVerificationTitle.
  ///
  /// In zh, this message translates to:
  /// **'验证当前手机号'**
  String get accountSocialPhoneVerificationTitle;

  /// No description provided for @accountSocialPhoneVerificationDescription.
  ///
  /// In zh, this message translates to:
  /// **'验证码将发送到当前账号已绑定的手机号，仅用于确认是你本人操作。'**
  String get accountSocialPhoneVerificationDescription;

  /// No description provided for @accountSocialCurrentPhone.
  ///
  /// In zh, this message translates to:
  /// **'当前绑定手机号  {maskedPhoneNumber}'**
  String accountSocialCurrentPhone(String maskedPhoneNumber);

  /// No description provided for @accountSocialConfirmBindAction.
  ///
  /// In zh, this message translates to:
  /// **'验证并完成绑定'**
  String get accountSocialConfirmBindAction;

  /// No description provided for @accountSocialConfirmRebindAction.
  ///
  /// In zh, this message translates to:
  /// **'验证并完成换绑'**
  String get accountSocialConfirmRebindAction;

  /// No description provided for @accountSocialAuthorizationSuccess.
  ///
  /// In zh, this message translates to:
  /// **'账号授权完成，请继续验证手机号。'**
  String get accountSocialAuthorizationSuccess;

  /// No description provided for @accountSocialAuthorizationFailed.
  ///
  /// In zh, this message translates to:
  /// **'账号授权没有完成，请重试。'**
  String get accountSocialAuthorizationFailed;

  /// No description provided for @accountSocialPhoneAndCodeRequired.
  ///
  /// In zh, this message translates to:
  /// **'请输入短信验证码。'**
  String get accountSocialPhoneAndCodeRequired;

  /// No description provided for @accountSocialBindingSuccess.
  ///
  /// In zh, this message translates to:
  /// **'新的登录方式已绑定。'**
  String get accountSocialBindingSuccess;

  /// No description provided for @accountSocialBindingFailed.
  ///
  /// In zh, this message translates to:
  /// **'绑定没有完成，请检查验证码后重试。'**
  String get accountSocialBindingFailed;

  /// No description provided for @legalDocumentsSectionTitle.
  ///
  /// In zh, this message translates to:
  /// **'协议与隐私'**
  String get legalDocumentsSectionTitle;

  /// No description provided for @legalDocumentsSectionDescription.
  ///
  /// In zh, this message translates to:
  /// **'查看 Memento Med 的服务边界、信息处理规则和你的个人信息权利。'**
  String get legalDocumentsSectionDescription;

  /// No description provided for @userServiceAgreementTitle.
  ///
  /// In zh, this message translates to:
  /// **'用户服务协议'**
  String get userServiceAgreementTitle;

  /// No description provided for @privacyPolicyTitle.
  ///
  /// In zh, this message translates to:
  /// **'隐私政策'**
  String get privacyPolicyTitle;

  /// No description provided for @legalEffectiveDate.
  ///
  /// In zh, this message translates to:
  /// **'生效日期：2026 年 8 月 16 日'**
  String get legalEffectiveDate;

  /// No description provided for @legalLastUpdated.
  ///
  /// In zh, this message translates to:
  /// **'最近更新：2026 年 8 月 16 日'**
  String get legalLastUpdated;

  /// No description provided for @legalSummaryTitle.
  ///
  /// In zh, this message translates to:
  /// **'先看重点'**
  String get legalSummaryTitle;

  /// No description provided for @privacyMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭认真保管你的学习档案'**
  String get privacyMingmingTitle;

  /// No description provided for @privacyMingmingMessage.
  ///
  /// In zh, this message translates to:
  /// **'只为账号安全、学习同步和个性化复习处理必要信息；不会读取通讯录，也不会把第三方账号密码交给 Memento Med。'**
  String get privacyMingmingMessage;

  /// No description provided for @privacySummary.
  ///
  /// In zh, this message translates to:
  /// **'你可以查看、更正或申请删除个人信息，也可以撤回非必要授权。医疗学习资料可能具有敏感性，请不要上传能够识别真实患者身份的内容。'**
  String get privacySummary;

  /// No description provided for @privacySectionInformationTitle.
  ///
  /// In zh, this message translates to:
  /// **'1. 我们处理哪些信息'**
  String get privacySectionInformationTitle;

  /// No description provided for @privacySectionInformationBody.
  ///
  /// In zh, this message translates to:
  /// **'账号与登录信息：手机号的加密或摘要结果、第三方平台账号标识、登录方式、账号状态和令牌状态。\n个人资料：昵称、头像、医学学习阶段和主攻科室。\n学习数据：词卡、练习、复习计划、记忆算法选择、答题表现和学习进度。\n设备与安全信息：随机生成的应用安装标识、设备型号、操作系统、应用版本、登录时间、网络地址及安全日志。我们不读取设备硬件序列号。'**
  String get privacySectionInformationBody;

  /// No description provided for @privacySectionPurposeTitle.
  ///
  /// In zh, this message translates to:
  /// **'2. 信息使用目的'**
  String get privacySectionPurposeTitle;

  /// No description provided for @privacySectionPurposeBody.
  ///
  /// In zh, this message translates to:
  /// **'我们使用上述信息创建并保护账号、同步多端学习进度、生成符合科室与学习阶段的复习安排、发现异常登录、处理反馈，以及履行适用法律法规要求。不会将个人信息用于与这些目的无关的营销画像。'**
  String get privacySectionPurposeBody;

  /// No description provided for @privacySectionPermissionsTitle.
  ///
  /// In zh, this message translates to:
  /// **'3. 系统权限'**
  String get privacySectionPermissionsTitle;

  /// No description provided for @privacySectionPermissionsBody.
  ///
  /// In zh, this message translates to:
  /// **'只有在你主动上传头像时，应用才会请求相册或相机权限。拒绝这些权限不会影响词汇学习、练习等基本功能。位置、通讯录、麦克风等权限如在未来功能中确有必要，我们会在调用前另行说明并请求授权。'**
  String get privacySectionPermissionsBody;

  /// No description provided for @privacySectionPartnersTitle.
  ///
  /// In zh, this message translates to:
  /// **'4. 第三方与受托处理'**
  String get privacySectionPartnersTitle;

  /// No description provided for @privacySectionPartnersBody.
  ///
  /// In zh, this message translates to:
  /// **'登录时，Apple、支付宝、微信或 QQ 依据你的选择完成身份授权；Memento Med 不会获得这些平台的登录密码。阿里云可受托提供短信验证码和对象存储服务。我们只向服务商提供完成对应功能所必需的信息，并通过配置、访问控制和合同要求限制其用途。'**
  String get privacySectionPartnersBody;

  /// No description provided for @privacySectionAiTitle.
  ///
  /// In zh, this message translates to:
  /// **'5. AI 与医疗学习内容'**
  String get privacySectionAiTitle;

  /// No description provided for @privacySectionAiBody.
  ///
  /// In zh, this message translates to:
  /// **'当你主动使用 AI 辅助学习或病情分析功能时，相关输入可能被发送给已明确告知的模型服务商进行处理。正式启用前，我们会展示单独说明并在必要时取得单独同意。请先去除姓名、证件号、住院号、联系方式、面部图像等可识别患者的信息。AI 输出仅供学习参考，不构成诊断、处方或临床决策。'**
  String get privacySectionAiBody;

  /// No description provided for @privacySectionStorageTitle.
  ///
  /// In zh, this message translates to:
  /// **'6. 存储、期限与安全'**
  String get privacySectionStorageTitle;

  /// No description provided for @privacySectionStorageBody.
  ///
  /// In zh, this message translates to:
  /// **'我们在实现处理目的所需的最短期限内保存信息。验证码短期有效，登录令牌按安全策略自动失效；注销或删除申请完成后，将删除或匿名化不再需要的数据，但法律法规要求保留的安全日志除外。我们采用传输加密、字段加密或摘要、访问控制、可信设备和审计日志等措施降低风险。'**
  String get privacySectionStorageBody;

  /// No description provided for @privacySectionRightsTitle.
  ///
  /// In zh, this message translates to:
  /// **'7. 你的个人信息权利'**
  String get privacySectionRightsTitle;

  /// No description provided for @privacySectionRightsBody.
  ///
  /// In zh, this message translates to:
  /// **'你可以在“我的—账号与安全”查看和更正资料、管理登录方式和设备，也可以申请查阅、复制、更正、补充、删除个人信息，撤回同意或注销账号。暂未提供页面入口的事项，可通过联系邮箱提交申请；我们会核验身份并在合理期限内处理。'**
  String get privacySectionRightsBody;

  /// No description provided for @privacySectionMinorsTitle.
  ///
  /// In zh, this message translates to:
  /// **'8. 未成年人保护'**
  String get privacySectionMinorsTitle;

  /// No description provided for @privacySectionMinorsBody.
  ///
  /// In zh, this message translates to:
  /// **'Memento Med 主要面向医学生、规培生和医疗从业学习者，并非专门面向儿童。不满十四周岁的用户应在监护人同意和指导下使用；如发现未经监护人同意处理了儿童信息，请联系我们删除。'**
  String get privacySectionMinorsBody;

  /// No description provided for @privacySectionChangesTitle.
  ///
  /// In zh, this message translates to:
  /// **'9. 政策更新与联系'**
  String get privacySectionChangesTitle;

  /// No description provided for @privacySectionChangesBody.
  ///
  /// In zh, this message translates to:
  /// **'处理目的、信息种类或共享对象发生实质变化时，我们会通过应用内提示等显著方式告知，并在法律要求时重新取得同意。个人信息保护、投诉或账号注销问题可发送至 zengxiangruiit@gmail.com，网站为 mingmingzeng.com。正式上线前，运营主体和注册地址将按实际登记信息更新。'**
  String get privacySectionChangesBody;

  /// No description provided for @termsMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭陪你学习，也帮你守住边界'**
  String get termsMingmingTitle;

  /// No description provided for @termsMingmingMessage.
  ///
  /// In zh, this message translates to:
  /// **'Memento Med 是医学学习工具，不替代执业医师判断。遇到真实患者问题，请遵循所在机构制度和专业规范。'**
  String get termsMingmingMessage;

  /// No description provided for @termsSummary.
  ///
  /// In zh, this message translates to:
  /// **'使用本服务即表示你同意遵守本协议。一个自然人应维护一个 Memento Med 账号，但可以绑定多个合法持有的登录方式。'**
  String get termsSummary;

  /// No description provided for @termsSectionScopeTitle.
  ///
  /// In zh, this message translates to:
  /// **'1. 服务内容与适用范围'**
  String get termsSectionScopeTitle;

  /// No description provided for @termsSectionScopeBody.
  ///
  /// In zh, this message translates to:
  /// **'Memento Med 提供医学英语词汇、间隔复习、临床与药物计算练习、规培工具及计划中的 AI 学习辅助能力。具体功能以应用当前展示为准，测试或开发功能可能调整、暂停或下线。'**
  String get termsSectionScopeBody;

  /// No description provided for @termsSectionAccountTitle.
  ///
  /// In zh, this message translates to:
  /// **'2. 账号注册与安全'**
  String get termsSectionAccountTitle;

  /// No description provided for @termsSectionAccountBody.
  ///
  /// In zh, this message translates to:
  /// **'你应提供本人合法控制的手机号或第三方账号，并妥善保护验证码、设备和登录凭证。一个人可在同一系统账号下绑定 Apple、支付宝、微信、QQ 等多种登录方式，不应通过不同方式重复创建或转让账号。发现异常设备或未经授权操作时，请立即退出相关设备并联系我们。'**
  String get termsSectionAccountBody;

  /// No description provided for @termsSectionMedicalTitle.
  ///
  /// In zh, this message translates to:
  /// **'3. 医学教育服务边界'**
  String get termsSectionMedicalTitle;

  /// No description provided for @termsSectionMedicalBody.
  ///
  /// In zh, this message translates to:
  /// **'词汇释义、公式、题目、复习建议和病例分析仅用于教育与训练，可能存在遗漏或错误，不构成医疗诊断、治疗建议、处方、检验或影像结论。临床使用前必须由具备相应资质的人员结合指南、药品说明书、机构流程和患者实际情况独立核验。'**
  String get termsSectionMedicalBody;

  /// No description provided for @termsSectionAiTitle.
  ///
  /// In zh, this message translates to:
  /// **'4. AI 辅助功能'**
  String get termsSectionAiTitle;

  /// No description provided for @termsSectionAiBody.
  ///
  /// In zh, this message translates to:
  /// **'AI 可能生成不准确、过时或不完整的内容。你不得将其作为紧急医疗处置或唯一临床依据，也不得输入患者可识别信息、国家秘密或无权处理的数据。高风险结论应由专业人员复核。'**
  String get termsSectionAiBody;

  /// No description provided for @termsSectionConductTitle.
  ///
  /// In zh, this message translates to:
  /// **'5. 使用规范与患者隐私'**
  String get termsSectionConductTitle;

  /// No description provided for @termsSectionConductBody.
  ///
  /// In zh, this message translates to:
  /// **'不得利用服务实施违法活动、攻击系统、绕过安全验证、批量抓取内容、冒用他人身份或侵犯知识产权。录入病例与影像前应完成合法授权和充分去标识化；因违规上传、传播或使用患者信息产生的责任由行为人依法承担。'**
  String get termsSectionConductBody;

  /// No description provided for @termsSectionIntellectualPropertyTitle.
  ///
  /// In zh, this message translates to:
  /// **'6. 知识产权'**
  String get termsSectionIntellectualPropertyTitle;

  /// No description provided for @termsSectionIntellectualPropertyBody.
  ///
  /// In zh, this message translates to:
  /// **'Memento Med、铭铭形象、界面设计、程序和自制学习内容的相关权利归其合法权利人所有。用户依法保留对其合法上传内容的权利，并仅授予我们为提供、同步和保护服务所必需的处理权限。'**
  String get termsSectionIntellectualPropertyBody;

  /// No description provided for @termsSectionAvailabilityTitle.
  ///
  /// In zh, this message translates to:
  /// **'7. 服务变更、费用与可用性'**
  String get termsSectionAvailabilityTitle;

  /// No description provided for @termsSectionAvailabilityBody.
  ///
  /// In zh, this message translates to:
  /// **'我们会合理维护服务，但网络、第三方平台、维护或不可抗力可能造成短暂中断。新增收费功能会在购买前明确价格、期限和退款规则，不会因本协议直接产生未告知的收费。'**
  String get termsSectionAvailabilityBody;

  /// No description provided for @termsSectionTerminationTitle.
  ///
  /// In zh, this message translates to:
  /// **'8. 暂停、终止与注销'**
  String get termsSectionTerminationTitle;

  /// No description provided for @termsSectionTerminationBody.
  ///
  /// In zh, this message translates to:
  /// **'违反法律、本协议或危害账号与系统安全时，我们可采取提醒、限制功能、退出设备、暂停或终止账号等必要措施。你可以申请注销账号；完成身份核验并处理法定留存事项后，我们将按隐私政策处理相关数据。'**
  String get termsSectionTerminationBody;

  /// No description provided for @termsSectionLiabilityTitle.
  ///
  /// In zh, this message translates to:
  /// **'9. 责任与争议处理'**
  String get termsSectionLiabilityTitle;

  /// No description provided for @termsSectionLiabilityBody.
  ///
  /// In zh, this message translates to:
  /// **'我们对因故意或重大过失、违法处理个人信息等依法应承担的责任不作不当排除。因使用未经核验的学习或 AI 内容直接作出临床决定造成的风险，应由实际决策者依法律和专业规范承担。争议应先友好协商；协商不成的，按中华人民共和国法律向有管辖权的人民法院处理。'**
  String get termsSectionLiabilityBody;

  /// No description provided for @termsSectionChangesTitle.
  ///
  /// In zh, this message translates to:
  /// **'10. 协议更新与联系'**
  String get termsSectionChangesTitle;

  /// No description provided for @termsSectionChangesBody.
  ///
  /// In zh, this message translates to:
  /// **'重大变化会通过应用内显著提示告知；继续使用前需要重新同意的，我们会再次征求你的选择。服务、投诉或账号问题请联系 zengxiangruiit@gmail.com，网站为 mingmingzeng.com。'**
  String get termsSectionChangesBody;

  /// No description provided for @loginAgreementLead.
  ///
  /// In zh, this message translates to:
  /// **'我已阅读并同意'**
  String get loginAgreementLead;

  /// No description provided for @loginAgreementAnd.
  ///
  /// In zh, this message translates to:
  /// **'和'**
  String get loginAgreementAnd;

  /// No description provided for @loginAgreementConsentRequired.
  ///
  /// In zh, this message translates to:
  /// **'请先阅读并同意用户服务协议和隐私政策。'**
  String get loginAgreementConsentRequired;

  /// No description provided for @slideCaptchaMingmingTitle.
  ///
  /// In zh, this message translates to:
  /// **'铭铭的安全拼图'**
  String get slideCaptchaMingmingTitle;

  /// No description provided for @slideCaptchaInstruction.
  ///
  /// In zh, this message translates to:
  /// **'拖动铭铭拼图，把她送回正确的位置。'**
  String get slideCaptchaInstruction;

  /// No description provided for @slideCaptchaDragHint.
  ///
  /// In zh, this message translates to:
  /// **'按住铭铭向右滑动'**
  String get slideCaptchaDragHint;

  /// No description provided for @slideCaptchaRetryMessage.
  ///
  /// In zh, this message translates to:
  /// **'还差一点，铭铭换了一个新位置。'**
  String get slideCaptchaRetryMessage;

  /// No description provided for @slideCaptchaRefreshTooltip.
  ///
  /// In zh, this message translates to:
  /// **'换一张拼图'**
  String get slideCaptchaRefreshTooltip;

  /// No description provided for @slideCaptchaAccessibilityLabel.
  ///
  /// In zh, this message translates to:
  /// **'拖动铭铭拼图完成安全验证'**
  String get slideCaptchaAccessibilityLabel;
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
