import { useEffect, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useMenuList } from "@/services/menuService";
import { useOrderCreate } from "@/services/orderService";
import { useApplyPromotions } from "@/services/promotionService";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useUserInfo } from "@/services/AuthUtils";

type CartItem = { id: number; quantity: number };

export default function CartScreen() {
  const queryClient = useQueryClient();
  const { data: menus, isLoading, error } = useMenuList();
  const createOrder = useOrderCreate();

  const [cart, setCart] = useState<CartItem[]>([]);
  const [discount, setDiscount] = useState<number>(0);
  const [promotion, setPromotion] = useState<any | null>(null);
  const { apply } = useApplyPromotions();

  const userInfo = useUserInfo();
  const clientId = userInfo?.id;

  useEffect(() => {
    const savedCart = localStorage.getItem("cart");
    if (savedCart) setCart(JSON.parse(savedCart));
  }, []);

  // Si el menú cambia (ej. se eliminan menús), eliminar del carrito los ítems que ya no existen
  useEffect(() => {
    if (!menus) return;
    setCart(prev => {
      const filtered = prev.filter(item => menus.some(m => m.id === item.id));
      if (filtered.length !== prev.length) {
        localStorage.setItem("cart", JSON.stringify(filtered));
      }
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
  if (!clientId) return <p style={{ color: "red" }}>Usuario no logeado.</p>;

  const selectedMenus = menus?.filter(menu => cart.some(item => item.id === menu.id)) || [];

  const total = selectedMenus.reduce((acc, menu) => {
    const item = cart.find(ci => ci.id === menu.id);
    return acc + (item ? menu.price * item.quantity : 0);
  }, 0);

  const increaseQuantity = (id: number) => {
    setCart(prev => prev.map(item =>
      item.id === id ? { ...item, quantity: item.quantity + 1 } : item
    ));
  };

  const decreaseQuantity = (id: number) => {
    setCart(prev => prev
      .map(item => item.id === id ? { ...item, quantity: item.quantity - 1 } : item)
      .filter(item => item.quantity > 0)
    );
  };

  const handlePay = () => {
    if (cart.length === 0) return alert("El carrito está vacío");
  
    const menuQuantities: Record<number, number> = {};
    cart.forEach(item => {
      menuQuantities[item.id] = item.quantity;
    });
  
    createOrder.mutate(
      { clientId, menuQuantities },
      {
        onSuccess: () => {
          alert("Pedido realizado y pagado ✅");
          setCart([]);
          localStorage.removeItem("cart");
          queryClient.invalidateQueries({ queryKey: ["orders", clientId] });
          window.location.href = "/myorders";
        },
        onError: () => alert("Error al crear el pedido ❌")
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
            <button
              onClick={handlePay}
              style={{
                backgroundColor: "#28a745",
                color: "white",
                border: "none",
                borderRadius: "4px",
                padding: "0.75rem 1.5rem",
                cursor: "pointer",
                fontWeight: "bold"
              }}
            >
              Pagar 💳
            </button>
          </div>
        )}
      </div>
    </CommonLayout>
  );
}
