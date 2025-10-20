import { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useIngredientList, useIngredientCreate } from "@/services/menuService";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";

export default function SimpleIngredientScreen() {
  const queryClient = useQueryClient();
  
  const [formData, setFormData] = useState({
    name: "",
    quantity: "",
  });

  const { data: ingredients, isLoading, error } = useIngredientList();
  const createMutation = useIngredientCreate();

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    const ingredientData = {
      name: formData.name,
      quantity: Number(formData.quantity),
    };

    createMutation.mutate(ingredientData, {
      onSuccess: () => {
        queryClient.invalidateQueries({ queryKey: ["ingredients"] });
        setFormData({ name: "", quantity: "" });
        alert("Ingrediente creado correctamente ✅");
      },
      onError: (error) => {
        console.error(error);
        alert("Error al crear el ingrediente ❌");
      },
    });
  };

  if (isLoading) return <p>Cargando ingredientes...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los ingredientes.</p>;

  return (
    <CommonLayout>
    <div style={{ padding: "2rem", maxWidth: "800px", margin: "0 auto" }}>
      <h1 style={{ color: "#ffffffff", marginBottom: "2rem" }}>Gestión de Ingredientes</h1>

      {/* Formulario de creación */}
      <div style={{ 
        backgroundColor: "#f8f9fa", 
        padding: "1.5rem", 
        borderRadius: "8px", 
        marginBottom: "2rem",
        border: "1px solid #dee2e6"
      }}>
        <h2 style={{ color: "#333", marginBottom: "1rem" }}>Crear Nuevo Ingrediente</h2>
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

          <div style={{ marginBottom: "1.5rem" }}>
            <label style={{ display: "block", marginBottom: "0.5rem", color: "#333", fontWeight: "bold" }}>
              Cantidad disponible:
            </label>
            <input
              type="number"
              name="quantity"
              value={formData.quantity}
              onChange={handleChange}
              required
              min="0"
              style={{ 
                width: "100%", 
                padding: "0.75rem", 
                borderRadius: "4px", 
                border: "1px solid #ccc",
                fontSize: "1rem"
              }}
            />
          </div>

          <button 
            type="submit" 
            disabled={createMutation.isPending}
            style={{ 
              backgroundColor: createMutation.isPending ? "#6c757d" : "#28a745",
              color: "white",
              padding: "0.75rem 2rem",
              border: "none",
              borderRadius: "4px",
              fontSize: "1rem",
              cursor: createMutation.isPending ? "not-allowed" : "pointer",
              fontWeight: "bold"
            }}
          >
            {createMutation.isPending ? "Creando..." : "Crear Ingrediente"}
          </button>
        </form>
      </div>

      {/* Lista de ingredientes */}
      <div>
        <h2 style={{ color: "#333", marginBottom: "1rem" }}>Lista de Ingredientes</h2>
        {ingredients && ingredients.length > 0 ? (
          <div style={{ display: "grid", gap: "1rem" }}>
            {ingredients.map((ingredient) => (
              <div 
                key={ingredient.id} 
                style={{ 
                  backgroundColor: "white",
                  padding: "1.5rem", 
                  borderRadius: "8px",
                  border: "1px solid #dee2e6",
                  boxShadow: "0 2px 4px rgba(0,0,0,0.1)"
                }}
              >
                <h3 style={{ margin: "0 0 0.5rem 0", color: "#333" }}>
                  {ingredient.name}
                  {ingredient.quantity === 0 && (
                    <span style={{ 
                      color: "#dc3545", 
                      fontSize: "0.8em", 
                      marginLeft: "0.5rem",
                      fontWeight: "normal"
                    }}>
                      (Sin stock)
                    </span>
                  )}
                </h3>
                
                <p style={{ 
                  margin: "0", 
                  fontWeight: "bold", 
                  color: ingredient.quantity > 0 ? "#28a745" : "#dc3545",
                  fontSize: "1.1em"
                }}>
                  Cantidad: {ingredient.quantity} unidades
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
            No hay ingredientes registrados. ¡Crea el primero!
          </p>
        )}
      </div>
    </div>
  </CommonLayout>);
}