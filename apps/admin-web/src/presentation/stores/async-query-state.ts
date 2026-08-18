import { ApiError } from '@/infrastructure/http/api-error';

export interface QueryFailurePresentation {
  readonly title: string;
  readonly description: string;
  readonly traceId: string | undefined;
  readonly requiresAuthentication: boolean;
}

export type AsyncQueryState<Value> =
  | { readonly status: 'idle' }
  | { readonly status: 'loading' }
  | { readonly status: 'success'; readonly data: Value }
  | { readonly status: 'error'; readonly error: QueryFailurePresentation };

export function toQueryFailure(error: unknown): QueryFailurePresentation {
  if (error instanceof ApiError) {
    const requiresAuthentication = error.kind === 'AUTHENTICATION';
    return {
      title: requiresAuthentication
        ? '管理会话已失效'
        : error.kind === 'AUTHORIZATION'
          ? '当前账号没有管理权限'
          : '医学内容暂时无法加载',
      description: error.message,
      traceId: error.traceId,
      requiresAuthentication,
    };
  }
  return {
    title: '医学内容暂时无法加载',
    description: error instanceof Error ? error.message : '发生未知错误，请稍后重试。',
    traceId: undefined,
    requiresAuthentication: false,
  };
}
