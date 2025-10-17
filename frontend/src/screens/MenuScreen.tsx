import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useMenuList, useMenuCreate } from "@/services/menuService";
import { useIsAdmin } from "@/services/AuthUtils";

export default function SimpleMenuScreen() {
  const queryClient = useQueryClient();
  const isAdmin = useIsAdmin();
  
  const [formData, setFormData] = useState({
    name: "",
    description: "",
    price: "",
    disponibility: true,
  });

  const { data: menus, isLoading, error } = useMenuList();

  const createMutation = useMenuCreate();
  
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

  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los menús.</p>;

  return (
    <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
      <h1 style={{ color: "#ffffffff", marginBottom: "2rem" }}>Gestión de Menús</h1>

      {/* Formulario de creación - Solo para admins */}
      {isAdmin ? (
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
      ) : (
        <div style={{ 
          backgroundColor: "#fff3cd", 
          padding: "1.5rem", 
          borderRadius: "8px", 
          marginBottom: "2rem",
          border: "1px solid #ffeaa7",
          textAlign: "center"
        }}>
          <p style={{ color: "#856404", margin: "0", fontWeight: "bold" }}>
            ⚠️ Solo los administradores pueden crear menús
          </p>
        </div>
      )}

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
    </div>
  );
}