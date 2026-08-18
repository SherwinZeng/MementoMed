import '../domain/entities/home_dashboard_snapshot.dart';

/// Provides first-page dashboard data before remote APIs are connected.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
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
          code: 'learning_center',
          name: '学习中心',
          description: '词卡、科室词库、病例推理和药物计算放在同一条训练线上。',
          actionLabels: ['词卡', '临床题', '计算'],
          iconCode: 'learning_center',
          tone: MedicalDashboardTone.mint,
        ),
        MedicalFeatureModule(
          code: 'calendar_todo',
          name: '日历待办',
          description: '今天该背、该练、该交班的安排，铭铭按优先级提醒。',
          actionLabels: ['日程', '提醒'],
          iconCode: 'calendar_todo',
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
          actionLabels: ['档案', '错题'],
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
