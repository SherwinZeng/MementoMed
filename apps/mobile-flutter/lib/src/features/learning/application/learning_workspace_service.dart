import '../domain/entities/learning_workspace_snapshot.dart';

/// Provides local learning workspace data before backend APIs are connected.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LearningWorkspaceService {
  const LearningWorkspaceService();

  static const _departmentCatalog =
      <({String code, String name, String englishName})>[
        (
          code: 'cardiovascular_medicine',
          name: '心血管内科',
          englishName: 'Cardiology',
        ),
        (
          code: 'respiratory_critical_care',
          name: '呼吸与危重症医学科',
          englishName: 'Pulmonary and Critical Care Medicine',
        ),
        (
          code: 'gastroenterology',
          name: '消化内科',
          englishName: 'Gastroenterology',
        ),
        (code: 'nephrology', name: '肾脏病科', englishName: 'Nephrology'),
        (code: 'hematology', name: '血液内科', englishName: 'Hematology'),
        (code: 'endocrinology', name: '内分泌科', englishName: 'Endocrinology'),
        (
          code: 'rheumatology',
          name: '风湿免疫科',
          englishName: 'Rheumatology and Immunology',
        ),
        (
          code: 'infectious_diseases',
          name: '感染病科',
          englishName: 'Infectious Diseases',
        ),
        (code: 'neurology', name: '神经内科', englishName: 'Neurology'),
        (code: 'oncology', name: '肿瘤科', englishName: 'Oncology'),
        (code: 'general_surgery', name: '普通外科', englishName: 'General Surgery'),
        (code: 'orthopedics', name: '骨科', englishName: 'Orthopedics'),
        (code: 'urology', name: '泌尿外科', englishName: 'Urology'),
        (
          code: 'thoracic_surgery',
          name: '胸外科',
          englishName: 'Thoracic Surgery',
        ),
        (
          code: 'cardiothoracic_surgery',
          name: '心脏大血管外科',
          englishName: 'Cardiovascular Surgery',
        ),
        (code: 'neurosurgery', name: '神经外科', englishName: 'Neurosurgery'),
        (
          code: 'burns_plastic_surgery',
          name: '烧伤整形科',
          englishName: 'Burns and Plastic Surgery',
        ),
        (
          code: 'obstetrics_and_gynecology',
          name: '妇产科',
          englishName: 'Obstetrics and Gynecology',
        ),
        (code: 'pediatrics', name: '儿科', englishName: 'Pediatrics'),
        (
          code: 'emergency_medicine',
          name: '急诊科',
          englishName: 'Emergency Medicine',
        ),
        (
          code: 'critical_care_medicine',
          name: '重症医学科',
          englishName: 'Critical Care Medicine',
        ),
        (code: 'anesthesiology', name: '麻醉科', englishName: 'Anesthesiology'),
        (code: 'dermatology', name: '皮肤科', englishName: 'Dermatology'),
        (code: 'ophthalmology', name: '眼科', englishName: 'Ophthalmology'),
        (
          code: 'otorhinolaryngology',
          name: '耳鼻咽喉头颈外科',
          englishName: 'Otorhinolaryngology Head and Neck Surgery',
        ),
        (code: 'psychiatry', name: '精神心理科', englishName: 'Psychiatry'),
        (code: 'geriatrics', name: '老年病科', englishName: 'Geriatrics'),
        (
          code: 'family_medicine',
          name: '全科医学科',
          englishName: 'Family Medicine',
        ),
        (
          code: 'medical_imaging',
          name: '医学影像科',
          englishName: 'Medical Imaging',
        ),
        (
          code: 'ultrasonography',
          name: '超声医学科',
          englishName: 'Ultrasound Medicine',
        ),
        (
          code: 'laboratory_medicine',
          name: '临床检验科',
          englishName: 'Laboratory Medicine',
        ),
        (code: 'pathology', name: '病理科', englishName: 'Pathology'),
        (
          code: 'nuclear_medicine',
          name: '核医学科',
          englishName: 'Nuclear Medicine',
        ),
        (
          code: 'rehabilitation_medicine',
          name: '康复医学科',
          englishName: 'Rehabilitation Medicine',
        ),
      ];

  /// Loads the current learner's medical vocabulary study workspace.
  LearningWorkspaceSnapshot loadWorkspace() {
    final departments = _departmentCatalog
        .map(
          (department) => MedicalDepartmentLearningStatus(
            code: department.code,
            name: department.name,
            englishName: department.englishName,
            masteredCount: 0,
            totalCount: 300,
            dueCount: 0,
          ),
        )
        .toList(growable: false);

    return LearningWorkspaceSnapshot(
      todayDueCount: 12,
      estimatedMinutes: 18,
      memoryAlgorithmLabel: 'FSRS',
      departments: departments,
      dailyNewCardsPlan: const MedicalDailyNewCardsPlan(
        minDailyNewCards: 10,
        maxDailyNewCards: 200,
        step: 5,
        defaultDailyNewCards: 50,
        estimatedMinutesPerTenCards: 4,
      ),
      specialtyTracks: const [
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
      sampleCards: const [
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
        MedicalVocabularyPreviewCard(
          term: 'ischemic stroke',
          pronunciation: '/ɪˈskiː.mɪk stroʊk/',
          definition: '缺血性卒中',
          department: '神经',
          description:
              'Brain injury caused by interrupted arterial blood flow.',
          isCompound: true,
          mingmingNote: 'ischemic 指缺血，stroke 在神经科常指卒中。',
        ),
        MedicalVocabularyPreviewCard(
          term: 'complete blood count',
          pronunciation: '/kəmˈpliːt blʌd kaʊnt/',
          definition: '全血细胞计数',
          department: '检验',
          description:
              'A blood test measuring red cells, white cells, and platelets.',
          isCompound: true,
          mingmingNote: 'CBC 是病历里最常见的检验缩写之一。',
        ),
        MedicalVocabularyPreviewCard(
          term: 'computed tomography',
          pronunciation: '/kəmˈpjuː.tɪd təˈmɑː.ɡrə.fi/',
          definition: '计算机断层扫描',
          department: '影像',
          description:
              'Cross-sectional imaging reconstructed from X-ray measurements.',
          isCompound: true,
          mingmingNote: 'computed 是计算生成，tomography 是断层成像。',
        ),
        MedicalVocabularyPreviewCard(
          term: 'preeclampsia',
          pronunciation: '/ˌpriː.ɪˈklæmp.si.ə/',
          definition: '子痫前期',
          department: '妇产',
          description:
              'Pregnancy disorder marked by hypertension and organ involvement.',
          isCompound: false,
          mingmingNote: 'pre- 表示之前，eclampsia 指子痫。',
        ),
      ],
    );
  }
}
