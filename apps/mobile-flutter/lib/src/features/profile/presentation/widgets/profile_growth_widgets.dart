part of '../pages/memento_profile_page.dart';

// Residency progress and learner-owned content widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _ResidencyProgressCard extends StatelessWidget {
  const _ResidencyProgressCard({
    required this.title,
    required this.subtitle,
    required this.casePracticeLabel,
    required this.dutyChecklistLabel,
    required this.vocabularyMasteryLabel,
  });

  final String title;
  final String subtitle;
  final String casePracticeLabel;
  final String dutyChecklistLabel;
  final String vocabularyMasteryLabel;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final metricBackground = isDark
        ? Colors.white.withAlpha(20)
        : const Color(0xFFEAF9F5);

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(10),
            blurRadius: 12,
            offset: const Offset(0, 8),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Expanded(
                child: Text(
                  title,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
              ),
              _SoftBadge(label: '66%', tone: _ProfileContentTone.blue),
            ],
          ),
          const SizedBox(height: 10),
          Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
          const SizedBox(height: 20),
          SizedBox(
            height: 9,
            child: ClipRRect(
              borderRadius: BorderRadius.circular(99),
              child: LinearProgressIndicator(
                value: 0.66,
                backgroundColor: isDark
                    ? Colors.white.withAlpha(24)
                    : const Color(0xFFEAF7F3),
                valueColor: AlwaysStoppedAnimation<Color>(
                  Theme.of(context).colorScheme.primary,
                ),
              ),
            ),
          ),
          const SizedBox(height: 18),
          Row(
            children: [
              Expanded(
                child: _ProgressMetric(
                  value: '18',
                  label: casePracticeLabel,
                  backgroundColor: metricBackground,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _ProgressMetric(
                  value: '7',
                  label: dutyChecklistLabel,
                  backgroundColor: metricBackground,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: _ProgressMetric(
                  value: '86%',
                  label: vocabularyMasteryLabel,
                  backgroundColor: metricBackground,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _ProgressMetric extends StatelessWidget {
  const _ProgressMetric({
    required this.value,
    required this.label,
    required this.backgroundColor,
  });

  final String value;
  final String label;
  final Color backgroundColor;

  @override
  Widget build(BuildContext context) {
    return Container(
      constraints: const BoxConstraints(minHeight: 82),
      padding: const EdgeInsets.all(10),
      decoration: BoxDecoration(
        color: backgroundColor,
        borderRadius: BorderRadius.circular(8),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text(
            value,
            style: Theme.of(
              context,
            ).textTheme.titleLarge?.copyWith(fontSize: 20),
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
    );
  }
}

class _ProfileContentList extends StatelessWidget {
  const _ProfileContentList({required this.items, required this.onSelected});

  final List<_ProfileContentItem> items;
  final ValueChanged<_ProfileContentItem> onSelected;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        for (final item in items) ...[
          _ProfileContentTile(item: item, onTap: () => onSelected(item)),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class _ProfileContentTile extends StatelessWidget {
  const _ProfileContentTile({required this.item, required this.onTap});

  final _ProfileContentItem item;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          constraints: const BoxConstraints(minHeight: 94),
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withAlpha(10),
                blurRadius: 12,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: Row(
            children: [
              _ToneIcon(icon: item.icon, tone: item.tone),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      item.title,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 6),
                    Text(
                      item.subtitle,
                      maxLines: 2,
                      softWrap: true,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              _SoftBadge(label: item.badgeLabel, tone: item.tone),
            ],
          ),
        ),
      ),
    );
  }
}

class _MingmingAdviceCard extends StatelessWidget {
  const _MingmingAdviceCard({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: isDark ? const Color(0xFF1A3236) : Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: Theme.of(context).colorScheme.outlineVariant),
      ),
      child: Row(
        children: [
          MingmingBrandImage(
            width: 58,
            height: 58,
            borderRadius: BorderRadius.circular(8),
            fit: BoxFit.cover,
            alignment: Alignment.topCenter,
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Text(
              message,
              style: Theme.of(
                context,
              ).textTheme.titleMedium?.copyWith(fontSize: 17),
            ),
          ),
        ],
      ),
    );
  }
}

class _ToneIcon extends StatelessWidget {
  const _ToneIcon({required this.icon, required this.tone});

  final IconData icon;
  final _ProfileContentTone tone;

  @override
  Widget build(BuildContext context) {
    final toneStyle = _toneStyle(context, tone);

    return Container(
      width: 54,
      height: 54,
      decoration: BoxDecoration(
        color: toneStyle.background,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Icon(icon, color: toneStyle.foreground, size: 25),
    );
  }
}

class _SoftBadge extends StatelessWidget {
  const _SoftBadge({required this.label, required this.tone});

  final String label;
  final _ProfileContentTone tone;

  @override
  Widget build(BuildContext context) {
    final toneStyle = _toneStyle(context, tone);

    return Container(
      constraints: const BoxConstraints(minWidth: 46, minHeight: 38),
      alignment: Alignment.center,
      padding: const EdgeInsets.symmetric(horizontal: 10),
      decoration: BoxDecoration(
        color: toneStyle.background,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Text(
        label,
        textAlign: TextAlign.center,
        style: TextStyle(
          color: toneStyle.foreground,
          fontSize: 15,
          fontWeight: FontWeight.w800,
        ),
      ),
    );
  }
}

class _ProfileHeroGridOverlay extends StatelessWidget {
  const _ProfileHeroGridOverlay();

  @override
  Widget build(BuildContext context) {
    return CustomPaint(painter: _ProfileHeroGridPainter());
  }
}

class _ProfileHeroGridPainter extends CustomPainter {
  static const double _gridSize = 30;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = Colors.white.withAlpha(22)
      ..strokeWidth = 1;

    for (double x = 0; x <= size.width; x += _gridSize) {
      canvas.drawLine(Offset(x, 0), Offset(x, size.height), paint);
    }

    for (double y = 0; y <= size.height; y += _gridSize) {
      canvas.drawLine(Offset(0, y), Offset(size.width, y), paint);
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _ProfileContentItem {
  const _ProfileContentItem({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.badgeLabel,
    required this.tone,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final String badgeLabel;
  final _ProfileContentTone tone;
}

enum _ProfileContentTone { teal, coral, blue, gold }

({Color background, Color foreground}) _toneStyle(
  BuildContext context,
  _ProfileContentTone tone,
) {
  final isDark = Theme.of(context).brightness == Brightness.dark;

  return switch (tone) {
    _ProfileContentTone.teal => (
      background: isDark ? const Color(0xFF173E42) : const Color(0xFFE6F8F4),
      foreground: isDark
          ? const Color(0xFF66DFE6)
          : MementoMedTheme.clinicalTeal,
    ),
    _ProfileContentTone.coral => (
      background: isDark ? const Color(0xFF3F2728) : const Color(0xFFFFEEE9),
      foreground: isDark ? const Color(0xFFFFB8A8) : const Color(0xFFE95B4D),
    ),
    _ProfileContentTone.blue => (
      background: isDark ? const Color(0xFF1D334E) : const Color(0xFFECF5FF),
      foreground: isDark ? const Color(0xFFA8CBFF) : const Color(0xFF4C91D9),
    ),
    _ProfileContentTone.gold => (
      background: isDark ? const Color(0xFF3D3320) : const Color(0xFFFFF5DD),
      foreground: isDark ? const Color(0xFFFFD98B) : const Color(0xFFC28A1A),
    ),
  };
}
