import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useClientOrders, useUpdateOrderStatus } from "@/services/orderService";
import { OrderStatus } from "@/models/Order";

export default function OrderHistory() {
  const queryClient = useQueryClient();

  const clientId = 1; // Por ahora hardcodeado

  const { data: orders, isLoading, error } = useClientOrders(clientId);
  const updateStatus = useUpdateOrderStatus();

  const [updatingId, setUpdatingId] = useState<number | null>(null);

  if (isLoading) return <p>Cargando historial...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar el historial.</p>;

  const ordersList = orders || [];

  const editableOrders = ordersList
    .filter(order => order.status !== "ENTREGADO")
    .sort((a, b) => a.id - b.id);

  const handleStatusChange = (orderId: number, newStatus: OrderStatus) => {
    setUpdatingId(orderId);
    updateStatus.mutate(
      { orderId, status: newStatus },
      {
        onSuccess: () => {
          queryClient.invalidateQueries({ queryKey: ["orders", clientId] });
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
        <h1>Historial de Pedidos </h1>
        {editableOrders.length === 0 ? (
          <p>No hay pedidos pendientes</p>
        ) : (
          <ul>
            {editableOrders.map(order => (
              <li key={order.id} style={{ marginBottom: "1rem" }}>
                <strong>Pedido #{order.id}</strong> - Total: ${order.price} - Estado:{" "}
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
                {updatingId === order.id && <span> Actualizando...</span>}
              </li>
            ))}
          </ul>
        )}
      </div>
    </CommonLayout>
  );
}
