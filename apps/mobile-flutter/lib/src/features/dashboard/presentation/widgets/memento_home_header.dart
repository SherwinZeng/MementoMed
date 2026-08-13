import 'package:flutter/material.dart';

import '../../../../shared/presentation/widgets/mingming_brand_image.dart';

/// Header that introduces Mingming as the medical learning companion.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoHomeHeader extends StatelessWidget {
  const MementoHomeHeader({
    required this.brandLockup,
    required this.headline,
    required this.subtitle,
    required this.notificationTooltip,
    required this.onNotificationPressed,
    super.key,
  });

  final String brandLockup;
  final String headline;
  final String subtitle;
  final String notificationTooltip;
  final VoidCallback onNotificationPressed;

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    final colorScheme = Theme.of(context).colorScheme;
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return Row(
      children: [
        Container(
          width: 68,
          height: 68,
          padding: const EdgeInsets.all(4),
          decoration: BoxDecoration(
            shape: BoxShape.circle,
            color: Colors.white,
            boxShadow: [
              BoxShadow(
                color: Colors.black.withAlpha(20),
                blurRadius: 16,
                offset: const Offset(0, 8),
              ),
            ],
          ),
          child: const ClipOval(
            child: MingmingBrandImage(
              width: 60,
              height: 60,
              borderShape: BoxShape.circle,
              fit: BoxFit.cover,
              alignment: Alignment.topCenter,
            ),
          ),
        ),
        const SizedBox(width: 16),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                brandLockup,
                style: textTheme.titleMedium?.copyWith(
                  color: isDark
                      ? const Color(0xFFEBD0C5)
                      : const Color(0xFF4F3B34),
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 4),
              Text(headline, style: textTheme.headlineLarge),
              const SizedBox(height: 6),
              Text(
                subtitle,
                maxLines: 2,
                softWrap: true,
                style: textTheme.bodyLarge?.copyWith(fontSize: 12),
              ),
            ],
          ),
        ),
        const SizedBox(width: 8),
        IconButton(
          tooltip: notificationTooltip,
          onPressed: onNotificationPressed,
          style: IconButton.styleFrom(
            backgroundColor: colorScheme.surface,
            foregroundColor: isDark
                ? const Color(0xFFEBD0C5)
                : const Color(0xFF5B4138),
            fixedSize: const Size(44, 44),
            side: BorderSide(color: colorScheme.outlineVariant),
            elevation: 4,
            shadowColor: Colors.black.withAlpha(24),
          ),
          icon: const Icon(Icons.notifications_none_rounded),
        ),
      ],
    );
  }
}
