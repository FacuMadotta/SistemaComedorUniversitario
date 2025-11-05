export type OrderStatus = "ORDEN_TOMADA" | "PREPARANDO" | "PARA_RETIRAR" | "ENTREGADO" | "CANCELADO"; 

export interface Order { 
  id: number; 
  clientId: number; 
  menus: Record<number, number>; 
  price: number; 
  status: OrderStatus; 
  estimatedReadyTime?: string;
  timeOrdered?: string;
}