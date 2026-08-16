import 'package:memento_med_app/src/features/auth/domain/entities/login_session_snapshot.dart';
import 'package:memento_med_app/src/features/auth/domain/login_session_storage.dart';

/// In-memory login session storage used by authentication tests.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class MemoryLoginSessionStorage implements LoginSessionStorage {
  LoginSessionSnapshot? cachedSession;

  @override
  Future<LoginSessionSnapshot?> read() async {
    return cachedSession;
  }

  @override
  Future<void> write(LoginSessionSnapshot session) async {
    cachedSession = session;
  }

  @override
  Future<void> clear() async {
    cachedSession = null;
  }
}
