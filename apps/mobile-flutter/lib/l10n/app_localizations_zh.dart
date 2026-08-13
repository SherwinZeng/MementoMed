// ignore: unused_import
import 'package:intl/intl.dart' as intl;
import 'app_localizations.dart';

// ignore_for_file: type=lint

/// The translations for Chinese (`zh`).
class AppLocalizationsZh extends AppLocalizations {
  AppLocalizationsZh([String locale = 'zh']) : super(locale);

  @override
  String get appTitle => 'Memento Med';

  @override
  String get brandLockup => 'MementoMed · 铭铭';

  @override
  String get homeHeadline => '医学成长助手';

  @override
  String get homeSubtitle => '医学英语、临床应用题、规培工具箱';

  @override
  String get notificationsTooltip => '通知';

  @override
  String get mingmingOnDuty => '铭铭值班中';

  @override
  String get dailyFocusTitle => '把难背、难用、难规培的事拆小';

  @override
  String get dailyFocusDescription => '铭铭会把词卡、临床题和规培工具放到不同模块里，首页只提醒今天该做什么。';

  @override
  String get dailyFocusCompanion => '你的临床学习搭子';

  @override
  String get startTodayTask => '开始今日任务';

  @override
  String get dueReviewCards => '待复习词卡';

  @override
  String get clinicalPracticeCases => '临床应用题';

  @override
  String get residencyTodo => '规培待办';

  @override
  String get featureSectionTitle => '功能分区';

  @override
  String get more => '更多';

  @override
  String get mingmingReminderTitle => '铭铭提醒';

  @override
  String get todayFirst => '今天优先';

  @override
  String get navHome => '首页';

  @override
  String get navLearning => '学习';

  @override
  String get navClinical => '临床';

  @override
  String get navResidency => '规培';

  @override
  String get navProfile => '我的';

  @override
  String get learningPageTitle => '学习';

  @override
  String get learningPageSubtitle => '医学英语词卡、科室词库、缩写和组合词专项。';

  @override
  String learningHeroTitle(int count) {
    return '今天 $count 个词卡到期';
  }

  @override
  String get learningHeroDescription => '铭铭会按记忆曲线安排复习，再把词汇放回临床语境里。';

  @override
  String get learningEstimatedMinutes => '预计分钟';

  @override
  String get learningCurrentAlgorithm => '当前算法';

  @override
  String get learningDepartmentSectionTitle => '科室词库';

  @override
  String get learningFiveDepartments => '五个科室';

  @override
  String get learningSpecialtySectionTitle => '专项学习';

  @override
  String get learningMemoryCurve => '记忆曲线';

  @override
  String get learningCardPreviewSectionTitle => '词卡预览';

  @override
  String get learningMingmingNote => '铭铭有话说';

  @override
  String get learningCompoundTerm => '组合词';

  @override
  String get learningSingleTerm => '单词';

  @override
  String get learningAlgorithmTooltip => '查看当前支持的记忆算法';

  @override
  String get learningAlgorithmSheetTitle => '当前支持的记忆算法';

  @override
  String get learningAlgorithmSheetDescription => '这里展示医学教育服务当前可选择的复习排程策略。';

  @override
  String get learningAlgorithmLoading => '正在整理记忆算法';

  @override
  String get learningAlgorithmBackendUnavailable => '记忆算法暂时加载不了，请稍后再试。';

  @override
  String get clinicalPageTitle => '临床';

  @override
  String get clinicalPageSubtitle => '病例推理、检验影像和药物计算放在同一条训练线上。';

  @override
  String get clinicalHeroBadge => '临床思维训练';

  @override
  String get clinicalHeroTitle => '先判断病情，再选择下一步';

  @override
  String get clinicalHeroDescription => '题目做完会回流到错题本，并推荐关联词卡继续复习。';

  @override
  String get clinicalTodayCases => '今日题量';

  @override
  String get clinicalAccuracy => '正确率';

  @override
  String get clinicalAverageMinutes => '平均分钟';

  @override
  String get clinicalTrackSectionTitle => '训练专项';

  @override
  String get clinicalReasoningMap => '推理路径';

  @override
  String get clinicalCaseQueueSectionTitle => '今日病例';

  @override
  String get residencyPageTitle => '规培';

  @override
  String get residencyPageSubtitle => '交班、病历、抢救流程和出科考试变成可复用工具。';

  @override
  String get residencyHeroTitle => '把今天值班要做的事列清楚';

  @override
  String residencyHeroDescription(int count) {
    return '还有 $count 个规培待办，铭铭会优先提醒交班和出科复盘。';
  }

  @override
  String get residencyOpenChecklist => '打开清单';

  @override
  String get residencyToolkitSectionTitle => '规培工具';

  @override
  String get residencyPocketTools => '口袋工具';

  @override
  String get residencyChecklistSectionTitle => '值班清单';

  @override
  String get themeTooltip => '切换主题';

  @override
  String get settingsTooltip => '设置';

  @override
  String get profileTitle => '我的';

  @override
  String get profileModeBadge => '主任模式';

  @override
  String get profileHeroTitle => '林同学，今天也稳住节奏';

  @override
  String get profileHeroDescription => '内科轮转第 3 周，铭铭已帮你整理今日复习、临床题和交班待办。';

  @override
  String get profileEditStudyArchive => '编辑学习档案';

  @override
  String get profileCompanion => '铭铭陪你规培';

  @override
  String get profileCumulativeDays => '累计天数';

  @override
  String get profileMasteredVocabulary => '掌握词汇';

  @override
  String get profileMistakeReview => '错题复盘';

  @override
  String get rotationProgressTitle => '轮转进度';

  @override
  String get rotationStageLabel => '内科 · 第 3 周';

  @override
  String get rotationCardTitle => '内科规培阶段';

  @override
  String get rotationProgressSubtitle => '本阶段目标完成 66%，剩余重点：病历书写、出科题库、夜班交接。';

  @override
  String get rotationCasePractice => '病历练习';

  @override
  String get rotationDutyChecklist => '值班清单';

  @override
  String get rotationVocabularyMastery => '词汇掌握';

  @override
  String get profileContentTitle => '我的内容';

  @override
  String get learningSettlement => '学习沉淀';

  @override
  String get favoritesTitle => '我的收藏';

  @override
  String get favoritesSubtitle => '词卡、病例题、抢救流程口袋卡';

  @override
  String get mistakeBookTitle => '错题本';

  @override
  String get mistakeBookSubtitle => '临床应用题和医学英语薄弱项';

  @override
  String get reviewPlanTitle => '复习计划';

  @override
  String get reviewPlanSubtitle => 'FSRS 排程、每日提醒、薄弱科室优先';

  @override
  String get graduationExamRecordTitle => '出科考试记录';

  @override
  String get graduationExamRecordSubtitle => '题库进度、分数趋势、带教反馈';

  @override
  String get today => '今日';

  @override
  String get residency => '规培';

  @override
  String get mingmingAdviceTitle => '铭铭建议';

  @override
  String get nextStep => '下一步';

  @override
  String get profileAdviceBody => '今晚先补交班清单，再复盘 6 道错题';

  @override
  String get settingsTitle => '设置';

  @override
  String get loginUserName => '铭铭主任';

  @override
  String get loginStatusDescription => '已登录，学习数据会同步到你的医学成长档案。';

  @override
  String get loginGuestName => '未登录';

  @override
  String get loginSignedOutDescription => '登录后会同步词卡复习、临床练习和规培进度。';

  @override
  String get loginAvatarTooltip => '查看账号与安全';

  @override
  String get accountSecurityPageTitle => '账号与安全';

  @override
  String get accountSecurityPageDescription => '管理你的登录方式、手机号和当前设备。';

  @override
  String get loginSignInPageTitle => '登录 Memento Med';

  @override
  String get loginSignInPageDescription => '登录后同步词卡复习、临床练习和规培进度。';

  @override
  String get loginPageTitle => '登录信息';

  @override
  String get loginPageDescription => '这里展示当前账号、三方绑定、令牌和设备会话状态。';

  @override
  String loginSignedInWithProvider(String provider) {
    return '已通过 $provider 登录';
  }

  @override
  String get loginAccountSectionTitle => '账号信息';

  @override
  String get loginAccountStatusLabel => '账号状态';

  @override
  String get loginAccountNormal => '正常';

  @override
  String get loginRecentLoginLabel => '最近登录';

  @override
  String get loginNotSignedIn => '未登录';

  @override
  String get loginNotAvailable => '暂无';

  @override
  String get loginMethodPanelTitle => '选择登录方式';

  @override
  String get loginMethodPanelSubtitle => '铭铭会把学习记录、安全设置和多端进度同步到你的账号。';

  @override
  String get loginAppleProviderName => 'Apple';

  @override
  String get loginWechatProviderName => '微信';

  @override
  String get loginAlipayProviderName => '支付宝';

  @override
  String get loginPhoneProviderName => '手机号';

  @override
  String get loginAppleButton => '通过 Apple 登录';

  @override
  String get loginWechatButton => '通过微信登录';

  @override
  String get loginAlipayButton => '通过支付宝登录';

  @override
  String get loginPhoneCodeSectionTitle => '手机号验证码';

  @override
  String get loginPhoneNumberLabel => '手机号';

  @override
  String get loginVerificationCodeLabel => '验证码';

  @override
  String get loginSendCodeButton => '获取验证码';

  @override
  String get loginSlideVerifyTitle => '滑块验证';

  @override
  String get loginSlideVerifySubtitle => '拖动滑块完成验证，成功后铭铭会发送短信验证码。';

  @override
  String get loginSlideVerifyButton => '滑动验证后发送';

  @override
  String get loginSlideVerificationFailed => '请先完成滑块验证。';

  @override
  String loginSmsCodeDebugHint(String code) {
    return '验证码已发送，开发验证码：$code';
  }

  @override
  String get loginPhoneLoginButton => '手机号登录';

  @override
  String get loginPhoneRequired => '请先填写手机号。';

  @override
  String get loginVerificationCodeRequired => '请先填写验证码。';

  @override
  String get loginVerificationCodeSent => '验证码已发送。';

  @override
  String get loginAgreementText => '登录即表示你同意服务协议和隐私政策。';

  @override
  String get loginLoggingIn => '正在登录';

  @override
  String get loginSucceeded => '登录成功。';

  @override
  String get loginFailedMessage => '登录没有成功，请检查网络后再试。';

  @override
  String get loginCodeSendFailedMessage => '验证码暂时没有发出去，请稍后再试。';

  @override
  String get loginProviderSectionTitle => '三方登录';

  @override
  String get loginProviderLabel => '登录方式';

  @override
  String get loginEnvironmentLabel => '环境';

  @override
  String get loginProviderBoundLabel => '绑定状态';

  @override
  String get loginEnabled => '已开启';

  @override
  String get loginDisabled => '未开启';

  @override
  String get loginPhoneNotBound => '未绑定';

  @override
  String get loginSecuritySectionTitle => '安全设置';

  @override
  String get loginCurrentDeviceLabel => '登录设备';

  @override
  String get loginCurrentDeviceValue => '当前设备';

  @override
  String get loginBindPhoneActionTitle => '绑定手机号';

  @override
  String get loginBindPhoneActionSubtitle => '用于验证码登录、账号找回和安全验证。';

  @override
  String get loginManageDevicesActionTitle => '管理登录设备';

  @override
  String get loginManageDevicesActionSubtitle => '查看当前设备，后面会支持互踢和可信设备。';

  @override
  String get loginDeveloperSectionTitle => '开发者信息';

  @override
  String get loginDeveloperSectionDescription => '仅调试模式显示，用于联调登录接口。';

  @override
  String get loginSecurityFeaturePreparingMessage => '这个安全功能正在准备中。';

  @override
  String get loginTokenSectionTitle => '令牌状态';

  @override
  String get loginTokenTypeLabel => '令牌类型';

  @override
  String get loginAccessTokenLabel => '访问令牌';

  @override
  String get loginAccessTokenExpireLabel => '访问过期';

  @override
  String get loginRefreshTokenLabel => '刷新令牌';

  @override
  String get loginRefreshTokenExpireLabel => '刷新过期';

  @override
  String get loginDeviceSectionTitle => '设备会话';

  @override
  String get loginClientTypeLabel => '客户端';

  @override
  String get loginDeviceNameLabel => '设备名称';

  @override
  String get loginDeviceIdLabel => '设备标识';

  @override
  String get loginTrustedDeviceLabel => '可信设备';

  @override
  String get loginPrivacySectionTitle => '隐私边界';

  @override
  String get loginPhoneBoundLabel => '手机号';

  @override
  String get loginPublicUserIdLabel => '公开用户ID';

  @override
  String get loginBackendEndpointLabel => '接口来源';

  @override
  String get loginLogoutButton => '退出登录';

  @override
  String get loginLogoutPreparingMessage => '正在退出登录。';

  @override
  String get loginLogoutSucceededMessage => '已退出登录。';

  @override
  String get loginAuthenticated => '已登录';

  @override
  String get loginUnauthenticated => '未登录';

  @override
  String loginLastLoginLabel(String dateTime) {
    return '最近登录 $dateTime';
  }

  @override
  String get settingsDescription => '主题和语言默认跟随系统，也可以在这里固定为你的学习习惯。';

  @override
  String get themeSettingTitle => '主题';

  @override
  String get preferenceSystem => '跟随系统';

  @override
  String get themeLight => '浅色';

  @override
  String get themeDark => '深色';

  @override
  String get languageSettingTitle => '语言';

  @override
  String get languageChinese => '中文';

  @override
  String get languageEnglish => 'English';

  @override
  String get languageEnglishPreparingMessage => '铭铭正在学习英文界面，先用中文继续。';

  @override
  String get notificationScheduleMessage => '今日提醒正在整理中。';

  @override
  String get profileNotificationMessage => '今日复习提醒会在这里通知你。';

  @override
  String get todayTaskStartedMessage => '已进入今日学习任务。';

  @override
  String get profileArchiveUpdatedMessage => '学习档案编辑正在准备中。';

  @override
  String get moreFeaturesMessage => '更多学习工具正在准备中。';

  @override
  String get todayPriorityFilteredMessage => '已筛选今天优先事项。';

  @override
  String moduleComingSoonMessage(String moduleName) {
    return '“$moduleName”正在准备中。';
  }

  @override
  String reminderPreparingMessage(String reminderTitle) {
    return '已记下“$reminderTitle”。';
  }

  @override
  String navigationComingSoonMessage(String moduleName) {
    return '“$moduleName”正在准备中。';
  }

  @override
  String profileItemSelected(String itemTitle) {
    return '“$itemTitle”正在准备中。';
  }
}
