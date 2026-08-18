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
  String get launchMingmingTitle => '铭铭来了';

  @override
  String get launchMingmingSubtitle => '先把今日词卡、科室重点和复习节奏整理好。';

  @override
  String get launchMingmingLoading => '铭铭正在整理今日词卡';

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
  String get navCalendar => '日历';

  @override
  String get navClinical => '临床';

  @override
  String get navResidency => '规培';

  @override
  String get navProfile => '我的';

  @override
  String get learningPageTitle => '学习中心';

  @override
  String get learningPageSubtitle => '词卡、科室词库、病例推理和医学计算放在同一条训练线上。';

  @override
  String learningHeroTitle(int count) {
    return '今天 $count 个词卡到期';
  }

  @override
  String get learningHeroDescription => '铭铭会按记忆曲线安排复习，再把词汇放回临床语境里。';

  @override
  String get learningStartButton => '开始学习';

  @override
  String get learningEstimatedMinutes => '预计分钟';

  @override
  String get learningCurrentAlgorithm => '当前算法';

  @override
  String get learningClinicalBridgeTitle => '铭铭把词卡和临床题串起来';

  @override
  String get learningClinicalBridgeDescription =>
      '先背会医学词，再放回病例和检验单里用，学习不会断成两截。';

  @override
  String get learningClinicalTodayCases => '临床题';

  @override
  String get learningClinicalAccuracy => '正确率';

  @override
  String get learningClinicalAverageMinutes => '平均分钟';

  @override
  String get learningClinicalSectionTitle => '临床训练';

  @override
  String get learningClinicalActionLabel => '学习中心';

  @override
  String get learningClinicalCaseQueueTitle => '今日病例';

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
  String departmentVocabularyLoadedCount(int count) {
    return '已加载 $count 个词汇';
  }

  @override
  String get departmentVocabularyTotal => '总词汇';

  @override
  String get departmentVocabularyLoaded => '已加载';

  @override
  String get departmentVocabularyBatch => '每批';

  @override
  String get departmentVocabularyDue => '待复习';

  @override
  String get departmentVocabularyMastery => '掌握';

  @override
  String get departmentVocabularyLoadFailed => '词汇暂时加载不了，请稍后再试。';

  @override
  String get departmentVocabularyEmpty => '这个科室暂时没有词汇。';

  @override
  String get departmentVocabularyLoadingMore => '正在加载更多词汇';

  @override
  String get departmentVocabularyNoMore => '已加载全部词汇';

  @override
  String get departmentVocabularyNoPronunciation => '暂无音标';

  @override
  String get departmentVocabularyNoDefinition => '暂无释义';

  @override
  String get departmentVocabularyEntryNumber => '词条编号';

  @override
  String get departmentVocabularyTranslation => '中文翻译';

  @override
  String get departmentVocabularyDefinition => '中文释义';

  @override
  String get departmentVocabularyAlias => '缩写 / 别名';

  @override
  String get departmentVocabularyPronunciation => '音标';

  @override
  String get departmentVocabularyDepartment => '科室';

  @override
  String get departmentVocabularyDepartmentEnglish => '科室英文';

  @override
  String get departmentVocabularySystem => '系统';

  @override
  String get departmentVocabularyType => '类型';

  @override
  String get departmentVocabularyDifferentiation => '鉴别辨析';

  @override
  String get departmentVocabularyClinicalExample => '临床例句';

  @override
  String get departmentVocabularyClinicalExampleTranslation => '例句翻译';

  @override
  String get departmentVocabularyKeyPoints => '关键数值 / 判读';

  @override
  String get departmentVocabularyClinicalTip => '临床提示';

  @override
  String get departmentVocabularySource => '来源';

  @override
  String get departmentVocabularyExpand => '展开完整词条';

  @override
  String get departmentVocabularyCollapse => '收起完整词条';

  @override
  String learningDepartmentCount(int count) {
    return '$count 个科室';
  }

  @override
  String get learningShowAllDepartments => '查看全部科室';

  @override
  String get learningCollapseDepartments => '收起科室';

  @override
  String learningDepartmentTerms(int count) {
    return '$count 词';
  }

  @override
  String get learningPlanSetupTitle => '设置学习计划';

  @override
  String get learningPlanSetupSubtitle => '科室范围和每日新词只需要设置一次，之后每天沿用。';

  @override
  String get learningPlanSetupMingmingTip =>
      '先定长期学习科室和每天新增词数，后面铭铭会让后端按这个计划生成你的学习任务。';

  @override
  String get learningPlanDepartmentTitle => '选择学习科室';

  @override
  String get learningPlanDepartmentDescription =>
      '这些科室会作为你的长期学习范围，后面可以在医生档案里调整。';

  @override
  String get learningPlanSelectDepartmentBeforeSave => '先选学习科室';

  @override
  String get learningPlanDailyNewCardsTitle => '每天学多少新词';

  @override
  String get learningPlanDailyNewCardsDescription =>
      '像背单词软件一样上下滚动选择，默认每天 50 个新词。';

  @override
  String get learningPlanSetupSaveButton => '保存学习计划';

  @override
  String get studySessionTitle => '今日学习';

  @override
  String get studySessionSubtitle => '铭铭按你的学习计划生成今日词卡。';

  @override
  String studySessionSelectedDepartmentCount(int count) {
    return '已选 $count 个科室';
  }

  @override
  String studySessionSelectedDailyNewCards(int count) {
    return '每日新词：$count 个';
  }

  @override
  String studySessionPlanNewCards(int count) {
    return '$count 个新词/天';
  }

  @override
  String studySessionDailyNewCardsDefault(int count) {
    return '默认 $count 个/天';
  }

  @override
  String get studySessionDailyNewCardsPickerHint => '上下滚动选择每日新增词数';

  @override
  String studySessionPickerNewCardsItem(int count) {
    return '$count 个';
  }

  @override
  String studySessionEstimatedStudyMinutes(int count) {
    return '预计 $count 分钟';
  }

  @override
  String get studySessionTodayDeck => '今日词卡';

  @override
  String get studySessionReviewMingmingTip => '先听发音，再看英文结构，最后用中文释义校准记忆。';

  @override
  String get studySessionLoadingTitle => '铭铭正在整理今日词卡';

  @override
  String get studySessionLoadingDescription => '复习词、新词和科室权重正在汇成今天这一组。';

  @override
  String get studySessionLoadFailedTitle => '铭铭暂时没拿到词卡';

  @override
  String get studySessionLoadFailedDescription => '你的学习记录没有丢失，检查网络后再试一次。';

  @override
  String get studySessionRetry => '重新连接';

  @override
  String get studySessionSyncSynced => '进度已保存';

  @override
  String studySessionSyncQueued(int count) {
    return '本地已保存 $count 条';
  }

  @override
  String get studySessionSyncing => '正在同步';

  @override
  String get studySessionSyncProcessing => '铭铭正在排复习时间';

  @override
  String get studySessionSyncOffline => '网络离线，答案已保管';

  @override
  String get studySessionSyncAttention => '答案已保管，等待服务恢复';

  @override
  String get studySessionCoachAgain => '没关系，铭铭会让这个词早点回来。';

  @override
  String get studySessionCoachHard => '有印象就很好，铭铭再陪你巩固一次。';

  @override
  String get studySessionCoachGood => '记住啦，铭铭把它放进你的记忆曲线。';

  @override
  String get studySessionReviewCard => '到期复习';

  @override
  String get studySessionNewCard => '今日新词';

  @override
  String get studySessionClinicalLink => '铭铭临床联想';

  @override
  String get studySessionPronunciationTooltip => '朗读音标';

  @override
  String get studySessionPronunciationComingSoon => '朗读功能马上接入';

  @override
  String studySessionProgress(int current, int total) {
    return '第 $current/$total 张';
  }

  @override
  String get studySessionKnow => '认识';

  @override
  String get studySessionUnsure => '模糊';

  @override
  String get studySessionForget => '不认识';

  @override
  String get studySessionFinishedTitle => '今天这组完成了';

  @override
  String get studySessionFinishedDescription => '答案已经交给铭铭，记忆曲线会在后台继续整理。';

  @override
  String get studySessionReturnToLearning => '返回学习台';

  @override
  String get studySessionRestartSelection => '再练一遍';

  @override
  String get authenticationRequiredTitle => '铭铭还认不出你';

  @override
  String get authenticationRequiredDescription =>
      '登录后，铭铭才能读取受保护的学习内容并同步你的学习进度。';

  @override
  String get authenticationRequiredAction => '去登录';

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
  String get calendarPageTitle => '日历待办';

  @override
  String get calendarPageSubtitle => '词卡、临床题、规培清单和复盘提醒都放在今天的节奏里。';

  @override
  String get calendarMingmingBadge => '铭铭排班';

  @override
  String calendarHeroTitle(int count) {
    return '今天还有 $count 件事';
  }

  @override
  String get calendarHeroDescription => '铭铭会按学习负荷和优先级整理提醒，先做最影响进度的任务。';

  @override
  String get calendarTodayTotal => '今日总数';

  @override
  String get calendarCompleted => '已完成';

  @override
  String get calendarPending => '待处理';

  @override
  String get calendarTodoSectionTitle => '今日待办';

  @override
  String get calendarMingmingFocusTitle => '铭铭建议';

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
  String get profileGuestName => '同学';

  @override
  String profileHeroTitle(String displayName) {
    return '$displayName，\n今天也稳住节奏';
  }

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
  String get avatarChangeTooltip => '更换头像';

  @override
  String get avatarPageTitle => '更换头像';

  @override
  String get avatarPageDescription => '选择一张清晰、容易辨认的照片，作为你的学习档案头像。';

  @override
  String get avatarMingmingMessage => '选好照片后交给铭铭，上传成功会自动同步到账号与安全页面。';

  @override
  String get avatarPreviewTitle => '你的新头像';

  @override
  String get avatarGalleryButton => '从相册选择';

  @override
  String get avatarCameraButton => '拍摄头像';

  @override
  String get avatarUploadButton => '保存新头像';

  @override
  String get avatarUploading => '正在上传';

  @override
  String get avatarFormatHint => '支持 JPG、PNG、WEBP，图片不超过 5 MB';

  @override
  String get avatarTooLargeMessage => '这张图片超过 5 MB，请重新选择。';

  @override
  String get avatarSelectionFailedMessage => '没有读取到图片，请检查相册或相机权限。';

  @override
  String get avatarUploadSucceededMessage => '新头像已经保存。';

  @override
  String get avatarUploadFailedMessage => '头像没有上传成功，请稍后再试。';

  @override
  String get mingmingAccountCompanionTitle => '铭铭在这里';

  @override
  String get mingmingLoginMessage => '选一种方便的方式登录，词卡、临床练习和规培进度就能安全同步。';

  @override
  String get mingmingAccountSecurityMessage => '头像和绑定方式都可以在这里管理，铭铭会帮你守住学习档案。';

  @override
  String get accountSecurityPageTitle => '账号与安全';

  @override
  String get accountSecurityPageDescription => '管理你的登录方式、手机号和当前设备。';

  @override
  String get personalProfileSectionTitle => '个人资料';

  @override
  String get personalProfileSectionDescription => '昵称、医学学习阶段和主攻科室';

  @override
  String get personalProfileIncomplete => '待完善';

  @override
  String get personalProfileEditAction => '编辑资料';

  @override
  String get personalProfilePageTitle => '编辑个人资料';

  @override
  String get personalProfilePageDescription => '这些信息会帮助铭铭调整词卡、病例题和复习建议。';

  @override
  String get personalProfileMingmingTitle => '铭铭更懂你的学习节奏';

  @override
  String get personalProfileMingmingMessage =>
      '选择当前阶段和主攻科室后，后续内容会优先贴近你的医学学习方向。';

  @override
  String get personalProfileNicknameLabel => '昵称';

  @override
  String get personalProfileNicknameHint => '你希望铭铭怎么称呼你';

  @override
  String get personalProfileNicknameRequired => '请输入昵称';

  @override
  String get personalProfileNicknameTooLong => '昵称不能超过 40 个字符';

  @override
  String get personalProfileTrainingStageLabel => '医学学习阶段';

  @override
  String get personalProfileDepartmentLabel => '主攻科室';

  @override
  String get personalProfileSelectionHint => '请选择';

  @override
  String get personalProfileSelectionRequired => '请选择一项';

  @override
  String get personalProfilePrivacyNote => '仅用于个性化学习内容，不收集真实姓名、生日、性别或所在医院。';

  @override
  String get personalProfileSaveButton => '保存个人资料';

  @override
  String get personalProfileSaving => '正在保存';

  @override
  String get personalProfileSaveSuccess => '个人资料已经更新。';

  @override
  String get personalProfileSaveFailed => '个人资料没有保存成功，请稍后再试。';

  @override
  String get clinicalTrainingStageMedicalStudent => '医学生';

  @override
  String get clinicalTrainingStageClinicalIntern => '临床实习生';

  @override
  String get clinicalTrainingStageResidentPhysician => '住院医师（规培）';

  @override
  String get clinicalTrainingStagePracticingClinician => '临床从业者';

  @override
  String get medicalDepartmentCardiovascularMedicine => '心血管内科';

  @override
  String get medicalDepartmentNeurology => '神经内科';

  @override
  String get medicalDepartmentLaboratoryMedicine => '检验医学';

  @override
  String get medicalDepartmentMedicalImaging => '医学影像';

  @override
  String get medicalDepartmentObstetricsGynecology => '妇产科';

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
  String get loginQqProviderName => 'QQ';

  @override
  String get loginAppleButton => '通过 Apple 登录';

  @override
  String get loginWechatButton => '通过微信登录';

  @override
  String get loginAlipayButton => '通过支付宝登录';

  @override
  String get loginQqButton => '通过 QQ 登录';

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
  String get loginCompletePhoneBindingButton => '验证并绑定手机号';

  @override
  String loginPhoneBindingRequiredMessage(String provider) {
    return '首次使用$provider登录，请先验证手机号。';
  }

  @override
  String loginPhoneBindingBanner(String provider) {
    return '正在绑定$provider，验证后将进入同一个 Memento Med 账号。';
  }

  @override
  String get socialPhoneBindingPageTitle => '绑定手机号';

  @override
  String socialPhoneBindingPageDescription(String provider) {
    return '$provider认证已完成，再验证手机号即可进入你的 Memento Med 账号。';
  }

  @override
  String get socialPhoneBindingCompanionTitle => '铭铭帮你合并账号';

  @override
  String socialPhoneBindingCompanionMessage(String provider) {
    return '手机号只用于确认这是同一个人，验证后$provider会成为这个账号的新登录方式。';
  }

  @override
  String socialPhoneBindingVerifiedProvider(String provider) {
    return '$provider身份已验证';
  }

  @override
  String socialPhoneBindingExpiresIn(int minutes) {
    return '请在 $minutes 分钟内完成手机号验证。';
  }

  @override
  String get socialPhoneBindingSubmitting => '正在绑定';

  @override
  String socialPhoneBindingExpiredMessage(String provider) {
    return '$provider授权已过期，请重新登录后再绑定手机号。';
  }

  @override
  String get loginPhoneRequired => '请先填写手机号。';

  @override
  String get loginPhoneInvalidMessage => '手机号格式不正确，请检查后重新填写。';

  @override
  String get loginVerificationCodeRequired => '请先填写验证码。';

  @override
  String get loginVerificationCodeInvalidMessage => '验证码不正确或已过期，请重新获取。';

  @override
  String get loginVerificationCodeSent => '验证码已发送。';

  @override
  String get loginSmsTooFrequentMessage => '验证码发送得太频繁，请稍后再试。';

  @override
  String get loginServiceUnavailableMessage => '登录服务暂时不可用，请稍后再试。';

  @override
  String get appleAccountAuthenticationFailedMessage =>
      'Apple 账户验证失败，请检查 Apple ID、密码或双重认证后重试。';

  @override
  String get appleAuthorizationResponseInvalidMessage =>
      'Apple 返回的登录信息无效，请重新发起登录。';

  @override
  String get appleAuthorizationSystemFailedMessage =>
      '系统没有完成 Apple 登录，请返回后重新尝试。';

  @override
  String get appleAuthorizationServiceUnavailableMessage =>
      '暂时无法连接 Apple 登录服务，请稍后再试。';

  @override
  String get appleAuthorizationExpiredMessage => 'Apple 登录凭证已失效，请重新授权。';

  @override
  String get loginAccountConflictMessage => '这个登录方式已绑定到其他账号，请更换登录方式或联系客服。';

  @override
  String oauthLoginFailedMessage(String provider) {
    return '$provider登录没有完成，请重新尝试。';
  }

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
  String get loginBindingSectionTitle => '账号绑定';

  @override
  String get loginBindingSectionDescription => '绑定多个登录方式，换设备或更换手机号时更容易找回账号。';

  @override
  String get loginBoundStatus => '已绑定';

  @override
  String get loginBindAction => '绑定';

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
  String get loginManageDevicesActionSubtitle => '查看登录设备，并让不再使用的设备退出登录。';

  @override
  String get deviceManagementTitle => '登录设备';

  @override
  String get deviceManagementDescription => '只有可信设备可以查看和管理账号的登录设备。';

  @override
  String get deviceManagementMingmingTitle => '铭铭守着你的学习档案';

  @override
  String get deviceManagementMingmingMessage =>
      '这里只展示设备名称和活跃时间。发现陌生设备时，可以立即让它退出登录。';

  @override
  String get deviceTrustPromptTitle => '先验证这台设备';

  @override
  String get deviceTrustPromptMessage =>
      '当前设备还不是可信设备。铭铭需要通过已绑定手机号确认是你本人，验证后才能打开设备管理。';

  @override
  String get deviceTrustPromptAction => '去验证';

  @override
  String get deviceTrustLater => '暂不验证';

  @override
  String get deviceTrustPageTitle => '验证当前设备';

  @override
  String get deviceTrustMingmingTitle => '铭铭陪你完成安全验证';

  @override
  String get deviceTrustMingmingMessage =>
      '完成滑块后，验证码会发送到账号已绑定的手机号。铭铭不会读取设备序列号。';

  @override
  String get deviceTrustCodeLabel => '短信验证码';

  @override
  String get deviceTrustSendCode => '滑动验证后发送';

  @override
  String get deviceTrustVerifyAction => '验证并设为可信设备';

  @override
  String deviceTrustCodeSent(String maskedPhone) {
    return '验证码已发送到 $maskedPhone';
  }

  @override
  String deviceTrustDebugCode(String code) {
    return '开发验证码：$code';
  }

  @override
  String get deviceTrustSuccess => '当前设备已设为可信设备。';

  @override
  String get deviceTrustFailure => '设备验证没有完成，请稍后再试。';

  @override
  String get deviceListCurrent => '当前设备';

  @override
  String get deviceListTrusted => '可信';

  @override
  String get deviceListUntrusted => '未可信';

  @override
  String deviceLastActive(String dateTime) {
    return '最近活跃：$dateTime';
  }

  @override
  String deviceFirstSeen(String dateTime) {
    return '首次登录：$dateTime';
  }

  @override
  String get deviceRemoteLogout => '退出该设备';

  @override
  String get deviceRemoteLogoutTitle => '让这台设备退出登录？';

  @override
  String deviceRemoteLogoutMessage(String deviceName) {
    return '$deviceName 的访问令牌和刷新令牌会立即失效。再次登录后，它仍然需要重新验证才能成为可信设备。';
  }

  @override
  String get deviceCancel => '取消';

  @override
  String get deviceConfirm => '确认退出';

  @override
  String get deviceRemoteLogoutSuccess => '该设备已退出登录。';

  @override
  String get deviceLoadFailed => '设备列表暂时没有加载出来，请稍后重试。';

  @override
  String get deviceEmpty => '目前没有其他活跃设备。';

  @override
  String get deviceSessionEnded => '这台设备的登录状态已结束，请重新登录。';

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
  String get notificationAllowedTooltip => '通知已开启';

  @override
  String get notificationDeniedTooltip => '通知未开启';

  @override
  String get notificationSheetEnabledTitle => '铭铭提醒已开启';

  @override
  String get notificationSheetEnabledDescription =>
      '每天 07:30、11:30、17:30，铭铭会提醒你按时吃饭。';

  @override
  String get notificationSheetDisabledTitle => '允许铭铭提醒你吃饭';

  @override
  String get notificationSheetDisabledDescription =>
      '开启通知后，铭铭会在三餐时间提醒你。你可以随时在系统设置中关闭。';

  @override
  String get notificationPermissionDeniedTitle => '通知还没有开启';

  @override
  String get notificationMealReminderTitle => '铭铭提醒您';

  @override
  String get notificationMealReminderBody => '工作再累也要记得吃饭。';

  @override
  String get notificationScheduleTitle => '每日提醒时间';

  @override
  String get notificationAllowAction => '允许通知';

  @override
  String get notificationOpenSettingsAction => '前往系统设置';

  @override
  String get notificationDoneAction => '知道了';

  @override
  String get notificationPermissionGrantedMessage => '通知已开启，铭铭会按三餐时间提醒你。';

  @override
  String get notificationPermissionErrorMessage => '通知设置暂时不可用，请稍后再试。';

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

  @override
  String accountSocialBindTitle(String providerName) {
    return '绑定$providerName';
  }

  @override
  String accountSocialRebindTitle(String providerName) {
    return '换绑$providerName';
  }

  @override
  String get accountSocialMingmingTitle => '铭铭陪你守好账号';

  @override
  String accountSocialMingmingBindMessage(String providerName) {
    return '先授权$providerName，再验证当前手机号。完成后，它会成为这个 Memento Med 账号的新登录方式。';
  }

  @override
  String accountSocialMingmingRebindMessage(String providerName) {
    return '先授权新的$providerName账号，再验证当前手机号。验证完成前，原来的登录方式不会改变。';
  }

  @override
  String get accountSocialAuthorizationStep => '账号授权';

  @override
  String get accountSocialPhoneVerificationStep => '手机验证';

  @override
  String get accountSocialAuthorizationTitle => '授权第三方账号';

  @override
  String accountSocialAuthorizationDescription(String providerName) {
    return '将打开$providerName完成 OAuth2 授权，授权本身不会立即修改账号绑定。';
  }

  @override
  String accountSocialAuthorizationCompleted(String providerName) {
    return '$providerName授权已完成，请继续验证当前手机号。';
  }

  @override
  String accountSocialAuthorizeAction(String providerName) {
    return '授权$providerName账号';
  }

  @override
  String accountSocialAuthorizeAnotherAction(String providerName) {
    return '重新授权$providerName账号';
  }

  @override
  String get accountSocialPhoneVerificationTitle => '验证当前手机号';

  @override
  String get accountSocialPhoneVerificationDescription =>
      '验证码将发送到当前账号已绑定的手机号，仅用于确认是你本人操作。';

  @override
  String accountSocialCurrentPhone(String maskedPhoneNumber) {
    return '当前绑定手机号  $maskedPhoneNumber';
  }

  @override
  String get accountSocialConfirmBindAction => '验证并完成绑定';

  @override
  String get accountSocialConfirmRebindAction => '验证并完成换绑';

  @override
  String get accountSocialAuthorizationSuccess => '账号授权完成，请继续验证手机号。';

  @override
  String get accountSocialAuthorizationFailed => '账号授权没有完成，请重试。';

  @override
  String get accountSocialPhoneAndCodeRequired => '请输入短信验证码。';

  @override
  String get accountSocialBindingSuccess => '新的登录方式已绑定。';

  @override
  String get accountSocialBindingFailed => '绑定没有完成，请检查验证码后重试。';

  @override
  String get legalDocumentsSectionTitle => '协议与隐私';

  @override
  String get legalDocumentsSectionDescription =>
      '查看 Memento Med 的服务边界、信息处理规则和你的个人信息权利。';

  @override
  String get userServiceAgreementTitle => '用户服务协议';

  @override
  String get privacyPolicyTitle => '隐私政策';

  @override
  String get legalEffectiveDate => '生效日期：2026 年 8 月 16 日';

  @override
  String get legalLastUpdated => '最近更新：2026 年 8 月 16 日';

  @override
  String get legalSummaryTitle => '先看重点';

  @override
  String get privacyMingmingTitle => '铭铭认真保管你的学习档案';

  @override
  String get privacyMingmingMessage =>
      '只为账号安全、学习同步和个性化复习处理必要信息；不会读取通讯录，也不会把第三方账号密码交给 Memento Med。';

  @override
  String get privacySummary =>
      '你可以查看、更正或申请删除个人信息，也可以撤回非必要授权。医疗学习资料可能具有敏感性，请不要上传能够识别真实患者身份的内容。';

  @override
  String get privacySectionInformationTitle => '1. 我们处理哪些信息';

  @override
  String get privacySectionInformationBody =>
      '账号与登录信息：手机号的加密或摘要结果、第三方平台账号标识、登录方式、账号状态和令牌状态。\n个人资料：昵称、头像、医学学习阶段和主攻科室。\n学习数据：词卡、练习、复习计划、记忆算法选择、答题表现和学习进度。\n设备与安全信息：随机生成的应用安装标识、设备型号、操作系统、应用版本、登录时间、网络地址及安全日志。我们不读取设备硬件序列号。';

  @override
  String get privacySectionPurposeTitle => '2. 信息使用目的';

  @override
  String get privacySectionPurposeBody =>
      '我们使用上述信息创建并保护账号、同步多端学习进度、生成符合科室与学习阶段的复习安排、发现异常登录、处理反馈，以及履行适用法律法规要求。不会将个人信息用于与这些目的无关的营销画像。';

  @override
  String get privacySectionPermissionsTitle => '3. 系统权限';

  @override
  String get privacySectionPermissionsBody =>
      '只有在你主动上传头像时，应用才会请求相册或相机权限。拒绝这些权限不会影响词汇学习、练习等基本功能。位置、通讯录、麦克风等权限如在未来功能中确有必要，我们会在调用前另行说明并请求授权。';

  @override
  String get privacySectionPartnersTitle => '4. 第三方与受托处理';

  @override
  String get privacySectionPartnersBody =>
      '登录时，Apple、支付宝、微信或 QQ 依据你的选择完成身份授权；Memento Med 不会获得这些平台的登录密码。阿里云可受托提供短信验证码和对象存储服务。我们只向服务商提供完成对应功能所必需的信息，并通过配置、访问控制和合同要求限制其用途。';

  @override
  String get privacySectionAiTitle => '5. AI 与医疗学习内容';

  @override
  String get privacySectionAiBody =>
      '当你主动使用 AI 辅助学习或病情分析功能时，相关输入可能被发送给已明确告知的模型服务商进行处理。正式启用前，我们会展示单独说明并在必要时取得单独同意。请先去除姓名、证件号、住院号、联系方式、面部图像等可识别患者的信息。AI 输出仅供学习参考，不构成诊断、处方或临床决策。';

  @override
  String get privacySectionStorageTitle => '6. 存储、期限与安全';

  @override
  String get privacySectionStorageBody =>
      '我们在实现处理目的所需的最短期限内保存信息。验证码短期有效，登录令牌按安全策略自动失效；注销或删除申请完成后，将删除或匿名化不再需要的数据，但法律法规要求保留的安全日志除外。我们采用传输加密、字段加密或摘要、访问控制、可信设备和审计日志等措施降低风险。';

  @override
  String get privacySectionRightsTitle => '7. 你的个人信息权利';

  @override
  String get privacySectionRightsBody =>
      '你可以在“我的—账号与安全”查看和更正资料、管理登录方式和设备，也可以申请查阅、复制、更正、补充、删除个人信息，撤回同意或注销账号。暂未提供页面入口的事项，可通过联系邮箱提交申请；我们会核验身份并在合理期限内处理。';

  @override
  String get privacySectionMinorsTitle => '8. 未成年人保护';

  @override
  String get privacySectionMinorsBody =>
      'Memento Med 主要面向医学生、规培生和医疗从业学习者，并非专门面向儿童。不满十四周岁的用户应在监护人同意和指导下使用；如发现未经监护人同意处理了儿童信息，请联系我们删除。';

  @override
  String get privacySectionChangesTitle => '9. 政策更新与联系';

  @override
  String get privacySectionChangesBody =>
      '处理目的、信息种类或共享对象发生实质变化时，我们会通过应用内提示等显著方式告知，并在法律要求时重新取得同意。个人信息保护、投诉或账号注销问题可发送至 zengxiangruiit@gmail.com，网站为 mingmingzeng.com。正式上线前，运营主体和注册地址将按实际登记信息更新。';

  @override
  String get termsMingmingTitle => '铭铭陪你学习，也帮你守住边界';

  @override
  String get termsMingmingMessage =>
      'Memento Med 是医学学习工具，不替代执业医师判断。遇到真实患者问题，请遵循所在机构制度和专业规范。';

  @override
  String get termsSummary =>
      '使用本服务即表示你同意遵守本协议。一个自然人应维护一个 Memento Med 账号，但可以绑定多个合法持有的登录方式。';

  @override
  String get termsSectionScopeTitle => '1. 服务内容与适用范围';

  @override
  String get termsSectionScopeBody =>
      'Memento Med 提供医学英语词汇、间隔复习、临床与药物计算练习、规培工具及计划中的 AI 学习辅助能力。具体功能以应用当前展示为准，测试或开发功能可能调整、暂停或下线。';

  @override
  String get termsSectionAccountTitle => '2. 账号注册与安全';

  @override
  String get termsSectionAccountBody =>
      '你应提供本人合法控制的手机号或第三方账号，并妥善保护验证码、设备和登录凭证。一个人可在同一系统账号下绑定 Apple、支付宝、微信、QQ 等多种登录方式，不应通过不同方式重复创建或转让账号。发现异常设备或未经授权操作时，请立即退出相关设备并联系我们。';

  @override
  String get termsSectionMedicalTitle => '3. 医学教育服务边界';

  @override
  String get termsSectionMedicalBody =>
      '词汇释义、公式、题目、复习建议和病例分析仅用于教育与训练，可能存在遗漏或错误，不构成医疗诊断、治疗建议、处方、检验或影像结论。临床使用前必须由具备相应资质的人员结合指南、药品说明书、机构流程和患者实际情况独立核验。';

  @override
  String get termsSectionAiTitle => '4. AI 辅助功能';

  @override
  String get termsSectionAiBody =>
      'AI 可能生成不准确、过时或不完整的内容。你不得将其作为紧急医疗处置或唯一临床依据，也不得输入患者可识别信息、国家秘密或无权处理的数据。高风险结论应由专业人员复核。';

  @override
  String get termsSectionConductTitle => '5. 使用规范与患者隐私';

  @override
  String get termsSectionConductBody =>
      '不得利用服务实施违法活动、攻击系统、绕过安全验证、批量抓取内容、冒用他人身份或侵犯知识产权。录入病例与影像前应完成合法授权和充分去标识化；因违规上传、传播或使用患者信息产生的责任由行为人依法承担。';

  @override
  String get termsSectionIntellectualPropertyTitle => '6. 知识产权';

  @override
  String get termsSectionIntellectualPropertyBody =>
      'Memento Med、铭铭形象、界面设计、程序和自制学习内容的相关权利归其合法权利人所有。用户依法保留对其合法上传内容的权利，并仅授予我们为提供、同步和保护服务所必需的处理权限。';

  @override
  String get termsSectionAvailabilityTitle => '7. 服务变更、费用与可用性';

  @override
  String get termsSectionAvailabilityBody =>
      '我们会合理维护服务，但网络、第三方平台、维护或不可抗力可能造成短暂中断。新增收费功能会在购买前明确价格、期限和退款规则，不会因本协议直接产生未告知的收费。';

  @override
  String get termsSectionTerminationTitle => '8. 暂停、终止与注销';

  @override
  String get termsSectionTerminationBody =>
      '违反法律、本协议或危害账号与系统安全时，我们可采取提醒、限制功能、退出设备、暂停或终止账号等必要措施。你可以申请注销账号；完成身份核验并处理法定留存事项后，我们将按隐私政策处理相关数据。';

  @override
  String get termsSectionLiabilityTitle => '9. 责任与争议处理';

  @override
  String get termsSectionLiabilityBody =>
      '我们对因故意或重大过失、违法处理个人信息等依法应承担的责任不作不当排除。因使用未经核验的学习或 AI 内容直接作出临床决定造成的风险，应由实际决策者依法律和专业规范承担。争议应先友好协商；协商不成的，按中华人民共和国法律向有管辖权的人民法院处理。';

  @override
  String get termsSectionChangesTitle => '10. 协议更新与联系';

  @override
  String get termsSectionChangesBody =>
      '重大变化会通过应用内显著提示告知；继续使用前需要重新同意的，我们会再次征求你的选择。服务、投诉或账号问题请联系 zengxiangruiit@gmail.com，网站为 mingmingzeng.com。';

  @override
  String get loginAgreementLead => '我已阅读并同意';

  @override
  String get loginAgreementAnd => '和';

  @override
  String get loginAgreementConsentRequired => '请先阅读并同意用户服务协议和隐私政策。';

  @override
  String get slideCaptchaMingmingTitle => '铭铭的安全拼图';

  @override
  String get slideCaptchaInstruction => '拖动铭铭拼图，把她送回正确的位置。';

  @override
  String get slideCaptchaDragHint => '按住铭铭向右滑动';

  @override
  String get slideCaptchaRetryMessage => '还差一点，铭铭换了一个新位置。';

  @override
  String get slideCaptchaRefreshTooltip => '换一张拼图';

  @override
  String get slideCaptchaAccessibilityLabel => '拖动铭铭拼图完成安全验证';
}
