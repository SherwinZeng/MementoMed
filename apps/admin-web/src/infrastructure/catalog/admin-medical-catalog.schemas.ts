import { z } from 'zod';

const pageFields = {
  pageNumber: z.number().int().positive(),
  pageSize: z.number().int().positive().max(100),
  totalElements: z.number().int().nonnegative(),
  totalPages: z.number().int().nonnegative(),
};

export const emptyDataSchema = z.null();

export const medicalTermPageSchema = z.object({
  items: z.array(
    z.object({
      termId: z.number().int().positive(),
      englishTerm: z.string(),
      normalizedEnglish: z.string(),
      speechText: z.string(),
      enabled: z.boolean(),
      contextCount: z.number().int().nonnegative(),
      departmentCount: z.number().int().nonnegative(),
      departmentCodes: z.array(z.string()),
      createdAt: z.string(),
      updatedAt: z.string(),
    }),
  ),
  ...pageFields,
});

export const medicalTermContextSchema = z.object({
  contextId: z.number().int().positive(),
  termId: z.number().int().positive(),
  departmentCode: z.string(),
  departmentChineseName: z.string(),
  departmentEnglishName: z.string(),
  englishTerm: z.string(),
  abbreviation: z.string().nullable(),
  chineseTranslation: z.string(),
  chineseDefinition: z.string(),
  medicalSystem: z.string(),
  termTypeCode: z.string(),
  differentiation: z.string(),
  clinicalExample: z.string(),
  clinicalExampleTranslation: z.string(),
  keyPoints: z.string(),
  clinicalTip: z.string(),
  sourceReference: z.string(),
  pronunciation: z.string(),
  difficultyCode: z.string(),
  compoundTerm: z.boolean(),
  enabled: z.boolean(),
  deleted: z.boolean(),
  createdAt: z.string(),
  updatedAt: z.string(),
});

export const medicalTermDetailSchema = z.object({
  termId: z.number().int().positive(),
  englishTerm: z.string(),
  normalizedEnglish: z.string(),
  enabled: z.boolean(),
  deleted: z.boolean(),
  speechText: z.string(),
  speechProfileSource: z.string().nullable(),
  speechProfileRevision: z.number().int().positive().nullable(),
  speechProfileCreatedAt: z.string().nullable(),
  speechProfileUpdatedAt: z.string().nullable(),
  contextCount: z.number().int().nonnegative(),
  departmentCount: z.number().int().nonnegative(),
  departmentCodes: z.array(z.string()),
  contexts: z.array(medicalTermContextSchema),
  createdAt: z.string(),
  updatedAt: z.string(),
});

export const medicalDepartmentSchema = z.object({
  departmentCode: z.string(),
  chineseName: z.string(),
  englishName: z.string(),
  displayOrder: z.number().int().nonnegative(),
  enabled: z.boolean(),
  canonicalTermCount: z.number().int().nonnegative(),
  contextCount: z.number().int().nonnegative(),
  createdAt: z.string(),
  updatedAt: z.string(),
});

export const medicalDepartmentPageSchema = z.object({
  items: z.array(medicalDepartmentSchema),
  ...pageFields,
});

export function apiEnvelopeSchema<Schema extends z.ZodType>(data: Schema) {
  return z.object({
    code: z.string(),
    message: z.string(),
    data: data.nullable(),
    timestamp: z.string(),
  });
}

export type MedicalTermPageDto = z.infer<typeof medicalTermPageSchema>;
export type MedicalTermDetailDto = z.infer<typeof medicalTermDetailSchema>;
export type MedicalTermContextDto = z.infer<typeof medicalTermContextSchema>;
export type MedicalDepartmentDto = z.infer<typeof medicalDepartmentSchema>;
export type MedicalDepartmentPageDto = z.infer<
  typeof medicalDepartmentPageSchema
>;
