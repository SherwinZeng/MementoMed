part of '../pages/memento_login_page.dart';

// Account identity and signed-in status widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _LoginPageHeader extends StatelessWidget {
  const _LoginPageHeader({required this.session, this.onAvatarPressed});

  final LoginSessionSnapshot session;
  final VoidCallback? onAvatarPressed;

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
                _AccountAvatarButton(
                  avatarUrl: session.avatarUrl,
                  onPressed: onAvatarPressed,
                ),
                const SizedBox(height: 14),
                Text(
                  session.authenticated
                      ? context.l10n.accountSecurityPageTitle
                      : context.l10n.loginSignInPageTitle,
                  style: Theme.of(context).textTheme.headlineLarge,
                ),
                const SizedBox(height: 8),
                Text(
                  session.authenticated
                      ? context.l10n.accountSecurityPageDescription
                      : context.l10n.loginSignInPageDescription,
                  textAlign: TextAlign.center,
                  style: Theme.of(context).textTheme.bodyLarge,
                ),
                const SizedBox(height: 16),
                MementoMingmingCompanion(
                  title: context.l10n.mingmingAccountCompanionTitle,
                  message: session.authenticated
                      ? context.l10n.mingmingAccountSecurityMessage
                      : context.l10n.mingmingLoginMessage,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _AccountAvatarButton extends StatelessWidget {
  const _AccountAvatarButton({required this.avatarUrl, this.onPressed});

  final String avatarUrl;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    final avatar = Stack(
      clipBehavior: Clip.none,
      children: [
        MementoAccountAvatar(avatarUrl: avatarUrl, size: 104),
        if (onPressed != null)
          Positioned(
            right: 0,
            bottom: 2,
            child: Container(
              width: 34,
              height: 34,
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.primary,
                shape: BoxShape.circle,
                border: Border.all(
                  color: Theme.of(context).colorScheme.surface,
                  width: 3,
                ),
              ),
              child: Icon(
                Icons.edit_rounded,
                color: Theme.of(context).colorScheme.onPrimary,
                size: 17,
              ),
            ),
          ),
      ],
    );
    if (onPressed == null) {
      return avatar;
    }
    return Tooltip(
      message: context.l10n.avatarChangeTooltip,
      child: InkWell(
        customBorder: const CircleBorder(),
        onTap: onPressed,
        child: avatar,
      ),
    );
  }
}

String _resolveAccountStatusLabel(BuildContext context, String accountStatus) {
  final normalizedStatus = accountStatus.toUpperCase();
  if (normalizedStatus.isEmpty || normalizedStatus == 'ENABLED') {
    return context.l10n.loginAccountNormal;
  }
  return accountStatus;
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
          MementoAccountAvatar(avatarUrl: session.avatarUrl, size: 52),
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
              Expanded(
                child: Text(
                  title,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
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
