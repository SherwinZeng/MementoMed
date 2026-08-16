import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:memento_med_app/src/features/auth/infrastructure/identity_auth_api_client.dart';

/// Flutter behavior tests for the corresponding Memento Med feature.
///
/// @author Sherwin Zeng
/// @email zengxiangruiit@gmail.com
void main() {
  test('sends Chinese profile names as UTF-8 JSON bytes', () async {
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    addTearDown(server.close);

    late String method;
    late String path;
    late String contentType;
    late String authorization;
    late Map<String, Object?> requestBody;
    final serverOperation = () async {
      final request = await server.first;
      method = request.method;
      path = request.uri.path;
      contentType = request.headers.value(HttpHeaders.contentTypeHeader) ?? '';
      authorization =
          request.headers.value(HttpHeaders.authorizationHeader) ?? '';
      final bodyBytes = await request.fold<List<int>>(
        <int>[],
        (buffer, data) => buffer..addAll(data),
      );
      final decodedBody = jsonDecode(utf8.decode(bodyBytes));
      requestBody = Map<String, Object?>.from(decodedBody as Map);

      request.response.statusCode = HttpStatus.ok;
      request.response.headers.contentType = ContentType.json;
      request.response.write(
        jsonEncode({
          'data': {
            'publicUserId': 'usr_dev_mingming',
            'displayName': '二进制小瑞',
            'avatarUrl': '',
            'accountStatus': 'ENABLED',
            'registrationProvider': 'DEV',
            'lastLoginAt': '2026-08-13T03:30:00Z',
            'phoneBound': false,
            'trustedDeviceEnabled': false,
            'boundProviders': <String>[],
            'clinicalTrainingStage': 'resident_physician',
            'primaryDepartment': 'neurology',
          },
        }),
      );
      await request.response.close();
    }();
    final apiClient = IdentityAuthApiClient(
      baseUri: Uri.parse('http://127.0.0.1:${server.port}'),
    );

    final profile = await apiClient.updateCurrentAccountProfile(
      accessToken: 'memento-access-token',
      displayName: '二进制小瑞',
      clinicalTrainingStage: 'resident_physician',
      primaryDepartment: 'neurology',
    );
    await serverOperation;

    final parsedContentType = ContentType.parse(contentType);
    expect(method, 'PUT');
    expect(path, '/api/v1/identity/account/profile');
    expect(parsedContentType.mimeType, 'application/json');
    expect(parsedContentType.charset?.toLowerCase(), 'utf-8');
    expect(authorization, 'Bearer memento-access-token');
    expect(requestBody['displayName'], '二进制小瑞');
    expect(requestBody['clinicalTrainingStage'], 'resident_physician');
    expect(requestBody['primaryDepartment'], 'neurology');
    expect(profile.displayName, '二进制小瑞');
  });
}
