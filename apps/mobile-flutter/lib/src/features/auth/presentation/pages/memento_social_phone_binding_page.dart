part of 'memento_login_page.dart';

class _SocialPhoneBindingPageResult {
  const _SocialPhoneBindingPageResult._({
    required this.completed,
    this.failureMessage,
  });

  const _SocialPhoneBindingPageResult.completed() : this._(completed: true);

  const _SocialPhoneBindingPageResult.failed(String message)
    : this._(completed: false, failureMessage: message);

  final bool completed;
  final String? failureMessage;
}

/// Completes mandatory phone binding after an external OAuth2 identity is verified.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoSocialPhoneBindingPage extends StatefulWidget {
  const MementoSocialPhoneBindingPage({
    required this.authController,
    required this.bindingTicket,
    required this.bindingExpiresIn,
    required this.provider,
    super.key,
  });

  final MementoAuthController authController;
  final String bindingTicket;
  final int bindingExpiresIn;
  final String provider;

  @override
  State<MementoSocialPhoneBindingPage> createState() =>
      _MementoSocialPhoneBindingPageState();
}

class _MementoSocialPhoneBindingPageState
    extends State<MementoSocialPhoneBindingPage> {
  final TextEditingController _phoneController = TextEditingController();
  final TextEditingController _verificationCodeController =
      TextEditingController();
  final _MementoSlideChallenge _slideChallenge = _MementoSlideChallenge();

  bool _sendingCode = false;
  bool _binding = false;

  @override
  void dispose() {
    _phoneController.dispose();
    _verificationCodeController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final expiresInMinutes = math.max(
      1,
      (widget.bindingExpiresIn / Duration.secondsPerMinute).ceil(),
    );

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
                    SliverPadding(
                      padding: const EdgeInsets.fromLTRB(18, 10, 18, 28),
                      sliver: SliverList.list(
                        children: [
                          Align(
                            alignment: Alignment.centerLeft,
                            child: IconButton(
                              tooltip: MaterialLocalizations.of(
                                context,
                              ).backButtonTooltip,
                              onPressed: _binding
                                  ? null
                                  : () => Navigator.of(context).pop(),
                              style: IconButton.styleFrom(
                                backgroundColor: colorScheme.surface,
                                foregroundColor: colorScheme.onSurface,
                                fixedSize: const Size(46, 46),
                                side: BorderSide(
                                  color: colorScheme.outlineVariant,
                                ),
                              ),
                              icon: const Icon(Icons.arrow_back_rounded),
                            ),
                          ),
                          const SizedBox(height: 18),
                          Text(
                            context.l10n.socialPhoneBindingPageTitle,
                            textAlign: TextAlign.center,
                            style: Theme.of(context).textTheme.headlineLarge,
                          ),
                          const SizedBox(height: 8),
                          Text(
                            context.l10n.socialPhoneBindingPageDescription(
                              widget.provider,
                            ),
                            textAlign: TextAlign.center,
                            style: Theme.of(context).textTheme.bodyLarge,
                          ),
                          const SizedBox(height: 18),
                          MementoMingmingCompanion(
                            title:
                                context.l10n.socialPhoneBindingCompanionTitle,
                            message: context.l10n
                                .socialPhoneBindingCompanionMessage(
                                  widget.provider,
                                ),
                          ),
                          const SizedBox(height: 18),
                          Container(
                            padding: const EdgeInsets.all(16),
                            decoration: BoxDecoration(
                              color: colorScheme.surface,
                              borderRadius: BorderRadius.circular(8),
                              border: Border.all(
                                color: colorScheme.outlineVariant,
                              ),
                            ),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  children: [
                                    Icon(
                                      Icons.verified_user_outlined,
                                      color: colorScheme.primary,
                                    ),
                                    const SizedBox(width: 10),
                                    Expanded(
                                      child: Text(
                                        context.l10n
                                            .socialPhoneBindingVerifiedProvider(
                                              widget.provider,
                                            ),
                                        style: Theme.of(
                                          context,
                                        ).textTheme.titleMedium,
                                      ),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 8),
                                Text(
                                  context.l10n.socialPhoneBindingExpiresIn(
                                    expiresInMinutes,
                                  ),
                                  style: Theme.of(context).textTheme.bodyMedium
                                      ?.copyWith(
                                        color: colorScheme.onSurfaceVariant,
                                      ),
                                ),
                                const SizedBox(height: 18),
                                TextField(
                                  controller: _phoneController,
                                  keyboardType: TextInputType.phone,
                                  enabled: !_binding,
                                  decoration: InputDecoration(
                                    labelText:
                                        context.l10n.loginPhoneNumberLabel,
                                    prefixIcon: const Icon(
                                      Icons.phone_iphone_rounded,
                                    ),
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
                                        controller: _verificationCodeController,
                                        keyboardType: TextInputType.number,
                                        enabled: !_binding,
                                        decoration: InputDecoration(
                                          labelText: context
                                              .l10n
                                              .loginVerificationCodeLabel,
                                          prefixIcon: const Icon(
                                            Icons.pin_outlined,
                                          ),
                                          border: OutlineInputBorder(
                                            borderRadius: BorderRadius.circular(
                                              8,
                                            ),
                                          ),
                                        ),
                                      ),
                                    ),
                                    const SizedBox(width: 10),
                                    SizedBox(
                                      height: 56,
                                      child: OutlinedButton(
                                        onPressed: _binding || _sendingCode
                                            ? null
                                            : _sendVerificationCode,
                                        child: _sendingCode
                                            ? const SizedBox(
                                                width: 18,
                                                height: 18,
                                                child:
                                                    CircularProgressIndicator(
                                                      strokeWidth: 2,
                                                    ),
                                              )
                                            : Text(
                                                context
                                                    .l10n
                                                    .loginSlideVerifyButton,
                                              ),
                                      ),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 14),
                                SizedBox(
                                  width: double.infinity,
                                  height: 50,
                                  child: FilledButton.icon(
                                    onPressed: _binding
                                        ? null
                                        : _completeBinding,
                                    icon: _binding
                                        ? const SizedBox(
                                            width: 18,
                                            height: 18,
                                            child: CircularProgressIndicator(
                                              strokeWidth: 2,
                                            ),
                                          )
                                        : const Icon(Icons.link_rounded),
                                    label: Text(
                                      _binding
                                          ? context
                                                .l10n
                                                .socialPhoneBindingSubmitting
                                          : context
                                                .l10n
                                                .loginCompletePhoneBindingButton,
                                    ),
                                  ),
                                ),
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

  Future<void> _sendVerificationCode() async {
    final phoneNumber = _phoneController.text.trim();
    if (phoneNumber.isEmpty) {
      _showFeedback(
        context.l10n.loginPhoneRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }
    final verified = await _showSlideVerification();
    if (!mounted || !verified) {
      return;
    }

    setState(() => _sendingCode = true);
    try {
      final result = await widget.authController.sendPhoneSmsCode(
        phoneNumber,
        socialBindingTicket: widget.bindingTicket,
      );
      if (!mounted) {
        return;
      }
      if (result.debugCode.isNotEmpty) {
        _verificationCodeController.text = result.debugCode;
        _showFeedback(context.l10n.loginSmsCodeDebugHint(result.debugCode));
      } else {
        _showFeedback(context.l10n.loginVerificationCodeSent);
      }
    } catch (error) {
      if (!mounted) {
        return;
      }
      if (_returnToLoginWhenTicketExpired(error)) {
        return;
      }
      _showFeedback(
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.loginCodeSendFailedMessage,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _sendingCode = false);
      }
    }
  }

  Future<void> _completeBinding() async {
    final phoneNumber = _phoneController.text.trim();
    final verificationCode = _verificationCodeController.text.trim();
    if (phoneNumber.isEmpty) {
      _showFeedback(
        context.l10n.loginPhoneRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }
    if (verificationCode.isEmpty) {
      _showFeedback(
        context.l10n.loginVerificationCodeRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }

    setState(() => _binding = true);
    try {
      await widget.authController.completeSocialPhoneBinding(
        bindingTicket: widget.bindingTicket,
        phoneNumber: phoneNumber,
        verificationCode: verificationCode,
        displayProvider: widget.provider,
      );
      if (!mounted) {
        return;
      }
      Navigator.of(
        context,
      ).pop(const _SocialPhoneBindingPageResult.completed());
    } catch (error) {
      if (!mounted) {
        return;
      }
      if (_returnToLoginWhenTicketExpired(error)) {
        return;
      }
      _showFeedback(
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.loginFailedMessage,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _binding = false);
      }
    }
  }

  Future<bool> _showSlideVerification() async {
    return await showDialog<bool>(
          context: context,
          barrierDismissible: false,
          builder: (dialogContext) {
            return _MementoSlideCaptchaDialog(
              title: context.l10n.loginSlideVerifyTitle,
              challenge: _slideChallenge,
              onSuccess: () => Navigator.of(dialogContext).pop(true),
            );
          },
        ) ??
        false;
  }

  void _showFeedback(
    String message, {
    MementoAuthFeedbackType type = MementoAuthFeedbackType.success,
  }) {
    MementoAuthFeedback.show(context, message: message, type: type);
  }

  bool _returnToLoginWhenTicketExpired(Object error) {
    if (error is! IdentityAuthApiException ||
        error.code != 'SOCIAL_BINDING_TICKET_INVALID') {
      return false;
    }
    Navigator.of(context).pop(
      _SocialPhoneBindingPageResult.failed(
        context.l10n.socialPhoneBindingExpiredMessage(widget.provider),
      ),
    );
    return true;
  }
}
