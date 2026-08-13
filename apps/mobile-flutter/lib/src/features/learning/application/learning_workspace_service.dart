import '../domain/entities/learning_workspace_snapshot.dart';

/// Provides local learning workspace data before backend APIs are connected.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class LearningWorkspaceService {
  const LearningWorkspaceService();

  /// Loads the current learner's medical vocabulary study workspace.
  LearningWorkspaceSnapshot loadWorkspace() {
    return const LearningWorkspaceSnapshot(
      todayDueCount: 12,
      estimatedMinutes: 18,
      memoryAlgorithmLabel: 'FSRS',
      departments: [
        MedicalDepartmentLearningStatus(
          code: 'cardiovascular_medicine',
          name: '心血管',
          masteredCount: 126,
          totalCount: 500,
          dueCount: 12,
        ),
        MedicalDepartmentLearningStatus(
          code: 'neurology',
          name: '神经',
          masteredCount: 84,
          totalCount: 500,
          dueCount: 9,
        ),
        MedicalDepartmentLearningStatus(
          code: 'laboratory_medicine',
          name: '检验',
          masteredCount: 72,
          totalCount: 500,
          dueCount: 6,
        ),
        MedicalDepartmentLearningStatus(
          code: 'medical_imaging',
          name: '影像',
          masteredCount: 58,
          totalCount: 500,
          dueCount: 5,
        ),
        MedicalDepartmentLearningStatus(
          code: 'obstetrics_gynecology',
          name: '妇产',
          masteredCount: 64,
          totalCount: 500,
          dueCount: 7,
        ),
      ],
      specialtyTracks: [
        MedicalSpecialtyTrack(
          title: '基础医学词',
          description: '先打稳 anatomy、physiology、pathology 等核心词根。',
          badgeLabel: '入门',
        ),
        MedicalSpecialtyTrack(
          title: '临床高频缩写',
          description: 'ECG、CHF、DVT、CBC 等缩写连接真实病历。',
          badgeLabel: '病历',
        ),
        MedicalSpecialtyTrack(
          title: '组合词专项',
          description: '把 myocardial infarction 这类组合词拆成可记忆结构。',
          badgeLabel: '铭铭有话说',
        ),
      ],
      sampleCards: [
        MedicalVocabularyPreviewCard(
          term: 'myocardial infarction',
          pronunciation: '/ˌmaɪ.oʊˈkɑːr.di.əl ɪnˈfɑːrk.ʃən/',
          definition: '心肌梗死',
          department: '心血管',
          description: 'Necrosis of heart muscle caused by prolonged ischemia.',
          isCompound: true,
          mingmingNote: 'myo 是肌肉，cardial 指心脏，infarction 是梗死。',
        ),
        MedicalVocabularyPreviewCard(
          term: 'arrhythmia',
          pronunciation: '/əˈrɪð.mi.ə/',
          definition: '心律失常',
          department: '心血管',
          description: 'Abnormal rhythm of cardiac electrical activity.',
          isCompound: false,
          mingmingNote: '临床题常和 palpitations、syncope、ECG 一起出现。',
        ),
      ],
    );
  }
}
