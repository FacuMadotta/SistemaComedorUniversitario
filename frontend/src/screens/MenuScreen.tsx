import React, { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useMenuList, useMenuCreate, useIngredientList, useMenuCreateWithIngredients } from "@/services/menuService";
import { useIsAdmin } from "@/services/AuthUtils";
import { Menu, Stock } from "@/models/Menu";
import "../styles/CenteredForm.css";

interface MenuCreatedResponse {
  menu: Menu;
  ingredients: Stock[];
}

export default function SimpleMenuScreen() {
  const queryClient = useQueryClient();
  const isAdmin = useIsAdmin();
  
  const [formData, setFormData] = useState({
    name: "",
    description: "",
    price: "",
    disponibility: true,
  });

  const [ingredientRows, setIngredientRows] = useState<Array<{ ingredientId: number | null; quantityNeeded: string }>>([]);
  const [createdResult, setCreatedResult] = useState<MenuCreatedResponse | null>(null);

  const { data: menus, isLoading, error } = useMenuList();
  const ingredientQuery = useIngredientList();
  const createMutation = useMenuCreate();
  const createWithIngredients = useMenuCreateWithIngredients();
  
  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value, type } = e.target;
    
    if (type === "checkbox" && "checked" in e.target) {
      setFormData(prev => ({ ...prev, [name]: (e.target as HTMLInputElement).checked }));
    } else {
      setFormData(prev => ({ ...prev, [name]: value }));
    }
  };

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    
    // Filtrar ingredientes válidos
    const ingredientsPayload = ingredientRows
      .filter((r) => r.ingredientId !== null)
      .map((r) => ({ ingredientId: Number(r.ingredientId), quantityNeeded: Number(r.quantityNeeded) }));

    const menuData = {
      name: formData.name,
      description: formData.description,
      price: Math.floor(Number(formData.price)),
      disponibility: formData.disponibility,
    };

    console.log("Datos del menú:", menuData);
    console.log("Ingredientes:", ingredientsPayload);

    // Si hay ingredientes, usar el endpoint con ingredientes
    if (ingredientsPayload.length > 0) {
      const payload = {
        menu: menuData,
        ingredients: ingredientsPayload,
      };

      console.log("Enviando payload con ingredientes:", payload);

      createWithIngredients.mutate(payload, {
        onSuccess: (res: MenuCreatedResponse) => {
          console.log("Respuesta exitosa:", res);
          queryClient.invalidateQueries({ queryKey: ["menus"] });
          setFormData({ name: "", description: "", price: "", disponibility: true });
          setIngredientRows([]);
          setCreatedResult(res);
          alert("Menú creado correctamente con ingredientes ✅");
        },
        onError: (error: Error) => {
          console.error("Error completo:", error);
          alert("Error al crear el menú ❌");
        },
      });
    } else {
      console.log("Enviando menú sin ingredientes:", menuData);
      
      // Crear menú sin ingredientes
      createMutation.mutate(menuData, {
        onSuccess: (res: Menu) => {
          console.log("Menú sin ingredientes creado exitosamente");
          queryClient.invalidateQueries({ queryKey: ["menus"] });
          setFormData({ name: "", description: "", price: "", disponibility: true });
          // Convertir Menu a MenuCreatedResponse para consistencia
          setCreatedResult({ menu: res, ingredients: [] });
          alert("Menú creado correctamente ✅");
        },
        onError: (error: Error) => {
          console.error(error);
          alert("Error al crear el menú ❌");
        },
      });
    }
  };

  // Funciones para manejar ingredientes
  const addIngredientRow = () => {
    setIngredientRows([...ingredientRows, { ingredientId: null, quantityNeeded: "1" }]);
  };

  const updateIngredientRow = (index: number, key: string, value: number | string | null) => {
    const copy = [...ingredientRows];
    if (key === 'ingredientId') {
      copy[index].ingredientId = value as number | null;
    } else if (key === 'quantityNeeded') {
      copy[index].quantityNeeded = value as string;
    }
    setIngredientRows(copy);
  };

  const removeIngredientRow = (index: number) => {
    const copy = [...ingredientRows];
    copy.splice(index, 1);
    setIngredientRows(copy);
  };

  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los menús.</p>;

  return (
    <div className="centered-screen">
      <h1 className="screen-title">Gestión de Menús</h1>

      {/* Formulario de creación - Solo para admins */}
      {isAdmin ? (
        <div className="form-container">
          <h2 className="form-title">Crear Nuevo Menú</h2>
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
            />
          </div>

          <div className="form-group">
            <label className="form-label">
              Descripción:
            </label>
            <textarea
              name="description"
              value={formData.description}
              onChange={handleChange}
              className="form-textarea"
            />
          </div>

          <div className="form-group">
            <label className="form-label">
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
              className="form-input-price"
            />
          </div>

          <div className="checkbox-container">
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="disponibility"
                checked={formData.disponibility}
                onChange={handleChange}
                className="form-checkbox"
              />
              Disponible
            </label>
          </div>

          {/* Sección de ingredientes */}
          <div className="dynamic-section">
            <h4 className="dynamic-section-title">Ingredientes requeridos</h4>
            {ingredientQuery.isLoading && <div className="loading-message">Cargando ingredientes...</div>}
            {ingredientQuery.isError && <div className="error-message">Error cargando ingredientes</div>}
            {ingredientRows.map((row, idx) => (
              <div key={idx} className="dynamic-row">
                <select
                  value={row.ingredientId ?? ""}
                  onChange={(e) => updateIngredientRow(idx, "ingredientId", e.target.value ? Number(e.target.value) : null)}
                  className="dynamic-select"
                >
                  <option value="">-- Seleccionar ingrediente --</option>
                  {ingredientQuery.data?.map((ing) => (
                    <option key={ing.id} value={ing.id}>
                      {ing.name} (disponible: {ing.quantity})
                    </option>
                  ))}
                </select>
                <input
                  type="number"
                  min="1"
                  value={row.quantityNeeded}
                  onChange={(e) => updateIngredientRow(idx, "quantityNeeded", e.target.value)}
                  placeholder="Cantidad"
                  className="dynamic-input"
                />
                <button 
                  type="button" 
                  onClick={() => removeIngredientRow(idx)}
                  className="danger-button"
                >
                  Eliminar
                </button>
              </div>
            ))}
            <button 
              type="button" 
              onClick={addIngredientRow}
              className="secondary-button"
            >
              + Agregar ingrediente
            </button>
          </div>

          <div className="button-container">
            <button 
              type="submit" 
              disabled={createMutation.isPending}
              className="primary-button"
            >
              {createMutation.isPending ? "Creando..." : "Crear Menú"}
            </button>
          </div>
        </form>

        {/* Mostrar resultado si se creó un menú con ingredientes */}
        {createdResult && (
          <div className="success-container">
            <h4 className="success-title">
              ✅ Menú creado exitosamente
            </h4>
            <div className="success-content">
              <strong>Menú:</strong> {createdResult.menu?.name}
              <br />
              <strong>Precio:</strong> ${createdResult.menu?.price}
              <br />
              {createdResult.ingredients && createdResult.ingredients.length > 0 && (
                <>
                  <strong>Ingredientes:</strong>
                  <ul className="success-list">
                    {createdResult.ingredients.map((s: Stock) => (
                      <li key={s.id}>
                        {s.ingredient.name} — cantidad requerida: {s.quantity}
                      </li>
                    ))}
                  </ul>
                </>
              )}
            </div>
          </div>
        )}
        </div>
      ) : (
        <div className="warning-container">
          <p className="warning-text">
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
                
                {/* Mostrar ingredientes si los tiene */}
                {menu.stockItems && menu.stockItems.length > 0 && (
                  <div style={{ marginTop: "0.8rem" }}>
                    <h5 style={{ margin: "0 0 0.4rem 0", color: "#495057", fontSize: "0.9em" }}>
                      Ingredientes:
                    </h5>
                    <ul style={{ 
                      margin: "0", 
                      paddingLeft: "1.2rem", 
                      color: "#6c757d", 
                      fontSize: "0.85em",
                      lineHeight: "1.4"
                    }}>
                      {menu.stockItems.map((stock) => (
                        <li key={stock.id}>
                          {stock.ingredient.name} (cantidad: {stock.quantity})
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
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