import { useMutation, useQuery } from "@tanstack/react-query";

import { BASE_API_URL } from "@/config/app-query-client";
import { Menu, Ingredient } from "../models/Menu";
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

export function useIngredientList() {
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
  });
}

export function useIngredientCreate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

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
  });
}

