part of 'memento_login_page.dart';

const _clinicalTrainingStageCodes = <String>[
  'medical_student',
  'clinical_intern',
  'resident_physician',
  'practicing_clinician',
];

const _primaryMedicalDepartmentCodes = <String>[
  'cardiovascular_medicine',
  'neurology',
  'laboratory_medicine',
  'medical_imaging',
  'obstetrics_and_gynecology',
];

/// Personal medical learning profile editor for the authenticated learner.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoPersonalProfilePage extends StatefulWidget {
  const _MementoPersonalProfilePage({
    required this.authController,
    required this.initialSession,
  });

  final MementoAuthController authController;
  final LoginSessionSnapshot initialSession;

  @override
  State<_MementoPersonalProfilePage> createState() =>
      _MementoPersonalProfilePageState();
}

class _MementoPersonalProfilePageState
    extends State<_MementoPersonalProfilePage> {
  final GlobalKey<FormState> _formKey = GlobalKey<FormState>();
  late final TextEditingController _displayNameController;
  String? _clinicalTrainingStage;
  String? _primaryDepartment;
  bool _saving = false;

  @override
  void initState() {
    super.initState();
    _displayNameController = TextEditingController(
      text: widget.initialSession.displayName,
    );
    _clinicalTrainingStage = _knownValueOrNull(
      widget.initialSession.clinicalTrainingStage,
      _clinicalTrainingStageCodes,
    );
    _primaryDepartment = _knownValueOrNull(
      widget.initialSession.primaryDepartment,
      _primaryMedicalDepartmentCodes,
    );
  }

  @override
  void dispose() {
    _displayNameController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: CustomScrollView(
                  slivers: [
                    SliverToBoxAdapter(child: _buildHeader(context)),
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 10, 18, 30),
                      sliver: SliverList.list(
                        children: [
                          MementoMingmingCompanion(
                            title: context.l10n.personalProfileMingmingTitle,
                            message:
                                context.l10n.personalProfileMingmingMessage,
                          ),
                          const SizedBox(height: 14),
                          _buildProfileForm(context),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildHeader(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(14, 8, 18, 4),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          IconButton.outlined(
            onPressed: _saving ? null : () => Navigator.of(context).pop(),
            icon: const Icon(Icons.arrow_back_rounded),
            tooltip: MaterialLocalizations.of(context).backButtonTooltip,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  context.l10n.personalProfilePageTitle,
                  style: Theme.of(context).textTheme.headlineSmall,
                ),
                const SizedBox(height: 5),
                Text(
                  context.l10n.personalProfilePageDescription,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildProfileForm(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Form(
        key: _formKey,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            TextFormField(
              controller: _displayNameController,
              enabled: !_saving,
              maxLength: 40,
              textInputAction: TextInputAction.done,
              autofillHints: const [AutofillHints.nickname],
              decoration: InputDecoration(
                labelText: context.l10n.personalProfileNicknameLabel,
                hintText: context.l10n.personalProfileNicknameHint,
                prefixIcon: const Icon(Icons.person_outline_rounded),
                border: const OutlineInputBorder(),
              ),
              validator: (value) {
                final displayName = value?.trim() ?? '';
                if (displayName.isEmpty) {
                  return context.l10n.personalProfileNicknameRequired;
                }
                if (displayName.length > 40) {
                  return context.l10n.personalProfileNicknameTooLong;
                }
                return null;
              },
            ),
            const SizedBox(height: 12),
            DropdownButtonFormField<String>(
              initialValue: _clinicalTrainingStage,
              isExpanded: true,
              decoration: InputDecoration(
                labelText: context.l10n.personalProfileTrainingStageLabel,
                prefixIcon: const Icon(Icons.school_outlined),
                border: const OutlineInputBorder(),
              ),
              hint: Text(context.l10n.personalProfileSelectionHint),
              items: _clinicalTrainingStageCodes
                  .map(
                    (code) => DropdownMenuItem<String>(
                      value: code,
                      child: Text(
                        _resolveClinicalTrainingStageLabel(context, code),
                      ),
                    ),
                  )
                  .toList(growable: false),
              onChanged: _saving
                  ? null
                  : (value) => setState(() => _clinicalTrainingStage = value),
              validator: (value) => value == null
                  ? context.l10n.personalProfileSelectionRequired
                  : null,
            ),
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              initialValue: _primaryDepartment,
              isExpanded: true,
              decoration: InputDecoration(
                labelText: context.l10n.personalProfileDepartmentLabel,
                prefixIcon: const Icon(Icons.local_hospital_outlined),
                border: const OutlineInputBorder(),
              ),
              hint: Text(context.l10n.personalProfileSelectionHint),
              items: _primaryMedicalDepartmentCodes
                  .map(
                    (code) => DropdownMenuItem<String>(
                      value: code,
                      child: Text(
                        _resolvePrimaryMedicalDepartmentLabel(context, code),
                      ),
                    ),
                  )
                  .toList(growable: false),
              onChanged: _saving
                  ? null
                  : (value) => setState(() => _primaryDepartment = value),
              validator: (value) => value == null
                  ? context.l10n.personalProfileSelectionRequired
                  : null,
            ),
            const SizedBox(height: 16),
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: colorScheme.primaryContainer.withValues(alpha: 0.34),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    Icons.lock_outline_rounded,
                    size: 20,
                    color: colorScheme.primary,
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      context.l10n.personalProfilePrivacyNote,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 18),
            SizedBox(
              width: double.infinity,
              height: 52,
              child: FilledButton.icon(
                onPressed: _saving ? null : _save,
                icon: _saving
                    ? const SizedBox(
                        width: 18,
                        height: 18,
                        child: CircularProgressIndicator(strokeWidth: 2),
                      )
                    : const Icon(Icons.save_outlined),
                label: Text(
                  _saving
                      ? context.l10n.personalProfileSaving
                      : context.l10n.personalProfileSaveButton,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _save() async {
    FocusManager.instance.primaryFocus?.unfocus();
    await Future<void>.delayed(const Duration(milliseconds: 80));
    if (!(_formKey.currentState?.validate() ?? false)) {
      return;
    }
    setState(() => _saving = true);
    try {
      await widget.authController.updateCurrentProfile(
        displayName: _displayNameController.text.trim(),
        clinicalTrainingStage: _clinicalTrainingStage!,
        primaryDepartment: _primaryDepartment!,
      );
      if (!mounted) {
        return;
      }
      Navigator.of(context).pop(true);
    } catch (error) {
      if (!mounted) {
        return;
      }
      MementoAuthFeedback.show(
        context,
        message: _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.personalProfileSaveFailed,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _saving = false);
      }
    }
  }
}

String? _knownValueOrNull(String value, List<String> supportedValues) {
  return supportedValues.contains(value) ? value : null;
}

String _resolveClinicalTrainingStageLabel(BuildContext context, String code) {
  return switch (code) {
    'medical_student' => context.l10n.clinicalTrainingStageMedicalStudent,
    'clinical_intern' => context.l10n.clinicalTrainingStageClinicalIntern,
    'resident_physician' => context.l10n.clinicalTrainingStageResidentPhysician,
    'practicing_clinician' =>
      context.l10n.clinicalTrainingStagePracticingClinician,
    _ => context.l10n.personalProfileIncomplete,
  };
}

String _resolvePrimaryMedicalDepartmentLabel(
  BuildContext context,
  String code,
) {
  return switch (code) {
    'cardiovascular_medicine' =>
      context.l10n.medicalDepartmentCardiovascularMedicine,
    'neurology' => context.l10n.medicalDepartmentNeurology,
    'laboratory_medicine' => context.l10n.medicalDepartmentLaboratoryMedicine,
    'medical_imaging' => context.l10n.medicalDepartmentMedicalImaging,
    'obstetrics_and_gynecology' =>
      context.l10n.medicalDepartmentObstetricsGynecology,
    _ => context.l10n.personalProfileIncomplete,
  };
}
