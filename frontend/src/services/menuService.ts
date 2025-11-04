import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

import { BASE_API_URL } from "@/config/app-query-client";
import { Menu, Ingredient, Stock } from "../models/Menu";
import { useAccessTokenGetter, useHandleResponse } from "./TokenContext";

// ========== HOOKS DE MENU ==========

export function useMenuList() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["menus"],
    queryFn: async (): Promise<Menu[]> => {
      const response = await fetch(`${BASE_API_URL}/menu`, {
        method: "GET",
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, (json) => json as Menu[]);
    },
  });
}

export function useMenuCreate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useMutation({
    mutationFn: async (menu: Omit<Menu, "id">): Promise<Menu> => {
      const response = await fetch(`${BASE_API_URL}/menu`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(menu),
      });

      return handleResponse(response, (json) => json as Menu);
    },
  });
}

// ========== HOOKS DE INGREDIENTES ==========

export function useIngredientList(enabled: boolean = true) {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["ingredients"],
    queryFn: async (): Promise<Ingredient[]> => {
      const response = await fetch(`${BASE_API_URL}/ingredients`, {
        method: "GET",
        headers: {
          Accept: "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, (json) => json as Ingredient[]);
    },
    enabled,
  });
}

export function useIngredientCreate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (ingredient: Omit<Ingredient, "id">): Promise<Ingredient> => {
      const response = await fetch(`${BASE_API_URL}/ingredients`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(ingredient),
      });

      return handleResponse(response, (json) => json as Ingredient);
    },
    onSuccess: () => {
      // Invalidar ambas caches cuando se crea un ingrediente
      queryClient.invalidateQueries({ queryKey: ["ingredients"] });
      queryClient.invalidateQueries({ queryKey: ["menus"] });
    },
  });
}

export function useIngredientUpdate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ id, ingredient }: { id: number; ingredient: Omit<Ingredient, "id"> }): Promise<Ingredient> => {
      const response = await fetch(`${BASE_API_URL}/ingredients/${id}`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(ingredient),
      });

      return handleResponse(response, (json) => json as Ingredient);
    },
    onSuccess: () => {
      // Invalidar ambas caches cuando se actualiza un ingrediente
      queryClient.invalidateQueries({ queryKey: ["ingredients"] });
      queryClient.invalidateQueries({ queryKey: ["menus"] });
    },
  });
}

export function useMenuCreateWithIngredients() {
  const getAccessToken = useAccessTokenGetter();
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async (payload: { menu: Omit<Menu, "id">; ingredients: { ingredientId: number; quantityNeeded: number }[] }) => {
      console.log("🔗 Enviando request a:", `${BASE_API_URL}/menu/with-ingredients`);
      console.log("📦 Payload:", JSON.stringify(payload, null, 2));
      
      const response = await fetch(`${BASE_API_URL}/menu/with-ingredients`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify({
          menu: payload.menu,
          ingredients: payload.ingredients.map((i) => ({
            ingredientId: i.ingredientId,
            quantityNeeded: i.quantityNeeded,
          })),
        }),
      });

      console.log("📡 Response status:", response.status);
      console.log("📡 Response ok:", response.ok);
      console.log("📡 Response headers:", Object.fromEntries(response.headers.entries()));
      
      if (!response.ok) {
        const errorText = await response.text();
        console.error("❌ Error response text:", errorText);
        throw new Error(`Backend error ${response.status}: ${errorText}`);
      }
      
      const jsonData = await response.json();
      console.log("✅ Response JSON:", jsonData);
      
      return jsonData as { menu: Menu; ingredients: Stock[] };
    },
    onSuccess: () => {
      // Invalidar caches cuando se crea un menú con ingredientes
      queryClient.invalidateQueries({ queryKey: ["menus"] });
      queryClient.invalidateQueries({ queryKey: ["ingredients"] });
    },
  });
}

export function useMenuDelete() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  const qc = useQueryClient();

  return useMutation({
    mutationFn: async (id: number) => {
      const response = await fetch(`${BASE_API_URL}/menu/${id}`, {
        method: "DELETE",
        headers: {
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });

      return handleResponse(response, () => ({}));
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["menus"] });
      qc.invalidateQueries({ queryKey: ["ingredients"] });
    },
  });
}

