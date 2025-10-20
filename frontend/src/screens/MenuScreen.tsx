import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useMenuList, useMenuCreate } from "@/services/menuService";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";

type CartItem = { id: number; quantity: number };

export default function SimpleMenuScreen() {
  const queryClient = useQueryClient();

  const [formData, setFormData] = useState({
    name: "",
    description: "",
    price: "",
    disponibility: true,
  });

  const { data: menus, isLoading, error } = useMenuList();

  const createMutation = useMenuCreate();
  
  const [cart, setCart] = useState<CartItem[]>(() => {
    const savedCart = localStorage.getItem("cart");
    return savedCart ? JSON.parse(savedCart) : [];
  });

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value, type } = e.target;
    if (type === "checkbox" && "checked" in e.target) {
      setFormData(prev => ({ ...prev, [name]: (e.target as HTMLInputElement).checked }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    const menuData = {
      name: formData.name,
      description: formData.description,
      price: Math.floor(Number(formData.price)),
      disponibility: formData.disponibility,
    };

    createMutation.mutate(menuData, {
      onSuccess: () => {
        queryClient.invalidateQueries({ queryKey: ["menus"] });
        setFormData({ name: "", description: "", price: "", disponibility: true });
        alert("Menú creado correctamente ✅");
      },
      onError: (error) => {
        console.error(error);
        alert("Error al crear el menú ❌");
      },
    });
  };

  const handleQuantityChange = (menuId: number, value: number) => {
    setQuantities((prev) => ({ ...prev, [menuId]: Math.max(1, value) }));
  };

  const [quantities, setQuantities] = useState<{ [key: number]: number }>({});

  const addToCart = (id: number) => {
    const numericId = Number(id);
    const quantityToAdd = quantities[numericId] || 1;
    const existingItem = cart.find((item) => item.id === numericId);

    let updatedCart;
    if (existingItem) {
      updatedCart = cart.map((item) =>
        item.id === numericId
          ? { ...item, quantity: item.quantity + quantityToAdd }
          : item
      );
    } else {
      updatedCart = [...cart, { id: numericId, quantity: quantityToAdd }];
    }

    setCart(updatedCart);
    localStorage.setItem("cart", JSON.stringify(updatedCart));
    alert(`Se agregaron ${quantityToAdd} unidad(es) al carrito 🛒`);
  };

  const totalItems = cart.reduce((sum, item) => sum + item.quantity, 0);
  
  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los menús.</p>;

  return (
    <CommonLayout>
    <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
      <h1 style={{ color: "#ffffffff", marginBottom: "2rem" }}>Gestión de Menús</h1>
      {/* Formulario de creación */}
      <div style={{ 
        backgroundColor: "#f8f9fa", 
        padding: "1.5rem", 
        borderRadius: "8px", 
        marginBottom: "2rem",
        border: "1px solid #dee2e6"
      }}>
        <h2 style={{ color: "#333", marginBottom: "1rem" }}>Crear Nuevo Menú</h2>
        <form onSubmit={handleSubmit}>
          <div style={{ marginBottom: "1rem" }}>
            <label style={{ display: "block", marginBottom: "0.5rem", color: "#333", fontWeight: "bold" }}>
              Nombre:
            </label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleChange}
              required
              style={{ 
                width: "100%", 
                padding: "0.75rem", 
                borderRadius: "4px", 
                border: "1px solid #ccc",
                fontSize: "1rem"
              }}
            />
          </div>

          <div style={{ marginBottom: "1rem" }}>
            <label style={{ display: "block", marginBottom: "0.5rem", color: "#333", fontWeight: "bold" }}>
              Descripción:
            </label>
            <textarea
              name="description"
              value={formData.description}
              onChange={handleChange}
              style={{ 
                width: "100%", 
                padding: "0.75rem", 
                borderRadius: "4px", 
                border: "1px solid #ccc",
                fontSize: "1rem",
                minHeight: "80px",
                resize: "vertical"
              }}
            />
          </div>

          <div style={{ marginBottom: "1rem" }}>
            <label style={{ display: "block", marginBottom: "0.5rem", color: "#333", fontWeight: "bold" }}>
              Precio:
            </label>
            <input
              type="number"
              name="price"
              value={formData.price}
              onChange={handleChange}
              required
              min="0"
              step="1"
              style={{ 
                width: "100%", 
                padding: "0.75rem", 
                borderRadius: "4px", 
                border: "1px solid #ccc",
                fontSize: "1rem"
              }}
            />
          </div>

          <div style={{ marginBottom: "1.5rem" }}>
            <label style={{ display: "flex", alignItems: "center", color: "#333", fontWeight: "bold" }}>
              <input
                type="checkbox"
                name="disponibility"
                checked={formData.disponibility}
                onChange={handleChange}
                style={{ marginRight: "0.5rem" }}
              />
              Disponible
            </label>
          </div>

          <button 
            type="submit" 
            disabled={createMutation.isPending}
            style={{ 
              backgroundColor: createMutation.isPending ? "#6c757d" : "#007bff",
              color: "white",
              padding: "0.75rem 2rem",
              border: "none",
              borderRadius: "4px",
              fontSize: "1rem",
              cursor: createMutation.isPending ? "not-allowed" : "pointer",
              fontWeight: "bold"
            }}
          >
            {createMutation.isPending ? "Creando..." : "Crear Menú"}
          </button>
        </form>
      </div>
      {/* Lista de menús */}
      <div>
        <h2 style={{ color: "#333", marginBottom: "1rem" }}>Lista de Menús</h2>
        {menus && menus.length > 0 ? (
          <div style={{ display: "grid", gap: "1rem" }}>
            {menus.map((menu) => (
              <div 
                key={menu.id} 
                style={{ 
                  backgroundColor: "white",
                  padding: "1.5rem", 
                  borderRadius: "8px",
                  border: "1px solid #dee2e6",
                  boxShadow: "0 2px 4px rgba(0,0,0,0.1)"
                }}
              >
                <h3 style={{ margin: "0 0 0.5rem 0", color: "#333" }}>
                  {menu.name}
                  {!menu.disponibility && (
                    <span style={{ 
                      color: "#dc3545", 
                      fontSize: "0.8em", 
                      marginLeft: "0.5rem",
                      fontWeight: "normal"
                    }}>
                      (No disponible)
                    </span>
                  )}
                </h3>
                
                {menu.description && (
                  <p style={{ margin: "0 0 0.5rem 0", color: "#666" }}>
                    {menu.description}
                  </p>
                )}
                
                <p style={{ margin: "0", fontWeight: "bold", color: "#28a745", fontSize: "1.1em" }}>
                  Precio: ${menu.price}
                </p>
                <div style={{ marginTop: "0.5rem", display: "flex", alignItems: "center", gap: "0.5rem" }}>
                    <label htmlFor={`qty-${menu.id}`} style={{ fontSize: "0.9rem" }}>
                      Cantidad:
                    </label>
                    <input
                      id={`qty-${menu.id}`}
                      type="number"
                      min="1"
                      value={quantities[menu.id] || 1}
                      onChange={(e) => handleQuantityChange(menu.id, Number(e.target.value))}
                      style={{
                        width: "60px",
                        padding: "0.3rem",
                        borderRadius: "4px",
                        border: "1px solid #ccc",
                        textAlign: "center",
                      }}
                    />
                <button
                  style={{
                    backgroundColor: "#007bff",
                    color: "white",
                    border: "none",
                    borderRadius: "4px",
                    padding: "0.5rem 1rem",
                    cursor: "pointer",
                    alignSelf: "flex-start"
                  }}
                  onClick={() => addToCart(menu.id)} 
                >
                  Agregar al carrito
                </button>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <p style={{ 
            color: "#666", 
            textAlign: "center", 
            padding: "2rem",
            backgroundColor: "white",
            borderRadius: "8px",
            border: "1px solid #dee2e6"
          }}>
            No hay menús disponibles. ¡Crea el primero!
          </p>
        )}
      </div>
      <div style={{ display: "flex", justifyContent: "flex-end", marginBottom: "1rem" }}>
          <button
            onClick={() =>  window.location.href = "/cart"}
            style={{
              backgroundColor: "#28a745",
              color: "white",
              padding: "0.6rem 1.2rem",
              border: "none",
              borderRadius: "6px",
              cursor: "pointer",
              fontSize: "1rem",
              fontWeight: "bold",
            }}
          >
            🛒 ({totalItems})
          </button>
        </div>
    </div>
    </CommonLayout>);
}