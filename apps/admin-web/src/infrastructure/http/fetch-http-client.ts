import { ApiError } from './api-error';
import type { HttpClient, RuntimeDecoder } from './http-client';
import type { SerializableQuery } from '@/core/types/type-toolkit';

const TRACE_ID_HEADER = 'X-Memento-Trace-Id';

/**
 * Executes authenticated Gateway requests with bounded latency and runtime contract validation.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class FetchHttpClient implements HttpClient {
  public constructor(
    private readonly baseUrl: string,
    private readonly accessTokenProvider: () => string | null,
    private readonly timeoutMs: number,
  ) {}

  public async get<Response, Query extends object>(
    path: string,
    query: SerializableQuery<Query>,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response> {
    const requestUrl = this.buildUrl(path, query);
    return this.execute(requestUrl, { method: 'GET' }, decoder);
  }

  public async post<Response, Body extends object>(
    path: string,
    body: Body,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response> {
    const requestUrl = this.buildUrl(path, {});
    return this.execute(
      requestUrl,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      },
      decoder,
    );
  }

  public async put<Response, Body extends object>(
    path: string,
    body: Body,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response> {
    return this.execute(
      this.buildUrl(path, {}),
      {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      },
      decoder,
    );
  }

  public async delete<Response>(
    path: string,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response> {
    return this.execute(
      this.buildUrl(path, {}),
      { method: 'DELETE' },
      decoder,
    );
  }

  private async execute<Response>(
    requestUrl: string,
    request: RequestInit,
    decoder: RuntimeDecoder<Response>,
  ): Promise<Response> {
    const controller = new AbortController();
    const timeout = window.setTimeout(() => controller.abort(), this.timeoutMs);

    try {
      const authorization = this.accessTokenProvider();
      const response = await fetch(requestUrl, {
        ...request,
        headers: {
          Accept: 'application/json',
          'Accept-Language': 'zh-CN',
          ...(authorization === null ? {} : { Authorization: authorization }),
          ...request.headers,
        },
        signal: controller.signal,
      });
      const traceId = response.headers.get(TRACE_ID_HEADER) ?? undefined;
      const payload = await this.readJson(response, traceId);

      try {
        return decoder.parse(payload);
      } catch (cause) {
        if (!response.ok) {
          throw new ApiError(
            'REMOTE',
            `HTTP_${response.status}`,
            `管理接口请求失败（HTTP ${response.status}）。`,
            response.status,
            traceId,
            { cause },
          );
        }
        throw new ApiError(
          'CONTRACT',
          'ADMIN_API_CONTRACT_INVALID',
          '管理接口返回结构与前端契约不一致。',
          response.status,
          traceId,
          { cause },
        );
      }
    } catch (error) {
      if (error instanceof ApiError) {
        throw error;
      }
      if (error instanceof DOMException && error.name === 'AbortError') {
        throw new ApiError(
          'TIMEOUT',
          'ADMIN_API_TIMEOUT',
          '管理接口响应超时，请检查 Gateway、Admin 和 Workflow 服务。',
          undefined,
          undefined,
          { cause: error },
        );
      }
      throw new ApiError(
        'NETWORK',
        'ADMIN_API_UNREACHABLE',
        '无法连接管理接口，请确认 Gateway 已启动。',
        undefined,
        undefined,
        { cause: error },
      );
    } finally {
      window.clearTimeout(timeout);
    }
  }

  private buildUrl<Query extends object>(
    path: string,
    query: SerializableQuery<Query>,
  ): string {
    const normalizedBaseUrl = this.baseUrl.replace(/\/$/, '');
    const url = new URL(`${normalizedBaseUrl}${path}`, window.location.origin);
    for (const [key, value] of Object.entries(query)) {
      if (value !== undefined && value !== null && `${value}`.length > 0) {
        url.searchParams.set(key, String(value));
      }
    }
    return url.toString();
  }

  private async readJson(response: Response, traceId?: string): Promise<unknown> {
    try {
      return await response.json();
    } catch (cause) {
      throw new ApiError(
        response.ok ? 'CONTRACT' : 'REMOTE',
        `HTTP_${response.status}`,
        response.ok
          ? '管理接口没有返回有效 JSON。'
          : `管理接口请求失败（HTTP ${response.status}）。`,
        response.status,
        traceId,
        { cause },
      );
    }
  }
}
