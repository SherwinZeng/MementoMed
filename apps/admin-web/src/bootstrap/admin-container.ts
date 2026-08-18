import { inject, type App, type InjectionKey } from 'vue';

import { AdminSessionService } from '@/application/auth/admin-session.service';
import { AcquireAdminTokenUseCase } from '@/application/auth/acquire-admin-token.use-case';
import { ListMedicalDepartmentsUseCase } from '@/application/catalog/list-medical-departments.use-case';
import { GetMedicalTermDetailUseCase } from '@/application/catalog/get-medical-term-detail.use-case';
import { ListMedicalTermsUseCase } from '@/application/catalog/list-medical-terms.use-case';
import { LoadCatalogDashboardUseCase } from '@/application/catalog/load-catalog-dashboard.use-case';
import { ManageMedicalCatalogUseCase } from '@/application/catalog/manage-medical-catalog.use-case';
import { BrowserAdminSessionRepository } from '@/infrastructure/auth/browser-admin-session.repository';
import { HttpAdminTokenGateway } from '@/infrastructure/auth/http-admin-token.gateway';
import { AdminMedicalCatalogHttpRepository } from '@/infrastructure/catalog/admin-medical-catalog.repository';
import { FetchHttpClient } from '@/infrastructure/http/fetch-http-client';
import {
  createAdminSessionStore,
  type AdminSessionStore,
} from '@/presentation/stores/admin-session.store';

export interface AdminContainer {
  readonly session: AdminSessionStore;
  readonly acquireAdminToken: AcquireAdminTokenUseCase;
  readonly listMedicalTerms: ListMedicalTermsUseCase;
  readonly getMedicalTermDetail: GetMedicalTermDetailUseCase;
  readonly listMedicalDepartments: ListMedicalDepartmentsUseCase;
  readonly loadCatalogDashboard: LoadCatalogDashboardUseCase;
  readonly manageMedicalCatalog: ManageMedicalCatalogUseCase;
}

const adminContainerKey: InjectionKey<AdminContainer> = Symbol(
  'MementoMedAdminContainer',
);

/**
 * Composes domain ports with browser adapters at the administration application boundary.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export function createAdminContainer(): AdminContainer {
  const sessionService = new AdminSessionService(
    new BrowserAdminSessionRepository(window.sessionStorage),
  );
  const timeoutMs = parseTimeout(import.meta.env.VITE_REQUEST_TIMEOUT_MS);
  const httpClient = new FetchHttpClient(
    import.meta.env.VITE_API_BASE_URL ?? '',
    () => sessionService.authorizationHeader(),
    timeoutMs,
  );
  const catalogRepository = new AdminMedicalCatalogHttpRepository(httpClient);

  return {
    session: createAdminSessionStore(sessionService),
    acquireAdminToken: new AcquireAdminTokenUseCase(
      new HttpAdminTokenGateway(httpClient),
    ),
    listMedicalTerms: new ListMedicalTermsUseCase(catalogRepository),
    getMedicalTermDetail: new GetMedicalTermDetailUseCase(catalogRepository),
    listMedicalDepartments: new ListMedicalDepartmentsUseCase(catalogRepository),
    loadCatalogDashboard: new LoadCatalogDashboardUseCase(catalogRepository),
    manageMedicalCatalog: new ManageMedicalCatalogUseCase(catalogRepository),
  };
}

export function installAdminContainer(
  app: App,
  container: AdminContainer,
): void {
  app.provide(adminContainerKey, container);
}

export function useAdminContainer(): AdminContainer {
  const container = inject(adminContainerKey);
  if (container === undefined) {
    throw new Error('The Memento Med administration container is not installed.');
  }
  return container;
}

function parseTimeout(rawValue: string | undefined): number {
  const parsed = Number(rawValue ?? 10_000);
  return Number.isFinite(parsed) && parsed >= 1_000 ? parsed : 10_000;
}
