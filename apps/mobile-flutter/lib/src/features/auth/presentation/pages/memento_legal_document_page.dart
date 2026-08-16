part of 'memento_login_page.dart';

/// Identifies the legal document presented to the learner.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
enum _MementoLegalDocumentType { termsOfService, privacyPolicy }

/// Immutable localized section rendered inside a legal document.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoLegalSection {
  const _MementoLegalSection({required this.title, required this.body});

  final String title;
  final String body;
}

/// In-app Terms of Service and Privacy Policy reader.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoLegalDocumentPage extends StatelessWidget {
  const _MementoLegalDocumentPage({required this.documentType});

  final _MementoLegalDocumentType documentType;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final title = _resolveTitle(context);
    final sections = _resolveSections(context);

    return Scaffold(
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 720),
                child: CustomScrollView(
                  slivers: [
                    SliverToBoxAdapter(child: _buildHeader(context, title)),
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 10, 18, 36),
                      sliver: SliverList.list(
                        children: [
                          MementoMingmingCompanion(
                            title: _resolveMingmingTitle(context),
                            message: _resolveMingmingMessage(context),
                          ),
                          const SizedBox(height: 14),
                          _buildDocumentMetadata(context),
                          const SizedBox(height: 14),
                          _buildSummary(context),
                          const SizedBox(height: 20),
                          Container(
                            decoration: BoxDecoration(
                              color: colorScheme.surface,
                              borderRadius: BorderRadius.circular(8),
                              border: Border.all(
                                color: colorScheme.outlineVariant,
                              ),
                            ),
                            child: Column(
                              children: [
                                for (
                                  var index = 0;
                                  index < sections.length;
                                  index++
                                ) ...[
                                  _LegalSectionView(section: sections[index]),
                                  if (index != sections.length - 1)
                                    Divider(
                                      height: 1,
                                      color: colorScheme.outlineVariant,
                                    ),
                                ],
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildHeader(BuildContext context, String title) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(14, 8, 18, 4),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          IconButton.outlined(
            onPressed: () => Navigator.of(context).pop(),
            icon: const Icon(Icons.arrow_back_rounded),
            tooltip: MaterialLocalizations.of(context).backButtonTooltip,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(title, style: Theme.of(context).textTheme.headlineSmall),
                const SizedBox(height: 5),
                Text(
                  context.l10n.legalLastUpdated,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildDocumentMetadata(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Row(
      children: [
        Icon(Icons.verified_user_outlined, color: colorScheme.primary),
        const SizedBox(width: 9),
        Expanded(
          child: Text(
            context.l10n.legalEffectiveDate,
            style: Theme.of(context).textTheme.labelLarge?.copyWith(
              color: colorScheme.onSurfaceVariant,
            ),
          ),
        ),
        Text(
          'Memento Med',
          style: Theme.of(
            context,
          ).textTheme.labelLarge?.copyWith(color: colorScheme.primary),
        ),
      ],
    );
  }

  Widget _buildSummary(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.primaryContainer.withValues(alpha: 0.42),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.primary.withValues(alpha: 0.34)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Icon(Icons.fact_check_outlined, color: colorScheme.primary),
              const SizedBox(width: 9),
              Text(
                context.l10n.legalSummaryTitle,
                style: Theme.of(context).textTheme.titleMedium,
              ),
            ],
          ),
          const SizedBox(height: 9),
          Text(
            documentType == _MementoLegalDocumentType.privacyPolicy
                ? context.l10n.privacySummary
                : context.l10n.termsSummary,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
        ],
      ),
    );
  }

  String _resolveTitle(BuildContext context) {
    return documentType == _MementoLegalDocumentType.privacyPolicy
        ? context.l10n.privacyPolicyTitle
        : context.l10n.userServiceAgreementTitle;
  }

  String _resolveMingmingTitle(BuildContext context) {
    return documentType == _MementoLegalDocumentType.privacyPolicy
        ? context.l10n.privacyMingmingTitle
        : context.l10n.termsMingmingTitle;
  }

  String _resolveMingmingMessage(BuildContext context) {
    return documentType == _MementoLegalDocumentType.privacyPolicy
        ? context.l10n.privacyMingmingMessage
        : context.l10n.termsMingmingMessage;
  }

  List<_MementoLegalSection> _resolveSections(BuildContext context) {
    if (documentType == _MementoLegalDocumentType.privacyPolicy) {
      return [
        _MementoLegalSection(
          title: context.l10n.privacySectionInformationTitle,
          body: context.l10n.privacySectionInformationBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionPurposeTitle,
          body: context.l10n.privacySectionPurposeBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionPermissionsTitle,
          body: context.l10n.privacySectionPermissionsBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionPartnersTitle,
          body: context.l10n.privacySectionPartnersBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionAiTitle,
          body: context.l10n.privacySectionAiBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionStorageTitle,
          body: context.l10n.privacySectionStorageBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionRightsTitle,
          body: context.l10n.privacySectionRightsBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionMinorsTitle,
          body: context.l10n.privacySectionMinorsBody,
        ),
        _MementoLegalSection(
          title: context.l10n.privacySectionChangesTitle,
          body: context.l10n.privacySectionChangesBody,
        ),
      ];
    }
    return [
      _MementoLegalSection(
        title: context.l10n.termsSectionScopeTitle,
        body: context.l10n.termsSectionScopeBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionAccountTitle,
        body: context.l10n.termsSectionAccountBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionMedicalTitle,
        body: context.l10n.termsSectionMedicalBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionAiTitle,
        body: context.l10n.termsSectionAiBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionConductTitle,
        body: context.l10n.termsSectionConductBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionIntellectualPropertyTitle,
        body: context.l10n.termsSectionIntellectualPropertyBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionAvailabilityTitle,
        body: context.l10n.termsSectionAvailabilityBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionTerminationTitle,
        body: context.l10n.termsSectionTerminationBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionLiabilityTitle,
        body: context.l10n.termsSectionLiabilityBody,
      ),
      _MementoLegalSection(
        title: context.l10n.termsSectionChangesTitle,
        body: context.l10n.termsSectionChangesBody,
      ),
    ];
  }
}

/// Renders one readable legal section without nested decorative surfaces.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _LegalSectionView extends StatelessWidget {
  const _LegalSectionView({required this.section});

  final _MementoLegalSection section;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(18),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(section.title, style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 9),
          SelectableText(
            section.body,
            style: Theme.of(
              context,
            ).textTheme.bodyMedium?.copyWith(height: 1.7),
          ),
        ],
      ),
    );
  }
}

/// Account settings entry for legal documents.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _LegalDocumentsCard extends StatelessWidget {
  const _LegalDocumentsCard({
    required this.onTermsPressed,
    required this.onPrivacyPressed,
  });

  final VoidCallback onTermsPressed;
  final VoidCallback onPrivacyPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 16, 16, 10),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Icon(Icons.policy_outlined, color: colorScheme.primary),
                const SizedBox(width: 10),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        context.l10n.legalDocumentsSectionTitle,
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      const SizedBox(height: 5),
                      Text(
                        context.l10n.legalDocumentsSectionDescription,
                        style: Theme.of(context).textTheme.bodyMedium,
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
          Divider(height: 1, color: colorScheme.outlineVariant),
          _LegalDocumentTile(
            icon: Icons.description_outlined,
            title: context.l10n.userServiceAgreementTitle,
            onPressed: onTermsPressed,
          ),
          Divider(height: 1, indent: 56, color: colorScheme.outlineVariant),
          _LegalDocumentTile(
            icon: Icons.shield_outlined,
            title: context.l10n.privacyPolicyTitle,
            onPressed: onPrivacyPressed,
          ),
        ],
      ),
    );
  }
}

class _LegalDocumentTile extends StatelessWidget {
  const _LegalDocumentTile({
    required this.icon,
    required this.title,
    required this.onPressed,
  });

  final IconData icon;
  final String title;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return InkWell(
      onTap: onPressed,
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
        child: Row(
          children: [
            Icon(icon, color: colorScheme.primary),
            const SizedBox(width: 14),
            Expanded(
              child: Text(title, style: Theme.of(context).textTheme.titleSmall),
            ),
            Icon(
              Icons.chevron_right_rounded,
              color: colorScheme.onSurfaceVariant,
            ),
          ],
        ),
      ),
    );
  }
}
