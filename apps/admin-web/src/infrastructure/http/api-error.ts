export type ApiErrorKind =
  | 'AUTHENTICATION'
  | 'AUTHORIZATION'
  | 'CONTRACT'
  | 'NETWORK'
  | 'REMOTE'
  | 'TIMEOUT';

/**
 * Carries stable failure classification and trace information across the HTTP boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class ApiError extends Error {
  public constructor(
    public readonly kind: ApiErrorKind,
    public readonly code: string,
    message: string,
    public readonly status?: number,
    public readonly traceId?: string,
    options?: ErrorOptions,
  ) {
    super(message, options);
    this.name = 'ApiError';
  }
}
