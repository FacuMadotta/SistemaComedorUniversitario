import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useAllOrders, useUpdateOrderStatus } from "@/services/orderService";
import { useMenuList } from "@/services/menuService";
import { OrderStatus } from "@/models/Order";

export default function AllOrders() {
  const queryClient = useQueryClient();
  const { data: orders, isLoading, error } = useAllOrders();
  const { data: menus } = useMenuList();
  const updateStatus = useUpdateOrderStatus();

  const [updatingId, setUpdatingId] = useState<number | null>(null);
  const [expandedOrderId, setExpandedOrderId] = useState<number | null>(null);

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

  const getMenuName = (id: number) => {
    const menu = menus?.find((m) => m.id === id);
    return menu ? menu.name : `Menu ${id}`;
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
                      onChange={e => handleStatusChange(order.id, e.target.value as OrderStatus)}>
                {order.status !== "PREPARANDO" && order.status !== "PARA_RETIRAR" && (
                    <option value="ORDEN_TOMADA">ORDEN TOMADA</option>
                  )}
                  {order.status !== "PARA_RETIRAR" && (
                    <option value="PREPARANDO">PREPARANDO</option>
                  )}
                    <option value="PARA_RETIRAR">PARA RETIRAR</option>
                    <option value="ENTREGADO">ENTREGADO</option>
                  </select>
                )}
                {updatingId === order.id && <span>Actualizando...</span>}

                <div style={{ marginTop: "0.5rem" }}>
                  <button
                    onClick={() =>
                      setExpandedOrderId(
                        expandedOrderId === order.id ? null : order.id
                      )
                    }
                    style={{
                      background: "#007bff",
                      color: "white",
                      border: "none",
                      borderRadius: "6px",
                      padding: "4px 10px",
                      cursor: "pointer",
                    }}
                  >
                    {expandedOrderId === order.id ? "Ocultar Detalle" : "Ver Detalle"}
                  </button>
                </div>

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
                      transition:
                        "background-color 0.2s ease-in-out, color 0.2s ease-in-out",
                    }}
                  >
                    <u>Detalle del pedido:</u>
                    <ul style={{ marginTop: "6px" }}>
                      {Object.entries(order.menuQuantities).map(([menuId, qty]) => (
                        <li key={menuId}>
                          {getMenuName(Number(menuId))} × {qty}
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
