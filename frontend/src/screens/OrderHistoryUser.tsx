import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useClientOrders } from "@/services/orderService";

export default function OrderHistoryReadOnly() {
  const clientId = 1; // hardcodeado
  const { data: orders, isLoading, error } = useClientOrders(clientId);

  if (isLoading) return <p>Cargando historial...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar el historial.</p>;

  const ordersList = (orders || []).sort((a, b) => a.id - b.id);

  return (
    <CommonLayout>
    <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
      <h1>Historial de Pedidos</h1>
      {ordersList.length === 0 ? (
        <p>No hay pedidos</p>
      ) : (
        <ul>
          {ordersList.map(order => (
            <li key={order.id} style={{ marginBottom: "1rem" }}>
              Pedido #{order.id} - Total: ${order.price} - Estado: {order.status}
            </li>
          ))}
        </ul>
      )}
    </div>
    </CommonLayout>
  );
}
