import '../domain/entities/home_dashboard_snapshot.dart';

/// Provides first-page dashboard data before remote APIs are connected.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class HomeDashboardService {
  const HomeDashboardService();

  /// Loads today's medical study summary for the current learner.
  HomeDashboardSnapshot loadTodayHomeDashboard() {
    return const HomeDashboardSnapshot(
      dueReviewVocabularyCount: 12,
      clinicalExerciseCount: 5,
      residencyPendingCount: 2,
      featureModules: [
        MedicalFeatureModule(
          code: 'medical_learning',
          name: '学习模块',
          description: '医学英语词卡、科室词库、音标缩写、间隔复习。',
          actionLabels: ['词卡', '复习', '公式'],
          iconCode: 'neurology',
          tone: MedicalDashboardTone.mint,
        ),
        MedicalFeatureModule(
          code: 'clinical_training',
          name: '临床训练',
          description: '临床应用题、病例推理、检验影像、药物计算。',
          actionLabels: ['病例题', '计算题'],
          iconCode: 'clinical_question',
          tone: MedicalDashboardTone.blue,
        ),
        MedicalFeatureModule(
          code: 'residency_toolkit',
          name: '规培工具',
          description: '交班、病历、抢救流程、出科考试、带教反馈。',
          actionLabels: ['值班', '文书', '考试'],
          iconCode: 'residency',
          tone: MedicalDashboardTone.coral,
        ),
        MedicalFeatureModule(
          code: 'learner_growth',
          name: '个人成长',
          description: '错题、收藏、轮转进度、学习画像和提醒偏好。',
          actionLabels: ['画像', '错题'],
          iconCode: 'graduation',
          tone: MedicalDashboardTone.amber,
        ),
      ],
      priorityReminders: [
        MedicalPriorityReminder(
          code: 'cardiovascular_review',
          title: '复习心血管高频词',
          subtitle: 'myocardial infarction, arrhythmia 等',
          metric: 12,
          iconCode: 'book',
          tone: MedicalDashboardTone.mint,
        ),
        MedicalPriorityReminder(
          code: 'clinical_case_practice',
          title: '完成临床应用题',
          subtitle: '心衰症状判断与处理顺序',
          metric: 5,
          iconCode: 'stethoscope',
          tone: MedicalDashboardTone.blue,
        ),
      ],
    );
  }
}
