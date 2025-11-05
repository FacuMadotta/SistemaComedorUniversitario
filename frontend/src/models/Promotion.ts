import { z } from "zod";

export const PromotionTypeSchema = z.enum(["2x1", "porcentaje", "porcentaje_producto"]);

export const PromotionProductSchema = z.object({
  id: z.number(),
  name: z.string(),
});

export const PromotionSchema = z.object({
  id: z.number(),
  name: z.string(),
  description: z.string().optional(),
  type: PromotionTypeSchema.optional(),
  start_date: z.string(),
  end_date: z.string(),
  active: z.boolean(),
  products: PromotionProductSchema.array().optional(),
});

export type Promotion = z.infer<typeof PromotionSchema>;

export const PromotionConditionCreateSchema = z.object({
  promotion_id: z.number().nullable().optional(),
  condition_type: z.string(),
  condition_value: z.string().nullable().optional(),
  amount: z.number().nullable().optional(),
  week_day: z.number().nullable().optional(),
});

export const PromotionBenefitCreateSchema = z.object({
  promotion_id: z.number().nullable().optional(),
  benefit_type: z.string(),
  value: z.number(),
  target_product_id: z.number().nullable().optional(),
});

export const PromotionCreateRequestSchema = z.object({
  name: z.string().min(1),
  description: z.string().min(0).optional(),
  start_date: z.string(),
  end_date: z.string(),
  active: z.boolean(),
  conditions: PromotionConditionCreateSchema.array().optional(),
  benefits: PromotionBenefitCreateSchema.optional(),
});

export type PromotionCreateRequest = z.infer<typeof PromotionCreateRequestSchema>;

export const PromotionUpdateRequestSchema = z.object({
  name: z.string().min(1).optional(),
  description: z.string().min(0).optional().nullable(),
  start_date: z.string().optional().nullable(),
  end_date: z.string().optional().nullable(),
  active: z.boolean().optional().nullable(),
  conditions: PromotionConditionCreateSchema.array().optional().nullable(),
  benefits: PromotionBenefitCreateSchema.optional().nullable(),
});

export type PromotionUpdateRequest = z.infer<typeof PromotionUpdateRequestSchema>;
