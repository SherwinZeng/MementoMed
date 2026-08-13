import 'dart:math' as math;
import 'dart:typed_data';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:gocaptcha/slide_captcha.dart';
import 'package:gocaptcha/slide_captcha_end_model.dart';
import 'package:gocaptcha/slide_captcha_model.dart';

import '../../../../core/localization/build_context_localizations.dart';
import '../../../../shared/presentation/widgets/memento_auth_feedback.dart';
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
  final TextEditingController _phoneController = TextEditingController();
  final TextEditingController _verificationCodeController =
      TextEditingController();

  bool _loggingIn = false;
  bool _sendingCode = false;
  bool _loggingOut = false;
  final math.Random _slideRandom = math.Random.secure();
  String? _activeSlideCaptchaId;
  int _activeSlideTargetX = 0;
  int _activeSlideTargetY = 0;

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
                          child: _LoginPageHeader(session: session),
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
                                    context.l10n.loginAppleProviderName,
                                  ),
                                  onWechatLogin: () => _loginWithProvider(
                                    context.l10n.loginWechatProviderName,
                                  ),
                                  onAlipayLogin: () => _loginWithProvider(
                                    context.l10n.loginAlipayProviderName,
                                  ),
                                  onSendCode: _sendVerificationCode,
                                  onPhoneLogin: _loginWithPhoneCode,
                                )
                              else ...[
                                _LoginStatusCard(session: session),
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
                                  title: context.l10n.loginBindPhoneActionTitle,
                                  subtitle:
                                      context.l10n.loginBindPhoneActionSubtitle,
                                  icon: Icons.phone_android_outlined,
                                  onPressed: () =>
                                      _showComingSoonMessage(context),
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
                                  onPressed: () =>
                                      _showComingSoonMessage(context),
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

  Future<void> _loginWithPhoneCode() async {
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
        context.l10n.loginFailedMessage,
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _loggingIn = false);
      }
    }
  }

  Future<void> _loginWithProvider(String displayProvider) async {
    setState(() => _loggingIn = true);
    try {
      await widget.authController.loginWithDevelopmentAccount(
        displayProvider: displayProvider,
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
        context.l10n.loginFailedMessage,
        type: MementoAuthFeedbackType.error,
      );
    } finally {
      if (mounted) {
        setState(() => _loggingIn = false);
      }
    }
  }

  Future<void> _sendVerificationCode() async {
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
        context.l10n.loginCodeSendFailedMessage,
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
            return SlideCaptcha(
              title: context.l10n.loginSlideVerifyTitle,
              getCaptcha: _buildMementoSlideCaptcha,
              checkCaptcha: _checkMementoSlideCaptcha,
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
      _showFeedback(
        context,
        context.l10n.loginLogoutSucceededMessage,
        type: MementoAuthFeedbackType.success,
      );
    } finally {
      if (mounted) {
        setState(() => _loggingOut = false);
      }
    }
  }

  void _showFeedback(
    BuildContext context,
    String message, {
    MementoAuthFeedbackType type = MementoAuthFeedbackType.success,
  }) {
    MementoAuthFeedback.show(context, message: message, type: type);
  }

  void _showComingSoonMessage(BuildContext context) {
    _showFeedback(
      context,
      context.l10n.loginSecurityFeaturePreparingMessage,
      type: MementoAuthFeedbackType.info,
    );
  }

  /// Builds randomized local slide verification assets for the gocaptcha widget.
  ///
  /// @return slide captcha model with random slot and background data
  Future<SlideCaptchaModel?> _buildMementoSlideCaptcha() async {
    const masterWidth = 300;
    const masterHeight = 160;
    const thumbSize = 54;
    const minTargetX = 112;
    const minTargetY = 36;
    const sidePadding = 16;
    final maxTargetX = masterWidth - thumbSize - sidePadding;
    final maxTargetY = masterHeight - thumbSize - 28;
    final targetX =
        minTargetX + _slideRandom.nextInt(maxTargetX - minTargetX + 1);
    final targetY =
        minTargetY + _slideRandom.nextInt(maxTargetY - minTargetY + 1);
    final seed = _slideRandom.nextInt(0x7fffffff);
    final captchaId =
        'memento-med-mobile-slide-${DateTime.now().microsecondsSinceEpoch}-${_slideRandom.nextInt(999999)}';
    _activeSlideCaptchaId = captchaId;
    _activeSlideTargetX = targetX;
    _activeSlideTargetY = targetY;
    return SlideCaptchaModel(
      captchaId: captchaId,
      captchaKey: 'phone-sms-code',
      displayX: 0,
      displayY: targetY,
      masterWidth: masterWidth,
      masterHeight: masterHeight,
      thumbWidth: thumbSize,
      thumbHeight: thumbSize,
      thumbSize: thumbSize,
      masterImageBase64: await _renderSlideMasterImage(
        width: masterWidth,
        height: masterHeight,
        targetX: targetX,
        targetY: targetY,
        thumbSize: thumbSize,
        seed: seed,
      ),
      thumbImageBase64: await _renderSlideThumbImage(
        size: thumbSize,
        seed: seed,
      ),
    );
  }

  /// Checks whether the learner dragged the slider into the randomized target slot.
  ///
  /// @param model slide captcha completion data returned by the widget
  /// @return true when the slider is close enough to the current target slot
  Future<bool> _checkMementoSlideCaptcha(SlideCaptchaEndModel model) async {
    if (model.captchaId != _activeSlideCaptchaId) {
      return false;
    }
    final valueParts = (model.captchaValue ?? '').split(',');
    if (valueParts.length != 2) {
      return false;
    }
    final x = int.tryParse(valueParts[0]) ?? -1;
    final y = int.tryParse(valueParts[1]) ?? -1;
    const tolerance = 8;
    return (x - _activeSlideTargetX).abs() <= tolerance &&
        y == _activeSlideTargetY;
  }
}

Future<Uint8List> _renderSlideMasterImage({
  required int width,
  required int height,
  required int targetX,
  required int targetY,
  required int thumbSize,
  required int seed,
}) async {
  final random = math.Random(seed);
  final recorder = ui.PictureRecorder();
  final canvas = Canvas(recorder);
  final backgroundPaint = Paint()
    ..shader = const LinearGradient(
      begin: Alignment.topLeft,
      end: Alignment.bottomRight,
      colors: [Color(0xFFEAF7F8), Color(0xFFFFF7EF)],
    ).createShader(Rect.fromLTWH(0, 0, width.toDouble(), height.toDouble()));
  canvas.drawRRect(
    RRect.fromRectAndRadius(
      Rect.fromLTWH(0, 0, width.toDouble(), height.toDouble()),
      const Radius.circular(8),
    ),
    backgroundPaint,
  );
  final accentPaint = Paint()..color = const Color(0xFF127F8A).withAlpha(28);
  final gridOffsetX = random.nextDouble() * 16;
  final gridOffsetY = random.nextDouble() * 16;
  for (var x = gridOffsetX; x < width; x += 28) {
    canvas.drawLine(Offset(x, 0), Offset(x, height.toDouble()), accentPaint);
  }
  for (var y = gridOffsetY; y < height; y += 28) {
    canvas.drawLine(Offset(0, y), Offset(width.toDouble(), y), accentPaint);
  }
  final dotPaint = Paint()..color = const Color(0xFF5F7D95).withAlpha(38);
  for (var index = 0; index < 10; index++) {
    canvas.drawCircle(
      Offset(
        18 + random.nextDouble() * (width - 36),
        18 + random.nextDouble() * (height - 36),
      ),
      1.5 + random.nextDouble() * 2.5,
      dotPaint,
    );
  }
  final slotPaint = Paint()
    ..color = Colors.white.withAlpha(160)
    ..style = PaintingStyle.fill;
  final slotStrokePaint = Paint()
    ..color = const Color(0xFF127F8A).withAlpha(130)
    ..style = PaintingStyle.stroke
    ..strokeWidth = 2;
  final slotRect = RRect.fromRectAndRadius(
    Rect.fromLTWH(
      targetX.toDouble(),
      targetY.toDouble(),
      thumbSize.toDouble(),
      thumbSize.toDouble(),
    ),
    const Radius.circular(10),
  );
  canvas.drawRRect(slotRect, slotPaint);
  canvas.drawRRect(slotRect, slotStrokePaint);
  canvas.drawCircle(
    Offset(targetX + thumbSize / 2, targetY + thumbSize / 2),
    thumbSize * 0.22,
    Paint()
      ..color = const Color(0xFF127F8A).withAlpha(34)
      ..style = PaintingStyle.fill,
  );
  canvas.drawRRect(
    RRect.fromRectAndRadius(
      Rect.fromLTWH(16, height - 42, width - 32, 22),
      const Radius.circular(8),
    ),
    Paint()..color = Colors.white.withAlpha(92),
  );
  final textPainter = TextPainter(
    text: const TextSpan(
      text: 'Memento Med',
      style: TextStyle(
        color: Color(0xFF127F8A),
        fontSize: 18,
        fontWeight: FontWeight.w800,
      ),
    ),
    textDirection: TextDirection.ltr,
  )..layout(maxWidth: width.toDouble());
  textPainter.paint(canvas, Offset(24 + random.nextDouble() * 8, 22));
  final picture = recorder.endRecording();
  final image = await picture.toImage(width, height);
  final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
  return byteData!.buffer.asUint8List();
}

Future<Uint8List> _renderSlideThumbImage({
  required int size,
  required int seed,
}) async {
  final random = math.Random(seed + 17);
  final recorder = ui.PictureRecorder();
  final canvas = Canvas(recorder);
  final colors = [
    const Color(0xFF127F8A),
    const Color(0xFF4E82CC),
    const Color(0xFF8A5A44),
  ];
  final paint = Paint()..color = colors[random.nextInt(colors.length)];
  canvas.drawRRect(
    RRect.fromRectAndRadius(
      Rect.fromLTWH(0, 0, size.toDouble(), size.toDouble()),
      const Radius.circular(10),
    ),
    paint,
  );
  final iconPainter = TextPainter(
    text: const TextSpan(
      text: 'OK',
      style: TextStyle(
        color: Colors.white,
        fontSize: 22,
        fontWeight: FontWeight.w900,
      ),
    ),
    textDirection: TextDirection.ltr,
  )..layout(maxWidth: size.toDouble());
  iconPainter.paint(canvas, Offset((size - iconPainter.width) / 2, 10));
  final picture = recorder.endRecording();
  final image = await picture.toImage(size, size);
  final byteData = await image.toByteData(format: ui.ImageByteFormat.png);
  return byteData!.buffer.asUint8List();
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
                _AccountAvatar(avatarUrl: session.avatarUrl, size: 104),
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
              ],
            ),
          ),
        ],
      ),
    );
  }
}

/// Displays the persisted avatar URL with a neutral account default.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _AccountAvatar extends StatelessWidget {
  const _AccountAvatar({required this.avatarUrl, required this.size});

  final String avatarUrl;
  final double size;

  @override
  Widget build(BuildContext context) {
    final normalizedAvatarUrl = avatarUrl.trim();
    if (normalizedAvatarUrl.isEmpty) {
      return _DefaultAccountAvatar(size: size);
    }

    return Container(
      width: size,
      height: size,
      padding: EdgeInsets.all(size >= 80 ? 5 : 3),
      decoration: const BoxDecoration(
        shape: BoxShape.circle,
        gradient: LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [Color(0xFFFFF7EF), Color(0xFFEAF7F8)],
        ),
      ),
      child: ClipOval(
        child: Image.network(
          normalizedAvatarUrl,
          width: size,
          height: size,
          fit: BoxFit.cover,
          errorBuilder: (context, error, stackTrace) {
            return _DefaultAccountAvatarArtwork(size: size);
          },
        ),
      ),
    );
  }
}

/// Renders the default account avatar with a theme-safe background.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _DefaultAccountAvatar extends StatelessWidget {
  const _DefaultAccountAvatar({required this.size});

  final double size;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: size,
      height: size,
      padding: EdgeInsets.all(size >= 80 ? 5 : 3),
      decoration: const BoxDecoration(
        shape: BoxShape.circle,
        gradient: LinearGradient(
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
          colors: [Color(0xFFEAF7F8), Color(0xFFEFF4FF)],
        ),
      ),
      child: ClipOval(child: _DefaultAccountAvatarArtwork(size: size)),
    );
  }
}

class _DefaultAccountAvatarArtwork extends StatelessWidget {
  const _DefaultAccountAvatarArtwork({required this.size});

  final double size;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return ColoredBox(
      color: const Color(0xFFEAF7F8),
      child: Center(
        child: Icon(
          Icons.person_rounded,
          color: colorScheme.primary,
          size: size * 0.58,
        ),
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
          _AccountAvatar(avatarUrl: session.avatarUrl, size: 52),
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

class _LoginMethodPanel extends StatelessWidget {
  const _LoginMethodPanel({
    required this.phoneController,
    required this.verificationCodeController,
    required this.loggingIn,
    required this.sendingCode,
    required this.onAppleLogin,
    required this.onWechatLogin,
    required this.onAlipayLogin,
    required this.onSendCode,
    required this.onPhoneLogin,
  });

  final TextEditingController phoneController;
  final TextEditingController verificationCodeController;
  final bool loggingIn;
  final bool sendingCode;
  final VoidCallback onAppleLogin;
  final VoidCallback onWechatLogin;
  final VoidCallback onAlipayLogin;
  final VoidCallback onSendCode;
  final VoidCallback onPhoneLogin;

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
          Text(
            context.l10n.loginAgreementText,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodySmall?.copyWith(
              color: colorScheme.onSurfaceVariant,
            ),
          ),
        ],
      ),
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

enum _LoginBrand { apple, wechat, alipay }

/// Stable local brand mark for third-party login buttons.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _BrandLoginMark extends StatelessWidget {
  const _BrandLoginMark({required this.brand});

  final _LoginBrand brand;

  @override
  Widget build(BuildContext context) {
    final brightness = Theme.of(context).brightness;

    return switch (brand) {
      _LoginBrand.apple => _AppleLoginMark(brightness: brightness),
      _LoginBrand.wechat => const _WechatLoginMark(),
      _LoginBrand.alipay => const _AlipayLoginMark(),
    };
  }
}

/// Renders the Apple sign-in mark with contrast adjusted for theme brightness.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _AppleLoginMark extends StatelessWidget {
  const _AppleLoginMark({required this.brightness});

  final Brightness brightness;

  @override
  Widget build(BuildContext context) {
    final backgroundColor = brightness == Brightness.dark
        ? Colors.white
        : Colors.black;
    final foregroundColor = brightness == Brightness.dark
        ? Colors.black
        : Colors.white;

    return Container(
      width: 30,
      height: 30,
      decoration: BoxDecoration(
        color: backgroundColor,
        borderRadius: BorderRadius.circular(8),
      ),
      child: Icon(Icons.apple_rounded, color: foregroundColor, size: 20),
    );
  }
}

/// Renders a local WeChat-style mark without remote assets.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _WechatLoginMark extends StatelessWidget {
  const _WechatLoginMark();

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 30,
      height: 30,
      decoration: BoxDecoration(
        color: const Color(0xFF07C160),
        borderRadius: BorderRadius.circular(8),
      ),
      child: const CustomPaint(painter: _WechatMarkPainter()),
    );
  }
}

/// Paints a compact WeChat-style dual-bubble mark.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _WechatMarkPainter extends CustomPainter {
  const _WechatMarkPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final whitePaint = Paint()
      ..color = Colors.white
      ..style = PaintingStyle.fill;
    final greenPaint = Paint()
      ..color = const Color(0xFF07C160)
      ..style = PaintingStyle.fill;

    final scaleX = size.width / 30;
    final scaleY = size.height / 30;

    canvas.save();
    canvas.scale(scaleX, scaleY);
    _paintBubble(
      canvas,
      whitePaint,
      rect: const Rect.fromLTWH(4.8, 8.1, 15.5, 11.7),
      tail: const Offset(8.5, 20.0),
      clockwise: false,
    );
    _paintBubble(
      canvas,
      whitePaint,
      rect: const Rect.fromLTWH(12.2, 11.6, 13.6, 10.4),
      tail: const Offset(21.8, 22.5),
      clockwise: true,
    );

    canvas.drawCircle(const Offset(10.0, 13.5), 1.0, greenPaint);
    canvas.drawCircle(const Offset(15.0, 13.5), 1.0, greenPaint);
    canvas.drawCircle(const Offset(17.1, 15.8), 0.85, greenPaint);
    canvas.drawCircle(const Offset(21.3, 15.8), 0.85, greenPaint);
    canvas.restore();
  }

  void _paintBubble(
    Canvas canvas,
    Paint paint, {
    required Rect rect,
    required Offset tail,
    required bool clockwise,
  }) {
    final path = Path()..addOval(rect);
    if (clockwise) {
      path
        ..moveTo(tail.dx - 2.5, tail.dy - 3.0)
        ..quadraticBezierTo(tail.dx - 0.2, tail.dy - 1.1, tail.dx, tail.dy)
        ..quadraticBezierTo(
          tail.dx - 2.9,
          tail.dy - 0.8,
          tail.dx - 4.2,
          tail.dy - 2.8,
        );
    } else {
      path
        ..moveTo(tail.dx + 1.2, tail.dy - 3.0)
        ..quadraticBezierTo(
          tail.dx - 0.4,
          tail.dy - 1.2,
          tail.dx - 1.4,
          tail.dy,
        )
        ..quadraticBezierTo(
          tail.dx + 2.4,
          tail.dy - 0.7,
          tail.dx + 3.8,
          tail.dy - 2.8,
        );
    }
    canvas.drawPath(path, paint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) {
    return false;
  }
}

/// Renders a local Alipay-style mark without remote assets.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class _AlipayLoginMark extends StatelessWidget {
  const _AlipayLoginMark();

  @override
  Widget build(BuildContext context) {
    return Container(
      width: 30,
      height: 30,
      alignment: Alignment.center,
      decoration: BoxDecoration(
        color: const Color(0xFF1677FF),
        borderRadius: BorderRadius.circular(8),
      ),
      child: const Text(
        '支',
        style: TextStyle(
          color: Colors.white,
          fontSize: 18,
          fontWeight: FontWeight.w900,
          height: 1,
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
