part of 'memento_login_page.dart';

// Trusted-device verification and account device management surfaces.
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
class _MementoUntrustedDeviceSheet extends StatelessWidget {
  const _MementoUntrustedDeviceSheet();

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.fromLTRB(
        18,
        4,
        18,
        18 + MediaQuery.viewInsetsOf(context).bottom,
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          MementoMingmingCompanion(
            title: context.l10n.deviceTrustPromptTitle,
            message: context.l10n.deviceTrustPromptMessage,
          ),
          const SizedBox(height: 18),
          SizedBox(
            width: double.infinity,
            height: 52,
            child: FilledButton.icon(
              onPressed: () => Navigator.of(context).pop(true),
              icon: const Icon(Icons.verified_user_outlined),
              label: Text(context.l10n.deviceTrustPromptAction),
            ),
          ),
          const SizedBox(height: 8),
          TextButton(
            onPressed: () => Navigator.of(context).pop(false),
            child: Text(context.l10n.deviceTrustLater),
          ),
        ],
      ),
    );
  }
}

class _MementoDeviceTrustPage extends StatefulWidget {
  const _MementoDeviceTrustPage({required this.authController});

  final MementoAuthController authController;

  @override
  State<_MementoDeviceTrustPage> createState() =>
      _MementoDeviceTrustPageState();
}

class _MementoDeviceTrustPageState extends State<_MementoDeviceTrustPage> {
  final TextEditingController _codeController = TextEditingController();
  final _MementoSlideChallenge _slideChallenge = _MementoSlideChallenge();
  bool _sending = false;
  bool _confirming = false;
  String? _maskedPhone;

  @override
  void dispose() {
    _codeController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(context.l10n.deviceTrustPageTitle),
        backgroundColor: Colors.transparent,
      ),
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            top: false,
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: ListView(
                  padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
                  children: [
                    MementoMingmingCompanion(
                      title: context.l10n.deviceTrustMingmingTitle,
                      message: context.l10n.deviceTrustMingmingMessage,
                    ),
                    const SizedBox(height: 18),
                    _DeviceTrustForm(
                      codeController: _codeController,
                      maskedPhone: _maskedPhone,
                      sending: _sending,
                      confirming: _confirming,
                      onSend: _sendVerificationCode,
                      onConfirm: _confirmTrust,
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
    final verified = await _showSlideVerification();
    if (!mounted || !verified) {
      return;
    }
    setState(() => _sending = true);
    try {
      final payload = await widget.authController
          .sendCurrentDeviceTrustSmsCode();
      if (!mounted) {
        return;
      }
      setState(() => _maskedPhone = payload.maskedPhone);
      if (payload.debugCode.isNotEmpty) {
        _codeController.text = payload.debugCode;
        MementoAuthFeedback.info(
          context,
          context.l10n.deviceTrustDebugCode(payload.debugCode),
        );
      } else {
        MementoAuthFeedback.success(
          context,
          context.l10n.deviceTrustCodeSent(payload.maskedPhone),
        );
      }
    } catch (error) {
      if (mounted) {
        MementoAuthFeedback.error(
          context,
          _resolveIdentityFailureMessage(
            context,
            error,
            context.l10n.deviceTrustFailure,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() => _sending = false);
      }
    }
  }

  Future<void> _confirmTrust() async {
    final code = _codeController.text.trim();
    if (code.isEmpty) {
      MementoAuthFeedback.info(
        context,
        context.l10n.loginVerificationCodeRequired,
      );
      return;
    }
    setState(() => _confirming = true);
    try {
      await widget.authController.trustCurrentDevice(code);
      if (!mounted) {
        return;
      }
      MementoAuthFeedback.success(context, context.l10n.deviceTrustSuccess);
      Navigator.of(context).pop(true);
    } catch (error) {
      if (mounted) {
        MementoAuthFeedback.error(
          context,
          _resolveIdentityFailureMessage(
            context,
            error,
            context.l10n.deviceTrustFailure,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() => _confirming = false);
      }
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
}

class _DeviceTrustForm extends StatelessWidget {
  const _DeviceTrustForm({
    required this.codeController,
    required this.maskedPhone,
    required this.sending,
    required this.confirming,
    required this.onSend,
    required this.onConfirm,
  });

  final TextEditingController codeController;
  final String? maskedPhone;
  final bool sending;
  final bool confirming;
  final VoidCallback onSend;
  final VoidCallback onConfirm;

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
          if (maskedPhone case final phone?) ...[
            Text(
              context.l10n.deviceTrustCodeSent(phone),
              style: Theme.of(context).textTheme.bodyMedium,
            ),
            const SizedBox(height: 12),
          ],
          TextField(
            controller: codeController,
            keyboardType: TextInputType.number,
            autofillHints: const [AutofillHints.oneTimeCode],
            maxLength: 6,
            decoration: InputDecoration(
              labelText: context.l10n.deviceTrustCodeLabel,
              prefixIcon: const Icon(Icons.password_rounded),
              border: const OutlineInputBorder(),
            ),
          ),
          const SizedBox(height: 4),
          SizedBox(
            width: double.infinity,
            height: 50,
            child: OutlinedButton.icon(
              onPressed: sending || confirming ? null : onSend,
              icon: sending
                  ? const SizedBox.square(
                      dimension: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Icon(Icons.sms_outlined),
              label: Text(context.l10n.deviceTrustSendCode),
            ),
          ),
          const SizedBox(height: 10),
          SizedBox(
            width: double.infinity,
            height: 52,
            child: FilledButton.icon(
              onPressed: sending || confirming ? null : onConfirm,
              icon: confirming
                  ? const SizedBox.square(
                      dimension: 18,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Icon(Icons.verified_user_rounded),
              label: Text(context.l10n.deviceTrustVerifyAction),
            ),
          ),
        ],
      ),
    );
  }
}

class _MementoTrustedDevicesPage extends StatefulWidget {
  const _MementoTrustedDevicesPage({required this.authController});

  final MementoAuthController authController;

  @override
  State<_MementoTrustedDevicesPage> createState() =>
      _MementoTrustedDevicesPageState();
}

class _MementoTrustedDevicesPageState
    extends State<_MementoTrustedDevicesPage> {
  late Future<List<IdentityDevicePayload>> _devices;
  final Set<String> _revokingDeviceIds = <String>{};

  @override
  void initState() {
    super.initState();
    _devices = _loadDevices();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(context.l10n.deviceManagementTitle),
        backgroundColor: Colors.transparent,
        actions: [
          IconButton(
            tooltip: context.l10n.deviceManagementTitle,
            onPressed: _reload,
            icon: const Icon(Icons.refresh_rounded),
          ),
        ],
      ),
      body: Stack(
        children: [
          const Positioned.fill(child: MedicalGridBackground()),
          SafeArea(
            top: false,
            child: Center(
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 430),
                child: FutureBuilder<List<IdentityDevicePayload>>(
                  future: _devices,
                  builder: (context, snapshot) {
                    if (snapshot.connectionState != ConnectionState.done) {
                      return const Center(child: CircularProgressIndicator());
                    }
                    if (snapshot.hasError) {
                      return _DeviceLoadFailure(onRetry: _reload);
                    }
                    return _buildDeviceList(snapshot.data ?? const []);
                  },
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildDeviceList(List<IdentityDevicePayload> devices) {
    return RefreshIndicator(
      onRefresh: _reload,
      child: ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
        children: [
          Text(
            context.l10n.deviceManagementDescription,
            style: Theme.of(context).textTheme.bodyLarge,
          ),
          const SizedBox(height: 14),
          MementoMingmingCompanion(
            title: context.l10n.deviceManagementMingmingTitle,
            message: context.l10n.deviceManagementMingmingMessage,
          ),
          const SizedBox(height: 18),
          if (devices.isEmpty)
            _DeviceEmptyState(message: context.l10n.deviceEmpty)
          else
            for (final device in devices) ...[
              _IdentityDeviceTile(
                device: device,
                revoking: _revokingDeviceIds.contains(device.deviceId),
                onRevoke: device.current
                    ? null
                    : () => _confirmRemoteLogout(device),
              ),
              if (device != devices.last) const SizedBox(height: 10),
            ],
        ],
      ),
    );
  }

  Future<List<IdentityDevicePayload>> _loadDevices() async {
    try {
      return await widget.authController.loadAccountDevices();
    } on IdentityAuthApiException catch (error) {
      if (error.code == 'SESSION_REVOKED') {
        await widget.authController.invalidateSession();
      }
      rethrow;
    }
  }

  Future<void> _reload() async {
    final operation = _loadDevices();
    setState(() => _devices = operation);
    await operation;
  }

  Future<void> _confirmRemoteLogout(IdentityDevicePayload device) async {
    final confirmed =
        await showDialog<bool>(
          context: context,
          builder: (context) => AlertDialog(
            title: Text(context.l10n.deviceRemoteLogoutTitle),
            content: Text(
              context.l10n.deviceRemoteLogoutMessage(device.deviceName),
            ),
            actions: [
              TextButton(
                onPressed: () => Navigator.of(context).pop(false),
                child: Text(context.l10n.deviceCancel),
              ),
              FilledButton(
                onPressed: () => Navigator.of(context).pop(true),
                child: Text(context.l10n.deviceConfirm),
              ),
            ],
          ),
        ) ??
        false;
    if (!confirmed || !mounted) {
      return;
    }
    setState(() => _revokingDeviceIds.add(device.deviceId));
    try {
      await widget.authController.revokeAccountDevice(device.deviceId);
      if (!mounted) {
        return;
      }
      MementoAuthFeedback.success(
        context,
        context.l10n.deviceRemoteLogoutSuccess,
      );
      await _reload();
    } catch (error) {
      if (mounted) {
        MementoAuthFeedback.error(
          context,
          _resolveIdentityFailureMessage(
            context,
            error,
            context.l10n.deviceLoadFailed,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() => _revokingDeviceIds.remove(device.deviceId));
      }
    }
  }
}

class _IdentityDeviceTile extends StatelessWidget {
  const _IdentityDeviceTile({
    required this.device,
    required this.revoking,
    required this.onRevoke,
  });

  final IdentityDevicePayload device;
  final bool revoking;
  final VoidCallback? onRevoke;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(
          color: device.current
              ? colorScheme.primary
              : colorScheme.outlineVariant,
          width: device.current ? 1.5 : 1,
        ),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                width: 44,
                height: 44,
                decoration: BoxDecoration(
                  color: colorScheme.primary.withAlpha(22),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Icon(
                  _deviceIcon(device.clientType),
                  color: colorScheme.primary,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      device.deviceName,
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 4),
                    Text(
                      device.clientType,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                  ],
                ),
              ),
              _DeviceStatusBadge(device: device),
            ],
          ),
          const SizedBox(height: 14),
          Text(
            context.l10n.deviceLastActive(
              _formatDeviceTime(device.lastActiveAt),
            ),
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 4),
          Text(
            context.l10n.deviceFirstSeen(_formatDeviceTime(device.firstSeenAt)),
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          if (!device.current) ...[
            const SizedBox(height: 14),
            SizedBox(
              width: double.infinity,
              child: OutlinedButton.icon(
                onPressed: revoking ? null : onRevoke,
                icon: revoking
                    ? const SizedBox.square(
                        dimension: 16,
                        child: CircularProgressIndicator(strokeWidth: 2),
                      )
                    : const Icon(Icons.logout_rounded),
                label: Text(context.l10n.deviceRemoteLogout),
              ),
            ),
          ],
        ],
      ),
    );
  }

  IconData _deviceIcon(String clientType) {
    return switch (clientType.toUpperCase()) {
      'PC' || 'WEB' => Icons.computer_rounded,
      _ => Icons.smartphone_rounded,
    };
  }

  String _formatDeviceTime(DateTime dateTime) {
    final local = dateTime.toLocal();
    return '${local.year.toString().padLeft(4, '0')}-'
        '${local.month.toString().padLeft(2, '0')}-'
        '${local.day.toString().padLeft(2, '0')} '
        '${local.hour.toString().padLeft(2, '0')}:'
        '${local.minute.toString().padLeft(2, '0')}';
  }
}

class _DeviceStatusBadge extends StatelessWidget {
  const _DeviceStatusBadge({required this.device});

  final IdentityDevicePayload device;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final label = device.current
        ? context.l10n.deviceListCurrent
        : device.trusted
        ? context.l10n.deviceListTrusted
        : context.l10n.deviceListUntrusted;
    final color = device.trusted || device.current
        ? colorScheme.primary
        : colorScheme.onSurfaceVariant;
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 6),
      decoration: BoxDecoration(
        color: color.withAlpha(20),
        borderRadius: BorderRadius.circular(8),
      ),
      child: Text(
        label,
        style: Theme.of(context).textTheme.labelLarge?.copyWith(color: color),
      ),
    );
  }
}

class _DeviceLoadFailure extends StatelessWidget {
  const _DeviceLoadFailure({required this.onRetry});

  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            MementoMingmingCompanion(
              title: context.l10n.deviceTrustPromptTitle,
              message: context.l10n.deviceLoadFailed,
            ),
            const SizedBox(height: 16),
            FilledButton.icon(
              onPressed: onRetry,
              icon: const Icon(Icons.refresh_rounded),
              label: Text(context.l10n.deviceManagementTitle),
            ),
          ],
        ),
      ),
    );
  }
}

class _DeviceEmptyState extends StatelessWidget {
  const _DeviceEmptyState({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 26),
      child: Column(
        children: [
          Icon(
            Icons.devices_other_outlined,
            size: 42,
            color: Theme.of(context).colorScheme.primary,
          ),
          const SizedBox(height: 10),
          Text(message, style: Theme.of(context).textTheme.bodyLarge),
        ],
      ),
    );
  }
}
