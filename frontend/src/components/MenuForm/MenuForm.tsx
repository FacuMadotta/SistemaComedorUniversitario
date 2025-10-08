import { useState } from "react";
import { useMenuCreate } from "@/services/menuService";
import { useQueryClient } from "@tanstack/react-query";

export default function MenuForm() {
  const queryClient = useQueryClient();
  const mutation = useMenuCreate();

  const [formData, setFormData] = useState({
    name: "",
    description: "",
    price: "",
    disponibility: true,
  });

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


  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    mutation.mutate({
      name: formData.name,
      description: formData.description,
      price: Number(formData.price),
      disponibility: formData.disponibility,
    }, {
      onSuccess: () => {
        queryClient.invalidateQueries({ queryKey: ["menus"] });
        setFormData({
          name: "",
          description: "",
          price: "",
          disponibility: true
        });
        alert("Menú creado correctamente ✅");
      },
      onError: (error) => {
        console.error(error);
        alert("Error al crear el menú ❌");
      },
    });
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

      <button type="submit" disabled={mutation.isPending}>
        {mutation.isPending ? "Guardando..." : "Guardar menú"}
      </button>
    </form>
  );
}
