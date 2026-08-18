import { describe, expect, it, vi } from 'vitest';

import { HttpAdminTokenGateway } from '@/infrastructure/auth/http-admin-token.gateway';
import { FetchHttpClient } from '@/infrastructure/http/fetch-http-client';

describe('HttpAdminTokenGateway', () => {
  it('submits both private credentials and returns only the access token', async () => {
    const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(
      Response.json({
        code: 'SUCCESS',
        message: 'OK',
        data: {
          accessToken: 'issued-admin-token',
        },
        timestamp: '2026-08-18T08:00:00Z',
      }),
    );
    vi.stubGlobal('fetch', fetchMock);
    const gateway = new HttpAdminTokenGateway(
      new FetchHttpClient('', () => null, 5_000),
    );

    const result = await gateway.issue({
      identityCredential: '110101199001010010',
      passphrase: 'test-medical-admin-passphrase',
      deviceId: 'admin-web-test',
      deviceName: 'Memento Med Admin Test',
    });

    expect(result).toEqual({ accessToken: 'issued-admin-token' });
    const [requestUrl, init] = fetchMock.mock.calls[0] ?? [];
    expect(String(requestUrl)).toContain('/api/v1/identity/auth/admin/dev-login');
    expect(init?.method).toBe('POST');
    expect(JSON.parse(String(init?.body))).toMatchObject({
      identityCredential: '110101199001010010',
      passphrase: 'test-medical-admin-passphrase',
    });
    expect(new Headers(init?.headers).has('Authorization')).toBe(false);
  });

  it('classifies a gateway allowlist rejection as authorization failure', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn<typeof fetch>().mockResolvedValue(
        Response.json(
          {
            code: 'ADMIN_TOKEN_SOURCE_NOT_ALLOWED',
            message: 'Source rejected.',
            data: null,
            timestamp: '2026-08-18T08:00:00Z',
          },
          { status: 403 },
        ),
      ),
    );
    const gateway = new HttpAdminTokenGateway(
      new FetchHttpClient('', () => null, 5_000),
    );

    await expect(
      gateway.issue({
        identityCredential: '110101199001010010',
        passphrase: 'test-medical-admin-passphrase',
        deviceId: 'admin-web-test',
        deviceName: 'Memento Med Admin Test',
      }),
    ).rejects.toMatchObject({
      kind: 'AUTHORIZATION',
      code: 'ADMIN_TOKEN_SOURCE_NOT_ALLOWED',
      message: '当前网络来源不在管理端白名单内。',
    });
  });

  it('presents gateway bearer-chain conflicts as a localized configuration failure', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn<typeof fetch>().mockResolvedValue(
        Response.json(
          {
            code: 'TOKEN_MISSING',
            message: 'Authorization token is required.',
            data: null,
            timestamp: '2026-08-18T08:00:00Z',
          },
          { status: 401 },
        ),
      ),
    );
    const gateway = new HttpAdminTokenGateway(
      new FetchHttpClient('', () => null, 5_000),
    );

    await expect(
      gateway.issue({
        identityCredential: '110101199001010010',
        passphrase: 'test-medical-admin-passphrase',
        deviceId: 'admin-web-test',
        deviceName: 'Memento Med Admin Test',
      }),
    ).rejects.toMatchObject({
      kind: 'REMOTE',
      code: 'TOKEN_MISSING',
      message: '管理 Token 签发链路配置异常，请重启 Gateway 后重试。',
    });
  });
});
