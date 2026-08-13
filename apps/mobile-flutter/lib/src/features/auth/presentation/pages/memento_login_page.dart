import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../shared/presentation/widgets/mingming_brand_image.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/memento_auth_controller.dart';
import '../../domain/entities/login_session_snapshot.dart';

/// Account security page showing user-facing login and device information.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoLoginPage extends StatefulWidget {
  MementoLoginPage({MementoAuthController? authController, super.key})
    : authController = authController ?? MementoAuthController();

  final MementoAuthController authController;

  @override
  State<MementoLoginPage> createState() => _MementoLoginPageState();
}

class _MementoLoginPageState extends State<MementoLoginPage> {
  final TextEditingController _authorizationCodeController =
      TextEditingController();

  bool _loggingIn = false;

  @override
  void dispose() {
    _authorizationCodeController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: ValueListenableBuilder<LoginSessionSnapshot>(
        valueListenable: widget.authController,
        builder: (context, session, child) {
          return Stack(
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
                              if (!session.authenticated) ...[
                                const SizedBox(height: 14),
                                _AlipaySandboxLoginCard(
                                  authorizationCodeController:
                                      _authorizationCodeController,
                                  loggingIn: _loggingIn,
                                  onSubmit: _loginWithAlipaySandboxCode,
                                ),
                              ],
                              const SizedBox(height: 14),
                              _LoginInfoCard(
                                title: context.l10n.loginAccountSectionTitle,
                                icon: Icons.badge_outlined,
                                rows: [
                                  _LoginInfoRow(
                                    label: context.l10n.loginProviderLabel,
                                    value: session.authenticated
                                        ? session.provider
                                        : context.l10n.loginNotSignedIn,
                                  ),
                                  _LoginInfoRow(
                                    label: context.l10n.loginPhoneBoundLabel,
                                    value: session.phoneBound
                                        ? context.l10n.loginEnabled
                                        : context.l10n.loginPhoneNotBound,
                                  ),
                                  _LoginInfoRow(
                                    label: context.l10n.loginRecentLoginLabel,
                                    value: session.authenticated
                                        ? _formatDateTime(session.lastLoginAt)
                                        : context.l10n.loginNotAvailable,
                                  ),
                                  _LoginInfoRow(
                                    label: context.l10n.loginAccountStatusLabel,
                                    value: session.authenticated
                                        ? context.l10n.loginAccountNormal
                                        : context.l10n.loginUnauthenticated,
                                  ),
                                ],
                              ),
                              const SizedBox(height: 14),
                              _LoginInfoCard(
                                title: context.l10n.loginSecuritySectionTitle,
                                icon: Icons.security_outlined,
                                rows: [
                                  _LoginInfoRow(
                                    label: context.l10n.loginTrustedDeviceLabel,
                                    value: session.trustedDeviceEnabled
                                        ? context.l10n.loginEnabled
                                        : context.l10n.loginDisabled,
                                  ),
                                  _LoginInfoRow(
                                    label: context.l10n.loginCurrentDeviceLabel,
                                    value: context.l10n.loginCurrentDeviceValue,
                                  ),
                                ],
                              ),
                              const SizedBox(height: 14),
                              _SecurityActionCard(
                                title: context.l10n.loginBindPhoneActionTitle,
                                subtitle:
                                    context.l10n.loginBindPhoneActionSubtitle,
                                icon: Icons.phone_android_outlined,
                                onPressed: () =>
                                    _showComingSoonMessage(context),
                              ),
                              const SizedBox(height: 14),
                              _SecurityActionCard(
                                title:
                                    context.l10n.loginManageDevicesActionTitle,
                                subtitle: context
                                    .l10n
                                    .loginManageDevicesActionSubtitle,
                                icon: Icons.devices_other_outlined,
                                onPressed: () =>
                                    _showComingSoonMessage(context),
                              ),
                              if (kDebugMode) ...[
                                const SizedBox(height: 14),
                                _DeveloperInfoExpansionCard(session: session),
                              ],
                              if (session.authenticated) ...[
                                const SizedBox(height: 18),
                                _LogoutButton(
                                  onPressed: () => _logout(context),
                                ),
                              ],
                            ],
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ],
          );
        },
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

  Future<void> _loginWithAlipaySandboxCode() async {
    final authorizationCode = _authorizationCodeController.text.trim();
    if (authorizationCode.isEmpty) {
      _showSnackBar(context, context.l10n.loginAuthorizationCodeRequired);
      return;
    }

    setState(() => _loggingIn = true);
    try {
      await widget.authController.loginWithAlipaySandboxCode(authorizationCode);
      if (!mounted) {
        return;
      }
      _authorizationCodeController.clear();
      _showSnackBar(context, context.l10n.loginBackendLoginSucceeded);
    } catch (error) {
      if (!mounted) {
        return;
      }
      _showSnackBar(
        context,
        context.l10n.loginBackendLoginFailed(error.toString()),
      );
    } finally {
      if (mounted) {
        setState(() => _loggingIn = false);
      }
    }
  }

  void _logout(BuildContext context) {
    widget.authController.logout();
    _showSnackBar(context, context.l10n.loginLogoutPreparingMessage);
  }

  void _showSnackBar(BuildContext context, String message) {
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

  void _showComingSoonMessage(BuildContext context) {
    _showSnackBar(context, context.l10n.loginSecurityFeaturePreparingMessage);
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
                  context.l10n.accountSecurityPageTitle,
                  style: Theme.of(context).textTheme.headlineLarge,
                ),
                const SizedBox(height: 8),
                Text(
                  context.l10n.accountSecurityPageDescription,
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
                  session.authenticated
                      ? session.displayName
                      : context.l10n.loginGuestName,
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                const SizedBox(height: 6),
                Text(
                  session.authenticated
                      ? context.l10n.loginSignedInWithProvider(session.provider)
                      : context.l10n.loginSignedOutDescription,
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

class _AlipaySandboxLoginCard extends StatelessWidget {
  const _AlipaySandboxLoginCard({
    required this.authorizationCodeController,
    required this.loggingIn,
    required this.onSubmit,
  });

  final TextEditingController authorizationCodeController;
  final bool loggingIn;
  final VoidCallback onSubmit;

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
              Icon(Icons.payments_outlined, color: colorScheme.primary),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  context.l10n.loginAlipaySandboxCardTitle,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Text(
            context.l10n.loginAlipaySandboxCardSubtitle,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 14),
          TextField(
            controller: authorizationCodeController,
            minLines: 1,
            maxLines: 3,
            enabled: !loggingIn,
            decoration: InputDecoration(
              labelText: context.l10n.loginAuthorizationCodeLabel,
              hintText: context.l10n.loginAuthorizationCodeHint,
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(8),
              ),
            ),
          ),
          const SizedBox(height: 12),
          SizedBox(
            width: double.infinity,
            height: 50,
            child: FilledButton.icon(
              onPressed: loggingIn ? null : onSubmit,
              icon: loggingIn
                  ? const SizedBox(
                      width: 18,
                      height: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Icon(Icons.login_rounded),
              label: Text(
                loggingIn
                    ? context.l10n.loginLoggingIn
                    : context.l10n.loginCallBackendButton,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SecurityActionCard extends StatelessWidget {
  const _SecurityActionCard({
    required this.title,
    required this.subtitle,
    required this.icon,
    required this.onPressed,
  });

  final String title;
  final String subtitle;
  final IconData icon;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        borderRadius: BorderRadius.circular(8),
        onTap: onPressed,
        child: Container(
          padding: const EdgeInsets.all(16),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
          ),
          child: Row(
            children: [
              Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(
                  color: colorScheme.primary.withAlpha(22),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Icon(icon, color: colorScheme.primary, size: 23),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(title, style: Theme.of(context).textTheme.titleMedium),
                    const SizedBox(height: 5),
                    Text(
                      subtitle,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
              Icon(
                Icons.chevron_right_rounded,
                color: colorScheme.onSurfaceVariant,
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _DeveloperInfoExpansionCard extends StatelessWidget {
  const _DeveloperInfoExpansionCard({required this.session});

  final LoginSessionSnapshot session;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: ExpansionTile(
        leading: Icon(Icons.code_rounded, color: colorScheme.primary),
        title: Text(
          context.l10n.loginDeveloperSectionTitle,
          style: Theme.of(context).textTheme.titleMedium,
        ),
        subtitle: Text(
          context.l10n.loginDeveloperSectionDescription,
          style: Theme.of(context).textTheme.bodyMedium,
        ),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
        collapsedShape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(8),
        ),
        childrenPadding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
        children: [
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginPublicUserIdLabel,
              value: session.publicUserId,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginEnvironmentLabel,
              value: session.environment,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginClientTypeLabel,
              value: session.clientType,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginDeviceIdLabel,
              value: session.deviceId,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginTokenTypeLabel,
              value: session.tokenType,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginAccessTokenLabel,
              value: session.accessTokenStatus,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginAccessTokenExpireLabel,
              value: _formatDateTime(session.accessTokenExpiresAt),
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginRefreshTokenLabel,
              value: session.refreshTokenStatus,
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginRefreshTokenExpireLabel,
              value: _formatDateTime(session.refreshTokenExpiresAt),
            ),
          ),
          const Divider(height: 18),
          _LoginInfoTile(
            row: _LoginInfoRow(
              label: context.l10n.loginBackendEndpointLabel,
              value: session.backendEndpoint,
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
