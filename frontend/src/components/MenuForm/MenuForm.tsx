import React, { useState } from "react";
import { useMenuCreate, useIngredientList, useMenuCreateWithIngredients } from "@/services/menuService";
import { useQueryClient } from "@tanstack/react-query";
import { Menu, Stock } from "@/models/Menu";

interface MenuCreatedResponse {
  menu: Menu;
  ingredients: Stock[];
}

export default function MenuForm() {
  const queryClient = useQueryClient();
  const mutation = useMenuCreate();

  const [formData, setFormData] = useState({
    name: "",
    description: "",
    category: "",
    price: "",
    disponibility: true,
    estimatedTime: "",
  });

  const [ingredientRows, setIngredientRows] = useState<Array<{ ingredientId: number | null; quantityNeeded: string }>>([]);

  const [createdResult, setCreatedResult] = useState<MenuCreatedResponse | null>(null);

  const ingredientQuery = useIngredientList();
  const createWithIngredients = useMenuCreateWithIngredients();

  const handleChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>
  ) => {
    const { name, value, type } = e.target;

    if (type === "checkbox" && "checked" in e.target) {
      setFormData({
        ...formData,
        [name]: (e.target as HTMLInputElement).checked,
      });
    } else {
      setFormData({
        ...formData,
        [name]: value,
      });
    }
  };


  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    // If there are ingredients, call the with-ingredients endpoint
    const ingredientsPayload = ingredientRows
      .filter((r) => r.ingredientId !== null)
      .map((r) => ({ ingredientId: Number(r.ingredientId), quantityNeeded: Number(r.quantityNeeded) } as { ingredientId: number; quantityNeeded: number }));

    const payload = {
      menu: {
        name: formData.name,
        description: formData.description,
        category: formData.category || undefined,
        price: Number(formData.price),
        disponibility: formData.disponibility,
        estimatedTime: formData.estimatedTime ? Number(formData.estimatedTime) : 0,
      },
      ingredients: ingredientsPayload,
    };

    if (ingredientsPayload.length > 0) {
      // Crear menú con ingredientes
      createWithIngredients.mutate(payload, {
        onSuccess: (res: MenuCreatedResponse) => {
          queryClient.invalidateQueries({ queryKey: ["menus"] });
          setFormData({ name: "", description: "", category: "", price: "", disponibility: true, estimatedTime: "" });
          setIngredientRows([]);
          setCreatedResult(res);
          alert("Menú creado correctamente ✅");
        },
        onError: (error: Error) => {
          console.error(error);
          alert(`Error al crear el menú: ${error.message}`);
        },
      });
    } else {
      // Crear menú sin ingredientes
      mutation.mutate(payload.menu, {
        onSuccess: (res: Menu) => {
          queryClient.invalidateQueries({ queryKey: ["menus"] });
          setFormData({ name: "", description: "", category: "", price: "", disponibility: true, estimatedTime: "" });
          setIngredientRows([]);
          // Convertir Menu a MenuCreatedResponse para consistencia
          setCreatedResult({ menu: res, ingredients: [] });
          alert("Menú creado correctamente ✅");
        },
        onError: (error: Error) => {
          console.error(error);
          alert(`Error al crear el menú: ${error.message}`);
        },
      });
    }
  };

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

  return (
    <form onSubmit={handleSubmit} style={{ marginBottom: "2rem" }}>
      <h3>Agregar nuevo menú</h3>

      <div>
        <label>Nombre: </label>
        <input
          type="text"
          name="name"
          value={formData.name}
          onChange={handleChange}
          required
        />
      </div>

      <div>
        <label>Categoría (opcional): </label>
        <input
          type="text"
          name="category"
          value={formData.category}
          onChange={handleChange}
          placeholder="(ej. Ensaladas, Pastas, Bebidas)"
        />
      </div>

      <div style={{ marginTop: 12 }}>
        <h4>Ingredientes requeridos</h4>
        {ingredientQuery.isLoading && <div>Cargando ingredientes...</div>}
        {ingredientQuery.isError && <div>Error cargando ingredientes</div>}
        {ingredientRows.map((row, idx) => (
          <div key={idx} style={{ display: "flex", gap: 8, marginBottom: 8 }}>
            <select
              value={row.ingredientId ?? ""}
              onChange={(e) => updateIngredientRow(idx, "ingredientId", e.target.value ? Number(e.target.value) : null)}
            >
              <option value="">-- seleccionar --</option>
              {ingredientQuery.data?.map((ing) => (
                <option key={ing.id} value={ing.id}>{ing.name} (stock: {ing.quantity})</option>
              ))}
            </select>
            <input
              type="number"
              min={1}
              value={row.quantityNeeded}
              onChange={(e) => updateIngredientRow(idx, "quantityNeeded", e.target.value)}
              style={{ width: 100 }}
            />
            <button type="button" onClick={() => removeIngredientRow(idx)}>Eliminar</button>
          </div>
        ))}
        <button type="button" onClick={addIngredientRow}>Agregar ingrediente</button>
      </div>

      {createdResult && (
        <div style={{ marginTop: 16, border: "1px solid #ccc", padding: 8 }}>
          <h4>Resultado</h4>
          <div>Menú: {createdResult.menu?.name}</div>
          <div>
            Ingredientes:
            <ul>
              {createdResult.ingredients?.map((s: Stock) => (
                <li key={s.id}>{s.ingredient.name} — cantidad requerida: {s.quantity}</li>
              ))}
            </ul>
          </div>
        </div>
      )}

      <div>
        <label>Descripción: </label>
        <textarea
          name="description"
          value={formData.description}
          onChange={handleChange}
        />
      </div>

      <div>
        <label>Precio: </label>
        <input
          type="number"
          name="price"
          value={formData.price}
          onChange={handleChange}
          required
        />
      </div>

      <div>
        <label>Disponible: </label>
        <input
          type="checkbox"
          name="disponibility"
          checked={formData.disponibility}
          onChange={handleChange}
        />
      </div>
      <div>
        <label>Tiempo estimado (minutos): </label>
        <input
          type="number"
          name="estimatedTime"
          value={formData.estimatedTime || ""}
          onChange={handleChange}
          required
        />
      </div>


      <button type="submit" disabled={mutation.isPending}>
        {mutation.isPending ? "Guardando..." : "Guardar menú"}
      </button>
    </form>
  );
}
