part of '../pages/memento_profile_page.dart';

// Profile header, summary, and residency overview widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _ProfileTopBar extends StatelessWidget {
  const _ProfileTopBar({
    required this.title,
    required this.notificationTooltip,
    required this.settingsTooltip,
    required this.onNotificationPressed,
    required this.onSettingsPressed,
  });

  final String title;
  final String notificationTooltip;
  final String settingsTooltip;
  final VoidCallback onNotificationPressed;
  final VoidCallback onSettingsPressed;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: Text(title, style: Theme.of(context).textTheme.headlineLarge),
        ),
        _ProfileIconButton(
          tooltip: notificationTooltip,
          icon: Icons.notifications_none_rounded,
          onPressed: onNotificationPressed,
        ),
        const SizedBox(width: 10),
        _ProfileIconButton(
          tooltip: settingsTooltip,
          icon: Icons.settings_outlined,
          onPressed: onSettingsPressed,
        ),
      ],
    );
  }
}

class _ProfileIconButton extends StatelessWidget {
  const _ProfileIconButton({
    required this.tooltip,
    required this.icon,
    required this.onPressed,
  });

  final String tooltip;
  final IconData icon;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return IconButton(
      tooltip: tooltip,
      onPressed: onPressed,
      style: IconButton.styleFrom(
        backgroundColor: Theme.of(context).colorScheme.surface,
        foregroundColor: isDark
            ? const Color(0xFFEBD0C5)
            : const Color(0xFF5B4138),
        fixedSize: const Size(52, 52),
        side: BorderSide(color: Theme.of(context).colorScheme.outlineVariant),
        elevation: 4,
        shadowColor: Colors.black.withAlpha(isDark ? 42 : 24),
      ),
      icon: Icon(icon, size: 24),
    );
  }
}

class _ProfileHeroCard extends StatelessWidget {
  const _ProfileHeroCard({
    required this.badgeLabel,
    required this.title,
    required this.description,
    required this.buttonLabel,
    required this.companionLabel,
    required this.onEditPressed,
  });

  final String badgeLabel;
  final String title;
  final String description;
  final String buttonLabel;
  final String companionLabel;
  final VoidCallback onEditPressed;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        return Container(
          constraints: const BoxConstraints(minHeight: 320),
          padding: const EdgeInsets.all(18),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            gradient: const LinearGradient(
              colors: [Color(0xFF4A3A34), Color(0xFF214B52), Color(0xFF0F9AA4)],
              stops: [0, 0.62, 1],
            ),
            boxShadow: [
              BoxShadow(
                color: const Color(0xFF0F6F75).withAlpha(34),
                blurRadius: 22,
                offset: const Offset(0, 14),
              ),
            ],
          ),
          child: ClipRRect(
            borderRadius: BorderRadius.circular(8),
            child: Stack(
              children: [
                const Positioned.fill(child: _ProfileHeroGridOverlay()),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _HeroBadge(label: badgeLabel),
                    const SizedBox(height: 34),
                    Row(
                      crossAxisAlignment: CrossAxisAlignment.end,
                      children: [
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                title,
                                style: Theme.of(context)
                                    .textTheme
                                    .headlineMedium
                                    ?.copyWith(
                                      color: Colors.white,
                                      fontSize: 27,
                                      height: 1.08,
                                    ),
                              ),
                              const SizedBox(height: 16),
                              Text(
                                description,
                                style: Theme.of(context).textTheme.bodyMedium
                                    ?.copyWith(
                                      color: Colors.white.withAlpha(220),
                                      fontWeight: FontWeight.w700,
                                    ),
                              ),
                              const SizedBox(height: 22),
                              SizedBox(
                                width: 164,
                                height: 58,
                                child: FilledButton.icon(
                                  onPressed: onEditPressed,
                                  style: FilledButton.styleFrom(
                                    backgroundColor: Colors.white,
                                    foregroundColor:
                                        MementoMedTheme.clinicalTeal,
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 12,
                                    ),
                                    shape: RoundedRectangleBorder(
                                      borderRadius: BorderRadius.circular(8),
                                    ),
                                  ),
                                  icon: const Icon(
                                    Icons.edit_outlined,
                                    size: 20,
                                  ),
                                  label: FittedBox(
                                    fit: BoxFit.scaleDown,
                                    child: Text(
                                      buttonLabel,
                                      maxLines: 1,
                                      softWrap: false,
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                        const SizedBox(width: 18),
                        Transform.rotate(
                          angle: 0.035,
                          child: _MingmingMiniPoster(
                            width: 124,
                            label: companionLabel,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _HeroBadge extends StatelessWidget {
  const _HeroBadge({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      decoration: BoxDecoration(
        color: const Color(0xFFFFCDBB),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          const Icon(
            Icons.verified_outlined,
            size: 18,
            color: Color(0xFF3F342F),
          ),
          const SizedBox(width: 8),
          Text(
            label,
            style: const TextStyle(
              color: Color(0xFF3F342F),
              fontSize: 14,
              fontWeight: FontWeight.w800,
            ),
          ),
        ],
      ),
    );
  }
}

class _MingmingMiniPoster extends StatelessWidget {
  const _MingmingMiniPoster({required this.width, required this.label});

  final double width;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: width,
      height: 176,
      clipBehavior: Clip.antiAlias,
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(8),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(24),
            blurRadius: 16,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Stack(
        children: [
          Positioned.fill(
            child: MingmingBrandImage(
              width: width,
              height: 176,
              borderRadius: BorderRadius.circular(8),
              fit: BoxFit.cover,
              alignment: Alignment.topCenter,
            ),
          ),
          Positioned(
            left: 8,
            right: 8,
            bottom: 10,
            child: Container(
              padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 8),
              decoration: BoxDecoration(
                color: const Color(0xFFFFD0BE),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(
                label,
                textAlign: TextAlign.center,
                style: const TextStyle(
                  color: Color(0xFF4B332B),
                  fontSize: 12,
                  fontWeight: FontWeight.w800,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _ProfileStatStrip extends StatelessWidget {
  const _ProfileStatStrip({
    required this.firstValue,
    required this.firstLabel,
    required this.secondValue,
    required this.secondLabel,
    required this.thirdValue,
    required this.thirdLabel,
  });

  final String firstValue;
  final String firstLabel;
  final String secondValue;
  final String secondLabel;
  final String thirdValue;
  final String thirdLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _ProfileStatCard(
            value: firstValue,
            label: firstLabel,
            accent: const Color(0xFF5B4138),
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: _ProfileStatCard(
            value: secondValue,
            label: secondLabel,
            accent: MementoMedTheme.clinicalTeal,
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: _ProfileStatCard(
            value: thirdValue,
            label: thirdLabel,
            accent: const Color(0xFFE95B4D),
          ),
        ),
      ],
    );
  }
}

class _ProfileStatCard extends StatelessWidget {
  const _ProfileStatCard({
    required this.value,
    required this.label,
    required this.accent,
  });

  final String value;
  final String label;
  final Color accent;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      height: 108,
      padding: const EdgeInsets.fromLTRB(12, 13, 12, 10),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(12),
            blurRadius: 12,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Stack(
        children: [
          Positioned(
            left: 0,
            top: 0,
            right: 0,
            child: Container(
              height: 4,
              decoration: BoxDecoration(
                color: accent,
                borderRadius: BorderRadius.circular(8),
              ),
            ),
          ),
          Positioned.fill(
            top: 8,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Text(
                  value,
                  style: Theme.of(
                    context,
                  ).textTheme.headlineMedium?.copyWith(fontSize: 24),
                ),
                const SizedBox(height: 8),
                Text(
                  label,
                  maxLines: 2,
                  softWrap: true,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _ProfileSectionHeader extends StatelessWidget {
  const _ProfileSectionHeader({required this.title, required this.actionLabel});

  final String title;
  final String actionLabel;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: Text(
            title,
            style: Theme.of(
              context,
            ).textTheme.headlineMedium?.copyWith(fontSize: 22),
          ),
        ),
        Text(
          actionLabel,
          style: Theme.of(context).textTheme.labelLarge?.copyWith(fontSize: 14),
        ),
      ],
    );
  }
}
