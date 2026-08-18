import { computed, ref, type ComputedRef } from 'vue';

import type { AdminSessionService } from '@/application/auth/admin-session.service';

export interface AdminSessionStore {
  readonly connected: ComputedRef<boolean>;
  connect(accessToken: string): void;
  disconnect(): void;
}

/**
 * Exposes reactive administration session state without leaking token material to components.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export function createAdminSessionStore(
  service: AdminSessionService,
): AdminSessionStore {
  const revision = ref(0);
  const connected = computed(() => {
    void revision.value;
    return service.current() !== null;
  });

  return {
    connected,
    connect(accessToken: string): void {
      service.connect(accessToken);
      revision.value += 1;
    },
    disconnect(): void {
      service.disconnect();
      revision.value += 1;
    },
  };
}
