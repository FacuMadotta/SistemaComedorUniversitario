import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { BASE_API_URL } from "@/config/app-query-client";
import { Promotion, PromotionSchema, PromotionCreateRequest, PromotionUpdateRequest, PromotionWithConditionSchema, PromotionWithCondition } from "@/models/Promotion";
import { useAccessTokenGetter, useHandleResponse } from "./TokenContext";

export function usePromotionList() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["promotions"],
    queryFn: async (): Promise<Promotion[]> => {
      const response = await fetch(`${BASE_API_URL}/promotions`, {
        method: "GET",
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, (json) => json as Promotion[]);
    },
  });
}

export function usePromotion(id: number | string) {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["promotion", id],
    queryFn: async (): Promise<PromotionWithCondition> => {
      const response = await fetch(`${BASE_API_URL}/promotions/${id}`, {
        method: "GET",
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, (json) => PromotionWithConditionSchema.parse(json));
    },
    enabled: !!id,
  });
}

export function usePromotionCreate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const qc = useQueryClient();

  return useMutation({
    mutationFn: async (payload: PromotionCreateRequest): Promise<Promotion> => {
      const bodyPayload: any = { ...payload, active: Boolean(payload.active) };
      if (bodyPayload.benefits && bodyPayload.benefits.value != null) {
        bodyPayload.benefits = { ...bodyPayload.benefits, value: Number(bodyPayload.benefits.value) };
      }

      console.log("Creating promotion with payload:", bodyPayload);

      const response = await fetch(`${BASE_API_URL}/promotions`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(bodyPayload),
      });

      return handleResponse(response, (json) => PromotionSchema.parse(json));
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ["promotions"] }),
  });
}

export function usePromotionUpdate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const qc = useQueryClient();

  return useMutation({
    mutationFn: async ({ id, payload }: { id: number; payload: PromotionCreateRequest }): Promise<Promotion> => {
      const bodyPayload: any = { ...payload, active: Boolean(payload.active) };
      if (bodyPayload.benefits && bodyPayload.benefits.value != null) {
        bodyPayload.benefits = { ...bodyPayload.benefits, value: Number(bodyPayload.benefits.value) };
      }

      const response = await fetch(`${BASE_API_URL}/promotions/${id}`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(bodyPayload),
      });

      return handleResponse(response, (json) => PromotionSchema.parse(json));
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ["promotions"] }),
  });
}

export function usePromotionDelete() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const qc = useQueryClient();

  return useMutation({
    mutationFn: async (id: number) => {
      const response = await fetch(`${BASE_API_URL}/promotions/${id}`, {
        method: "DELETE",
        headers: {
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, () => ({}));
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ["promotions"] }),
  });
}

export function useApplyPromotions() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  const mutation = useMutation({
    mutationFn: async (cart: {
      totalAmount: number;
      products: { productId: number; quantity: number; unitPrice: number }[];
    }) => {
      const response = await fetch(`${BASE_API_URL}/promotions/apply`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(cart),
      });

      return handleResponse(response, (json) => json as {
        discountAmount: number;
        appliedPromotion?: any | null;
      });
    },
  });

  return { apply: mutation.mutateAsync, ...mutation } as const;
}

export function useActivePromotions() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["promotions", "active"],
    queryFn: async (): Promise<Promotion[]> => {
      console.log("Fetching active promotions");
      const response = await fetch(`${BASE_API_URL}/promotions/active`, {
        method: "GET",
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, (json) => json as Promotion[]);
    },
  });
}

export function usePromotionInvolvedProductIds() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["promotions", "involved-product-ids"],
    queryFn: async (): Promise<number[]> => {
      const response = await fetch(`${BASE_API_URL}/promotions/involved-product-ids`, {
        method: "GET",
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, (json) => json as number[]);
    },
  });
}

export function useEditPromotion() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const qc = useQueryClient();

  return useMutation({
    mutationFn: async ({ id, payload }: { id: number; payload: PromotionUpdateRequest }): Promise<Promotion> => {
      const bodyPayload: any = { ...payload };
      if (bodyPayload.active !== undefined) bodyPayload.active = Boolean(bodyPayload.active);
      if (bodyPayload.benefits && bodyPayload.benefits.value != null) {
        bodyPayload.benefits = { ...bodyPayload.benefits, value: Number(bodyPayload.benefits.value) };
      }
      const response = await fetch(`${BASE_API_URL}/promotions/${id}`, {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(bodyPayload),
      });

      return handleResponse(response, (json) => PromotionSchema.parse(json));
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ["promotions"] }),
  });
}
