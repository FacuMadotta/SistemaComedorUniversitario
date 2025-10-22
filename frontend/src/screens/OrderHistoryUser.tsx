import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useClientOrders } from "@/services/orderService";
import { useUserInfo } from "@/services/AuthUtils";
import { useState } from "react";

export default function OrderHistoryReadOnly() {
  const userInfo = useUserInfo();
  const clientId = userInfo?.id;
  const { data: orders, isLoading, error } = useClientOrders(clientId ?? 0);

  const [statusFilter, setStatusFilter] = useState<string>("");

  if (isLoading) return <p>Cargando historial...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar el historial.</p>;

  const ordersList = (orders || []).sort((a, b) => a.id - b.id);

  const filteredOrders = statusFilter
    ? ordersList.filter((order) => order.status === statusFilter)
    : ordersList;

  return (
    <CommonLayout>
      <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
        <h1>Historial de Pedidos</h1>
        <div style={{ marginBottom: "1rem" }}>
          <label>Filtrar por estado: </label>
          <select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="">Todos</option>
            <option value="PREPARANDO">Preparando</option>
            <option value="ORDEN_TOMADA">Orden tomada</option>
            <option value="ENTREGADO">Entregado</option>
            <option value="PARA_RETIRAR">Para retirar</option>
          </select>
        </div>

        {filteredOrders.length === 0 ? (
          <p>No hay pedidos que coincidan con el filtro</p>
        ) : (
          <ul>
            {filteredOrders.map((order) => (
              <li key={order.id} style={{ marginBottom: "1rem" }}>
                <strong>Pedido #{order.id}</strong> — Total: ${order.price} —{" "}
                Estado: {order.status}
              </li>
            ))}
          </ul>
        )}
      </div>
    </CommonLayout>
  );
}
