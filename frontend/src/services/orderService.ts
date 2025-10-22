import { useMutation, useQuery } from "@tanstack/react-query";
import { BASE_API_URL } from "@/config/app-query-client";
import { useAccessTokenGetter, useHandleResponse } from "./TokenContext";
import { Order } from "../models/Order";

export interface CreateOrderRequest {
  clientId: number;
  menuQuantities: Record<number, number>;
}

export interface UpdateOrderStatusRequest {
  status: "ORDEN_TOMADA" | "PREPARANDO" | "PARA_RETIRAR" | "ENTREGADO";
}

export function useOrderCreate() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useMutation({
    mutationFn: async (orderData: CreateOrderRequest): Promise<Order> => {
      const response = await fetch(`${BASE_API_URL}/order`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify(orderData),
      });
      return handleResponse(response, json => json as Order);
    },
  });
}


export function useClientOrders(clientId: number) {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["orders", clientId],
    queryFn: async (): Promise<Order[]> => {
      const response = await fetch(`${BASE_API_URL}/order/clients/${clientId}`, {
        headers: { Authorization: `Bearer ${await getAccessToken()}` },
      });
      return handleResponse(response, json => json as Order[]);
    },
  });
}

export function useUpdateOrderStatus() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useMutation({
    mutationFn: async ({ orderId, status }: { orderId: number; status: UpdateOrderStatusRequest["status"] }) => {
      const response = await fetch(`${BASE_API_URL}/order/${orderId}/status`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${await getAccessToken()}`,
        },
        body: JSON.stringify({ status }),
      });
      return handleResponse(response, json => json as Order);
    },
  });
}

export function useAllOrders() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useQuery({
    queryKey: ["allOrders"],
    queryFn: async (): Promise<Order[]> => {
      const response = await fetch(`${BASE_API_URL}/order`, {
        headers: { Authorization: `Bearer ${await getAccessToken()}` },
      });
      return handleResponse(response, json => json as Order[]);
    },
  });
}

export function useDeleteOrder() {
  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  return useMutation({
    mutationFn: async (orderId: number) => {
      const response = await fetch(`${BASE_API_URL}/order/${orderId}`, {
        method: "DELETE",
        headers: {
          Authorization: `Bearer ${await getAccessToken()}`,
        },
      });
      // Some DELETE endpoints return empty body; avoid forcing JSON parse on success
      if (response.ok) {
        return undefined;
      }
      return handleResponse(response, () => undefined);
    },
  });
}
