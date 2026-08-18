import { z } from 'zod';

import type {
  AdminTokenCredentials,
  AdminTokenGateway,
  IssuedAdminToken,
} from '@/domain/auth/gateways/admin-token.gateway';
import { ApiError } from '@/infrastructure/http/api-error';
import type { HttpClient } from '@/infrastructure/http/http-client';

const adminTokenEnvelopeSchema = z.object({
  code: z.string(),
  message: z.string(),
  data: z
    .object({
      accessToken: z.string(),
    })
    .nullable(),
  timestamp: z.string(),
});

/**
 * Adapts the gateway-authorized identity endpoint to the administration token port.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class HttpAdminTokenGateway implements AdminTokenGateway {
  public constructor(private readonly httpClient: HttpClient) {}

  public async issue(
    credentials: AdminTokenCredentials,
  ): Promise<IssuedAdminToken> {
    const envelope = await this.httpClient.post(
      '/api/v1/identity/auth/admin/dev-login',
      credentials,
      adminTokenEnvelopeSchema,
    );
    if (
      envelope.code === 'SUCCESS' &&
      envelope.data !== null
    ) {
      return { accessToken: envelope.data.accessToken };
    }
    throw new ApiError(
      this.errorKind(envelope.code),
      envelope.code,
      this.errorMessage(envelope.code, envelope.message),
    );
  }

  private errorKind(code: string): 'AUTHENTICATION' | 'AUTHORIZATION' | 'REMOTE' {
    if (code.includes('CREDENTIAL')) {
      return 'AUTHENTICATION';
    }
    if (code.includes('NOT_ALLOWED') || code.includes('GRANT_REQUIRED')) {
      return 'AUTHORIZATION';
    }
    return 'REMOTE';
  }

  private errorMessage(code: string, fallback: string): string {
    const localizedMessages: Readonly<Record<string, string>> = {
      ADMIN_TOKEN_CONFIGURATION_INCOMPLETE: '网关管理凭据配置不完整，请检查 Nacos 配置。',
      ADMIN_TOKEN_CREDENTIALS_INVALID: '身份证号或管理端密语不正确。',
      ADMIN_TOKEN_CREDENTIALS_REQUIRED: '请输入身份证号和管理端密语。',
      ADMIN_TOKEN_GATEWAY_GRANT_REQUIRED: 'Gateway 与 Identity 的内部授权配置不一致。',
      ADMIN_TOKEN_SOURCE_NOT_ALLOWED: '当前网络来源不在管理端白名单内。',
      TOKEN_MISSING: '管理 Token 签发链路配置异常，请重启 Gateway 后重试。',
    };
    return localizedMessages[code] ?? fallback;
  }
}
