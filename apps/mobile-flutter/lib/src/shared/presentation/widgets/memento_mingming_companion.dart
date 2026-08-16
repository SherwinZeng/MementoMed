import 'package:flutter/material.dart';

import 'mingming_brand_image.dart';

/// A compact Mingming guidance panel for account-related journeys.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoMingmingCompanion extends StatelessWidget {
  const MementoMingmingCompanion({
    required this.title,
    required this.message,
    super.key,
  });

  final String title;
  final String message;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      width: double.infinity,
      constraints: const BoxConstraints(minHeight: 118),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Container(
            width: 6,
            height: 102,
            decoration: BoxDecoration(
              color: colorScheme.primary,
              borderRadius: const BorderRadius.horizontal(
                left: Radius.circular(7),
              ),
            ),
          ),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.fromLTRB(14, 16, 10, 16),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: Theme.of(context).textTheme.titleMedium),
                  const SizedBox(height: 7),
                  Text(message, style: Theme.of(context).textTheme.bodyMedium),
                ],
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(0, 8, 10, 8),
            child: MingmingBrandImage(
              width: 88,
              height: 102,
              borderShape: BoxShape.rectangle,
              borderRadius: BorderRadius.circular(8),
              padding: const EdgeInsets.fromLTRB(5, 5, 5, 0),
              fit: BoxFit.cover,
              alignment: Alignment.topCenter,
            ),
          ),
        ],
      ),
    );
  }
}
