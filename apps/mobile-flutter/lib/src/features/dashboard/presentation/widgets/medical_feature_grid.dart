import 'package:flutter/material.dart';

import '../../../../core/theme/memento_med_theme.dart';
import '../../domain/entities/home_dashboard_snapshot.dart';
import 'dashboard_visuals.dart';

/// Renders the first-page medical capability cards.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MedicalFeatureGrid extends StatelessWidget {
  const MedicalFeatureGrid({
    required this.modules,
    required this.onModuleSelected,
    super.key,
  });

  final List<MedicalFeatureModule> modules;
  final ValueChanged<MedicalFeatureModule> onModuleSelected;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final itemWidth = (constraints.maxWidth - 14) / 2;

        return Wrap(
          spacing: 14,
          runSpacing: 14,
          children: [
            for (final module in modules)
              SizedBox(
                width: itemWidth,
                child: _MedicalFeatureCard(
                  module: module,
                  onTap: () => onModuleSelected(module),
                ),
              ),
          ],
        );
      },
    );
  }
}

class _MedicalFeatureCard extends StatelessWidget {
  const _MedicalFeatureCard({required this.module, required this.onTap});

  final MedicalFeatureModule module;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final style = DashboardVisuals.styleFor(module.tone);
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final badgeColor = isDark
        ? Colors.white.withAlpha(28)
        : Colors.white.withAlpha(235);
    final actionForeground = isDark
        ? const Color(0xFF62DDE6)
        : MementoMedTheme.clinicalTeal;

    return Material(
      color: isDark ? const Color(0xFF143034) : style.background,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          height: 232,
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: style.border, width: 1.4),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Expanded(
                    child: Text(
                      module.name,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(
                        context,
                      ).textTheme.titleLarge?.copyWith(fontSize: 19),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Container(
                    width: 32,
                    height: 32,
                    decoration: BoxDecoration(
                      color: isDark
                          ? Colors.white.withAlpha(28)
                          : Colors.white.withAlpha(210),
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: Icon(
                      DashboardVisuals.iconFor(module.iconCode),
                      color: style.foreground,
                      size: 21,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 8),
              Text(
                module.description,
                maxLines: 4,
                softWrap: true,
                style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                  fontSize: 13,
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 12),
              Wrap(
                spacing: 8,
                runSpacing: 6,
                children: [
                  for (final actionLabel in module.actionLabels)
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 10,
                        vertical: 8,
                      ),
                      decoration: BoxDecoration(
                        color: badgeColor,
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Text(
                        actionLabel,
                        maxLines: 1,
                        softWrap: false,
                        style: TextStyle(
                          color: actionForeground,
                          fontSize: 13,
                          fontWeight: FontWeight.w800,
                        ),
                      ),
                    ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
