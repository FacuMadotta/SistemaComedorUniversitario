import React, { useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { useMenuList, useMenuCreate, useIngredientList, useMenuCreateWithIngredients, useMenuDelete } from "@/services/menuService";
import { useActivePromotions, usePromotionInvolvedProductIds } from "@/services/promotionService";
import { useIsAdmin } from "@/services/AuthUtils";
import { Menu, Stock } from "@/models/Menu";
import "../styles/CenteredForm.css";
import {CommonLayout} from "@/components/CommonLayout/CommonLayout.tsx";

interface MenuCreatedResponse {
  menu: Menu;
  ingredients: Stock[];
}

type CartItem = { id: number; quantity: number };

export default function SimpleMenuScreen() {
    const queryClient = useQueryClient();
    const isAdmin = useIsAdmin();

    const [formData, setFormData] = useState({
        name: "",
        description: "",
        category: "",
        price: "",
        disponibility: true,
        estimatedTime: "",
    });

    const [ingredientRows, setIngredientRows] = useState<Array<{
        ingredientId: number | null;
        quantityNeeded: string
    }>>([]);
    const [createdResult, setCreatedResult] = useState<MenuCreatedResponse | null>(null);

    const {data: menus, isLoading, error} = useMenuList();
    const ingredientQuery = useIngredientList(isAdmin);
    const createMutation = useMenuCreate();
    const createWithIngredients = useMenuCreateWithIngredients();
    const deleteMutation = useMenuDelete();
    const { data: activePromotions, isLoading: loadingPromotions, error: errorPromotions } = useActivePromotions();
    const { data: involvedProductIds } = usePromotionInvolvedProductIds();
    const involvedSet = new Set<number>(involvedProductIds ?? []);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const {name, value, type} = e.target;
        if (type === "checkbox" && "checked" in e.target) {
            setFormData(prev => ({...prev, [name]: (e.target as HTMLInputElement).checked}));
        } else {
            setFormData(prev => ({...prev, [name]: value}));
        }
    };

    const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        // Filtrar ingredientes válidos
        const ingredientsPayload = ingredientRows
            .filter((r) => r.ingredientId !== null)
            .map((r) => ({ingredientId: Number(r.ingredientId), quantityNeeded: Number(r.quantityNeeded)}));

        const menuData = {
            name: formData.name,
            description: formData.description,
            category: formData.category || undefined,
            price: Math.floor(Number(formData.price)),
            disponibility: formData.disponibility,
            estimatedTime: formData.estimatedTime ? Number(formData.estimatedTime) : 0,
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
                    queryClient.invalidateQueries({queryKey: ["menus"]});
                    setFormData({ name: "", description: "", category: "", price: "", disponibility: true, estimatedTime: "" });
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
                    queryClient.invalidateQueries({queryKey: ["menus"]});
                    setFormData({ name: "", description: "", category: "", price: "", disponibility: true, estimatedTime: "" });
                    setCreatedResult({menu: res, ingredients: []});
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
        setIngredientRows([...ingredientRows, {ingredientId: null, quantityNeeded: "1"}]);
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

    //CARRITO

    const [cart, setCart] = useState<CartItem[]>(() => {
      const savedCart = localStorage.getItem("cart");
      return savedCart ? JSON.parse(savedCart) : [];
    });

    const handleQuantityChange = (menuId: number, value: number) => {
      setQuantities((prev) => ({ ...prev, [menuId]: Math.max(1, value) }));
    };
  
    const [quantities, setQuantities] = useState<{ [key: number]: number }>({});
  
    const addToCart = (id: number) => {
      const numericId = Number(id);
      const quantityToAdd = quantities[numericId] || 1;
      const existingItem = cart.find((item) => item.id === numericId);
  
      let updatedCart;
      if (existingItem) {
        updatedCart = cart.map((item) =>
          item.id === numericId
            ? { ...item, quantity: item.quantity + quantityToAdd }
            : item
        );
      } else {
        updatedCart = [...cart, { id: numericId, quantity: quantityToAdd }];
      }
  
      setCart(updatedCart);
      localStorage.setItem("cart", JSON.stringify(updatedCart));
      alert(`Se agregaron ${quantityToAdd} unidad(es) al carrito 🛒`);
    };
  
    const totalItems = cart.reduce((sum, item) => sum + item.quantity, 0);

    if (isLoading) return <p>Cargando menús...</p>;
    if (error) return <p style={{color: "red"}}>Error al cargar los menús.</p>;

    return (
        <CommonLayout>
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
                            <label className="form-label">Categoría:</label>
                            <input
                                type="text"
                                name="category"
                                value={formData.category}
                                onChange={handleChange}
                                placeholder="(e.g. Ensaladas, Pastas)"
                                className="form-input"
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
                        <div className="form-group">
                            <label className="form-label">
                                Tiempo Estimado (minutos):
                            </label>
                            <input
                                type="number"
                                name="estimatedTime"
                                value={formData.estimatedTime}
                                onChange={handleChange}
                                required
                                min="1"
                                step="1"
                                className="form-input-estimated-time"
                            />
                        </div>

                        {/* Sección de ingredientes */}
                        <div className="dynamic-section">
                            <h4 className="dynamic-section-title">Ingredientes requeridos</h4>
                            {ingredientQuery.isLoading &&
                                <div className="loading-message">Cargando ingredientes...</div>}
                            {ingredientQuery.isError &&
                                <div className="error-message">Error cargando ingredientes</div>}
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
                                <br/>
                                <strong>Precio:</strong> ${createdResult.menu?.price}
                                <br/>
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
                <>
                </>
            )}

            {/* Lista de menús */}
            {/* Sección de promociones activas (lista horizontal que wrappea cuando llena el ancho) */}
            <div style={{ width: "100%", margin: "1rem 0" }}>
                <div style={{ padding: "1rem", backgroundColor: "#f0f8ff", border: "1px solid #cfe8ff", borderRadius: 8 }}>
                    <h2 style={{ color: "#0d6efd", margin: 0, paddingBottom: "0.5rem", borderBottom: "2px solid #0d6efd", textAlign: "center" }}>Promociones activas</h2>

                    {loadingPromotions ? (
                        <div style={{ textAlign: "center", padding: "1rem 0" }}>Cargando promociones...</div>
                    ) : errorPromotions ? (
                        <div style={{ textAlign: "center", color: "red", padding: "1rem 0" }}>Error al cargar promociones activas.</div>
                    ) : activePromotions && activePromotions.length > 0 ? (
                        <div className="items-grid items-grid-horizontal" style={{ marginTop: 12 }}>
                            {activePromotions.map((p) => (
                                <div key={p.id} className="grid-item" style={{ borderColor: "#0d6efd" }}>
                                    <h3 className="item-title" style={{ color: "#0d6efd" }}>{p.name}</h3>
                                    <p className="item-description">{p.description}</p>
                                    <div style={{ fontSize: "0.85rem", color: "#555" }}>
                                        {p.type ? <span style={{ marginRight: 8 }}>Tipo: {p.type}</span> : null}
                                        <span>Desde: {new Date(p.start_date).toLocaleDateString()}</span>
                                        <span style={{ marginLeft: 8 }}>Hasta: {new Date(p.end_date).toLocaleDateString()}</span>
                                    </div>
                                </div>
                            ))}
                        </div>
                    ) : (
                        <div style={{ textAlign: "center", color: "#555", padding: "1rem 0" }}>No hay promociones activas.</div>
                    )}
                </div>
            </div>

            <div style={{width: "100%", margin: "2rem 0"}}>
                {menus && menus.length > 0 ? (
                    <>
                        {/* Sección de Menús Disponibles */}
                        <div style={{
                            marginBottom: "3rem",
                            padding: "1.5rem",
                            backgroundColor: "#f8fff8",
                            border: "2px solid #28a745",
                            borderRadius: "8px"
                        }}>
                            <h2 style={{
                                color: "#28a745",
                                borderBottom: "3px solid #28a745",
                                paddingBottom: "0.5rem",
                                marginBottom: "1.5rem",
                                fontSize: "1.5rem",
                                fontWeight: "600",
                                textAlign: "center"
                            }}>
                                ✅ Menús Disponibles ({menus.filter(menu => menu.disponibility).length})
                            </h2>
                            {menus.filter(menu => menu.disponibility).length > 0 ? (
                                <div className="items-grid">
                                {menus.filter(menu => menu.disponibility).map((menu) => (
                                    <div key={menu.id} className="grid-item"
                                                style={{borderColor: "#28a745", borderWidth: "2px"}}>
                                            <h3 className="item-title" style={{color: "#28a745"}}>
                                                {menu.name} {involvedSet.has(menu.id) && <span className="availability-badge promo-badge">Promo</span>}
                                            </h3>
                                            <p className="item-description">{menu.description}</p>
                                            {menu.category ? <div style={{ fontSize: '0.85rem', color: '#666', marginTop: 6 }}>Categoría: <strong>{menu.category}</strong></div> : null}
                                            <div className="item-info">
                                                <span className="item-info-label">Precio:</span>
                                                <span className="item-info-value">${menu.price}</span>
                                            </div>
                                            <div style={{textAlign: "center", marginTop: "1rem"}}>
                                                <span
                                                    className="availability-badge availability-available">Disponible</span>
                                            </div>
                                            {menu.stockItems && menu.stockItems.length > 0 && (
                                                <div className="item-ingredients">
                                                    <h4 className="item-ingredients-title">Ingredientes:</h4>
                                                    <ul className="ingredients-list">
                                                        {menu.stockItems.map((stock) => (
                                                            <li key={stock.id} className="ingredient-item">
                                                                <span
                                                                    className="ingredient-name">{stock.ingredient.name}</span>
                                                                <span
                                                                    className="ingredient-quantity">Cantidad: {stock.quantity}</span>
                                                            </li>                                                      
                                                        ))}
                                                    </ul>
                                                </div>
                                            )}
<<<<<<< frontend/src/screens/MenuScreen.tsx
                                            {isAdmin ? (<></>): 
                                            <div style={{ marginTop: "0.5rem", display: "flex", alignItems: "center", gap: "0.5rem" }}>
                                                              <label htmlFor={`qty-${menu.id}`} style={{ fontSize: "0.9rem" }}>
                                                                Cantidad:
                                                              </label>
                                                              <input
                                                                id={`qty-${menu.id}`}
                                                                type="number"
                                                                min="1"
                                                                value={quantities[menu.id] || 1}
                                                                onChange={(e) => handleQuantityChange(menu.id, Number(e.target.value))}
                                                                style={{
                                                                  width: "60px",
                                                                  padding: "0.3rem",
                                                                  borderRadius: "4px",
                                                                  border: "1px solid #ccc",
                                                                  textAlign: "center",
                                                                }}
                                                              />
                                                          <button
                                                            style={{
                                                              backgroundColor: "#007bff",
                                                              color: "white",
                                                              border: "none",
                                                              borderRadius: "4px",
                                                              padding: "0.5rem 1rem",
                                                              cursor: "pointer",
                                                              alignSelf: "flex-start"
                                                            }}
                                                            onClick={() => addToCart(menu.id)} 
                                                          >
                                                            🛒
                                                          </button>
                                                          </div>
                                                  }
=======
                                            {isAdmin ? (
                                                <div style={{ marginTop: "0.5rem", display: "flex", gap: "0.5rem", justifyContent: "center" }}>
                                                    <button
                                                        type="button"
                                                        className="danger-button"
                                                        onClick={async () => {
                                                            if (!window.confirm(`¿Seguro que querés eliminar el menú "${menu.name}"? Esta acción no se puede deshacer.`)) return;
                                                            try {
                                                                await deleteMutation.mutateAsync(menu.id);
                                                                alert("Menú eliminado");
                                                            } catch (err) {
                                                                alert("Error eliminando el menú: " + (err instanceof Error ? err.message : String(err)));
                                                            }
                                                        }}
                                                    >Eliminar</button>
                                                </div>
                                            ) : (
                                                <div style={{ marginTop: "0.5rem", display: "flex", alignItems: "center", gap: "0.5rem" }}>
                                                    <label htmlFor={`qty-${menu.id}`} style={{ fontSize: "0.9rem" }}>
                                                        Cantidad:
                                                    </label>
                                                    <input
                                                        id={`qty-${menu.id}`}
                                                        type="number"
                                                        min="1"
                                                        value={quantities[menu.id] || 1}
                                                        onChange={(e) => handleQuantityChange(menu.id, Number(e.target.value))}
                                                        style={{
                                                            width: "60px",
                                                            padding: "0.3rem",
                                                            borderRadius: "4px",
                                                            border: "1px solid #ccc",
                                                            textAlign: "center",
                                                        }}
                                                    />
                                                    <button
                                                        style={{
                                                            backgroundColor: "#007bff",
                                                            color: "white",
                                                            border: "none",
                                                            borderRadius: "4px",
                                                            padding: "0.5rem 1rem",
                                                            cursor: "pointer",
                                                            alignSelf: "flex-start"
                                                        }}
                                                        onClick={() => addToCart(menu.id)}
                                                    >
                                                        Agregar al carrito
                                                    </button>
                                                </div>
                                            )}
>>>>>>> frontend/src/screens/MenuScreen.tsx
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <div style={{
                                    textAlign: "center",
                                    padding: "2rem",
                                    color: "#666",
                                    fontStyle: "italic"
                                }}>
                                    No hay menús disponibles actualmente.
                                </div>
                            )}
                        </div>

                        {/* Sección de Menús No Disponibles */}
                        <div style={{
                            padding: "1.5rem",
                            backgroundColor: "#fff8f8",
                            border: "2px solid #dc3545",
                            borderRadius: "8px"
                        }}>
                            <h2 style={{
                                color: "#dc3545",
                                borderBottom: "3px solid #dc3545",
                                paddingBottom: "0.5rem",
                                marginBottom: "1.5rem",
                                fontSize: "1.5rem",
                                fontWeight: "600",
                                textAlign: "center"
                            }}>
                                ❌ Menús No Disponibles ({menus.filter(menu => !menu.disponibility).length})
                            </h2>
                                    {menus.filter(menu => !menu.disponibility).length > 0 ? (
                                <div className="items-grid">
                                    {menus.filter(menu => !menu.disponibility).map((menu) => (
                                        <div key={menu.id} className="grid-item"
                                             style={{borderColor: "#dc3545", borderWidth: "2px", opacity: 0.8}}>
                                            <h3 className="item-title" style={{color: "#dc3545"}}>
                                              {menu.name} {involvedSet.has(menu.id) && <span className="availability-badge promo-badge">Promo</span>}
                                            </h3>
                                            <p className="item-description">{menu.description}</p>
                                            {menu.category ? <div style={{ fontSize: '0.85rem', color: '#666', marginTop: 6 }}>Categoría: <strong>{menu.category}</strong></div> : null}
                                            <div className="item-info">
                                                <span className="item-info-label">Precio:</span>
                                                <span className="item-info-value">${menu.price}</span>
                                            </div>
                                            <div style={{textAlign: "center", marginTop: "1rem"}}>
                                                <span className="availability-badge availability-unavailable">No Disponible</span>
                                            </div>
                                            <p style={{
                                                margin: "0.75rem 0",
                                                color: "#dc3545",
                                                fontStyle: "italic",
                                                fontSize: "0.9rem",
                                                textAlign: "center"
                                            }}>
                                                <strong>Motivo:</strong> Ingredientes insuficientes
                                            </p>
                                            {menu.stockItems && menu.stockItems.length > 0 && (
                                                <div className="item-ingredients">
                                                    <h4 className="item-ingredients-title">Ingredientes requeridos:</h4>
                                                    <ul className="ingredients-list">
                                                        {menu.stockItems.map((stock) => (
                                                            <li key={stock.id} className="ingredient-item">
                                                                <span
                                                                    className="ingredient-name">{stock.ingredient.name}</span>
                                                                <span
                                                                    className="ingredient-quantity">Cantidad: {stock.quantity}</span>
                                                            </li>
                                                        ))}
                                                    </ul>
                                                </div>
                                            )}
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <div style={{
                                    textAlign: "center",
                                    padding: "2rem",
                                    color: "#666",
                                    fontStyle: "italic"
                                }}>
                                    Todos los menús están disponibles.
                                </div>
                            )}
                        </div>
                    </>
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
            {isAdmin ? <></> :
            <div style={{ display: "flex", justifyContent: "flex-end", marginBottom: "1rem" }}>
          <button
            onClick={() =>  window.location.href = "/cart"}
            style={{
              backgroundColor: "#28a745",
              color: "white",
              padding: "0.6rem 1.2rem",
              border: "none",
              borderRadius: "6px",
              cursor: "pointer",
              fontSize: "1rem",
              fontWeight: "bold",
            }}
          >
            🛒 ({totalItems})
          </button>
        </div>
        }
        </div>
        </CommonLayout>
    );
}