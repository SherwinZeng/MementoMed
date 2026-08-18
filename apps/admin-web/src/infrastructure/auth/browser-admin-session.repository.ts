import type {
  AdminSession,
  AdminSessionRepository,
} from '@/domain/auth/repositories/admin-session.repository';

const SESSION_STORAGE_KEY = 'memento-med.admin.session.v1';

/**
 * Stores the access token in sessionStorage so browser closure ends the local administration session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class BrowserAdminSessionRepository implements AdminSessionRepository {
  public constructor(private readonly storage: Storage) {}

  public load(): AdminSession | null {
    const accessToken = this.storage.getItem(SESSION_STORAGE_KEY)?.trim();
    return accessToken ? { accessToken } : null;
  }

  public save(session: AdminSession): void {
    this.storage.setItem(SESSION_STORAGE_KEY, session.accessToken);
  }

  public clear(): void {
    this.storage.removeItem(SESSION_STORAGE_KEY);
  }
}
