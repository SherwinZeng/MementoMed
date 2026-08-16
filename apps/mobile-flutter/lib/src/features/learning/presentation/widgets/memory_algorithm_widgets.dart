part of '../pages/medical_learning_page.dart';

// Memory algorithm selection and loading state widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _LearningTopBar extends StatelessWidget {
  const _LearningTopBar({
    required this.title,
    required this.subtitle,
    required this.algorithmLabel,
    required this.onAlgorithmPressed,
  });

  final String title;
  final String subtitle;
  final String algorithmLabel;
  final VoidCallback onAlgorithmPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(title, style: Theme.of(context).textTheme.headlineLarge),
              const SizedBox(height: 8),
              Text(subtitle, style: Theme.of(context).textTheme.bodyLarge),
            ],
          ),
        ),
        const SizedBox(width: 12),
        Tooltip(
          message: context.l10n.learningAlgorithmTooltip,
          child: Material(
            color: colorScheme.surface,
            borderRadius: BorderRadius.circular(8),
            child: InkWell(
              onTap: onAlgorithmPressed,
              borderRadius: BorderRadius.circular(8),
              child: Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 12,
                  vertical: 10,
                ),
                decoration: BoxDecoration(
                  borderRadius: BorderRadius.circular(8),
                  border: Border.all(color: colorScheme.outlineVariant),
                ),
                child: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(
                      Icons.timeline_rounded,
                      size: 18,
                      color: colorScheme.primary,
                    ),
                    const SizedBox(width: 6),
                    Text(
                      algorithmLabel,
                      style: TextStyle(
                        color: colorScheme.primary,
                        fontSize: 14,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }
}

class _MemoryAlgorithmSheet extends StatefulWidget {
  const _MemoryAlgorithmSheet({
    required this.algorithmsLoader,
    required this.onSignIn,
  });

  final Future<List<MemoryAlgorithmOption>> Function() algorithmsLoader;
  final VoidCallback onSignIn;

  @override
  State<_MemoryAlgorithmSheet> createState() => _MemoryAlgorithmSheetState();
}

class _MemoryAlgorithmSheetState extends State<_MemoryAlgorithmSheet> {
  late final Future<List<MemoryAlgorithmOption>> _algorithmsFuture;

  @override
  void initState() {
    super.initState();
    _algorithmsFuture = widget.algorithmsLoader();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(18, 4, 18, 20),
        child: FutureBuilder<List<MemoryAlgorithmOption>>(
          future: _algorithmsFuture,
          builder: (context, snapshot) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  context.l10n.learningAlgorithmSheetTitle,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                const SizedBox(height: 8),
                Text(
                  context.l10n.learningAlgorithmSheetDescription,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
                const SizedBox(height: 18),
                if (snapshot.connectionState != ConnectionState.done)
                  _MemoryAlgorithmLoadingTile()
                else if (_requiresAuthentication(snapshot.error))
                  MementoAuthenticationPrompt(
                    title: context.l10n.authenticationRequiredTitle,
                    description: context.l10n.authenticationRequiredDescription,
                    actionLabel: context.l10n.authenticationRequiredAction,
                    onSignIn: widget.onSignIn,
                  )
                else if (snapshot.hasError)
                  _MemoryAlgorithmErrorTile(errorColor: colorScheme.error)
                else
                  _MemoryAlgorithmOptionList(
                    algorithms: snapshot.data ?? const [],
                  ),
              ],
            );
          },
        ),
      ),
    );
  }

  bool _requiresAuthentication(Object? error) {
    return error is MemoryAlgorithmApiException && error.authenticationRequired;
  }
}

class _MemoryAlgorithmOptionList extends StatelessWidget {
  const _MemoryAlgorithmOptionList({required this.algorithms});

  final List<MemoryAlgorithmOption> algorithms;

  @override
  Widget build(BuildContext context) {
    if (algorithms.isEmpty) {
      return _MemoryAlgorithmErrorTile(
        errorColor: Theme.of(context).colorScheme.error,
      );
    }

    return Column(
      children: [
        for (final algorithm in algorithms) ...[
          _MemoryAlgorithmOptionTile(algorithm: algorithm),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class _MemoryAlgorithmOptionTile extends StatelessWidget {
  const _MemoryAlgorithmOptionTile({required this.algorithm});

  final MemoryAlgorithmOption algorithm;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isCurrentAlgorithm = algorithm.code == 'fsrs';

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: isCurrentAlgorithm
            ? colorScheme.primary.withAlpha(18)
            : colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(
          color: isCurrentAlgorithm
              ? colorScheme.primary.withAlpha(90)
              : colorScheme.outlineVariant,
        ),
      ),
      child: Row(
        children: [
          Icon(
            isCurrentAlgorithm
                ? Icons.check_circle_rounded
                : Icons.radio_button_unchecked_rounded,
            color: isCurrentAlgorithm
                ? colorScheme.primary
                : Theme.of(context).textTheme.bodyMedium?.color,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  algorithm.displayName,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 4),
                Text(
                  algorithm.code.toUpperCase(),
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

class _MemoryAlgorithmLoadingTile extends StatelessWidget {
  const _MemoryAlgorithmLoadingTile();

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.primary.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        children: [
          const SizedBox(
            width: 20,
            height: 20,
            child: CircularProgressIndicator(strokeWidth: 2.4),
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              context.l10n.learningAlgorithmLoading,
              style: Theme.of(context).textTheme.bodyMedium,
            ),
          ),
        ],
      ),
    );
  }
}

class _MemoryAlgorithmErrorTile extends StatelessWidget {
  const _MemoryAlgorithmErrorTile({required this.errorColor});

  final Color errorColor;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: errorColor.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(Icons.info_outline_rounded, color: errorColor, size: 22),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              context.l10n.learningAlgorithmBackendUnavailable,
              style: Theme.of(
                context,
              ).textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w800),
            ),
          ),
        ],
      ),
    );
  }
}
