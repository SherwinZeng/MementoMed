import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/login_session_service.dart';
import '../../domain/entities/login_session_snapshot.dart';

/// Login account page showing current authentication and token information.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoLoginPage extends StatelessWidget {
  const MementoLoginPage({
    this.loginSessionService = const LoginSessionService(),
    super.key,
  });

  final LoginSessionService loginSessionService;

  @override
  Widget build(BuildContext context) {
    final session = loginSessionService.loadCurrentSession();

    return Scaffold(
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: CustomScrollView(
                  slivers: [
                    SliverToBoxAdapter(
                      child: _LoginPageHeader(session: session),
                    ),
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 8, 18, 28),
                      sliver: SliverList.list(
                        children: [
                          _LoginStatusCard(session: session),
                          const SizedBox(height: 14),
                          _LoginInfoCard(
                            title: context.l10n.loginProviderSectionTitle,
                            icon: Icons.verified_user_outlined,
                            rows: [
                              _LoginInfoRow(
                                label: context.l10n.loginProviderLabel,
                                value: session.provider,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginEnvironmentLabel,
                                value: session.environment,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginProviderBoundLabel,
                                value: session.providerBound
                                    ? context.l10n.loginEnabled
                                    : context.l10n.loginDisabled,
                              ),
                            ],
                          ),
                          const SizedBox(height: 14),
                          _LoginInfoCard(
                            title: context.l10n.loginTokenSectionTitle,
                            icon: Icons.key_outlined,
                            rows: [
                              _LoginInfoRow(
                                label: context.l10n.loginTokenTypeLabel,
                                value: session.tokenType,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginAccessTokenLabel,
                                value: session.accessTokenStatus,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginAccessTokenExpireLabel,
                                value: _formatDateTime(
                                  session.accessTokenExpiresAt,
                                ),
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginRefreshTokenLabel,
                                value: session.refreshTokenStatus,
                              ),
                              _LoginInfoRow(
                                label:
                                    context.l10n.loginRefreshTokenExpireLabel,
                                value: _formatDateTime(
                                  session.refreshTokenExpiresAt,
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 14),
                          _LoginInfoCard(
                            title: context.l10n.loginDeviceSectionTitle,
                            icon: Icons.phone_iphone_rounded,
                            rows: [
                              _LoginInfoRow(
                                label: context.l10n.loginClientTypeLabel,
                                value: session.clientType,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginDeviceNameLabel,
                                value: session.deviceName,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginDeviceIdLabel,
                                value: session.deviceId,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginTrustedDeviceLabel,
                                value: session.trustedDeviceEnabled
                                    ? context.l10n.loginEnabled
                                    : context.l10n.loginDisabled,
                              ),
                            ],
                          ),
                          const SizedBox(height: 14),
                          _LoginInfoCard(
                            title: context.l10n.loginPrivacySectionTitle,
                            icon: Icons.privacy_tip_outlined,
                            rows: [
                              _LoginInfoRow(
                                label: context.l10n.loginPhoneBoundLabel,
                                value: session.phoneBound
                                    ? context.l10n.loginEnabled
                                    : context.l10n.loginDisabled,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginPublicUserIdLabel,
                                value: session.publicUserId,
                              ),
                              _LoginInfoRow(
                                label: context.l10n.loginBackendEndpointLabel,
                                value: session.backendEndpoint,
                              ),
                            ],
                          ),
                          const SizedBox(height: 18),
                          _LogoutButton(
                            onPressed: () => _showLogoutMessage(context),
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

  String _formatDateTime(DateTime dateTime) {
    final local = dateTime.toLocal();

    return '${local.year.toString().padLeft(4, '0')}-'
        '${local.month.toString().padLeft(2, '0')}-'
        '${local.day.toString().padLeft(2, '0')} '
        '${local.hour.toString().padLeft(2, '0')}:'
        '${local.minute.toString().padLeft(2, '0')}';
  }

  void _showLogoutMessage(BuildContext context) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(context.l10n.loginLogoutPreparingMessage),
          behavior: SnackBarBehavior.floating,
          duration: const Duration(milliseconds: 1400),
        ),
      );
  }
}

class _LoginPageHeader extends StatelessWidget {
  const _LoginPageHeader({required this.session});

  final LoginSessionSnapshot session;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Padding(
      padding: const EdgeInsets.fromLTRB(18, 10, 18, 14),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          IconButton(
            tooltip: MaterialLocalizations.of(context).backButtonTooltip,
            onPressed: () => Navigator.of(context).pop(),
            style: IconButton.styleFrom(
              backgroundColor: colorScheme.surface,
              foregroundColor: colorScheme.onSurface,
              fixedSize: const Size(46, 46),
              side: BorderSide(color: colorScheme.outlineVariant),
            ),
            icon: const Icon(Icons.arrow_back_rounded),
          ),
          const SizedBox(height: 18),
          Center(
            child: Column(
              children: [
                const MingmingBrandImage(
                  width: 104,
                  height: 104,
                  borderShape: BoxShape.circle,
                  padding: EdgeInsets.all(5),
                  fit: BoxFit.cover,
                  alignment: Alignment.topCenter,
                ),
                const SizedBox(height: 14),
                Text(
                  context.l10n.loginPageTitle,
                  style: Theme.of(context).textTheme.headlineLarge,
                ),
                const SizedBox(height: 8),
                Text(
                  context.l10n.loginPageDescription,
                  textAlign: TextAlign.center,
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _LoginStatusCard extends StatelessWidget {
  const _LoginStatusCard({required this.session});

  final LoginSessionSnapshot session;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withAlpha(18),
            blurRadius: 18,
            offset: const Offset(0, 10),
          ),
        ],
      ),
      child: Row(
        children: [
          Container(
            width: 52,
            height: 52,
            decoration: BoxDecoration(
              color: colorScheme.primary.withAlpha(24),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Icon(
              Icons.account_circle_outlined,
              color: colorScheme.primary,
              size: 28,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  session.displayName,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                const SizedBox(height: 6),
                Text(
                  context.l10n.loginLastLoginLabel(
                    _formatDateTime(session.lastLoginAt),
                  ),
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ],
            ),
          ),
          _StatusBadge(
            label: session.authenticated
                ? context.l10n.loginAuthenticated
                : context.l10n.loginUnauthenticated,
          ),
        ],
      ),
    );
  }

  String _formatDateTime(DateTime dateTime) {
    final local = dateTime.toLocal();

    return '${local.month.toString().padLeft(2, '0')}-'
        '${local.day.toString().padLeft(2, '0')} '
        '${local.hour.toString().padLeft(2, '0')}:'
        '${local.minute.toString().padLeft(2, '0')}';
  }
}

class _StatusBadge extends StatelessWidget {
  const _StatusBadge({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 7),
      decoration: BoxDecoration(
        color: colorScheme.primary.withAlpha(24),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        style: Theme.of(
          context,
        ).textTheme.labelLarge?.copyWith(color: colorScheme.primary),
      ),
    );
  }
}

class _LoginInfoCard extends StatelessWidget {
  const _LoginInfoCard({
    required this.title,
    required this.icon,
    required this.rows,
  });

  final String title;
  final IconData icon;
  final List<_LoginInfoRow> rows;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Icon(icon, size: 22, color: colorScheme.primary),
              const SizedBox(width: 8),
              Text(title, style: Theme.of(context).textTheme.titleMedium),
            ],
          ),
          const SizedBox(height: 12),
          for (final row in rows) ...[
            _LoginInfoTile(row: row),
            if (row != rows.last) const Divider(height: 18),
          ],
        ],
      ),
    );
  }
}

class _LoginInfoRow {
  const _LoginInfoRow({required this.label, required this.value});

  final String label;
  final String value;
}

class _LoginInfoTile extends StatelessWidget {
  const _LoginInfoTile({required this.row});

  final _LoginInfoRow row;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          width: 108,
          child: Text(row.label, style: Theme.of(context).textTheme.bodyMedium),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: SelectableText(
            row.value,
            textAlign: TextAlign.right,
            style: Theme.of(context).textTheme.bodyMedium?.copyWith(
              color: Theme.of(context).colorScheme.onSurface,
              fontWeight: FontWeight.w800,
            ),
          ),
        ),
      ],
    );
  }
}

class _LogoutButton extends StatelessWidget {
  const _LogoutButton({required this.onPressed});

  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 54,
      width: double.infinity,
      child: OutlinedButton.icon(
        onPressed: onPressed,
        style: OutlinedButton.styleFrom(
          foregroundColor: const Color(0xFFC74C3F),
          side: const BorderSide(color: Color(0xFFE8A69D)),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
          textStyle: const TextStyle(fontWeight: FontWeight.w800),
        ),
        icon: const Icon(Icons.logout_rounded),
        label: Text(context.l10n.loginLogoutButton),
      ),
    );
  }
}
