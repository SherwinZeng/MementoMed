import 'dart:io';

/// Resolves the Memento Med gateway endpoint for supported mobile platforms.
///
/// <p>All mobile backend requests must enter through the gateway so routing,
/// authentication, and locale propagation remain consistent.</p>
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
abstract final class MementoGatewayEndpoint {
  /// Returns the local development gateway URI for the current platform.
  static Uri resolve() {
    if (Platform.isAndroid) {
      return Uri.parse('http://10.0.2.2:10000');
    }
    return Uri.parse('http://localhost:10000');
  }
}
