import { describe, expect, it, vi } from 'vitest';

import { departmentCode, medicalTermId } from '@/domain/catalog/entities/medical-term';
import { AdminMedicalCatalogHttpRepository } from '@/infrastructure/catalog/admin-medical-catalog.repository';
import { FetchHttpClient } from '@/infrastructure/http/fetch-http-client';

const SUCCESS_TIMESTAMP = '2026-08-18T08:00:00Z';

describe('AdminMedicalCatalogHttpRepository', () => {
  it('maps the existing Java term page contract and forwards typed filters', async () => {
    const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(
      Response.json({
        code: 'SUCCESS',
        message: 'OK',
        data: {
          items: [
            {
              termId: 1001,
              englishTerm: 'myocardial infarction',
              normalizedEnglish: 'myocardial infarction',
              speechText: 'myocardial infarction',
              enabled: true,
              contextCount: 2,
              departmentCount: 2,
              departmentCodes: [
                'cardiovascular_medicine',
                'emergency_medicine',
              ],
              createdAt: '2026-08-18T10:00:00',
              updatedAt: '2026-08-18T11:00:00',
            },
          ],
          pageNumber: 2,
          pageSize: 20,
          totalElements: 6088,
          totalPages: 305,
        },
        timestamp: SUCCESS_TIMESTAMP,
      }),
    );
    vi.stubGlobal('fetch', fetchMock);
    const repository = repositoryWithToken();

    const page = await repository.findMedicalTerms({
      pageNumber: 2,
      pageSize: 20,
      keyword: 'infarction',
      departmentCode: departmentCode('cardiovascular_medicine'),
      enabled: true,
    });

    expect(page.totalElements).toBe(6088);
    expect(page.items[0]).toMatchObject({
      id: 1001,
      englishTerm: 'myocardial infarction',
      departmentCount: 2,
    });
    const [requestUrl, init] = fetchMock.mock.calls[0] ?? [];
    expect(String(requestUrl)).toContain(
      '/api/v1/admin/medical-catalog/terms?pageNumber=2&pageSize=20',
    );
    expect(String(requestUrl)).toContain('keyword=infarction');
    expect(String(requestUrl)).toContain(
      'departmentCode=cardiovascular_medicine',
    );
    expect(new Headers(init?.headers).get('Authorization')).toBe(
      'Bearer admin-access-token',
    );
  });

  it('maps the existing Java department page contract', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn<typeof fetch>().mockResolvedValue(
        Response.json({
          code: 'SUCCESS',
          message: 'OK',
          data: {
            items: [
              {
                departmentCode: 'cardiovascular_medicine',
                chineseName: '心血管内科',
                englishName: 'Cardiovascular Medicine',
                displayOrder: 1,
                enabled: true,
                canonicalTermCount: 300,
                contextCount: 300,
                createdAt: '2026-08-18T10:00:00',
                updatedAt: '2026-08-18T11:00:00',
              },
            ],
            pageNumber: 1,
            pageSize: 100,
            totalElements: 34,
            totalPages: 1,
          },
          timestamp: SUCCESS_TIMESTAMP,
        }),
      ),
    );

    const page = await repositoryWithToken().findMedicalDepartments({
      pageNumber: 1,
      pageSize: 100,
      enabled: true,
    });

    expect(page.totalElements).toBe(34);
    expect(page.items[0]).toMatchObject({
      code: 'cardiovascular_medicine',
      chineseName: '心血管内科',
      canonicalTermCount: 300,
    });
  });

  it('maps every canonical, speech-profile, and clinical-context detail field', async () => {
    const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(
      Response.json({
        code: 'SUCCESS',
        message: 'OK',
        data: {
          termId: 1001,
          englishTerm: 'myocardial infarction',
          normalizedEnglish: 'myocardial infarction',
          enabled: true,
          deleted: false,
          speechText: 'myocardial infarction',
          speechProfileSource: 'ADMIN_WORKFLOW',
          speechProfileRevision: 2,
          speechProfileCreatedAt: '2026-08-18T09:00:00',
          speechProfileUpdatedAt: '2026-08-18T11:00:00',
          contextCount: 1,
          departmentCount: 1,
          departmentCodes: ['cardiovascular_medicine'],
          contexts: [
            {
              contextId: 2001,
              termId: 1001,
              departmentCode: 'cardiovascular_medicine',
              departmentChineseName: '心血管内科',
              departmentEnglishName: 'Cardiovascular Medicine',
              englishTerm: 'myocardial infarction',
              abbreviation: 'MI',
              chineseTranslation: '心肌梗死',
              chineseDefinition: '冠状动脉供血中断导致的心肌坏死。',
              medicalSystem: '循环系统',
              termTypeCode: 'DIAGNOSIS',
              differentiation: '需与心绞痛进行临床鉴别。',
              clinicalExample: 'The ECG indicated an acute myocardial infarction.',
              clinicalExampleTranslation: '心电图提示急性心肌梗死。',
              keyPoints: 'Urgent reperfusion assessment is required.',
              clinicalTip: 'Assess symptom onset before selecting reperfusion strategy.',
              sourceReference: 'Curated clinical terminology',
              pronunciation: '/ˌmaɪoʊˈkɑːrdiəl ɪnˈfɑːrkʃən/',
              difficultyCode: 'clinical',
              compoundTerm: true,
              enabled: true,
              deleted: false,
              createdAt: '2026-08-18T10:00:00',
              updatedAt: '2026-08-18T11:00:00',
            },
          ],
          createdAt: '2026-08-18T10:00:00',
          updatedAt: '2026-08-18T11:00:00',
        },
        timestamp: SUCCESS_TIMESTAMP,
      }),
    );
    vi.stubGlobal('fetch', fetchMock);

    const detail = await repositoryWithToken().findMedicalTermDetail(medicalTermId(1001));

    expect(detail.speechProfileSource).toBe('ADMIN_WORKFLOW');
    expect(detail.contexts[0]).toMatchObject({
      departmentChineseName: '心血管内科',
      clinicalExampleTranslation: '心电图提示急性心肌梗死。',
      pronunciation: '/ˌmaɪoʊˈkɑːrdiəl ɪnˈfɑːrkʃən/',
    });
    expect(String(fetchMock.mock.calls[0]?.[0])).toContain(
      '/api/v1/admin/medical-catalog/terms/1001',
    );
  });

  it('classifies expired administration sessions without exposing tokens', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn<typeof fetch>().mockResolvedValue(
        Response.json(
          {
            code: 'TOKEN_EXPIRED',
            message: 'Authorization token has expired.',
            data: null,
            timestamp: SUCCESS_TIMESTAMP,
          },
          { status: 401 },
        ),
      ),
    );

    await expect(
      repositoryWithToken().findMedicalTerms({ pageNumber: 1, pageSize: 20 }),
    ).rejects.toMatchObject({
      kind: 'AUTHENTICATION',
      code: 'TOKEN_EXPIRED',
    });
  });

  it('reactivates a canonical term through the dedicated status endpoint', async () => {
    const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(
      Response.json({
        code: 'SUCCESS',
        message: 'Canonical medical term activated.',
        data: null,
        timestamp: SUCCESS_TIMESTAMP,
      }),
    );
    vi.stubGlobal('fetch', fetchMock);

    await repositoryWithToken().activateMedicalTerm(medicalTermId(1001));

    const [requestUrl, init] = fetchMock.mock.calls[0] ?? [];
    expect(String(requestUrl)).toContain(
      '/api/v1/admin/medical-catalog/terms/1001/activation',
    );
    expect(init?.method).toBe('PUT');
  });

  it('classifies non-contract gateway errors by HTTP status', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn<typeof fetch>().mockResolvedValue(
        Response.json(
          {
            timestamp: SUCCESS_TIMESTAMP,
            path: '/api/v1/admin/medical-catalog/terms',
            status: 404,
            error: 'Not Found',
          },
          { status: 404 },
        ),
      ),
    );

    await expect(
      repositoryWithToken().findMedicalTerms({ pageNumber: 1, pageSize: 20 }),
    ).rejects.toMatchObject({
      kind: 'REMOTE',
      code: 'HTTP_404',
      message: '管理接口请求失败（HTTP 404）。',
    });
  });
});

function repositoryWithToken(): AdminMedicalCatalogHttpRepository {
  return new AdminMedicalCatalogHttpRepository(
    new FetchHttpClient('', () => 'Bearer admin-access-token', 5_000),
  );
}
