import 'entities/login_session_snapshot.dart';

/// Repository port for local mobile login session persistence.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
abstract interface class LoginSessionStorage {
  /// Reads the cached login session from local secure storage.
  ///
  /// @return cached login session when available
  Future<LoginSessionSnapshot?> read();

  /// Writes the latest authenticated login session to local secure storage.
  ///
  /// @param session authenticated login session snapshot
  Future<void> write(LoginSessionSnapshot session);

  /// Removes the cached login session from local secure storage.
  Future<void> clear();
}
