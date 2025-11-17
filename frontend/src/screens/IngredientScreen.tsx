import React, { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useIngredientList, useIngredientCreate, useIngredientUpdate } from "@/services/menuService";
import { Ingredient } from "@/models/Menu";
import "../styles/CenteredForm.css";
import {CommonLayout} from "@/components/CommonLayout/CommonLayout";

export default function SimpleIngredientScreen() {
  const queryClient = useQueryClient();
  
  const [formData, setFormData] = useState({
    name: "",
    quantity: "",
  });

  const [editingId, setEditingId] = useState<number | null>(null);
  const [editFormData, setEditFormData] = useState({
    name: "",
    quantity: "",
  });

  const { data: ingredients, isLoading, error } = useIngredientList();
  const createMutation = useIngredientCreate();
  const updateMutation = useIngredientUpdate();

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
        alert(`Error al crear el ingrediente: ${error.message}`);
      },
    });
  };

  const startEdit = (ingredient: Ingredient) => {
    setEditingId(ingredient.id);
    setEditFormData({
      name: ingredient.name,
      quantity: ingredient.quantity.toString(),
    });
  };

  const cancelEdit = () => {
    setEditingId(null);
    setEditFormData({ name: "", quantity: "" });
  };

  const handleEditChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setEditFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleUpdateSubmit = (id: number) => {
    const quantity = Number(editFormData.quantity);
    if (isNaN(quantity) || quantity < 0) {
      alert("Por favor, ingresá una cantidad válida.");
      return;
    }

    const updatedIngredient = {
      name: editFormData.name,
      quantity: Number(editFormData.quantity),
    };

    updateMutation.mutate({ id, ingredient: updatedIngredient }, {
      onSuccess: () => {
        setEditingId(null);
        setEditFormData({ name: "", quantity: "" });
        alert("Ingrediente actualizado correctamente ✅");
      },
      onError: (error) => {
        console.error(error);
        alert(`Error al actualizar el ingrediente: ${error.message}`);
      },
    });
  };

  if (isLoading) return <p>Cargando ingredientes...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los ingredientes.</p>;

  return (
      <CommonLayout>
    <div className="centered-screen">
      <h1 className="screen-title">Gestión de Ingredientes</h1>

      {/* Formulario de creación */}
      <div className="form-container">
        <h2 className="form-title">Crear Nuevo Ingrediente</h2>
        <form onSubmit={handleSubmit} className="centered-form">
          <div className="form-group">
            <label className="form-label">
              Nombre:
            </label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleChange}
              required
              className="form-input"
              placeholder="Ej: Tomate, Lechuga, Carne..."
            />
          </div>

          <div className="form-group">
            <label className="form-label">
              Cantidad disponible:
            </label>
            <input
              type="number"
              name="quantity"
              value={formData.quantity}
              onChange={handleChange}
              required
              min="0"
              className="form-input-price"
              placeholder="0"
            />
          </div>

          <div className="button-container">
            <button 
              type="submit" 
              disabled={createMutation.isPending}
              className="primary-button"
              style={{ backgroundColor: createMutation.isPending ? "#6c757d" : "#28a745" }}
            >
              {createMutation.isPending ? "Creando..." : "Crear Ingrediente"}
            </button>
          </div>
        </form>
      </div>

      {/* Lista de ingredientes */}
      <div className="grid-container">
        <h2 className="grid-title">Lista de Ingredientes</h2>
        {ingredients && ingredients.length > 0 ? (
          <div className="items-grid">
            {ingredients.map((ingredient) => (
              <div key={ingredient.id} className="grid-item">
                {editingId === ingredient.id ? (
                  // Modo edición
                  <div>
                    <div className="form-group">
                      <label className="form-label">Nombre:</label>
                      <input
                        type="text"
                        name="name"
                        value={editFormData.name}
                        onChange={handleEditChange}
                        className="form-input"
                      />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Cantidad:</label>
                      <input
                        type="number"
                        name="quantity"
                        value={editFormData.quantity}
                        onChange={handleEditChange}
                        className="form-input"
                        min="0"
                      />
                    </div>
                    <div style={{ display: "flex", gap: "0.5rem", justifyContent: "center", marginTop: "1rem" }}>
                      <button
                        type="button"
                        onClick={() => handleUpdateSubmit(ingredient.id)}
                        className="primary-button"
                        style={{ fontSize: "0.8rem", padding: "0.4rem 0.8rem" }}
                      >
                        Guardar
                      </button>
                      <button
                        type="button"
                        onClick={cancelEdit}
                        className="secondary-button"
                        style={{ fontSize: "0.8rem", padding: "0.4rem 0.8rem" }}
                      >
                        Cancelar
                      </button>
                    </div>
                  </div>
                ) : (
                  // Modo visualización
                  <div>
                    <h3 className="item-title">
                      {ingredient.name}
                      {ingredient.quantity === 0 && (
                        <span style={{ 
                          color: "#dc3545", 
                          fontSize: "0.7em", 
                          marginLeft: "0.5rem",
                          fontWeight: "normal"
                        }}>
                          (Sin Stock)
                        </span>
                      )}
                    </h3>
                    
                    <div className="item-info">
                      <span className="item-info-label">Cantidad Disponible:</span>
                      <span 
                        className="item-info-value"
                        style={{ 
                          color: ingredient.quantity > 0 ? "#28a745" : "#dc3545",
                          fontWeight: "bold"
                        }}
                      >
                        {ingredient.quantity} unidades
                      </span>
                    </div>
                    
                    <div style={{ textAlign: "center", marginTop: "1rem" }}>
                      {ingredient.quantity > 0 ? (
                        <span className="availability-badge availability-available">En Stock</span>
                      ) : (
                        <span className="availability-badge availability-unavailable">Sin Stock</span>
                      )}
                    </div>
                    
                    <div style={{ textAlign: "center", marginTop: "0.5rem" }}>
                      <button
                        type="button"
                        onClick={() => startEdit(ingredient)}
                        className="secondary-button"
                        style={{ fontSize: "0.8rem", padding: "0.4rem 0.8rem" }}
                      >
                        Editar Stock
                      </button>
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>
        ) : (
          <div className="no-items-message">
            No hay ingredientes registrados. ¡Crea el primero!
          </div>
        )}
      </div>
    </div>
  </CommonLayout>);
}