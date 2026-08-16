import 'dart:math' as math;
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:gocaptcha/slide_captcha_model.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../shared/presentation/widgets/memento_account_avatar.dart';
import '../../../../shared/presentation/widgets/memento_auth_feedback.dart';
import '../../../../shared/presentation/widgets/memento_mingming_companion.dart';
import '../../../dashboard/presentation/widgets/medical_grid_background.dart';
import '../../application/memento_auth_controller.dart';
import '../../domain/entities/login_session_snapshot.dart';
import '../../infrastructure/identity_auth_api_client.dart';
import '../../infrastructure/apple_authorization_service.dart';
import 'memento_avatar_upload_page.dart';

part '../widgets/login_account_widgets.dart';
part '../widgets/login_method_widgets.dart';
part '../widgets/login_security_widgets.dart';
part '../captcha/slide_captcha_images.dart';
part 'memento_social_phone_binding_page.dart';
part 'memento_account_social_binding_page.dart';
part 'memento_trusted_devices_page.dart';
part 'memento_personal_profile_page.dart';
part 'memento_legal_document_page.dart';

/// Account security page showing user-facing login and device information.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MementoLoginPage extends StatefulWidget {
  MementoLoginPage({
    MementoAuthController? authController,
    this.onLoggedOut,
    super.key,
  }) : authController = authController ?? MementoAuthController();

  final MementoAuthController authController;
  final VoidCallback? onLoggedOut;

  @override
  State<MementoLoginPage> createState() => _MementoLoginPageState();
}

class _MementoLoginPageState extends State<MementoLoginPage> {
  final TextEditingController _phoneController = TextEditingController();
  final TextEditingController _verificationCodeController =
      TextEditingController();

  bool _loggingIn = false;
  bool _sendingCode = false;
  bool _loggingOut = false;
  bool _legalDocumentsAccepted = false;
  final _MementoSlideChallenge _slideChallenge = _MementoSlideChallenge();

  @override
  void dispose() {
    _phoneController.dispose();
    _verificationCodeController.dispose();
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
                          child: _LoginPageHeader(
                            session: session,
                            onAvatarPressed: session.authenticated
                                ? _openAvatarUpload
                                : null,
                          ),
                        ),
                        SliverPadding(
                          padding: const EdgeInsets.fromLTRB(18, 8, 18, 28),
                          sliver: SliverList.list(
                            children: [
                              if (!session.authenticated)
                                _LoginMethodPanel(
                                  phoneController: _phoneController,
                                  verificationCodeController:
                                      _verificationCodeController,
                                  loggingIn: _loggingIn,
                                  sendingCode: _sendingCode,
                                  onAppleLogin: () => _loginWithProvider(
                                    'APPLE',
                                    context.l10n.loginAppleProviderName,
                                  ),
                                  onWechatLogin: () => _loginWithProvider(
                                    'WECHAT',
                                    context.l10n.loginWechatProviderName,
                                  ),
                                  onAlipayLogin: () => _loginWithProvider(
                                    'ALIPAY',
                                    context.l10n.loginAlipayProviderName,
                                  ),
                                  onQqLogin: () => _loginWithProvider(
                                    'QQ',
                                    context.l10n.loginQqProviderName,
                                  ),
                                  onSendCode: _sendVerificationCode,
                                  onPhoneLogin: _loginWithPhoneCode,
                                  legalDocumentsAccepted:
                                      _legalDocumentsAccepted,
                                  onLegalDocumentsAcceptedChanged: (accepted) {
                                    setState(
                                      () => _legalDocumentsAccepted = accepted,
                                    );
                                  },
                                  onTermsPressed: () => _openLegalDocument(
                                    _MementoLegalDocumentType.termsOfService,
                                  ),
                                  onPrivacyPressed: () => _openLegalDocument(
                                    _MementoLegalDocumentType.privacyPolicy,
                                  ),
                                )
                              else ...[
                                _LoginStatusCard(session: session),
                                const SizedBox(height: 14),
                                _PersonalProfileCard(
                                  session: session,
                                  onPressed: _openPersonalProfile,
                                ),
                                const SizedBox(height: 14),
                                _AccountBindingCard(
                                  session: session,
                                  onBindingSelected: _openSocialBinding,
                                ),
                                const SizedBox(height: 14),
                                _LoginInfoCard(
                                  title: context.l10n.loginAccountSectionTitle,
                                  icon: Icons.badge_outlined,
                                  rows: [
                                    _LoginInfoRow(
                                      label: context.l10n.loginProviderLabel,
                                      value: session.provider,
                                    ),
                                    _LoginInfoRow(
                                      label: context.l10n.loginPhoneBoundLabel,
                                      value: session.phoneBound
                                          ? context.l10n.loginEnabled
                                          : context.l10n.loginPhoneNotBound,
                                    ),
                                    _LoginInfoRow(
                                      label: context.l10n.loginRecentLoginLabel,
                                      value: _formatDateTime(
                                        session.lastLoginAt,
                                      ),
                                    ),
                                    _LoginInfoRow(
                                      label:
                                          context.l10n.loginAccountStatusLabel,
                                      value: _resolveAccountStatusLabel(
                                        context,
                                        session.accountStatus,
                                      ),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 14),
                                _LoginInfoCard(
                                  title: context.l10n.loginSecuritySectionTitle,
                                  icon: Icons.security_outlined,
                                  rows: [
                                    _LoginInfoRow(
                                      label:
                                          context.l10n.loginTrustedDeviceLabel,
                                      value: session.trustedDeviceEnabled
                                          ? context.l10n.loginEnabled
                                          : context.l10n.loginDisabled,
                                    ),
                                    _LoginInfoRow(
                                      label:
                                          context.l10n.loginCurrentDeviceLabel,
                                      value:
                                          context.l10n.loginCurrentDeviceValue,
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 14),
                                _SecurityActionCard(
                                  title: context
                                      .l10n
                                      .loginManageDevicesActionTitle,
                                  subtitle: context
                                      .l10n
                                      .loginManageDevicesActionSubtitle,
                                  icon: Icons.devices_other_outlined,
                                  onPressed: _openDeviceManagement,
                                ),
                                const SizedBox(height: 14),
                                _LegalDocumentsCard(
                                  onTermsPressed: () => _openLegalDocument(
                                    _MementoLegalDocumentType.termsOfService,
                                  ),
                                  onPrivacyPressed: () => _openLegalDocument(
                                    _MementoLegalDocumentType.privacyPolicy,
                                  ),
                                ),
                                const SizedBox(height: 14),
                                _DeveloperInfoExpansionCard(session: session),
                                const SizedBox(height: 18),
                                _LogoutButton(
                                  loggingOut: _loggingOut,
                                  onPressed: _logout,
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

  Future<void> _openAvatarUpload() async {
    await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (context) =>
            MementoAvatarUploadPage(authController: widget.authController),
      ),
    );
  }

  Future<void> _openPersonalProfile() async {
    final completed = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (context) => _MementoPersonalProfilePage(
          authController: widget.authController,
          initialSession: widget.authController.value,
        ),
      ),
    );
    if (!mounted || completed != true) {
      return;
    }
    _showFeedback(context, context.l10n.personalProfileSaveSuccess);
  }

  Future<void> _loginWithPhoneCode() async {
    if (!_ensureLegalDocumentsAccepted()) {
      return;
    }
    final phoneNumber = _phoneController.text.trim();
    final verificationCode = _verificationCodeController.text.trim();
    if (phoneNumber.isEmpty) {
      _showFeedback(
        context,
        context.l10n.loginPhoneRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }
    if (verificationCode.isEmpty) {
      _showFeedback(
        context,
        context.l10n.loginVerificationCodeRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }

    setState(() => _loggingIn = true);
    try {
      await widget.authController.loginWithPhoneSmsCode(
        phoneNumber: phoneNumber,
        verificationCode: verificationCode,
        displayProvider: context.l10n.loginPhoneProviderName,
      );
      if (!mounted) {
        return;
      }
      _phoneController.clear();
      _verificationCodeController.clear();
      _showFeedback(context, context.l10n.loginSucceeded);
    } catch (error) {
      if (!mounted) {
        return;
      }
      _showFeedback(
        context,
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.loginFailedMessage,
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _loggingIn = false);
      }
    }
  }

  Future<void> _loginWithProvider(
    String provider,
    String displayProvider,
  ) async {
    if (!_ensureLegalDocumentsAccepted()) {
      return;
    }
    setState(() => _loggingIn = true);
    try {
      if (provider == 'APPLE') {
        await widget.authController.loginWithApple(
          displayProvider: displayProvider,
        );
      } else {
        await widget.authController.loginWithDevelopmentSocialAccount(
          provider: provider,
          displayProvider: displayProvider,
        );
      }
      if (!mounted) {
        return;
      }
      _phoneController.clear();
      _verificationCodeController.clear();
      _showFeedback(context, context.l10n.loginSucceeded);
    } on IdentityPhoneBindingRequiredException catch (error) {
      if (!mounted) {
        return;
      }
      final bindingResult = await Navigator.of(context)
          .push<_SocialPhoneBindingPageResult>(
            MaterialPageRoute<_SocialPhoneBindingPageResult>(
              builder: (context) => MementoSocialPhoneBindingPage(
                authController: widget.authController,
                bindingTicket: error.bindingTicket,
                bindingExpiresIn: error.expiresIn,
                provider: displayProvider,
              ),
            ),
          );
      if (!mounted) {
        return;
      }
      if (bindingResult?.completed == true) {
        _showFeedback(context, context.l10n.loginSucceeded);
      } else if (bindingResult?.failureMessage case final message?) {
        _showFeedback(context, message, type: MementoAuthFeedbackType.error);
      }
    } on AppleAuthorizationCancelled {
      return;
    } catch (error) {
      if (!mounted) {
        return;
      }
      _showFeedback(
        context,
        _resolveIdentityFailureMessage(
          context,
          error,
          context.l10n.oauthLoginFailedMessage(displayProvider),
        ),
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _loggingIn = false);
      }
    }
  }

  Future<void> _sendVerificationCode() async {
    if (!_ensureLegalDocumentsAccepted()) {
      return;
    }
    final phoneNumber = _phoneController.text.trim();
    if (phoneNumber.isEmpty) {
      _showFeedback(
        context,
        context.l10n.loginPhoneRequired,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }
    final verified = await _showSlideVerification();
    if (!mounted) {
      return;
    }
    if (!verified) {
      _showFeedback(
        context,
        context.l10n.loginSlideVerificationFailed,
        type: MementoAuthFeedbackType.info,
      );
      return;
    }

    setState(() => _sendingCode = true);
    try {
      final result = await widget.authController.sendPhoneSmsCode(phoneNumber);
      if (!mounted) {
        return;
      }
      if (result.debugCode.isNotEmpty) {
        _verificationCodeController.text = result.debugCode;
        _showFeedback(
          context,
          context.l10n.loginSmsCodeDebugHint(result.debugCode),
        );
      } else {
        _showFeedback(context, context.l10n.loginVerificationCodeSent);
      }
    } catch (error) {
      if (!mounted) {
        return;
      }
      _showFeedback(
        context,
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

  Future<void> _logout() async {
    if (_loggingOut) {
      return;
    }
    setState(() => _loggingOut = true);
    try {
      await widget.authController.logout();
      if (!mounted) {
        return;
      }
      setState(() => _loggingOut = false);
      _showFeedback(
        context,
        context.l10n.loginLogoutSucceededMessage,
        type: MementoAuthFeedbackType.success,
      );
      widget.onLoggedOut?.call();
      final navigator = Navigator.of(context);
      if (navigator.canPop()) {
        navigator.pop();
      }
    } finally {
      if (mounted && _loggingOut) {
        setState(() => _loggingOut = false);
      }
    }
  }

  Future<void> _openSocialBinding(_AccountBindingItem binding) async {
    if (binding.providerCode == null) {
      return;
    }
    final completed = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (context) => _MementoAccountSocialBindingPage(
          authController: widget.authController,
          providerCode: binding.providerCode!,
          providerName: binding.title,
          brand: binding.brand,
          initiallyBound: binding.bound,
        ),
      ),
    );
    if (!mounted || completed != true) {
      return;
    }
    _showFeedback(context, context.l10n.accountSocialBindingSuccess);
  }

  Future<void> _openDeviceManagement() async {
    if (!widget.authController.value.trustedDeviceEnabled) {
      final verifyNow = await showModalBottomSheet<bool>(
        context: context,
        useSafeArea: true,
        isScrollControlled: true,
        showDragHandle: true,
        builder: (context) => const _MementoUntrustedDeviceSheet(),
      );
      if (!mounted || verifyNow != true) {
        return;
      }
      final trusted = await Navigator.of(context).push<bool>(
        MaterialPageRoute<bool>(
          builder: (context) =>
              _MementoDeviceTrustPage(authController: widget.authController),
        ),
      );
      if (!mounted || trusted != true) {
        return;
      }
    }
    await Navigator.of(context).push<void>(
      MaterialPageRoute<void>(
        builder: (context) =>
            _MementoTrustedDevicesPage(authController: widget.authController),
      ),
    );
  }

  Future<void> _openLegalDocument(
    _MementoLegalDocumentType documentType,
  ) async {
    await Navigator.of(context).push<void>(
      MaterialPageRoute<void>(
        builder: (context) =>
            _MementoLegalDocumentPage(documentType: documentType),
      ),
    );
  }

  bool _ensureLegalDocumentsAccepted() {
    if (_legalDocumentsAccepted) {
      return true;
    }
    _showFeedback(
      context,
      context.l10n.loginAgreementConsentRequired,
      type: MementoAuthFeedbackType.info,
    );
    return false;
  }

  void _showFeedback(
    BuildContext context,
    String message, {
    MementoAuthFeedbackType type = MementoAuthFeedbackType.success,
  }) {
    MementoAuthFeedback.show(context, message: message, type: type);
  }
}

/// Resolves a safe backend authentication message for learner feedback.
///
/// @param error authentication request failure
/// @param fallback localized message for transport or unexpected failures
/// @return message suitable for presentation
String _resolveIdentityFailureMessage(
  BuildContext context,
  Object error,
  String fallback,
) {
  if (error is AppleAuthorizationFailure) {
    return switch (error.code) {
      'APPLE_ACCOUNT_AUTHENTICATION_FAILED' =>
        context.l10n.appleAccountAuthenticationFailedMessage,
      'APPLE_NATIVE_RESPONSE_INVALID' ||
      'APPLE_NATIVE_CREDENTIAL_INVALID' ||
      'APPLE_CREDENTIAL_MISSING' ||
      'APPLE_STATE_INVALID' =>
        context.l10n.appleAuthorizationResponseInvalidMessage,
      'APPLE_NATIVE_REQUEST_NOT_HANDLED' ||
      'APPLE_NATIVE_AUTHORIZATION_FAILED' =>
        context.l10n.appleAuthorizationSystemFailedMessage,
      'APPLE_LOGIN_UNAVAILABLE' =>
        context.l10n.appleAuthorizationServiceUnavailableMessage,
      _ => fallback,
    };
  }
  if (error is! IdentityAuthApiException) {
    return fallback;
  }
  return switch (error.code) {
    'PHONE_NUMBER_INVALID' => context.l10n.loginPhoneInvalidMessage,
    'PHONE_SMS_CODE_INVALID' =>
      context.l10n.loginVerificationCodeInvalidMessage,
    'PHONE_SMS_SEND_TOO_FREQUENT' => context.l10n.loginSmsTooFrequentMessage,
    'ACCOUNT_MERGE_REQUIRED' ||
    'SOCIAL_ACCOUNT_CONFLICT' => context.l10n.loginAccountConflictMessage,
    'ACCOUNT_PHONE_VERIFICATION_FAILED' ||
    'ACCOUNT_SOCIAL_BINDING_TICKET_INVALID' ||
    'ACCOUNT_PHONE_SMS_CODE_INVALID' => context.l10n.accountSocialBindingFailed,
    'APPLE_AUTHORIZATION_INVALID' ||
    'APPLE_IDENTITY_MISSING' ||
    'APPLE_NONCE_INVALID' => context.l10n.appleAuthorizationExpiredMessage,
    'APPLE_GATEWAY_UNAVAILABLE' =>
      context.l10n.appleAuthorizationServiceUnavailableMessage,
    'ALIPAY_CONFIGURATION_MISSING' ||
    'ALIPAY_CONFIGURATION_INVALID' ||
    'ALIPAY_LOGIN_DISABLED' ||
    'APPLE_CONFIGURATION_MISSING' ||
    'APPLE_CONFIGURATION_INVALID' ||
    'APPLE_LOGIN_DISABLED' ||
    'PHONE_LOGIN_CONFIGURATION_INVALID' ||
    'IDENTITY_PRIVACY_CONFIGURATION_MISSING' ||
    'IDENTITY_PRIVACY_CONFIGURATION_INVALID' =>
      context.l10n.loginServiceUnavailableMessage,
    'PHONE_SMS_CONFIGURATION_INVALID' ||
    'PHONE_SMS_SEND_FAILED' => context.l10n.loginCodeSendFailedMessage,
    'SOCIAL_PROVIDER_AUTHORIZATION_UNAVAILABLE' ||
    'ACCOUNT_PHONE_NOT_BOUND' => context.l10n.loginServiceUnavailableMessage,
    'DEVICE_SMS_CODE_INVALID' =>
      context.l10n.loginVerificationCodeInvalidMessage,
    'DEVICE_SMS_SEND_TOO_FREQUENT' => context.l10n.loginSmsTooFrequentMessage,
    'AUTHENTICATION_REQUIRED' ||
    'REFRESH_TOKEN_EXPIRED' ||
    'REFRESH_TOKEN_INVALID' ||
    'REFRESH_TOKEN_REUSED' ||
    'REFRESH_TOKEN_DEVICE_MISMATCH' ||
    'SESSION_REVOKED' => context.l10n.deviceSessionEnded,
    _ => fallback,
  };
}
