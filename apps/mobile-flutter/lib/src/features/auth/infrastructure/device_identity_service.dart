import 'dart:math';

import 'package:device_info_plus/device_info_plus.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

/// Privacy-safe identity for one Memento Med app installation.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class ClientDeviceIdentity {
  const ClientDeviceIdentity({
    required this.installationId,
    required this.deviceName,
  });

  final String installationId;
  final String deviceName;
}

/// Creates and securely persists an app-scoped installation identifier.
///
/// <p>The generated UUID is not a hardware serial number and is never shared across apps. Device
/// metadata is used only as a human-readable label on the account's login-device screen.</p>
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class DeviceIdentityService {
  DeviceIdentityService({
    FlutterSecureStorage? secureStorage,
    DeviceInfoPlugin? deviceInfoPlugin,
  }) : _secureStorage = secureStorage ?? const FlutterSecureStorage(),
       _deviceInfoPlugin = deviceInfoPlugin ?? DeviceInfoPlugin();

  static const String _installationIdKey =
      'memento_med.auth.installation_id.v1';
  static const Duration _platformCallTimeout = Duration(seconds: 2);

  final FlutterSecureStorage _secureStorage;
  final DeviceInfoPlugin _deviceInfoPlugin;

  /// Loads the stable installation UUID and current human-readable device name.
  Future<ClientDeviceIdentity> load() async {
    String? installationId;
    try {
      installationId = await _readInstallationId();
    } catch (_) {
      installationId = null;
    }
    if (installationId == null) {
      installationId = _randomUuidV4();
      try {
        await _secureStorage
            .write(key: _installationIdKey, value: installationId)
            .timeout(_platformCallTimeout);
      } catch (_) {
        // Widget tests and unsupported previews can run without platform storage.
      }
    }
    return ClientDeviceIdentity(
      installationId: installationId,
      deviceName: await _resolveDeviceName(),
    );
  }

  Future<String?> _readInstallationId() async {
    final value = await _secureStorage
        .read(key: _installationIdKey)
        .timeout(_platformCallTimeout);
    if (value == null || value.trim().isEmpty) {
      return null;
    }
    return value.trim();
  }

  Future<String> _resolveDeviceName() async {
    try {
      if (kIsWeb) {
        final info = await _deviceInfoPlugin.webBrowserInfo.timeout(
          _platformCallTimeout,
        );
        return 'Memento Med ${info.browserName.name}';
      }
      return switch (defaultTargetPlatform) {
        TargetPlatform.iOS => _iosDeviceName(
          await _deviceInfoPlugin.iosInfo.timeout(_platformCallTimeout),
        ),
        TargetPlatform.android => _androidDeviceName(
          await _deviceInfoPlugin.androidInfo.timeout(_platformCallTimeout),
        ),
        TargetPlatform.macOS => (await _deviceInfoPlugin.macOsInfo.timeout(
          _platformCallTimeout,
        )).computerName,
        TargetPlatform.windows => (await _deviceInfoPlugin.windowsInfo.timeout(
          _platformCallTimeout,
        )).computerName,
        TargetPlatform.linux => (await _deviceInfoPlugin.linuxInfo.timeout(
          _platformCallTimeout,
        )).prettyName,
        TargetPlatform.fuchsia => 'Memento Med mobile device',
      };
    } catch (_) {
      return 'Memento Med mobile device';
    }
  }

  String _iosDeviceName(IosDeviceInfo info) {
    final model = info.utsname.machine.trim();
    final name = info.name.trim();
    if (name.isNotEmpty && model.isNotEmpty) {
      return '$name ($model)';
    }
    return name.isNotEmpty ? name : 'iPhone or iPad';
  }

  String _androidDeviceName(AndroidDeviceInfo info) {
    final manufacturer = info.manufacturer.trim();
    final model = info.model.trim();
    final name = '$manufacturer $model'.trim();
    return name.isEmpty ? 'Android device' : name;
  }

  String _randomUuidV4() {
    final random = Random.secure();
    final bytes = List<int>.generate(16, (_) => random.nextInt(256));
    bytes[6] = (bytes[6] & 0x0f) | 0x40;
    bytes[8] = (bytes[8] & 0x3f) | 0x80;
    final hex = bytes
        .map((byte) => byte.toRadixString(16).padLeft(2, '0'))
        .join();
    return '${hex.substring(0, 8)}-'
        '${hex.substring(8, 12)}-'
        '${hex.substring(12, 16)}-'
        '${hex.substring(16, 20)}-'
        '${hex.substring(20)}';
  }
}
