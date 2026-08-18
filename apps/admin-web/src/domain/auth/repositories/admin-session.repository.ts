export interface AdminSession {
  readonly accessToken: string;
}

/**
 * Persists the active administration credential only for the current browser session.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface AdminSessionRepository {
  load(): AdminSession | null;
  save(session: AdminSession): void;
  clear(): void;
}
