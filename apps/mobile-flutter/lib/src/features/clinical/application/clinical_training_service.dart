import '../domain/entities/clinical_training_snapshot.dart';

/// Provides local clinical training data before backend APIs are connected.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ClinicalTrainingService {
  const ClinicalTrainingService();

  /// Loads today's clinical reasoning and calculation training workspace.
  ClinicalTrainingSnapshot loadTrainingWorkspace() {
    return const ClinicalTrainingSnapshot(
      todayCaseCount: 5,
      accuracyLabel: '76%',
      averageReasoningMinutes: 6,
      tracks: [
        ClinicalTrainingTrack(
          title: '病例推理',
          description: '从主诉、病史、查体到诊断路径，练真实临床思维。',
          metricLabel: '3 题待练',
          iconCode: 'case_reasoning',
        ),
        ClinicalTrainingTrack(
          title: '检验影像',
          description: '把异常值、影像关键词和疾病鉴别连在一起。',
          metricLabel: '2 题待练',
          iconCode: 'lab_imaging',
        ),
        ClinicalTrainingTrack(
          title: '药物计算',
          description: '剂量、滴速、补液、电解质和抗凝计算专项训练。',
          metricLabel: '薄弱项',
          iconCode: 'drug_calculation',
        ),
      ],
      caseQueue: [
        ClinicalCaseQueueItem(
          title: '心衰症状判断与处理顺序',
          subtitle: '呼吸困难、下肢水肿、BNP 升高，先判断危险程度。',
          tags: ['心血管', '急诊思路', '用药顺序'],
          priorityLabel: '今日',
        ),
        ClinicalCaseQueueItem(
          title: '贫血检验单解读',
          subtitle: 'Hb、MCV、铁蛋白和网织红细胞一起看。',
          tags: ['检验', '鉴别诊断'],
          priorityLabel: '复盘',
        ),
      ],
    );
  }
}
