import '../domain/entities/residency_toolkit_snapshot.dart';

/// Provides local residency toolkit data before backend APIs are connected.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ResidencyToolkitService {
  const ResidencyToolkitService();

  /// Loads the current resident's rotation tools and shift checklist.
  ResidencyToolkitSnapshot loadToolkitWorkspace() {
    return const ResidencyToolkitSnapshot(
      currentRotation: '内科轮转',
      weekLabel: '第 3 周',
      pendingTaskCount: 2,
      toolkits: [
        ResidencyToolkitItem(
          title: '交班模板',
          description: '按主诉、诊断、重点风险、待处理事项整理交接。',
          badgeLabel: '值班',
          iconCode: 'handoff',
        ),
        ResidencyToolkitItem(
          title: '病历书写',
          description: '入院记录、首次病程、出院小结和上级查房要点。',
          badgeLabel: '文书',
          iconCode: 'medical_record',
        ),
        ResidencyToolkitItem(
          title: '抢救流程卡',
          description: '心肺复苏、休克、过敏反应等流程卡片化。',
          badgeLabel: '急救',
          iconCode: 'rescue',
        ),
        ResidencyToolkitItem(
          title: '出科考试',
          description: '题库进度、错题复盘和带教反馈统一归档。',
          badgeLabel: '考试',
          iconCode: 'exam',
        ),
      ],
      shiftChecklist: [
        ResidencyShiftChecklistItem(
          title: '夜班交接清单',
          description: '重点病人、异常检验、未完成医嘱和家属沟通。',
          statusLabel: '待补',
        ),
        ResidencyShiftChecklistItem(
          title: '出科题库复盘',
          description: '今晚复盘循环系统错题，再回看关联词卡。',
          statusLabel: '今日',
        ),
      ],
    );
  }
}
