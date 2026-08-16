part of '../pages/memento_login_page.dart';

// Social and phone authentication method widgets.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _LoginMethodPanel extends StatelessWidget {
  const _LoginMethodPanel({
    required this.phoneController,
    required this.verificationCodeController,
    required this.loggingIn,
    required this.sendingCode,
    required this.onAppleLogin,
    required this.onWechatLogin,
    required this.onAlipayLogin,
    required this.onQqLogin,
    required this.onSendCode,
    required this.onPhoneLogin,
    required this.legalDocumentsAccepted,
    required this.onLegalDocumentsAcceptedChanged,
    required this.onTermsPressed,
    required this.onPrivacyPressed,
  });

  final TextEditingController phoneController;
  final TextEditingController verificationCodeController;
  final bool loggingIn;
  final bool sendingCode;
  final VoidCallback onAppleLogin;
  final VoidCallback onWechatLogin;
  final VoidCallback onAlipayLogin;
  final VoidCallback onQqLogin;
  final VoidCallback onSendCode;
  final VoidCallback onPhoneLogin;
  final bool legalDocumentsAccepted;
  final ValueChanged<bool> onLegalDocumentsAcceptedChanged;
  final VoidCallback onTermsPressed;
  final VoidCallback onPrivacyPressed;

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
              Icon(Icons.lock_outline_rounded, color: colorScheme.primary),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  context.l10n.loginMethodPanelTitle,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Text(
            context.l10n.loginMethodPanelSubtitle,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 14),
          _ThirdPartyLoginButton(
            brand: _LoginBrand.apple,
            label: context.l10n.loginAppleButton,
            onPressed: loggingIn ? null : onAppleLogin,
          ),
          const SizedBox(height: 10),
          _ThirdPartyLoginButton(
            brand: _LoginBrand.wechat,
            label: context.l10n.loginWechatButton,
            onPressed: loggingIn ? null : onWechatLogin,
          ),
          const SizedBox(height: 10),
          _ThirdPartyLoginButton(
            brand: _LoginBrand.alipay,
            label: context.l10n.loginAlipayButton,
            onPressed: loggingIn ? null : onAlipayLogin,
          ),
          const SizedBox(height: 10),
          _ThirdPartyLoginButton(
            brand: _LoginBrand.qq,
            label: context.l10n.loginQqButton,
            onPressed: loggingIn ? null : onQqLogin,
          ),
          const SizedBox(height: 18),
          Row(
            children: [
              Expanded(child: Divider(color: colorScheme.outlineVariant)),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 10),
                child: Text(
                  context.l10n.loginPhoneCodeSectionTitle,
                  style: Theme.of(context).textTheme.labelLarge?.copyWith(
                    color: colorScheme.onSurfaceVariant,
                  ),
                ),
              ),
              Expanded(child: Divider(color: colorScheme.outlineVariant)),
            ],
          ),
          const SizedBox(height: 12),
          TextField(
            controller: phoneController,
            keyboardType: TextInputType.phone,
            enabled: !loggingIn,
            decoration: InputDecoration(
              labelText: context.l10n.loginPhoneNumberLabel,
              prefixIcon: const Icon(Icons.phone_iphone_rounded),
              border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(8),
              ),
            ),
          ),
          const SizedBox(height: 10),
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: TextField(
                  controller: verificationCodeController,
                  keyboardType: TextInputType.number,
                  enabled: !loggingIn,
                  decoration: InputDecoration(
                    labelText: context.l10n.loginVerificationCodeLabel,
                    prefixIcon: const Icon(Icons.pin_outlined),
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(8),
                    ),
                  ),
                ),
              ),
              const SizedBox(width: 10),
              SizedBox(
                height: 56,
                child: OutlinedButton(
                  onPressed: loggingIn || sendingCode ? null : onSendCode,
                  child: sendingCode
                      ? const SizedBox(
                          width: 18,
                          height: 18,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        )
                      : Text(context.l10n.loginSlideVerifyButton),
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          SizedBox(
            width: double.infinity,
            height: 50,
            child: FilledButton.icon(
              onPressed: loggingIn ? null : onPhoneLogin,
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
                    : context.l10n.loginPhoneLoginButton,
              ),
            ),
          ),
          const SizedBox(height: 12),
          _LoginLegalConsent(
            accepted: legalDocumentsAccepted,
            enabled: !loggingIn && !sendingCode,
            onChanged: onLegalDocumentsAcceptedChanged,
            onTermsPressed: onTermsPressed,
            onPrivacyPressed: onPrivacyPressed,
          ),
        ],
      ),
    );
  }
}

/// Explicit legal consent shown before any sign-in request processes data.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _LoginLegalConsent extends StatelessWidget {
  const _LoginLegalConsent({
    required this.accepted,
    required this.enabled,
    required this.onChanged,
    required this.onTermsPressed,
    required this.onPrivacyPressed,
  });

  final bool accepted;
  final bool enabled;
  final ValueChanged<bool> onChanged;
  final VoidCallback onTermsPressed;
  final VoidCallback onPrivacyPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final bodyStyle = Theme.of(
      context,
    ).textTheme.bodySmall?.copyWith(color: colorScheme.onSurfaceVariant);
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Checkbox(
          value: accepted,
          onChanged: enabled ? (value) => onChanged(value ?? false) : null,
          semanticLabel: context.l10n.loginAgreementLead,
        ),
        const SizedBox(width: 2),
        Expanded(
          child: Padding(
            padding: const EdgeInsets.only(top: 9),
            child: Wrap(
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                Text('${context.l10n.loginAgreementLead} ', style: bodyStyle),
                _InlineLegalLink(
                  label: context.l10n.userServiceAgreementTitle,
                  onPressed: onTermsPressed,
                ),
                Text(' ${context.l10n.loginAgreementAnd} ', style: bodyStyle),
                _InlineLegalLink(
                  label: context.l10n.privacyPolicyTitle,
                  onPressed: onPrivacyPressed,
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class _InlineLegalLink extends StatelessWidget {
  const _InlineLegalLink({required this.label, required this.onPressed});

  final String label;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return TextButton(
      onPressed: onPressed,
      style: TextButton.styleFrom(
        minimumSize: Size.zero,
        padding: const EdgeInsets.symmetric(horizontal: 1, vertical: 3),
        tapTargetSize: MaterialTapTargetSize.shrinkWrap,
        textStyle: Theme.of(
          context,
        ).textTheme.bodySmall?.copyWith(fontWeight: FontWeight.w700),
      ),
      child: Text(label),
    );
  }
}

class _ThirdPartyLoginButton extends StatelessWidget {
  const _ThirdPartyLoginButton({
    required this.brand,
    required this.label,
    required this.onPressed,
  });

  final _LoginBrand brand;
  final String label;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return SizedBox(
      width: double.infinity,
      height: 52,
      child: OutlinedButton.icon(
        onPressed: onPressed,
        icon: _BrandLoginMark(brand: brand),
        label: Text(label),
        style: OutlinedButton.styleFrom(
          alignment: Alignment.centerLeft,
          padding: const EdgeInsets.symmetric(horizontal: 16),
          side: BorderSide(color: colorScheme.outlineVariant),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
        ),
      ),
    );
  }
}

enum _LoginBrand { apple, wechat, alipay, qq, phone }

/// Stable local brand mark for third-party login buttons.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _BrandLoginMark extends StatelessWidget {
  const _BrandLoginMark({required this.brand});

  final _LoginBrand brand;

  @override
  Widget build(BuildContext context) {
    if (brand == _LoginBrand.phone) {
      return const _PhoneLoginMark();
    }

    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      width: 32,
      height: 32,
      padding: const EdgeInsets.all(4),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: colorScheme.outlineVariant),
      ),
      child: SvgPicture.asset(
        _assetPath,
        fit: BoxFit.contain,
        semanticsLabel: brand.name,
      ),
    );
  }

  String get _assetPath {
    return switch (brand) {
      _LoginBrand.apple => 'assets/brand/providers/apple.svg',
      _LoginBrand.wechat => 'assets/brand/providers/wechat.svg',
      _LoginBrand.alipay => 'assets/brand/providers/alipay.svg',
      _LoginBrand.qq => 'assets/brand/providers/qq.svg',
      _LoginBrand.phone => throw StateError(
        'Phone login uses the native application icon.',
      ),
    };
  }
}

class _PhoneLoginMark extends StatelessWidget {
  const _PhoneLoginMark();

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      width: 30,
      height: 30,
      decoration: BoxDecoration(
        color: colorScheme.primary,
        borderRadius: BorderRadius.circular(8),
      ),
      child: Icon(
        Icons.phone_iphone_rounded,
        color: colorScheme.onPrimary,
        size: 19,
      ),
    );
  }
}
