import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../domain/entities/learning_plan_preference.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';

/// First-time learner plan setup before daily study sessions.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class LearningPlanSetupPage extends StatefulWidget {
  const LearningPlanSetupPage({
    required this.dailyNewCardsPlan,
    required this.departments,
    this.initialDailyNewCards,
    this.initialDepartmentCodes = const [],
    super.key,
  });

  final MedicalDailyNewCardsPlan dailyNewCardsPlan;
  final List<MedicalDepartmentLearningStatus> departments;
  final int? initialDailyNewCards;
  final List<String> initialDepartmentCodes;

  @override
  State<LearningPlanSetupPage> createState() => _LearningPlanSetupPageState();
}

class _LearningPlanSetupPageState extends State<LearningPlanSetupPage> {
  late int _selectedDailyNewCards;
  late final Set<String> _selectedDepartmentCodes;

  @override
  void initState() {
    super.initState();
    _selectedDailyNewCards =
        widget.initialDailyNewCards ??
        widget.dailyNewCardsPlan.defaultDailyNewCards;
    _selectedDepartmentCodes = widget.initialDepartmentCodes.toSet();
  }

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    final canSave = _selectedDepartmentCodes.isNotEmpty;

    return Scaffold(
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Align(
              alignment: Alignment.topCenter,
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: LayoutBuilder(
                  builder: (context, constraints) {
                    final viewportHeight =
                        constraints.hasBoundedHeight &&
                            constraints.maxHeight.isFinite
                        ? constraints.maxHeight
                        : MediaQuery.sizeOf(context).height -
                              MediaQuery.paddingOf(context).vertical;

                    return SizedBox(
                      height: viewportHeight,
                      child: Stack(
                        children: [
                          Positioned.fill(
                            child: SingleChildScrollView(
                              padding: const EdgeInsets.fromLTRB(
                                18,
                                12,
                                18,
                                104,
                              ),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  _LearningPlanHeader(
                                    title: l10n.learningPlanSetupTitle,
                                    subtitle: l10n.learningPlanSetupSubtitle,
                                    onBack: () => Navigator.of(context).pop(),
                                  ),
                                  const SizedBox(height: 16),
                                  _LearningPlanMingmingCard(
                                    message: l10n.learningPlanSetupMingmingTip,
                                  ),
                                  const SizedBox(height: 18),
                                  _LearningPlanDepartmentSection(
                                    departments: widget.departments,
                                    selectedDepartmentCodes:
                                        _selectedDepartmentCodes,
                                    onDepartmentToggled: _toggleDepartment,
                                  ),
                                  const SizedBox(height: 18),
                                  _DailyNewCardsWheelPicker(
                                    plan: widget.dailyNewCardsPlan,
                                    selectedDailyNewCards:
                                        _selectedDailyNewCards,
                                    onChanged: (dailyNewCards) {
                                      setState(() {
                                        _selectedDailyNewCards = dailyNewCards;
                                      });
                                    },
                                  ),
                                ],
                              ),
                            ),
                          ),
                          Positioned(
                            left: 18,
                            right: 18,
                            bottom: 16,
                            child: SizedBox(
                              width: double.infinity,
                              height: 52,
                              child: FilledButton.icon(
                                onPressed: canSave ? _savePlan : null,
                                icon: const Icon(Icons.check_rounded),
                                label: Text(
                                  canSave
                                      ? l10n.learningPlanSetupSaveButton
                                      : l10n.learningPlanSelectDepartmentBeforeSave,
                                ),
                                style: FilledButton.styleFrom(
                                  shape: RoundedRectangleBorder(
                                    borderRadius: BorderRadius.circular(8),
                                  ),
                                  textStyle: const TextStyle(
                                    fontSize: 16,
                                    fontWeight: FontWeight.w900,
                                  ),
                                ),
                              ),
                            ),
                          ),
                        ],
                      ),
                    );
                  },
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  void _toggleDepartment(MedicalDepartmentLearningStatus department) {
    setState(() {
      if (_selectedDepartmentCodes.contains(department.code)) {
        _selectedDepartmentCodes.remove(department.code);
      } else {
        _selectedDepartmentCodes.add(department.code);
      }
    });
  }

  void _savePlan() {
    if (_selectedDepartmentCodes.isEmpty) {
      return;
    }

    Navigator.of(context).pop(
      LearningPlanPreference(
        dailyNewCards: _selectedDailyNewCards,
        departmentCodes: _selectedDepartmentCodes,
      ),
    );
  }
}

class _LearningPlanDepartmentSection extends StatelessWidget {
  const _LearningPlanDepartmentSection({
    required this.departments,
    required this.selectedDepartmentCodes,
    required this.onDepartmentToggled,
  });

  final List<MedicalDepartmentLearningStatus> departments;
  final Set<String> selectedDepartmentCodes;
  final ValueChanged<MedicalDepartmentLearningStatus> onDepartmentToggled;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            Text(
              l10n.learningPlanDepartmentTitle,
              style: Theme.of(context).textTheme.headlineMedium,
            ),
            _LearningPlanBadge(
              label: l10n.studySessionSelectedDepartmentCount(
                selectedDepartmentCodes.length,
              ),
            ),
          ],
        ),
        const SizedBox(height: 8),
        Text(
          l10n.learningPlanDepartmentDescription,
          style: Theme.of(context).textTheme.bodyLarge,
        ),
        const SizedBox(height: 12),
        SizedBox(
          height: 314,
          child: GridView.builder(
            padding: EdgeInsets.zero,
            itemCount: departments.length,
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 2,
              crossAxisSpacing: 9,
              mainAxisSpacing: 9,
              mainAxisExtent: 72,
            ),
            itemBuilder: (context, index) {
              final department = departments[index];
              return _LearningPlanDepartmentTile(
                department: department,
                selected: selectedDepartmentCodes.contains(department.code),
                onTap: () => onDepartmentToggled(department),
              );
            },
          ),
        ),
      ],
    );
  }
}

class _LearningPlanDepartmentTile extends StatelessWidget {
  const _LearningPlanDepartmentTile({
    required this.department,
    required this.selected,
    required this.onTap,
  });

  final MedicalDepartmentLearningStatus department;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Material(
      color: selected ? colorScheme.primary.withAlpha(18) : colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 160),
          padding: const EdgeInsets.symmetric(horizontal: 11, vertical: 9),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(
              color: selected
                  ? colorScheme.primary.withAlpha(140)
                  : colorScheme.outlineVariant,
            ),
          ),
          child: Row(
            children: [
              Icon(
                selected
                    ? Icons.check_circle_rounded
                    : Icons.add_circle_outline_rounded,
                color: colorScheme.primary,
                size: 22,
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      department.name,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: Theme.of(context).textTheme.titleSmall?.copyWith(
                        fontWeight: FontWeight.w900,
                        height: 1.2,
                      ),
                    ),
                    const SizedBox(height: 3),
                    Text(
                      context.l10n.learningDepartmentTerms(
                        department.totalCount,
                      ),
                      style: Theme.of(context).textTheme.labelSmall?.copyWith(
                        color: colorScheme.primary,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _DailyNewCardsWheelPicker extends StatefulWidget {
  const _DailyNewCardsWheelPicker({
    required this.plan,
    required this.selectedDailyNewCards,
    required this.onChanged,
  });

  final MedicalDailyNewCardsPlan plan;
  final int selectedDailyNewCards;
  final ValueChanged<int> onChanged;

  @override
  State<_DailyNewCardsWheelPicker> createState() =>
      _DailyNewCardsWheelPickerState();
}

class _DailyNewCardsWheelPickerState extends State<_DailyNewCardsWheelPicker> {
  late final FixedExtentScrollController _controller;

  List<int> get _options => widget.plan.selectableDailyNewCards;

  @override
  void initState() {
    super.initState();
    _controller = FixedExtentScrollController(
      initialItem: _indexFor(widget.selectedDailyNewCards),
    );
  }

  @override
  void didUpdateWidget(covariant _DailyNewCardsWheelPicker oldWidget) {
    super.didUpdateWidget(oldWidget);
    final nextIndex = _indexFor(widget.selectedDailyNewCards);
    if (_controller.hasClients && _controller.selectedItem != nextIndex) {
      _controller.jumpToItem(nextIndex);
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  int _indexFor(int dailyNewCards) {
    final exactIndex = _options.indexOf(dailyNewCards);
    if (exactIndex >= 0) {
      return exactIndex;
    }

    var closestIndex = 0;
    var closestDistance = (dailyNewCards - _options.first).abs();
    for (var index = 1; index < _options.length; index += 1) {
      final distance = (dailyNewCards - _options[index]).abs();
      if (distance < closestDistance) {
        closestDistance = distance;
        closestIndex = index;
      }
    }
    return closestIndex;
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final l10n = context.l10n;
    final selectedDailyNewCards = widget.selectedDailyNewCards;
    final estimatedMinutes = widget.plan.estimatedMinutesFor(
      selectedDailyNewCards,
    );

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: Theme.of(context).brightness == Brightness.dark
            ? const Color(0xFF143034)
            : Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Wrap(
            spacing: 8,
            runSpacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              Text(
                l10n.learningPlanDailyNewCardsTitle,
                style: Theme.of(context).textTheme.headlineMedium,
              ),
              _LearningPlanBadge(
                label: l10n.studySessionDailyNewCardsDefault(
                  widget.plan.defaultDailyNewCards,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Text(
            l10n.learningPlanDailyNewCardsDescription,
            style: Theme.of(context).textTheme.bodyLarge,
          ),
          const SizedBox(height: 16),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(18),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Row(
              children: [
                Icon(Icons.style_rounded, color: colorScheme.primary),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    l10n.studySessionSelectedDailyNewCards(
                      selectedDailyNewCards,
                    ),
                    style: Theme.of(context).textTheme.titleMedium,
                  ),
                ),
                Text(
                  '$selectedDailyNewCards',
                  style: Theme.of(context).textTheme.headlineLarge?.copyWith(
                    color: colorScheme.primary,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 14),
          Text(
            l10n.studySessionDailyNewCardsPickerHint,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 10),
          SizedBox(
            height: 188,
            child: Stack(
              alignment: Alignment.center,
              children: [
                ListWheelScrollView.useDelegate(
                  controller: _controller,
                  itemExtent: 46,
                  diameterRatio: 1.55,
                  perspective: 0.002,
                  physics: const FixedExtentScrollPhysics(),
                  overAndUnderCenterOpacity: 0.42,
                  onSelectedItemChanged: (index) {
                    widget.onChanged(_options[index]);
                  },
                  childDelegate: ListWheelChildBuilderDelegate(
                    childCount: _options.length,
                    builder: (context, index) {
                      final value = _options[index];
                      final selected = value == selectedDailyNewCards;
                      return Center(
                        child: Text(
                          l10n.studySessionPickerNewCardsItem(value),
                          style: TextStyle(
                            color: selected
                                ? colorScheme.primary
                                : colorScheme.onSurface.withAlpha(150),
                            fontSize: selected ? 26 : 18,
                            fontWeight: selected
                                ? FontWeight.w900
                                : FontWeight.w800,
                          ),
                        ),
                      );
                    },
                  ),
                ),
                IgnorePointer(
                  child: Container(
                    height: 50,
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(8),
                      border: Border.symmetric(
                        horizontal: BorderSide(
                          color: colorScheme.primary.withAlpha(120),
                          width: 1.4,
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              _LearningPlanMetricChip(
                icon: Icons.today_rounded,
                label: l10n.studySessionPlanNewCards(selectedDailyNewCards),
              ),
              _LearningPlanMetricChip(
                icon: Icons.schedule_rounded,
                label: l10n.studySessionEstimatedStudyMinutes(estimatedMinutes),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _LearningPlanHeader extends StatelessWidget {
  const _LearningPlanHeader({
    required this.title,
    required this.subtitle,
    required this.onBack,
  });

  final String title;
  final String subtitle;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        IconButton(
          onPressed: onBack,
          icon: const Icon(Icons.arrow_back_rounded),
          tooltip: MaterialLocalizations.of(context).backButtonTooltip,
        ),
        const SizedBox(width: 8),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(title, style: Theme.of(context).textTheme.headlineLarge),
              const SizedBox(height: 6),
              Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
            ],
          ),
        ),
      ],
    );
  }
}

class _LearningPlanMingmingCard extends StatelessWidget {
  const _LearningPlanMingmingCard({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF143034) : const Color(0xFFEAF8F6),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.primary.withAlpha(45)),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          MingmingBrandImage(
            width: 62,
            height: 70,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              message,
              style: Theme.of(context).textTheme.bodyLarge?.copyWith(
                color: isDark ? Colors.white : MementoMedTheme.ink,
                fontWeight: FontWeight.w900,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _LearningPlanMetricChip extends StatelessWidget {
  const _LearningPlanMetricChip({required this.icon, required this.label});

  final IconData icon;
  final String label;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
      decoration: BoxDecoration(
        color: colorScheme.primary.withAlpha(14),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.primary.withAlpha(35)),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(icon, size: 16, color: colorScheme.primary),
          const SizedBox(width: 6),
          Text(
            label,
            style: const TextStyle(
              color: MementoMedTheme.clinicalTeal,
              fontSize: 12,
              fontWeight: FontWeight.w900,
            ),
          ),
        ],
      ),
    );
  }
}

class _LearningPlanBadge extends StatelessWidget {
  const _LearningPlanBadge({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 7),
      decoration: BoxDecoration(
        color: colorScheme.primary.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        style: const TextStyle(
          color: MementoMedTheme.clinicalTeal,
          fontSize: 12,
          fontWeight: FontWeight.w900,
        ),
      ),
    );
  }
}
