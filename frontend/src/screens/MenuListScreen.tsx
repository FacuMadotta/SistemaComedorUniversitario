import { useMenuList } from "@/services/menuService";
import MenuForm from "@/components/MenuForm/MenuForm";
import "../styles/CenteredForm.css";

export default function MenuListScreen() {
  const { data: menus, isLoading, error } = useMenuList();

  if (isLoading) return <p>Cargando menús...</p>;
  if (error) return <p style={{ color: "red" }}>Error al cargar los menús.</p>;

  const availableMenus = menus?.filter(menu => menu.disponibility) || [];
  const unavailableMenus = menus?.filter(menu => !menu.disponibility) || [];

return (
    <div className="centered-screen">
      <h1 className="screen-title">Menú del Comedor</h1>

      <MenuForm /> {/*{user?.role === "ROLE_ADMIN" && <MenuForm />}*/}

      {menus && menus.length > 0 ? (
        <div className="grid-container">
          {/* Sección de Menús Disponibles */}
          <div style={{ marginBottom: "2rem" }}>
            <h2 className="grid-title" style={{ color: "green", borderBottom: "2px solid green", paddingBottom: "0.5rem" }}>
              Menús Disponibles
            </h2>
            {availableMenus.length > 0 ? (
              <div className="items-grid">
                {availableMenus.map((menu) => (
                  <div key={menu.id} className="grid-item" style={{ borderColor: "green" }}>
                    <h3 className="item-title" style={{ color: "green" }}>{menu.name}</h3>
                    <p className="item-description">{menu.description}</p>
                    {menu.category ? <div style={{ fontSize: '0.85rem', color: '#666', marginTop: 6 }}>Categoría: <strong>{menu.category}</strong></div> : null}
                    <div className="item-info">
                      <span className="item-info-label">Precio:</span>
                      <span className="item-info-value">${menu.price}</span>
                    </div>
                    <div style={{ textAlign: "center", marginTop: "1rem" }}>
                      <span className="availability-badge availability-available">Disponible</span>
                    </div>
                    {menu.stockItems && menu.stockItems.length > 0 && (
                      <div className="item-ingredients">
                        <h4 className="item-ingredients-title">Ingredientes:</h4>
                        <ul className="ingredients-list">
                          {menu.stockItems.map((stock) => (
                            <li key={stock.id} className="ingredient-item">
                              <span className="ingredient-name">{stock.ingredient.name}</span>
                              <span className="ingredient-quantity">Cantidad: {stock.quantity}</span>
                            </li>
                          ))}
                        </ul>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            ) : (
              <div className="no-items-message">No hay menús disponibles actualmente.</div>
            )}
          </div>

          {/* Sección de Menús No Disponibles */}
          <div>
            <h2 className="grid-title" style={{ color: "red", borderBottom: "2px solid red", paddingBottom: "0.5rem" }}>
              Menús No Disponibles
            </h2>
            {unavailableMenus.length > 0 ? (
              <div className="items-grid">
                {unavailableMenus.map((menu) => (
                  <div key={menu.id} className="grid-item" style={{ borderColor: "red", opacity: 0.7 }}>
                    <h3 className="item-title" style={{ color: "red" }}>{menu.name}</h3>
                    <p className="item-description">{menu.description}</p>
                    {menu.category ? <div style={{ fontSize: '0.85rem', color: '#666', marginTop: 6 }}>Categoría: <strong>{menu.category}</strong></div> : null}
                    <div className="item-info">
                      <span className="item-info-label">Precio:</span>
                      <span className="item-info-value">${menu.price}</span>
                    </div>
                    <div style={{ textAlign: "center", marginTop: "1rem" }}>
                      <span className="availability-badge availability-unavailable">No Disponible</span>
                    </div>
                    <p style={{ margin: "0.75rem 0", color: "red", fontStyle: "italic", fontSize: "0.9rem", textAlign: "center" }}>
                      <strong>Motivo:</strong> Ingredientes insuficientes
                    </p>
                    {menu.stockItems && menu.stockItems.length > 0 && (
                      <div className="item-ingredients">
                        <h4 className="item-ingredients-title">Ingredientes requeridos:</h4>
                        <ul className="ingredients-list">
                          {menu.stockItems.map((stock) => (
                            <li key={stock.id} className="ingredient-item">
                              <span className="ingredient-name">{stock.ingredient.name}</span>
                              <span className="ingredient-quantity">Cantidad: {stock.quantity}</span>
                            </li>
                          ))}
                        </ul>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            ) : (
              <div className="no-items-message">Todos los menús están disponibles.</div>
            )}
          </div>
        </div>
      ) : (
        <div className="no-items-message">No hay menús registrados.</div>
      )}
    </div>
  );
}
