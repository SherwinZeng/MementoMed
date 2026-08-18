import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/memento_authentication_prompt.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../auth/presentation/pages/memento_login_page.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../domain/entities/department_vocabulary_page.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';
import '../../infrastructure/medical_vocabulary_api_client.dart';

/// Department vocabulary list with 100-term incremental loading.
///
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class DepartmentVocabularyPage extends StatefulWidget {
  const DepartmentVocabularyPage({
    required this.department,
    required this.vocabularyApiClient,
    required this.authController,
    super.key,
  });

  static const int pageSize = 100;

  final MedicalDepartmentLearningStatus department;
  final MedicalVocabularyApiClient vocabularyApiClient;
  final MementoAuthController authController;

  @override
  State<DepartmentVocabularyPage> createState() =>
      _DepartmentVocabularyPageState();
}

class _DepartmentVocabularyPageState extends State<DepartmentVocabularyPage> {
  final ScrollController _scrollController = ScrollController();
  final List<MedicalVocabularyTerm> _terms = [];

  String _nextPageToken = '';
  bool _hasMore = true;
  bool _loadingInitial = true;
  bool _loadingMore = false;
  Object? _loadError;

  @override
  void initState() {
    super.initState();
    _scrollController.addListener(_loadMoreWhenNearBottom);
    _loadNextPage(initial: true);
  }

  @override
  void dispose() {
    _scrollController.removeListener(_loadMoreWhenNearBottom);
    _scrollController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: CustomScrollView(
                  controller: _scrollController,
                  slivers: [
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 18, 18, 14),
                      sliver: SliverToBoxAdapter(
                        child: _DepartmentVocabularyHeader(
                          department: widget.department,
                          loadedCount: _terms.length,
                          onBack: () => Navigator.of(context).pop(),
                        ),
                      ),
                    ),
                    if (_loadingInitial)
                      SliverFillRemaining(
                        hasScrollBody: false,
                        child: Center(
                          child: CircularProgressIndicator(
                            color: colorScheme.primary,
                          ),
                        ),
                      )
                    else if (_authenticationRequired)
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(18, 24, 18, 24),
                        sliver: SliverToBoxAdapter(
                          child: MementoAuthenticationPrompt(
                            title: context.l10n.authenticationRequiredTitle,
                            description:
                                context.l10n.authenticationRequiredDescription,
                            actionLabel:
                                context.l10n.authenticationRequiredAction,
                            onSignIn: _openLoginPage,
                          ),
                        ),
                      )
                    else if (_loadError != null && _terms.isEmpty)
                      SliverFillRemaining(
                        hasScrollBody: false,
                        child: _DepartmentVocabularyStateMessage(
                          icon: Icons.cloud_off_rounded,
                          message: context.l10n.departmentVocabularyLoadFailed,
                        ),
                      )
                    else if (_terms.isEmpty)
                      SliverFillRemaining(
                        hasScrollBody: false,
                        child: _DepartmentVocabularyStateMessage(
                          icon: Icons.menu_book_outlined,
                          message: context.l10n.departmentVocabularyEmpty,
                        ),
                      )
                    else ...[
                      SliverPadding(
                        padding: const EdgeInsets.symmetric(horizontal: 18),
                        sliver: SliverList.separated(
                          itemCount: _terms.length,
                          itemBuilder: (context, index) {
                            return _DepartmentVocabularyTermTile(
                              term: _terms[index],
                            );
                          },
                          separatorBuilder: (context, index) =>
                              const SizedBox(height: 10),
                        ),
                      ),
                      SliverPadding(
                        padding: const EdgeInsets.fromLTRB(18, 14, 18, 24),
                        sliver: SliverToBoxAdapter(
                          child: _DepartmentVocabularyFooter(
                            loading: _loadingMore,
                            loadFailed: _loadError != null,
                            hasMore: _hasMore,
                            onRetry: () => _loadNextPage(),
                          ),
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  bool get _authenticationRequired {
    final error = _loadError;
    return error is MedicalVocabularyApiException &&
        error.authenticationRequired;
  }

  void _loadMoreWhenNearBottom() {
    if (!_scrollController.hasClients || !_hasMore || _loadingMore) {
      return;
    }
    if (_scrollController.position.extentAfter < 420) {
      _loadNextPage();
    }
  }

  Future<void> _loadNextPage({bool initial = false}) async {
    if ((!initial && !_hasMore) || _loadingMore) {
      return;
    }
    setState(() {
      _loadError = null;
      if (initial) {
        _loadingInitial = true;
      } else {
        _loadingMore = true;
      }
    });

    try {
      final page = await widget.vocabularyApiClient.listDepartmentTerms(
        departmentCode: widget.department.code,
        pageSize: DepartmentVocabularyPage.pageSize,
        pageToken: initial ? '' : _nextPageToken,
      );
      if (!mounted) {
        return;
      }
      setState(() {
        if (initial) {
          _terms.clear();
        }
        _terms.addAll(page.items);
        _nextPageToken = page.nextPageToken;
        _hasMore = page.hasMore;
        _loadingInitial = false;
        _loadingMore = false;
      });
    } catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _loadError = error;
        _loadingInitial = false;
        _loadingMore = false;
      });
    }
  }

  Future<void> _openLoginPage() async {
    await widget.authController.invalidateSession();
    if (!mounted) {
      return;
    }
    await Navigator.of(context).push(
      MaterialPageRoute<void>(
        builder: (context) =>
            MementoLoginPage(authController: widget.authController),
      ),
    );
    if (!mounted) {
      return;
    }
    _loadNextPage(initial: true);
  }
}

class _DepartmentVocabularyHeader extends StatelessWidget {
  const _DepartmentVocabularyHeader({
    required this.department,
    required this.loadedCount,
    required this.onBack,
  });

  final MedicalDepartmentLearningStatus department;
  final int loadedCount;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            IconButton.filledTonal(
              tooltip: MaterialLocalizations.of(context).backButtonTooltip,
              onPressed: onBack,
              icon: const Icon(Icons.arrow_back_rounded),
            ),
            const SizedBox(width: 10),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    department.name,
                    style: Theme.of(context).textTheme.headlineMedium,
                  ),
                  if (department.englishName.isNotEmpty) ...[
                    const SizedBox(height: 3),
                    Text(
                      department.englishName,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                  const SizedBox(height: 3),
                  Text(
                    context.l10n.departmentVocabularyLoadedCount(loadedCount),
                    style: Theme.of(context).textTheme.bodyMedium,
                  ),
                ],
              ),
            ),
          ],
        ),
        const SizedBox(height: 16),
        Container(
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: colorScheme.surface,
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
          ),
          child: Row(
            children: [
              MingmingBrandImage(
                width: 48,
                height: 58,
                borderRadius: BorderRadius.circular(8),
                fit: BoxFit.cover,
                alignment: Alignment.topCenter,
              ),
              const SizedBox(width: 12),
              Expanded(
                child: _DepartmentVocabularyMetric(
                  value: '${department.totalCount}',
                  label: context.l10n.departmentVocabularyTotal,
                ),
              ),
              Container(
                width: 1,
                height: 38,
                color: colorScheme.outlineVariant,
              ),
              Expanded(
                child: _DepartmentVocabularyMetric(
                  value: '$loadedCount',
                  label: context.l10n.departmentVocabularyLoaded,
                ),
              ),
              Container(
                width: 1,
                height: 38,
                color: colorScheme.outlineVariant,
              ),
              Expanded(
                child: _DepartmentVocabularyMetric(
                  value: '${DepartmentVocabularyPage.pageSize}',
                  label: context.l10n.departmentVocabularyBatch,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _DepartmentVocabularyMetric extends StatelessWidget {
  const _DepartmentVocabularyMetric({required this.value, required this.label});

  final String value;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Text(value, style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: 3),
        Text(
          label,
          textAlign: TextAlign.center,
          style: Theme.of(context).textTheme.bodySmall,
        ),
      ],
    );
  }
}

class _DepartmentVocabularyTermTile extends StatefulWidget {
  const _DepartmentVocabularyTermTile({required this.term});

  final MedicalVocabularyTerm term;

  @override
  State<_DepartmentVocabularyTermTile> createState() =>
      _DepartmentVocabularyTermTileState();
}

class _DepartmentVocabularyTermTileState
    extends State<_DepartmentVocabularyTermTile> {
  bool _expanded = false;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final term = widget.term;
    final pronunciation = term.pronunciation.isEmpty
        ? context.l10n.departmentVocabularyNoPronunciation
        : term.pronunciation;
    final translation = term.displayTranslation.isEmpty
        ? context.l10n.departmentVocabularyNoDefinition
        : term.displayTranslation;

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: _toggleExpanded,
        child: Container(
          padding: const EdgeInsets.fromLTRB(16, 15, 16, 13),
          decoration: BoxDecoration(
            border: Border.all(color: colorScheme.outlineVariant),
            borderRadius: BorderRadius.circular(8),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  _DepartmentVocabularyBadge(
                    label:
                        '#${term.contextId == 0 ? term.termId : term.contextId}',
                  ),
                  const Spacer(),
                  if (term.termTypeDisplayName.isNotEmpty)
                    _DepartmentVocabularyBadge(label: term.termTypeDisplayName),
                ],
              ),
              const SizedBox(height: 13),
              Text(
                term.englishTerm,
                style: Theme.of(context).textTheme.titleLarge?.copyWith(
                  fontWeight: FontWeight.w900,
                  height: 1.25,
                ),
              ),
              const SizedBox(height: 9),
              Row(
                children: [
                  Expanded(
                    child: Text(
                      pronunciation,
                      style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                        color: MementoMedTheme.clinicalTeal,
                        fontWeight: FontWeight.w800,
                        height: 1.35,
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Tooltip(
                    message: context.l10n.studySessionPronunciationTooltip,
                    child: IconButton.outlined(
                      onPressed: _showPronunciationNotice,
                      icon: const Icon(Icons.volume_up_rounded),
                      color: colorScheme.primary,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 12),
              Text(
                translation,
                style: Theme.of(
                  context,
                ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w900),
              ),
              const SizedBox(height: 11),
              Wrap(
                spacing: 7,
                runSpacing: 7,
                children: [
                  if (term.medicalSystem.isNotEmpty)
                    _DepartmentVocabularyBadge(label: term.medicalSystem),
                  if (term.abbreviation.isNotEmpty)
                    _DepartmentVocabularyBadge(label: term.abbreviation),
                  if (term.compoundTerm)
                    _DepartmentVocabularyBadge(
                      label: context.l10n.learningCompoundTerm,
                    ),
                ],
              ),
              const SizedBox(height: 11),
              Divider(height: 1, color: colorScheme.outlineVariant),
              AnimatedSize(
                duration: const Duration(milliseconds: 180),
                curve: Curves.easeOutCubic,
                child: _expanded
                    ? Padding(
                        padding: const EdgeInsets.only(top: 14),
                        child: _DepartmentVocabularyDetails(term: term),
                      )
                    : const SizedBox.shrink(),
              ),
              const SizedBox(height: 8),
              Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Text(
                    _expanded
                        ? context.l10n.departmentVocabularyCollapse
                        : context.l10n.departmentVocabularyExpand,
                    style: Theme.of(context).textTheme.labelLarge?.copyWith(
                      color: colorScheme.primary,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(width: 5),
                  Icon(
                    _expanded
                        ? Icons.keyboard_arrow_up_rounded
                        : Icons.keyboard_arrow_down_rounded,
                    color: colorScheme.primary,
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _toggleExpanded() {
    setState(() {
      _expanded = !_expanded;
    });
  }

  void _showPronunciationNotice() {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(context.l10n.studySessionPronunciationComingSoon),
          behavior: SnackBarBehavior.floating,
        ),
      );
  }
}

class _DepartmentVocabularyDetails extends StatelessWidget {
  const _DepartmentVocabularyDetails({required this.term});

  final MedicalVocabularyTerm term;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        _VocabularyDetailRow(
          icon: Icons.translate_rounded,
          label: context.l10n.departmentVocabularyTranslation,
          value: term.displayTranslation,
        ),
        _VocabularyDetailRow(
          icon: Icons.notes_rounded,
          label: context.l10n.departmentVocabularyDefinition,
          value: term.chineseDefinition,
        ),
        _VocabularyDetailRow(
          icon: Icons.short_text_rounded,
          label: context.l10n.departmentVocabularyAlias,
          value: term.abbreviation,
        ),
        _VocabularyDetailRow(
          icon: Icons.compare_arrows_rounded,
          label: context.l10n.departmentVocabularyDifferentiation,
          value: term.differentiation,
        ),
        _VocabularyDetailRow(
          icon: Icons.format_quote_rounded,
          label: context.l10n.departmentVocabularyClinicalExample,
          value: term.clinicalExample,
        ),
        _VocabularyDetailRow(
          icon: Icons.g_translate_rounded,
          label: context.l10n.departmentVocabularyClinicalExampleTranslation,
          value: term.clinicalExampleTranslation,
        ),
        _VocabularyDetailRow(
          icon: Icons.monitor_heart_outlined,
          label: context.l10n.departmentVocabularyKeyPoints,
          value: term.keyPoints,
        ),
        _VocabularyDetailRow(
          icon: Icons.lightbulb_outline_rounded,
          label: context.l10n.departmentVocabularyClinicalTip,
          value: term.clinicalTip,
          emphasized: true,
        ),
        _VocabularyDetailRow(
          icon: Icons.local_hospital_outlined,
          label: context.l10n.departmentVocabularyDepartment,
          value: term.departmentDisplayName,
        ),
        _VocabularyDetailRow(
          icon: Icons.language_rounded,
          label: context.l10n.departmentVocabularyDepartmentEnglish,
          value: term.departmentEnglishName,
        ),
        _VocabularyDetailRow(
          icon: Icons.category_outlined,
          label: context.l10n.departmentVocabularyType,
          value: term.termTypeDisplayName,
        ),
        _VocabularyDetailRow(
          icon: Icons.account_tree_outlined,
          label: context.l10n.departmentVocabularySystem,
          value: term.medicalSystem,
        ),
        _VocabularyDetailRow(
          icon: Icons.menu_book_outlined,
          label: context.l10n.departmentVocabularySource,
          value: term.sourceReference,
          showDivider: false,
        ),
      ],
    );
  }
}

class _VocabularyDetailRow extends StatelessWidget {
  const _VocabularyDetailRow({
    required this.icon,
    required this.label,
    required this.value,
    this.emphasized = false,
    this.showDivider = true,
  });

  final IconData icon;
  final String label;
  final String value;
  final bool emphasized;
  final bool showDivider;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 11),
      decoration: BoxDecoration(
        color: emphasized ? colorScheme.primary.withAlpha(12) : null,
        border: showDivider
            ? Border(bottom: BorderSide(color: colorScheme.outlineVariant))
            : null,
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, size: 18, color: colorScheme.primary),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  label,
                  style: Theme.of(context).textTheme.labelMedium?.copyWith(
                    color: colorScheme.primary,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  value.isEmpty ? '-' : value,
                  style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                    height: 1.5,
                    fontWeight: emphasized ? FontWeight.w700 : FontWeight.w500,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _DepartmentVocabularyBadge extends StatelessWidget {
  const _DepartmentVocabularyBadge({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 6),
      decoration: BoxDecoration(
        color: colorScheme.primary.withAlpha(18),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        style: TextStyle(
          color: colorScheme.primary,
          fontSize: 12,
          fontWeight: FontWeight.w900,
        ),
      ),
    );
  }
}

class _DepartmentVocabularyFooter extends StatelessWidget {
  const _DepartmentVocabularyFooter({
    required this.loading,
    required this.loadFailed,
    required this.hasMore,
    required this.onRetry,
  });

  final bool loading;
  final bool loadFailed;
  final bool hasMore;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    if (loading) {
      return _DepartmentVocabularyFooterBox(
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const SizedBox(
              width: 18,
              height: 18,
              child: CircularProgressIndicator(strokeWidth: 2),
            ),
            const SizedBox(width: 10),
            Text(context.l10n.departmentVocabularyLoadingMore),
          ],
        ),
      );
    }
    if (loadFailed) {
      return _DepartmentVocabularyFooterBox(
        child: TextButton.icon(
          onPressed: onRetry,
          icon: const Icon(Icons.refresh_rounded),
          label: Text(context.l10n.departmentVocabularyLoadFailed),
        ),
      );
    }
    if (!hasMore) {
      return _DepartmentVocabularyFooterBox(
        child: Text(
          context.l10n.departmentVocabularyNoMore,
          textAlign: TextAlign.center,
        ),
      );
    }
    return const SizedBox.shrink();
  }
}

class _DepartmentVocabularyFooterBox extends StatelessWidget {
  const _DepartmentVocabularyFooterBox({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface.withAlpha(220),
        borderRadius: BorderRadius.circular(8),
      ),
      child: child,
    );
  }
}

class _DepartmentVocabularyStateMessage extends StatelessWidget {
  const _DepartmentVocabularyStateMessage({
    required this.icon,
    required this.message,
  });

  final IconData icon;
  final String message;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Padding(
      padding: const EdgeInsets.all(18),
      child: Container(
        width: double.infinity,
        padding: const EdgeInsets.all(18),
        decoration: BoxDecoration(
          color: colorScheme.surface,
          borderRadius: BorderRadius.circular(8),
          border: Border.all(color: colorScheme.outlineVariant),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, color: colorScheme.primary, size: 34),
            const SizedBox(height: 10),
            Text(
              message,
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.titleMedium,
            ),
          ],
        ),
      ),
    );
  }
}
