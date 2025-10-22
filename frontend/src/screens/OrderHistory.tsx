import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useAllOrders, useUpdateOrderStatus } from "@/services/orderService";
import { OrderStatus } from "@/models/Order";

export default function AllOrders() {
  const queryClient = useQueryClient();
  const { data: orders, isLoading, error } = useAllOrders();
  const updateStatus = useUpdateOrderStatus();

  const [updatingId, setUpdatingId] = useState<number | null>(null);

  if (isLoading) return <p>Cargando pedidos...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los pedidos.</p>;

  const ordersList = (orders || []).filter(order => order.status !== "ENTREGADO" && order.status !== "CANCELADO")
                                    .sort((a, b) => a.id - b.id);

  const handleStatusChange = (orderId: number, newStatus: OrderStatus) => {
    setUpdatingId(orderId);
  
    updateStatus.mutate(
      { orderId, status: newStatus },
      {
        onSuccess: (updatedOrder) => {
          if (updatedOrder.status === "CANCELADO") {
            alert("El pedido fue cancelado automáticamente por falta de stock.");
          }
          queryClient.invalidateQueries({ queryKey: ["allOrders"] });
          setUpdatingId(null);
        },
        onError: () => {
          alert("Error al actualizar el estado");
          setUpdatingId(null);
        },
      }
    );
  };

  return (
    <CommonLayout>
      <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
        <h1>Pedidos Pendientes</h1>
        {ordersList.length === 0 ? (
          <p>No hay pedidos</p>
        ) : (
          <ul>
            {ordersList.map(order => (
              <li key={order.id} style={{ marginBottom: "1rem" }}>
                <strong>Pedido #{order.id}</strong> - Total: ${order.price} - Estado:{" "}
                {order.status === "ENTREGADO" ? (
                  <span style={{ color: "gray" }}>{order.status}</span>
                ) : (
                  <select
                    value={order.status}
                    disabled={updatingId === order.id}
                    onChange={e => handleStatusChange(order.id, e.target.value as OrderStatus)}
                  >
                    <option value="ORDEN_TOMADA">ORDEN TOMADA</option>
                    <option value="PREPARANDO">PREPARANDO</option>
                    <option value="PARA_RETIRAR">PARA RETIRAR</option>
                    <option value="ENTREGADO">ENTREGADO</option>
                  </select>
                )}
                {updatingId === order.id && <span>Actualizando...</span>}
              </li>
            ))}
          </ul>
        )}
      </div>
    </CommonLayout>
  );
}
