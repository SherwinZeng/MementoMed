import 'package:memento_med_app/src/features/auth/infrastructure/device_identity_service.dart';

/// Deterministic app-installation identity used by authentication tests.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class FakeDeviceIdentityService extends DeviceIdentityService {
  @override
  Future<ClientDeviceIdentity> load() async {
    return const ClientDeviceIdentity(
      installationId: 'test-installation-id',
      deviceName: 'Test iPhone',
    );
  }
}
