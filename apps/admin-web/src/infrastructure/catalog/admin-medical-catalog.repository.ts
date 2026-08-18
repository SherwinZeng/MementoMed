import {
  apiEnvelopeSchema,
  emptyDataSchema,
  medicalDepartmentSchema,
  medicalDepartmentPageSchema,
  medicalTermContextSchema,
  medicalTermPageSchema,
  medicalTermDetailSchema,
  type MedicalDepartmentPageDto,
  type MedicalDepartmentDto,
  type MedicalTermPageDto,
  type MedicalTermContextDto,
  type MedicalTermDetailDto,
} from './admin-medical-catalog.schemas';
import type { DeepReadonly } from '@/core/types/type-toolkit';
import type {
  MedicalDepartmentQuery,
  MedicalTermQuery,
} from '@/domain/catalog/entities/catalog-query';
import type { MedicalDepartment } from '@/domain/catalog/entities/medical-department';
import type { MedicalDepartmentDraft } from '@/domain/catalog/entities/medical-department';
import {
  departmentCode,
  medicalTermContextId,
  medicalTermId,
  type MedicalTerm,
  type MedicalTermContext,
  type MedicalTermContextDraft,
  type MedicalTermContextId,
  type MedicalTermDetail,
  type MedicalTermDraft,
  type MedicalTermId,
} from '@/domain/catalog/entities/medical-term';
import type { MedicalCatalogRepository } from '@/domain/catalog/repositories/medical-catalog.repository';
import type { Page } from '@/domain/shared/pagination';
import { ApiError } from '@/infrastructure/http/api-error';
import type { HttpClient } from '@/infrastructure/http/http-client';

interface MedicalTermApiQuery {
  readonly pageNumber: number;
  readonly pageSize: number;
  readonly keyword?: string;
  readonly departmentCode?: string;
  readonly enabled?: boolean;
}

interface MedicalDepartmentApiQuery {
  readonly pageNumber: number;
  readonly pageSize: number;
  readonly keyword?: string;
  readonly enabled?: boolean;
}

/**
 * Adapts the memento-admin REST contract to the canonical medical catalog domain.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class AdminMedicalCatalogHttpRepository
  implements MedicalCatalogRepository
{
  public constructor(private readonly httpClient: HttpClient) {}

  public async findMedicalTerms(
    query: MedicalTermQuery,
  ): Promise<Page<MedicalTerm>> {
    const envelope = await this.httpClient.get(
      '/api/v1/admin/medical-catalog/terms',
      this.termQuery(query),
      apiEnvelopeSchema(medicalTermPageSchema),
    );
    const data = this.requireSuccess(envelope);
    return this.mapPage(data, (item) => ({
      id: medicalTermId(item.termId),
      englishTerm: item.englishTerm,
      normalizedEnglish: item.normalizedEnglish,
      speechText: item.speechText,
      enabled: item.enabled,
      contextCount: item.contextCount,
      departmentCount: item.departmentCount,
      departmentCodes: item.departmentCodes.map(departmentCode),
      createdAt: item.createdAt,
      updatedAt: item.updatedAt,
    }));
  }

  public async findMedicalTermDetail(
    termId: MedicalTermId,
  ): Promise<MedicalTermDetail> {
    const envelope = await this.httpClient.get(
      `/api/v1/admin/medical-catalog/terms/${termId}`,
      {},
      apiEnvelopeSchema(medicalTermDetailSchema),
    );
    const item: MedicalTermDetailDto = this.requireSuccess(envelope);
    return this.mapTermDetail(item);
  }

  public async createMedicalTerm(
    draft: MedicalTermDraft,
  ): Promise<MedicalTermDetail> {
    const envelope = await this.httpClient.post(
      '/api/v1/admin/medical-catalog/terms',
      draft,
      apiEnvelopeSchema(medicalTermDetailSchema),
    );
    return this.mapTermDetail(this.requireSuccess(envelope));
  }

  public async updateMedicalTerm(
    termId: MedicalTermId,
    draft: MedicalTermDraft,
  ): Promise<MedicalTermDetail> {
    const envelope = await this.httpClient.put(
      `/api/v1/admin/medical-catalog/terms/${termId}`,
      draft,
      apiEnvelopeSchema(medicalTermDetailSchema),
    );
    return this.mapTermDetail(this.requireSuccess(envelope));
  }

  public async deactivateMedicalTerm(termId: MedicalTermId): Promise<void> {
    const envelope = await this.httpClient.delete(
      `/api/v1/admin/medical-catalog/terms/${termId}`,
      apiEnvelopeSchema(emptyDataSchema),
    );
    this.requireVoidSuccess(envelope);
  }

  public async activateMedicalTerm(termId: MedicalTermId): Promise<void> {
    const envelope = await this.httpClient.put(
      `/api/v1/admin/medical-catalog/terms/${termId}/activation`,
      {},
      apiEnvelopeSchema(emptyDataSchema),
    );
    this.requireVoidSuccess(envelope);
  }

  public async createMedicalTermContext(
    draft: MedicalTermContextDraft,
  ): Promise<MedicalTermContext> {
    const envelope = await this.httpClient.post(
      `/api/v1/admin/medical-catalog/terms/${draft.termId}/contexts`,
      draft,
      apiEnvelopeSchema(medicalTermContextSchema),
    );
    return this.mapContext(this.requireSuccess(envelope));
  }

  public async updateMedicalTermContext(
    contextId: MedicalTermContextId,
    draft: MedicalTermContextDraft,
  ): Promise<MedicalTermContext> {
    const envelope = await this.httpClient.put(
      `/api/v1/admin/medical-catalog/contexts/${contextId}`,
      draft,
      apiEnvelopeSchema(medicalTermContextSchema),
    );
    return this.mapContext(this.requireSuccess(envelope));
  }

  public async deactivateMedicalTermContext(
    contextId: MedicalTermContextId,
  ): Promise<void> {
    const envelope = await this.httpClient.delete(
      `/api/v1/admin/medical-catalog/contexts/${contextId}`,
      apiEnvelopeSchema(emptyDataSchema),
    );
    this.requireVoidSuccess(envelope);
  }

  public async activateMedicalTermContext(
    contextId: MedicalTermContextId,
  ): Promise<void> {
    const envelope = await this.httpClient.put(
      `/api/v1/admin/medical-catalog/contexts/${contextId}/activation`,
      {},
      apiEnvelopeSchema(emptyDataSchema),
    );
    this.requireVoidSuccess(envelope);
  }

  public async createMedicalDepartment(
    draft: MedicalDepartmentDraft,
  ): Promise<MedicalDepartment> {
    const envelope = await this.httpClient.post(
      '/api/v1/admin/medical-catalog/departments',
      this.departmentBody(draft),
      apiEnvelopeSchema(medicalDepartmentSchema),
    );
    return this.mapDepartment(this.requireSuccess(envelope));
  }

  public async updateMedicalDepartment(
    code: ReturnType<typeof departmentCode>,
    draft: MedicalDepartmentDraft,
  ): Promise<MedicalDepartment> {
    const envelope = await this.httpClient.put(
      `/api/v1/admin/medical-catalog/departments/${code}`,
      this.departmentBody(draft),
      apiEnvelopeSchema(medicalDepartmentSchema),
    );
    return this.mapDepartment(this.requireSuccess(envelope));
  }

  public async deactivateMedicalDepartment(
    code: ReturnType<typeof departmentCode>,
  ): Promise<void> {
    const envelope = await this.httpClient.delete(
      `/api/v1/admin/medical-catalog/departments/${code}`,
      apiEnvelopeSchema(emptyDataSchema),
    );
    this.requireVoidSuccess(envelope);
  }

  public async activateMedicalDepartment(
    code: ReturnType<typeof departmentCode>,
  ): Promise<void> {
    const envelope = await this.httpClient.put(
      `/api/v1/admin/medical-catalog/departments/${code}/activation`,
      {},
      apiEnvelopeSchema(emptyDataSchema),
    );
    this.requireVoidSuccess(envelope);
  }

  private mapTermDetail(item: MedicalTermDetailDto): MedicalTermDetail {
    return {
      id: medicalTermId(item.termId),
      englishTerm: item.englishTerm,
      normalizedEnglish: item.normalizedEnglish,
      speechText: item.speechText,
      enabled: item.enabled,
      deleted: item.deleted,
      contextCount: item.contextCount,
      departmentCount: item.departmentCount,
      departmentCodes: item.departmentCodes.map(departmentCode),
      speechProfileSource: item.speechProfileSource,
      speechProfileRevision: item.speechProfileRevision,
      speechProfileCreatedAt: item.speechProfileCreatedAt,
      speechProfileUpdatedAt: item.speechProfileUpdatedAt,
      contexts: item.contexts.map((context) => this.mapContext(context)),
      createdAt: item.createdAt,
      updatedAt: item.updatedAt,
    };
  }

  public async findMedicalDepartments(
    query: MedicalDepartmentQuery,
  ): Promise<Page<MedicalDepartment>> {
    const envelope = await this.httpClient.get(
      '/api/v1/admin/medical-catalog/departments',
      this.departmentQuery(query),
      apiEnvelopeSchema(medicalDepartmentPageSchema),
    );
    const data = this.requireSuccess(envelope);
    return this.mapPage(data, (item) => this.mapDepartment(item));
  }

  private mapContext(context: MedicalTermContextDto): MedicalTermContext {
    return {
      id: medicalTermContextId(context.contextId),
      termId: medicalTermId(context.termId),
      departmentCode: departmentCode(context.departmentCode),
      departmentChineseName: context.departmentChineseName,
      departmentEnglishName: context.departmentEnglishName,
      englishTerm: context.englishTerm,
      abbreviation: context.abbreviation,
      chineseTranslation: context.chineseTranslation,
      chineseDefinition: context.chineseDefinition,
      medicalSystem: context.medicalSystem,
      termTypeCode: context.termTypeCode,
      differentiation: context.differentiation,
      clinicalExample: context.clinicalExample,
      clinicalExampleTranslation: context.clinicalExampleTranslation,
      keyPoints: context.keyPoints,
      clinicalTip: context.clinicalTip,
      sourceReference: context.sourceReference,
      pronunciation: context.pronunciation,
      difficultyCode: context.difficultyCode,
      compoundTerm: context.compoundTerm,
      enabled: context.enabled,
      deleted: context.deleted,
      createdAt: context.createdAt,
      updatedAt: context.updatedAt,
    };
  }

  private mapDepartment(item: MedicalDepartmentDto): MedicalDepartment {
    return {
      code: departmentCode(item.departmentCode),
      chineseName: item.chineseName,
      englishName: item.englishName,
      displayOrder: item.displayOrder,
      enabled: item.enabled,
      canonicalTermCount: item.canonicalTermCount,
      contextCount: item.contextCount,
      createdAt: item.createdAt,
      updatedAt: item.updatedAt,
    };
  }

  private departmentBody(draft: MedicalDepartmentDraft) {
    return {
      departmentCode: draft.code,
      chineseName: draft.chineseName,
      englishName: draft.englishName,
      displayOrder: draft.displayOrder,
      enabled: draft.enabled,
    };
  }

  private termQuery(query: MedicalTermQuery): MedicalTermApiQuery {
    return {
      pageNumber: query.pageNumber,
      pageSize: query.pageSize,
      ...(query.keyword ? { keyword: query.keyword.trim() } : {}),
      ...(query.departmentCode
        ? { departmentCode: query.departmentCode }
        : {}),
      ...(query.enabled === undefined ? {} : { enabled: query.enabled }),
    };
  }

  private departmentQuery(
    query: MedicalDepartmentQuery,
  ): MedicalDepartmentApiQuery {
    return {
      pageNumber: query.pageNumber,
      pageSize: query.pageSize,
      ...(query.keyword ? { keyword: query.keyword.trim() } : {}),
      ...(query.enabled === undefined ? {} : { enabled: query.enabled }),
    };
  }

  private requireSuccess<Data>(envelope: {
    readonly code: string;
    readonly message: string;
    readonly data: Data | null;
  }): Data {
    if (envelope.code === 'SUCCESS' && envelope.data !== null) {
      return envelope.data;
    }
    const kind =
      envelope.code.includes('AUTHENTICATION') ||
      envelope.code.startsWith('TOKEN_') ||
      envelope.code === 'SESSION_REVOKED'
        ? 'AUTHENTICATION'
        : envelope.code.includes('ACCESS_DENIED')
          ? 'AUTHORIZATION'
          : 'REMOTE';
    throw new ApiError(kind, envelope.code, envelope.message);
  }

  private requireVoidSuccess(envelope: {
    readonly code: string;
    readonly message: string;
    readonly data: null;
  }): void {
    if (envelope.code !== 'SUCCESS') {
      this.requireSuccess(envelope);
    }
  }

  private mapPage<DtoPage extends MedicalTermPageDto | MedicalDepartmentPageDto, Item>(
    page: DtoPage,
    mapper: (item: DtoPage['items'][number]) => DeepReadonly<Item>,
  ): Page<Item> {
    return {
      items: page.items.map(mapper),
      pageNumber: page.pageNumber,
      pageSize: page.pageSize,
      totalElements: page.totalElements,
      totalPages: page.totalPages,
    };
  }
}
