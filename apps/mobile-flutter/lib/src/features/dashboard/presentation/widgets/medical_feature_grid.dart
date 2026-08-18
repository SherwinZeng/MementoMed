import 'package:flutter/material.dart';

import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../domain/entities/home_dashboard_snapshot.dart';
import 'dashboard_visuals.dart';

/// Renders the first-page medical capability cards.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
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
    if (modules.isEmpty) {
      return const SizedBox.shrink();
    }

    return LayoutBuilder(
      builder: (context, constraints) {
        final featuredModule = modules.first;
        final compactModules = modules.skip(1).toList(growable: false);
        final compactItemWidth = (constraints.maxWidth - 12) / 2;

        return Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            _FeaturedMedicalLearningCard(
              module: featuredModule,
              onTap: () => onModuleSelected(featuredModule),
            ),
            const SizedBox(height: 12),
            Wrap(
              spacing: 12,
              runSpacing: 12,
              children: [
                for (final module in compactModules)
                  SizedBox(
                    width: compactItemWidth,
                    child: _CompactMedicalFeatureCard(
                      module: module,
                      onTap: () => onModuleSelected(module),
                    ),
                  ),
              ],
            ),
          ],
        );
      },
    );
  }
}

class _FeaturedMedicalLearningCard extends StatelessWidget {
  const _FeaturedMedicalLearningCard({
    required this.module,
    required this.onTap,
  });

  final MedicalFeatureModule module;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final style = DashboardVisuals.styleFor(module.tone);
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final cardColor = isDark ? const Color(0xFF143034) : Colors.white;
    final accentSurface = isDark
        ? Colors.white.withAlpha(20)
        : const Color(0xFFEAF8F6);

    return Material(
      color: cardColor,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          width: double.infinity,
          padding: const EdgeInsets.all(16),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        _FeatureBadge(
                          label: '铭铭推荐',
                          foreground: style.foreground,
                          background: style.softBadge,
                        ),
                        const SizedBox(height: 12),
                        Text(
                          module.name,
                          style: Theme.of(context).textTheme.headlineMedium,
                        ),
                        const SizedBox(height: 8),
                        Text(
                          module.description,
                          style: Theme.of(context).textTheme.bodyLarge,
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 12),
                  Stack(
                    alignment: Alignment.bottomRight,
                    children: [
                      MingmingBrandImage(
                        width: 84,
                        height: 98,
                        borderRadius: BorderRadius.circular(8),
                        fit: BoxFit.cover,
                      ),
                      Container(
                        width: 34,
                        height: 34,
                        decoration: BoxDecoration(
                          color: colorScheme.primary,
                          borderRadius: BorderRadius.circular(8),
                          border: Border.all(color: cardColor, width: 2),
                        ),
                        child: const Icon(
                          Icons.arrow_forward_rounded,
                          color: Colors.white,
                          size: 19,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
              const SizedBox(height: 14),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: accentSurface,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final actionLabel in module.actionLabels)
                      _FeatureBadge(
                        label: actionLabel,
                        foreground: style.foreground,
                        background: isDark
                            ? Colors.white.withAlpha(18)
                            : Colors.white,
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

class _CompactMedicalFeatureCard extends StatelessWidget {
  const _CompactMedicalFeatureCard({required this.module, required this.onTap});

  final MedicalFeatureModule module;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final style = DashboardVisuals.styleFor(module.tone);
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final foreground = isDark ? const Color(0xFF62DDE6) : style.foreground;
    final surface = isDark ? const Color(0xFF143034) : Colors.white;

    return Material(
      color: surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          height: 174,
          padding: const EdgeInsets.all(13),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Container(
                    width: 38,
                    height: 38,
                    decoration: BoxDecoration(
                      color: isDark
                          ? Colors.white.withAlpha(18)
                          : style.background,
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Icon(
                      DashboardVisuals.iconFor(module.iconCode),
                      color: foreground,
                      size: 22,
                    ),
                  ),
                  const Spacer(),
                  Icon(
                    Icons.arrow_forward_rounded,
                    color: colorScheme.primary,
                    size: 18,
                  ),
                ],
              ),
              const SizedBox(height: 11),
              Text(
                module.name,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: Theme.of(
                  context,
                ).textTheme.titleMedium?.copyWith(fontSize: 16),
              ),
              const SizedBox(height: 6),
              Expanded(
                child: Text(
                  module.description,
                  maxLines: 3,
                  overflow: TextOverflow.ellipsis,
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    fontSize: 12,
                    height: 1.25,
                    fontWeight: FontWeight.w700,
                  ),
                ),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 6,
                runSpacing: 6,
                children: [
                  for (final actionLabel in module.actionLabels.take(2))
                    _FeatureBadge(
                      label: actionLabel,
                      foreground: foreground,
                      background: isDark
                          ? Colors.white.withAlpha(18)
                          : style.softBadge,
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

class _FeatureBadge extends StatelessWidget {
  const _FeatureBadge({
    required this.label,
    required this.foreground,
    required this.background,
  });

  final String label;
  final Color foreground;
  final Color background;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 7),
      decoration: BoxDecoration(
        color: background,
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        maxLines: 1,
        overflow: TextOverflow.ellipsis,
        style: TextStyle(
          color: foreground,
          fontSize: 12,
          fontWeight: FontWeight.w900,
        ),
      ),
    );
  }
}
