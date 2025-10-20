import { useMenuList } from "@/services/menuService";
import MenuForm from "@/components/MenuForm/MenuForm";

export default function MenuListScreen() {
  const { data: menus, isLoading, error } = useMenuList();

  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los menús.</p>;

return (
    <div style={{ padding: "1rem" }}>
      <h2>Menú del Comedor</h2>

      <MenuForm /> {/*{user?.role === "ROLE_ADMIN" && <MenuForm />}*/}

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
