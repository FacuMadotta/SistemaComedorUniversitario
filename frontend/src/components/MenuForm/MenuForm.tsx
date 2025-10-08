import { useState } from "react";
import { createMenu } from "@/services/menuService";
import { useMutation, useQueryClient } from "@tanstack/react-query";

export default function MenuForm() {
  const queryClient = useQueryClient();

  const [formData, setFormData] = useState({
    name: "",
    description: "",
    price: "",
    disponibility: true,
    timeToCook: "",
  });

  const mutation = useMutation({
    mutationFn: createMenu,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["menus"] });
      setFormData({
        name: "",
        description: "",
        price: "",
        disponibility: true,
        timeToCook: "",
      });
      alert("Menú creado correctamente ✅");
    },
    onError: (error) => {
      console.error(error);
      alert("Error al crear el menú ❌");
    },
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
      timeToCook: formData.timeToCook,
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

      <div>
        <label>Tiempo de preparación (HH:mm:ss): </label>
        <input
          type="text"
          name="timeToCook"
          value={formData.timeToCook}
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
