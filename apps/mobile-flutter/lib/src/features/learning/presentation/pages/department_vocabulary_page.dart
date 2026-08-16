import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../core/theme/memento_med_theme.dart';
import '../../../../shared/presentation/widgets/memento_authentication_prompt.dart';
import '../../../auth/application/memento_auth_controller.dart';
import '../../../auth/presentation/pages/memento_login_page.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../domain/entities/department_vocabulary_page.dart';
import '../../domain/entities/learning_workspace_snapshot.dart';
import '../../infrastructure/medical_vocabulary_api_client.dart';

/// Department vocabulary list with 100-term incremental loading.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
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
                  value: '${department.dueCount}',
                  label: context.l10n.departmentVocabularyDue,
                ),
              ),
              Container(
                width: 1,
                height: 38,
                color: colorScheme.outlineVariant,
              ),
              Expanded(
                child: _DepartmentVocabularyMetric(
                  value: '${(department.masteryRatio * 100).round()}%',
                  label: context.l10n.departmentVocabularyMastery,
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

class _DepartmentVocabularyTermTile extends StatelessWidget {
  const _DepartmentVocabularyTermTile({required this.term});

  final MedicalVocabularyTerm term;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final pronunciation = term.pronunciation.isEmpty
        ? context.l10n.departmentVocabularyNoPronunciation
        : term.pronunciation;
    final definition = term.chineseDefinition.isEmpty
        ? context.l10n.departmentVocabularyNoDefinition
        : term.chineseDefinition;

    return Container(
      padding: const EdgeInsets.all(15),
      decoration: BoxDecoration(
        color: colorScheme.surface,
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
                child: Text(
                  term.englishTerm,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
              ),
              if (term.difficultyDisplayName.isNotEmpty) ...[
                const SizedBox(width: 10),
                _DepartmentVocabularyBadge(label: term.difficultyDisplayName),
              ],
            ],
          ),
          const SizedBox(height: 8),
          Text(
            pronunciation,
            style: Theme.of(context).textTheme.bodyMedium?.copyWith(
              color: MementoMedTheme.clinicalTeal,
              fontWeight: FontWeight.w800,
            ),
          ),
          const SizedBox(height: 10),
          Text(definition, style: Theme.of(context).textTheme.titleMedium),
          if (term.abbreviation.isNotEmpty || term.compoundTerm) ...[
            const SizedBox(height: 10),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                if (term.abbreviation.isNotEmpty)
                  _DepartmentVocabularyBadge(label: term.abbreviation),
                if (term.compoundTerm)
                  _DepartmentVocabularyBadge(
                    label: context.l10n.learningCompoundTerm,
                  ),
              ],
            ),
          ],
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
