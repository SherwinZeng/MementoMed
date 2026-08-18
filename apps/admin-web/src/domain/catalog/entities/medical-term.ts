import type { Brand, DeepReadonly } from '@/core/types/type-toolkit';
import { unsafeBrand } from '@/core/types/type-toolkit';

export type MedicalTermId = Brand<number, 'MedicalTermId'>;
export type MedicalTermContextId = Brand<number, 'MedicalTermContextId'>;
export type DepartmentCode = Brand<string, 'DepartmentCode'>;

/**
 * Represents one globally deduplicated canonical medical term in administration queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface MedicalTerm {
  readonly id: MedicalTermId;
  readonly englishTerm: string;
  readonly normalizedEnglish: string;
  readonly speechText: string;
  readonly enabled: boolean;
  readonly contextCount: number;
  readonly departmentCount: number;
  readonly departmentCodes: readonly DepartmentCode[];
  readonly createdAt: string;
  readonly updatedAt: string;
}

export type ReadonlyMedicalTerm = DeepReadonly<MedicalTerm>;

/**
 * Represents every persisted clinical field for one department-specific medical term context.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface MedicalTermContext {
  readonly id: MedicalTermContextId;
  readonly termId: MedicalTermId;
  readonly departmentCode: DepartmentCode;
  readonly departmentChineseName: string;
  readonly departmentEnglishName: string;
  readonly englishTerm: string;
  readonly abbreviation: string | null;
  readonly chineseTranslation: string;
  readonly chineseDefinition: string;
  readonly medicalSystem: string;
  readonly termTypeCode: string;
  readonly differentiation: string;
  readonly clinicalExample: string;
  readonly clinicalExampleTranslation: string;
  readonly keyPoints: string;
  readonly clinicalTip: string;
  readonly sourceReference: string;
  readonly pronunciation: string;
  readonly difficultyCode: string;
  readonly compoundTerm: boolean;
  readonly enabled: boolean;
  readonly deleted: boolean;
  readonly createdAt: string;
  readonly updatedAt: string;
}

/**
 * Represents the complete canonical, speech-profile, and clinical-context administration detail.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface MedicalTermDetail extends MedicalTerm {
  readonly deleted: boolean;
  readonly speechProfileSource: string | null;
  readonly speechProfileRevision: number | null;
  readonly speechProfileCreatedAt: string | null;
  readonly speechProfileUpdatedAt: string | null;
  readonly contexts: readonly MedicalTermContext[];
}

export type ReadonlyMedicalTermDetail = DeepReadonly<MedicalTermDetail>;

export interface MedicalTermDraft {
  readonly englishTerm: string;
  readonly speechText: string;
  readonly enabled: boolean;
}

export interface MedicalTermContextDraft {
  readonly termId: MedicalTermId;
  readonly departmentCode: DepartmentCode;
  readonly englishTerm: string;
  readonly abbreviation: string | null;
  readonly chineseTranslation: string;
  readonly chineseDefinition: string;
  readonly medicalSystem: string;
  readonly termTypeCode: string;
  readonly differentiation: string;
  readonly clinicalExample: string;
  readonly clinicalExampleTranslation: string;
  readonly keyPoints: string;
  readonly clinicalTip: string;
  readonly sourceReference: string;
  readonly pronunciation: string;
  readonly difficultyCode: string;
  readonly compoundTerm: boolean;
  readonly enabled: boolean;
}

export function medicalTermId(value: number): MedicalTermId {
  if (!Number.isSafeInteger(value) || value <= 0) {
    throw new RangeError('Canonical medical term identifiers must be positive safe integers.');
  }
  return unsafeBrand<number, 'MedicalTermId'>(value);
}

export function medicalTermContextId(value: number): MedicalTermContextId {
  if (!Number.isSafeInteger(value) || value <= 0) {
    throw new RangeError('Medical term context identifiers must be positive safe integers.');
  }
  return unsafeBrand<number, 'MedicalTermContextId'>(value);
}

export function departmentCode(value: string): DepartmentCode {
  const normalized = value.trim();
  if (normalized.length === 0) {
    throw new TypeError('Medical department codes must not be blank.');
  }
  return unsafeBrand<string, 'DepartmentCode'>(normalized);
}
