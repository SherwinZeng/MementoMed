part of 'memento_login_page.dart';

/// Authenticated two-step social account binding and rebinding journey.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _MementoAccountSocialBindingPage extends StatefulWidget {
  const _MementoAccountSocialBindingPage({
    required this.authController,
    required this.providerCode,
    required this.providerName,
    required this.brand,
    required this.initiallyBound,
  });

  final MementoAuthController authController;
  final String providerCode;
  final String providerName;
  final _LoginBrand brand;
  final bool initiallyBound;

  @override
  State<_MementoAccountSocialBindingPage> createState() =>
      _MementoAccountSocialBindingPageState();
}

class _MementoAccountSocialBindingPageState
    extends State<_MementoAccountSocialBindingPage> {
  final TextEditingController _verificationCodeController =
      TextEditingController();
  final _MementoSlideChallenge _slideChallenge = _MementoSlideChallenge();

  String _bindingTicket = '';
  String _maskedPhoneNumber = '';
  bool _authorizing = false;
  bool _sendingCode = false;
  bool _confirming = false;

  bool get _authorized => _bindingTicket.isNotEmpty;

  @override
  void dispose() {
    _verificationCodeController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final rebinding = widget.initiallyBound;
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
                      child: Padding(
                        padding: const EdgeInsets.fromLTRB(14, 8, 18, 4),
                        child: Row(
                          children: [
                            IconButton.outlined(
                              onPressed: () => Navigator.of(context).pop(),
                              icon: const Icon(Icons.arrow_back_rounded),
                              tooltip: MaterialLocalizations.of(
                                context,
                              ).backButtonTooltip,
                            ),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Text(
                                rebinding
                                    ? context.l10n.accountSocialRebindTitle(
                                        widget.providerName,
                                      )
                                    : context.l10n.accountSocialBindTitle(
                                        widget.providerName,
                                      ),
                                style: Theme.of(
                                  context,
                                ).textTheme.headlineSmall,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 10, 18, 30),
                      sliver: SliverList.list(
                        children: [
                          MementoMingmingCompanion(
                            title: context.l10n.accountSocialMingmingTitle,
                            message: rebinding
                                ? context.l10n
                                      .accountSocialMingmingRebindMessage(
                                        widget.providerName,
                                      )
                                : context.l10n.accountSocialMingmingBindMessage(
                                    widget.providerName,
                                  ),
                          ),
                          const SizedBox(height: 14),
                          _BindingProgress(authorized: _authorized),
                          const SizedBox(height: 14),
                          _buildAuthorizationCard(colorScheme, rebinding),
                          if (_authorized) ...[
                            const SizedBox(height: 14),
                            _buildPhoneVerificationCard(colorScheme, rebinding),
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
      ),
    );
  }

  Widget _buildAuthorizationCard(ColorScheme colorScheme, bool rebinding) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(
          color: _authorized
              ? const Color(0xFF159467)
              : colorScheme.outlineVariant,
        ),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              _BrandLoginMark(brand: widget.brand),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      context.l10n.accountSocialAuthorizationTitle,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 4),
                    Text(
                      _authorized
                          ? context.l10n.accountSocialAuthorizationCompleted(
                              widget.providerName,
                            )
                          : context.l10n.accountSocialAuthorizationDescription(
                              widget.providerName,
                            ),
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
              if (_authorized)
                const Icon(
                  Icons.check_circle_rounded,
                  color: Color(0xFF159467),
                ),
            ],
          ),
          const SizedBox(height: 14),
          SizedBox(
            width: double.infinity,
            height: 50,
            child: OutlinedButton.icon(
              onPressed: _authorizing ? null : _authorizeProvider,
              icon: _authorizing
                  ? const SizedBox(
                      width: 18,
                      height: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : Icon(
                      _authorized
                          ? Icons.refresh_rounded
                          : Icons.open_in_new_rounded,
                    ),
              label: Text(
                _authorized || rebinding
                    ? context.l10n.accountSocialAuthorizeAnotherAction(
                        widget.providerName,
                      )
                    : context.l10n.accountSocialAuthorizeAction(
                        widget.providerName,
                      ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildPhoneVerificationCard(ColorScheme colorScheme, bool rebinding) {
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
              Icon(Icons.verified_user_outlined, color: colorScheme.primary),
              const SizedBox(width: 9),
              Expanded(
                child: Text(
                  context.l10n.accountSocialPhoneVerificationTitle,
                  style: Theme.of(context).textTheme.titleMedium,
                ),
              ),
            ],
          ),
          const SizedBox(height: 7),
          Text(
            context.l10n.accountSocialPhoneVerificationDescription,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 14),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 13),
            decoration: BoxDecoration(
              color: colorScheme.primaryContainer.withValues(alpha: 0.38),
              borderRadius: BorderRadius.circular(8),
              border: Border.all(color: colorScheme.outlineVariant),
            ),
            child: Row(
              children: [
                Icon(Icons.phone_iphone_rounded, color: colorScheme.primary),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    context.l10n.accountSocialCurrentPhone(_maskedPhoneNumber),
                    style: Theme.of(context).textTheme.titleSmall,
                  ),
                ),
                Icon(Icons.lock_rounded, color: colorScheme.onSurfaceVariant),
              ],
            ),
          ),
          const SizedBox(height: 10),
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: TextField(
                  controller: _verificationCodeController,
                  keyboardType: TextInputType.number,
                  enabled: !_confirming,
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
                  onPressed: _sendingCode || _confirming ? null : _sendCode,
                  child: _sendingCode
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
            height: 52,
            child: FilledButton.icon(
              onPressed: _confirming ? null : _confirmBinding,
              icon: _confirming
                  ? const SizedBox(
                      width: 18,
                      height: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Icon(Icons.link_rounded),
              label: Text(
                rebinding
                    ? context.l10n.accountSocialConfirmRebindAction
                    : context.l10n.accountSocialConfirmBindAction,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Future<void> _authorizeProvider() async {
    setState(() => _authorizing = true);
    try {
      final result = await widget.authController.authorizeAccountSocialBinding(
        provider: widget.providerCode,
      );
      if (!mounted) return;
      setState(() {
        _bindingTicket = result.bindingTicket;
        _maskedPhoneNumber = result.maskedPhoneNumber;
      });
      _showPageFeedback(context.l10n.accountSocialAuthorizationSuccess);
    } on AppleAuthorizationCancelled {
      return;
    } catch (error) {
      if (!mounted) return;
      _showPageFeedback(
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.accountSocialAuthorizationFailed,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) setState(() => _authorizing = false);
    }
  }

  Future<void> _sendCode() async {
    final verified = await _showSlideVerification();
    if (!mounted || !verified) return;
    setState(() => _sendingCode = true);
    try {
      final result = await widget.authController
          .sendAccountSocialBindingSmsCode(bindingTicket: _bindingTicket);
      if (!mounted) return;
      if (result.debugCode.isNotEmpty) {
        _verificationCodeController.text = result.debugCode;
      }
      _showPageFeedback(context.l10n.loginVerificationCodeSent);
    } catch (error) {
      if (!mounted) return;
      _showPageFeedback(
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.loginCodeSendFailedMessage,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) setState(() => _sendingCode = false);
    }
  }

  Future<void> _confirmBinding() async {
    final code = _verificationCodeController.text.trim();
    if (code.isEmpty) {
      _showPageFeedback(
        context.l10n.loginVerificationCodeRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }
    setState(() => _confirming = true);
    try {
      await widget.authController.confirmAccountSocialBinding(
        bindingTicket: _bindingTicket,
        verificationCode: code,
      );
      if (!mounted) return;
      Navigator.of(context).pop(true);
    } catch (error) {
      if (!mounted) return;
      _showPageFeedback(
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.accountSocialBindingFailed,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) setState(() => _confirming = false);
    }
  }

  Future<bool> _showSlideVerification() async {
    return await showDialog<bool>(
          context: context,
          barrierDismissible: false,
          builder: (dialogContext) => _MementoSlideCaptchaDialog(
            title: context.l10n.loginSlideVerifyTitle,
            challenge: _slideChallenge,
            onSuccess: () => Navigator.of(dialogContext).pop(true),
          ),
        ) ??
        false;
  }

  void _showPageFeedback(
    String message, {
    MementoAuthFeedbackType type = MementoAuthFeedbackType.success,
  }) {
    MementoAuthFeedback.show(context, message: message, type: type);
  }
}

class _BindingProgress extends StatelessWidget {
  const _BindingProgress({required this.authorized});

  final bool authorized;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: _BindingProgressStep(
            number: '1',
            label: context.l10n.accountSocialAuthorizationStep,
            active: true,
            completed: authorized,
          ),
        ),
        const SizedBox(width: 8),
        Expanded(
          child: _BindingProgressStep(
            number: '2',
            label: context.l10n.accountSocialPhoneVerificationStep,
            active: authorized,
            completed: false,
          ),
        ),
      ],
    );
  }
}

class _BindingProgressStep extends StatelessWidget {
  const _BindingProgressStep({
    required this.number,
    required this.label,
    required this.active,
    required this.completed,
  });

  final String number;
  final String label;
  final bool active;
  final bool completed;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final color = active ? colorScheme.primary : colorScheme.outline;
    return Container(
      height: 52,
      padding: const EdgeInsets.symmetric(horizontal: 12),
      decoration: BoxDecoration(
        color: active
            ? colorScheme.primaryContainer.withAlpha(105)
            : colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: color),
      ),
      child: Row(
        children: [
          Icon(
            completed ? Icons.check_circle_rounded : Icons.circle_outlined,
            size: 21,
            color: color,
          ),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              '$number  $label',
              style: Theme.of(
                context,
              ).textTheme.labelLarge?.copyWith(color: color),
            ),
          ),
        ],
      ),
    );
  }
}
