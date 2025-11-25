export type OrderStatus = "ORDEN_TOMADA" | "PREPARANDO" | "PARA_RETIRAR" | "ENTREGADO" | "CANCELADO"; 

export interface Order { 
  id: number; 
  clientId: number; 
  menuQuantities?: Record<number, number>; 
  price: number; 
  status: OrderStatus; 
  estimatedReadyTime?: string;
  timeOrdered?: string;
  timeDelivered?: string;
  paymentMethod: "CASH" | "CARD";
}

export function getOrderStatusLabel(status: OrderStatus | string | undefined): string {
  switch (status) {
    case "ORDEN_TOMADA":
      return "Orden tomada";
    case "PREPARANDO":
      return "Preparando";
    case "PARA_RETIRAR":
      return "Para retirar";
    case "ENTREGADO":
      return "Entregado";
    case "CANCELADO":
      return "Cancelado";
    default:
      return status ?? "-";
  }
}