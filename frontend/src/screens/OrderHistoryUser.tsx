import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useClientOrders } from "@/services/orderService";
import { useUserInfo } from "@/services/AuthUtils";
import { useState } from "react";
import { useDeleteOrder } from "@/services/orderService";
import { useMenuList } from "@/services/menuService";
import { getOrderStatusLabel } from "@/models/Order";
import { useQueryClient } from "@tanstack/react-query";

export default function OrderHistoryReadOnly() {
  const userInfo = useUserInfo();
  const clientId = userInfo?.id;
  const queryClient = useQueryClient();
  const { data: orders, isLoading, error } = useClientOrders(clientId ?? 0);
  const { data: menus } = useMenuList();

  const [statusFilter, setStatusFilter] = useState<string>("");
  const [startDate, setStartDate] = useState<string>("");
  const [endDate, setEndDate] = useState<string>("");
  const { mutate: deleteOrder } = useDeleteOrder();
  const [expandedOrderId, setExpandedOrderId] = useState<number | null>(null);

  if (isLoading) return <p>Cargando historial...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar el historial.</p>;

  const ordersList = (orders || []).sort((a, b) => a.id - b.id);

  const filteredOrders = ordersList.filter((order) => {
    const matchesStatus = statusFilter ? order.status === statusFilter : true;
    const orderDate = order.timeOrdered ? new Date(order.timeOrdered) : null;

    const matchesStart = startDate ? orderDate && orderDate >= new Date(startDate) : true;
    const matchesEnd = endDate ? orderDate && orderDate <= new Date(endDate + "T23:59:59") : true;

    return matchesStatus && matchesStart && matchesEnd;
  });

  const handleDelete = (orderId: number) => {
    if (!confirm('¿Confirma borrar el pedido?')) return;
    deleteOrder(orderId, {
      onSuccess: () => queryClient.invalidateQueries({ queryKey: ["orders", clientId ?? 0] }),
      onError: () => alert('No se pudo borrar el pedido'),
    });
  }

  const getMenuName = (menuId: number, order: any) => {
    if (order.menuNames && order.menuNames[menuId]) {
        return order.menuNames[menuId];
    }
    return menus?.find((m) => m.id === menuId)?.name ?? `Menú #${menuId} (Eliminado)`;
  }

  return (
    <CommonLayout>
      <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
        <h1>Historial de Pedidos</h1>
        <div style={{ marginBottom: "1rem", display: "flex", flexWrap: "wrap", gap: "1rem" }}>
          <div>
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
              <option value="CANCELADO">Cancelado</option>
            </select>
          </div>

          <div>
            <label>Desde: </label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
            />
          </div>

          <div>
            <label>Hasta: </label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
            />
          </div>
        </div>

        {filteredOrders.length === 0 ? (
          <p>No hay pedidos que coincidan con el filtro</p>
        ) : (
          <ul>
            {filteredOrders.map((order) => (
              <li key={order.id} style={{ marginBottom: "1rem" }}>
                <strong>Pedido #{order.id}</strong> — Total: ${order.price} —{" "}
                Estado: {getOrderStatusLabel(order.status)}
                 <br />
                 Realizado: {order.timeOrdered ? new Date(order.timeOrdered).toLocaleString([], {
                  day: '2-digit',
                  month: '2-digit',
                  year: 'numeric',
                  hour: '2-digit',
                  minute: '2-digit',
                }) : "—"}
                <br />
                {order.status === "ENTREGADO" ? (
                    <>
                      Horario de entrega:{" "}
                      {order.timeDelivered
                        ? new Date(order.timeDelivered).toLocaleString([], {
                            day: "2-digit",
                            month: "2-digit",
                            year: "numeric",
                            hour: "2-digit",
                            minute: "2-digit",
                          })
                        : "El pedido todavía no fue entregado"}
                    </>
                  ) : (
                    <>
                      Horario estimado de entrega:{" "}
                      {order.estimatedReadyTime
                        ? new Date(order.estimatedReadyTime).toLocaleString([], {
                            day: "2-digit",
                            month: "2-digit",
                            year: "numeric",
                            hour: "2-digit",
                            minute: "2-digit",
                          })
                        : "Calculando..."}
                    </>
                  )}

                <button
                  onClick={() => handleDelete(order.id)}
                  disabled={["PREPARANDO", "PARA_RETIRAR", "ENTREGADO", "CANCELADO"].includes(order.status)}
                  style={{ marginLeft: '12px' }}
                >
                  Cancelar
                </button>
                <button
                    onClick={() =>
                      setExpandedOrderId(expandedOrderId === order.id ? null : order.id)
                    }
                    style={{ marginLeft: "12px" }}
                  >
                    {expandedOrderId === order.id ? "Ocultar Detalle" : "Ver Detalle"}
                  </button>

                  {expandedOrderId === order.id && order.menuQuantities && (
                    <div
                    style={{
                      marginTop: "8px",
                      padding: "10px 12px",
                      borderRadius: "10px",
                      backgroundColor:
                        window.matchMedia("(prefers-color-scheme: dark)").matches
                          ? "#222" 
                          : "#f0f0f0", 
                      color:
                        window.matchMedia("(prefers-color-scheme: dark)").matches
                          ? "#fff" 
                          : "#000", 
                      transition: "background-color 0.2s ease-in-out, color 0.2s ease-in-out",
                    }}
                    >
                      <u>Detalle del pedido:</u>
                      <ul>
                        {Object.entries(order.menuQuantities).map(([menuId, qty]) => (
                          <li key={menuId}>
                            {getMenuName(Number(menuId), order)} × {qty}
                          </li>
                        ))}
                      </ul>
                    </div>
                  )}
              </li>

            ))}
          </ul>
        )}
      </div>
    </CommonLayout>
  );
}