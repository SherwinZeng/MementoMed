import 'dart:convert';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../domain/entities/login_session_snapshot.dart';
import '../domain/login_session_storage.dart';

/// Secure storage implementation for cached mobile login sessions.
///
/// <p>The whole session is stored in platform secure storage so access tokens,
/// refresh tokens, and user profile fields are restored locally without a
/// network request on every app launch.</p>
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
class SecureLoginSessionStorage implements LoginSessionStorage {
  SecureLoginSessionStorage({FlutterSecureStorage? secureStorage})
    : _secureStorage = secureStorage ?? const FlutterSecureStorage();

  static const String _storageKey = 'memento_med.auth.session.v1';
  static const int _schemaVersion = 1;

  final FlutterSecureStorage _secureStorage;

  @override
  Future<LoginSessionSnapshot?> read() async {
    final rawSession = await _secureStorage.read(key: _storageKey);
    if (rawSession == null || rawSession.trim().isEmpty) {
      return null;
    }
    final decodedSession = jsonDecode(rawSession);
    if (decodedSession is! Map) {
      return null;
    }
    final json = Map<String, Object?>.from(decodedSession);
    if (json['schemaVersion'] != _schemaVersion) {
      return null;
    }

    return LoginSessionSnapshot(
      authenticated: _readBool(json, 'authenticated'),
      displayName: _readString(json, 'displayName'),
      avatarUrl: _readString(json, 'avatarUrl'),
      provider: _readString(json, 'provider'),
      environment: _readString(json, 'environment'),
      publicUserId: _readString(json, 'publicUserId'),
      boundProviders: _readStringList(json, 'boundProviders'),
      accountStatus: _readString(json, 'accountStatus'),
      providerBound: _readBool(json, 'providerBound'),
      clientType: _readString(json, 'clientType'),
      deviceId: _readString(json, 'deviceId'),
      deviceName: _readString(json, 'deviceName'),
      tokenType: _readString(json, 'tokenType'),
      accessTokenStatus: _readString(json, 'accessTokenStatus'),
      refreshTokenStatus: _readString(json, 'refreshTokenStatus'),
      accessToken: _readString(json, 'accessToken'),
      refreshToken: _readString(json, 'refreshToken'),
      lastLoginAt: _readDateTime(json, 'lastLoginAt'),
      accessTokenExpiresAt: _readDateTime(json, 'accessTokenExpiresAt'),
      refreshTokenExpiresAt: _readDateTime(json, 'refreshTokenExpiresAt'),
      trustedDeviceEnabled: _readBool(json, 'trustedDeviceEnabled'),
      phoneBound: _readBool(json, 'phoneBound'),
      backendEndpoint: _readString(json, 'backendEndpoint'),
      clinicalTrainingStage: _readString(json, 'clinicalTrainingStage'),
      primaryDepartment: _readString(json, 'primaryDepartment'),
    );
  }

  @override
  Future<void> write(LoginSessionSnapshot session) async {
    if (!session.authenticated) {
      await clear();
      return;
    }
    await _secureStorage.write(
      key: _storageKey,
      value: jsonEncode(_toJson(session)),
    );
  }

  @override
  Future<void> clear() async {
    await _secureStorage.delete(key: _storageKey);
  }

  Map<String, Object?> _toJson(LoginSessionSnapshot session) {
    return {
      'schemaVersion': _schemaVersion,
      'authenticated': session.authenticated,
      'displayName': session.displayName,
      'avatarUrl': session.avatarUrl,
      'provider': session.provider,
      'environment': session.environment,
      'publicUserId': session.publicUserId,
      'boundProviders': session.boundProviders,
      'accountStatus': session.accountStatus,
      'providerBound': session.providerBound,
      'clientType': session.clientType,
      'deviceId': session.deviceId,
      'deviceName': session.deviceName,
      'tokenType': session.tokenType,
      'accessTokenStatus': session.accessTokenStatus,
      'refreshTokenStatus': session.refreshTokenStatus,
      'accessToken': session.accessToken,
      'refreshToken': session.refreshToken,
      'lastLoginAt': _toStorageTime(session.lastLoginAt),
      'accessTokenExpiresAt': _toStorageTime(session.accessTokenExpiresAt),
      'refreshTokenExpiresAt': _toStorageTime(session.refreshTokenExpiresAt),
      'trustedDeviceEnabled': session.trustedDeviceEnabled,
      'phoneBound': session.phoneBound,
      'backendEndpoint': session.backendEndpoint,
      'clinicalTrainingStage': session.clinicalTrainingStage,
      'primaryDepartment': session.primaryDepartment,
    };
  }

  String _toStorageTime(DateTime dateTime) {
    return dateTime.toUtc().toIso8601String();
  }

  String _readString(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is String) {
      return value;
    }
    return '';
  }

  bool _readBool(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is bool) {
      return value;
    }
    return false;
  }

  List<String> _readStringList(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is! List) {
      return const [];
    }
    return value.whereType<String>().toList(growable: false);
  }

  DateTime _readDateTime(Map<String, Object?> json, String key) {
    final value = json[key];
    if (value is String) {
      return DateTime.tryParse(value) ?? DateTime.fromMillisecondsSinceEpoch(0);
    }
    return DateTime.fromMillisecondsSinceEpoch(0);
  }
}
