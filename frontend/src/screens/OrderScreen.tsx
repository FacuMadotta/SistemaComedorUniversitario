import { useEffect, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useMenuList } from "@/services/menuService";
import { useOrderCreate } from "@/services/orderService";
import { useApplyPromotions } from "@/services/promotionService";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useUserInfo } from "@/services/AuthUtils";

type CartItem = { id: number; quantity: number };

export default function CartScreen() {
  const CURRENT_CENTURY = 2000;
  const queryClient = useQueryClient();
  const { data: menus, isLoading, error } = useMenuList();
  const createOrder = useOrderCreate();

  const [cart, setCart] = useState<CartItem[]>([]);
  const [showPaymentForm, setShowPaymentForm] = useState(false);
  const [paymentData, setPaymentData] = useState({
    cardNumber: "",
    cvv: "",
    expiry: "",
    dni: "",
    firstName: "",
    lastName: "",
    direction: "",
    titular: ""
  });

  const [discount, setDiscount] = useState<number>(0);
  const [promotion, setPromotion] = useState<any | null>(null);
  const { apply } = useApplyPromotions();

  const userInfo = useUserInfo();
  const clientId = userInfo?.id;

  useEffect(() => {
    const savedCart = localStorage.getItem("cart");
    if (savedCart) setCart(JSON.parse(savedCart));
  }, []);

  useEffect(() => {
    if (!menus) return;
    setCart(prev => {
      const filtered = prev.filter(item => menus.some(m => m.id === item.id));
      if (filtered.length !== prev.length) localStorage.setItem("cart", JSON.stringify(filtered));
      return filtered;
    });
  }, [menus]);

  useEffect(() => {
    localStorage.setItem("cart", JSON.stringify(cart));
  }, [cart]);

    useEffect(() => {
    if (!menus?.length || cart.length === 0) {
      if (discount !== 0) setDiscount(0);
      if (promotion !== null) setPromotion(null);
      return;
    }

    const selectedMenus = menus.filter(menu => cart.some(item => item.id === menu.id));
    const total = selectedMenus.reduce((acc, menu) => {
      const item = cart.find(ci => ci.id === menu.id);
      return acc + (item ? menu.price * item.quantity : 0);
    }, 0);

    const cartDto = {
      totalAmount: total,
      products: selectedMenus.map((menu) => {
        const item = cart.find(ci => ci.id === menu.id)!;
        return {
          productId: menu.id,
          quantity: item.quantity,
          unitPrice: menu.price,
        };
      }),
    };

    apply(cartDto)
      .then((res) => {
        setDiscount(res.discountAmount ?? 0);
        setPromotion(res.appliedPromotion ?? null);
      })
      .catch((err) => {
        console.error("Error applying promotions:", err);
        setDiscount(0);
        setPromotion(null);
      });
  }, [cart, menus, apply]);

  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar el carrito.</p>;
  if (!clientId) return <p style={{ color: "red" }}>Usuario no identificado.</p>;

  const selectedMenus = menus?.filter(menu => cart.some(item => item.id === menu.id)) || [];

  const total = selectedMenus.reduce((acc, menu) => {
    const item = cart.find(ci => ci.id === menu.id);
    return acc + (item ? menu.price * item.quantity : 0);
  }, 0);

  const increaseQuantity = (id: number) => {
    setCart(prev => prev.map(item => item.id === id ? { ...item, quantity: item.quantity + 1 } : item));
  };

  const decreaseQuantity = (id: number) => {
    setCart(prev => prev
      .map(item => item.id === id ? { ...item, quantity: item.quantity - 1 } : item)
      .filter(item => item.quantity > 0)
    );
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setPaymentData(prev => ({
      ...prev,
      [e.target.name]: e.target.value
    }));
  };

  const handleCashPayment = () => {
    const menuQuantities: Record<number, number> = {};
    cart.forEach(item => {
      menuQuantities[item.id] = item.quantity;
    });

    createOrder.mutate(
      { clientId,
        menuQuantities,
        paymentMethod: "CASH"},
      {
        onSuccess: () => {
          alert("Pedido realizado (pago en efectivo) 💵");
          setCart([]);
          localStorage.removeItem("cart");
          queryClient.invalidateQueries({ queryKey: ["orders", clientId] });
          window.location.href = "/myorders";
        },
        onError: (error: Error) =>
          alert(`Error al crear el pedido: ${error.message}`)
      }
    );
  };


  const handleSubmitPayment = () => {
    const { cardNumber, cvv, expiry, dni, firstName, lastName, direction, titular } = paymentData;

    if (!cardNumber || !cvv || !expiry || !dni || !firstName || !lastName || !direction || !titular) {
      return alert("Completá todos los campos");
    }

    if (cardNumber.length !== 16) return alert("Número de tarjeta inválido");
    if (cvv.length !== 3) return alert("CVV inválido");
    
    const match = expiry.match(/^(0[1-9]|1[0-2])\/(\d{2})$/);
    if (!match) return alert("Fecha de vencimiento inválida");
    const [, monthStr, yearStr] = match;
    const month = parseInt(monthStr, 10);
    const year = CURRENT_CENTURY + parseInt(yearStr, 10); 
    const now = new Date();
    const currentMonth = now.getMonth() + 1;
    const currentYear = now.getFullYear();
    if (year < currentYear || (year === currentYear && month < currentMonth)) {
      return alert("La tarjeta está vencida");
    }

    if (isNaN(Number(dni)) || dni.length !== 8) return alert("DNI inválido");
    if (!/^[a-zA-Z]+$/.test(lastName)) return alert("Apellido inválido");
    if (!/^[a-zA-Z]+$/.test(firstName)) return alert("Nombre inválido");
    if (direction.length < 5) return alert("Dirección inválida");
    if (!/^[a-zA-Z\s]+$/.test(titular)) return alert("Nombre del titular inválido");

    const menuQuantities: Record<number, number> = {};
    cart.forEach(item => {
      menuQuantities[item.id] = item.quantity;
    });

    createOrder.mutate(
      { clientId,
      menuQuantities,
      paymentMethod: "CARD" },
      {
        onSuccess: () => {
          alert("Pedido realizado y pagado ✅");
          setCart([]);
          localStorage.removeItem("cart");
          queryClient.invalidateQueries({ queryKey: ["orders", clientId] });
          window.location.href = "/myorders";
        },
        onError: (error: Error) => alert(`Error al crear el pedido: ${error.message}`)
      }
    );
  };

  return (
    <CommonLayout>
      <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
        <h1>🛒 Carrito</h1>
        {selectedMenus.length === 0 ? (
          <p>No hay menús en el carrito</p>
        ) : (
          <div>
            <ul>
              {selectedMenus.map(menu => {
                const item = cart.find(ci => ci.id === menu.id)!;
                return (
                  <li key={menu.id} style={{ marginBottom: "1rem" }}>
                    {menu.name} - ${menu.price} x {item.quantity} 
                    <button onClick={() => increaseQuantity(menu.id)} style={{ margin: "0 0.5rem" }}>+</button>
                    <button onClick={() => decreaseQuantity(menu.id)}>-</button>
                  </li>
                );
              })}
            </ul>

            <h3>Total: ${total.toFixed(2)}</h3>
            <h4>Descuento aplicado: ${discount?.toFixed(2) ?? 0}</h4>
            <h3>Total con descuento: ${(total - (discount ?? 0)).toFixed(2)}</h3>
            {promotion && <p>Promoción aplicada: {promotion.name}</p>}
            {!showPaymentForm ? (
              <button
                onClick={() => setShowPaymentForm(true)}
                style={{ backgroundColor: "#28a745", color: "white", padding: "0.75rem 1.5rem", border: "none", borderRadius: "4px", cursor: "pointer" }}
              >
                Pagar 💳
              </button>
            ) : (
              <div style={{ border: "1px solid #ccc", padding: "1rem", borderRadius: "8px", marginTop: "1rem", display: "flex", flexDirection: "column", gap: "0.5rem" }}>
                <h3>Formulario de Pago (simulado)</h3>
                <input name="cardNumber" placeholder="Número de tarjeta" value={paymentData.cardNumber} onChange={handleChange} />
                <input name="cvv" placeholder="CVV" value={paymentData.cvv} onChange={handleChange} />
                <input name="expiry" placeholder="MM/AA" value={paymentData.expiry} onChange={handleChange} />
                <input name="dni" placeholder="DNI" value={paymentData.dni} onChange={handleChange} />
                <input name="firstName" placeholder="Nombre" value={paymentData.firstName} onChange={handleChange} />
                <input name="lastName" placeholder="Apellido" value={paymentData.lastName} onChange={handleChange} />
                <input name="direction" placeholder="Dirección" value={paymentData.direction} onChange={handleChange} />
                <input name="titular" placeholder="Titular" value={paymentData.titular} onChange={handleChange} />
                <button onClick={handleSubmitPayment} style={{ backgroundColor: "#28a745", color: "white", padding: "0.5rem 1rem", border: "none", borderRadius: "4px", cursor: "pointer" }}>
                  Confirmar Pago
                </button>
                <button
                  onClick={handleCashPayment}
                  style={{
                    backgroundColor: "#007bff",
                    color: "white",
                    padding: "0.75rem 1.5rem",
                    border: "none",
                    borderRadius: "4px",
                    cursor: "pointer",
                    marginTop: "1rem"
                  }}
                >
                  Pagar en efectivo 💵
                </button>

              </div>
            )}

          </div>
        )}
      </div>
    </CommonLayout>
  );
}
