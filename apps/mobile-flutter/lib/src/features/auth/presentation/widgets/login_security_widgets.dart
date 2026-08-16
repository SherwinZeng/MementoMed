part of '../pages/memento_login_page.dart';

// Account security actions and developer diagnostics widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _PersonalProfileCard extends StatelessWidget {
  const _PersonalProfileCard({required this.session, required this.onPressed});

  final LoginSessionSnapshot session;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final trainingStage = _resolveClinicalTrainingStageLabel(
      context,
      session.clinicalTrainingStage,
    );
    final department = _resolvePrimaryMedicalDepartmentLabel(
      context,
      session.primaryDepartment,
    );

    return Material(
      color: colorScheme.surface,
      borderRadius: BorderRadius.circular(8),
      child: InkWell(
        onTap: onPressed,
        borderRadius: BorderRadius.circular(8),
        child: Container(
          padding: const EdgeInsets.all(16),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(8),
            border: Border.all(color: colorScheme.outlineVariant),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.center,
                children: [
                  Container(
                    width: 42,
                    height: 42,
                    decoration: BoxDecoration(
                      color: colorScheme.primary.withAlpha(22),
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Icon(
                      Icons.assignment_ind_outlined,
                      color: colorScheme.primary,
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          context.l10n.personalProfileSectionTitle,
                          style: Theme.of(context).textTheme.titleMedium
                              ?.copyWith(fontWeight: FontWeight.w700),
                        ),
                        const SizedBox(height: 3),
                        Text(
                          session.displayName,
                          style: Theme.of(context).textTheme.bodyMedium
                              ?.copyWith(
                                color: colorScheme.onSurfaceVariant,
                                fontWeight: FontWeight.w500,
                              ),
                        ),
                      ],
                    ),
                  ),
                  IconButton(
                    onPressed: onPressed,
                    icon: const Icon(Icons.edit_outlined),
                    color: colorScheme.primary,
                    tooltip: context.l10n.personalProfileEditAction,
                  ),
                ],
              ),
              const SizedBox(height: 12),
              const Divider(height: 1),
              const SizedBox(height: 12),
              IntrinsicHeight(
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Expanded(
                      child: _PersonalProfileSummaryItem(
                        icon: Icons.school_outlined,
                        label: context.l10n.personalProfileTrainingStageLabel,
                        value: trainingStage,
                      ),
                    ),
                    const VerticalDivider(width: 25),
                    Expanded(
                      child: _PersonalProfileSummaryItem(
                        icon: Icons.local_hospital_outlined,
                        label: context.l10n.personalProfileDepartmentLabel,
                        value: department,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _PersonalProfileSummaryItem extends StatelessWidget {
  const _PersonalProfileSummaryItem({
    required this.icon,
    required this.label,
    required this.value,
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, size: 19, color: colorScheme.primary),
        const SizedBox(width: 8),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(label, style: Theme.of(context).textTheme.labelMedium),
              const SizedBox(height: 4),
              Text(
                value,
                style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                  color: colorScheme.onSurface,
                  fontWeight: FontWeight.w700,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _AccountBindingCard extends StatelessWidget {
  const _AccountBindingCard({
    required this.session,
    required this.onBindingSelected,
  });

  final LoginSessionSnapshot session;
  final ValueChanged<_AccountBindingItem> onBindingSelected;

  @override
  Widget build(BuildContext context) {
    final bindings = [
      _AccountBindingItem(
        title: context.l10n.loginPhoneProviderName,
        brand: _LoginBrand.phone,
        bound: session.phoneBound,
        providerCode: null,
      ),
      _AccountBindingItem(
        title: context.l10n.loginAlipayProviderName,
        brand: _LoginBrand.alipay,
        bound: _isSocialProviderBound('ALIPAY'),
        providerCode: 'ALIPAY',
      ),
      _AccountBindingItem(
        title: context.l10n.loginWechatProviderName,
        brand: _LoginBrand.wechat,
        bound: _isSocialProviderBound('WECHAT'),
        providerCode: 'WECHAT',
      ),
      _AccountBindingItem(
        title: context.l10n.loginAppleProviderName,
        brand: _LoginBrand.apple,
        bound: _isSocialProviderBound('APPLE'),
        providerCode: 'APPLE',
      ),
      _AccountBindingItem(
        title: context.l10n.loginQqProviderName,
        brand: _LoginBrand.qq,
        bound: _isSocialProviderBound('QQ'),
        providerCode: 'QQ',
      ),
    ];
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 6),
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
              Icon(Icons.link_rounded, color: colorScheme.primary),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  context.l10n.loginBindingSectionTitle,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
            ],
          ),
          const SizedBox(height: 7),
          Text(
            context.l10n.loginBindingSectionDescription,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 8),
          for (final binding in bindings) ...[
            _AccountBindingTile(
              binding: binding,
              onPressed: binding.providerCode == null
                  ? null
                  : () => onBindingSelected(binding),
            ),
            if (binding != bindings.last) const Divider(height: 1),
          ],
        ],
      ),
    );
  }

  bool _isSocialProviderBound(String providerCode) {
    return session.boundProviders.any(
      (provider) => provider.trim().toUpperCase() == providerCode,
    );
  }
}

class _AccountBindingItem {
  const _AccountBindingItem({
    required this.title,
    required this.brand,
    required this.bound,
    required this.providerCode,
  });

  final String title;
  final _LoginBrand brand;
  final bool bound;
  final String? providerCode;
}

class _AccountBindingTile extends StatelessWidget {
  const _AccountBindingTile({required this.binding, required this.onPressed});

  final _AccountBindingItem binding;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Colors.transparent,
      child: InkWell(
        onTap: onPressed,
        child: SizedBox(
          height: 62,
          child: Row(
            children: [
              _BrandLoginMark(brand: binding.brand),
              const SizedBox(width: 12),
              Expanded(
                child: Text(
                  binding.title,
                  style: Theme.of(context).textTheme.titleSmall,
                ),
              ),
              if (binding.bound)
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    const Icon(
                      Icons.check_circle_rounded,
                      color: Color(0xFF159467),
                      size: 20,
                    ),
                    const SizedBox(width: 6),
                    Text(
                      context.l10n.loginBoundStatus,
                      style: Theme.of(context).textTheme.labelLarge?.copyWith(
                        color: const Color(0xFF159467),
                      ),
                    ),
                  ],
                )
              else
                Text(
                  context.l10n.loginBindAction,
                  style: Theme.of(context).textTheme.labelLarge?.copyWith(
                    color: onPressed == null
                        ? Theme.of(context).colorScheme.onSurfaceVariant
                        : Theme.of(context).colorScheme.primary,
                  ),
                ),
            ],
          ),
        ),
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
  const _LogoutButton({required this.loggingOut, required this.onPressed});

  final bool loggingOut;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 54,
      width: double.infinity,
      child: OutlinedButton.icon(
        onPressed: loggingOut ? null : onPressed,
        style: OutlinedButton.styleFrom(
          foregroundColor: const Color(0xFFC74C3F),
          side: const BorderSide(color: Color(0xFFE8A69D)),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
          textStyle: const TextStyle(fontWeight: FontWeight.w800),
        ),
        icon: loggingOut
            ? const SizedBox(
                width: 18,
                height: 18,
                child: CircularProgressIndicator(strokeWidth: 2),
              )
            : const Icon(Icons.logout_rounded),
        label: Text(context.l10n.loginLogoutButton),
      ),
    );
  }
}
