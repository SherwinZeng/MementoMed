import type {
  AdminSession,
  AdminSessionRepository,
} from '@/domain/auth/repositories/admin-session.repository';

/**
 * Coordinates a short-lived administration session without exposing credentials to logs.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class AdminSessionService {
  public constructor(private readonly repository: AdminSessionRepository) {}

  public current(): AdminSession | null {
    return this.repository.load();
  }

  public connect(rawAccessToken: string): AdminSession {
    const accessToken = rawAccessToken.replace(/^Bearer\s+/i, '').trim();
    if (accessToken.length === 0) {
      throw new TypeError('An administration access token is required.');
    }
    const session = { accessToken } satisfies AdminSession;
    this.repository.save(session);
    return session;
  }

  public disconnect(): void {
    this.repository.clear();
  }

  public authorizationHeader(): string | null {
    const session = this.current();
    return session === null ? null : `Bearer ${session.accessToken}`;
  }
}
