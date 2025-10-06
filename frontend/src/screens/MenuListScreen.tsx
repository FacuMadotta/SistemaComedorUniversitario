import { useQuery } from "@tanstack/react-query";
import { getMenus } from "@/services/menuService";
import { Menu } from "@/models/Menu";

export default function MenuListScreen() {
  const { data: menus, isLoading, error } = useQuery<Menu[]>({
    queryKey: ["menus"],
    queryFn: getMenus,
  });

  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los menús.</p>;

  return (
    <div style={{ padding: "1rem" }}>
      <h2>Menú del Comedor</h2>
      {menus && menus.length > 0 ? (
        <ul>
          {menus.map((menu) => (
            <li key={menu.id}>
              <h3>{menu.name}</h3>
              <p>{menu.description}</p>
              <p><strong>Precio:</strong> ${menu.price}</p>
              <p><strong>Disponible:</strong> {menu.disponibility ? "Sí" : "No"}</p>
            </li>
          ))}
        </ul>
      ) : (
        <p>No hay menús disponibles.</p>
      )}
    </div>
  );
}
