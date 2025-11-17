import React, { useEffect, useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { useUserInfo } from "@/services/AuthUtils";
import logoFiuba from "@/imgs/logo_fiuba.png";

export const MainScreen = () => {
  const user = useUserInfo();
  const [isDark, setIsDark] = useState(false);

  useEffect(() => {
    const mq = window.matchMedia("(prefers-color-scheme: dark)");
    setIsDark(mq.matches);

    const listener = (e: MediaQueryListEvent) => setIsDark(e.matches);
    mq.addEventListener("change", listener);
    return () => mq.removeEventListener("change", listener);
  }, []);

  const cardStyle = {
    maxWidth: "800px",
    margin: "0 auto",
    padding: "2rem",
    borderRadius: "12px",
    transition: "0.3s",
    background: isDark ? "#1e1e1e" : "white",
    color: isDark ? "#f1f1f1" : "black",
    boxShadow: isDark
      ? "0 4px 12px rgba(255,255,255,0.08)"
      : "0 4px 12px rgba(0,0,0,0.1)"
  };

  const buttonRowStyle = {
    display: "flex",
    gap: "12px",
    marginTop: "20px",
    flexWrap: "wrap" as const
  };

  const buttonStyle: React.CSSProperties = {
    padding: "10px 16px",
    borderRadius: "8px",
    border: "none",
    cursor: "pointer",
    textDecoration: "none",
    fontWeight: 500,
    background: isDark ? "#2d2d2d" : "#e8e8e8",
    color: isDark ? "white" : "black",
    boxShadow: isDark
      ? "0 2px 6px rgba(255,255,255,0.08)"
      : "0 2px 6px rgba(0,0,0,0.15)",
    transition: "all 0.2s ease",
  };
  

  const renderMessageByRole = () => {
    if (!user) return <p>Cargando información del usuario...</p>;

    const actionButtons: { href: string; label: string }[] = [];

    if (user.role === "ROLE_USER") {
      actionButtons.push(
        { href: "/menu", label: "🛍️ Ver menús disponibles" },
        { href: "/myorders", label: "Historial" },
        { href: "/cart", label: "Ver carrito" },
        { href: "/profile", label: "Ver mi perfil" },
      );
    }

    if (user.role === "ROLE_ADMIN") {
      actionButtons.push(
        { href: "/menu", label: "Menús" },
        { href: "/ingredients", label: "Ingredientes" },
        { href: "/promotions", label: "Promociones" },
        { href: "/stats", label: "Estadísticas" },
        { href: "/orders", label: "Órdenes" },
        { href: "/users", label: "Editar Usuarios" },
        { href: "/profile", label: "Ver mi perfil" },
      );
    }

    if (user.role === "ROLE_CHEF") {
      actionButtons.push(
        { href: "/orders", label: "Pedidos Pendientes" },
        { href: "/profile", label: "Ver mi perfil" },
      );
    }

    return (
      <>
        {user.role === "ROLE_USER" && (
          <>
            <p>Como <strong>Usuario</strong> podés:</p>
            <ul>
              <li>🛍️ Ver menús disponibles</li>
              <li>🛒 Agregar productos al carrito</li>
              <li>📦 Realizar pedidos</li>
              <li>🔎 Consultar el estado de tus pedidos</li>
            </ul>
          </>
        )}

        {user.role === "ROLE_ADMIN" && (
          <>
            <p>Como <strong>Administrador</strong> tenés acceso a:</p>
            <ul>
              <li>📋 Gestión completa de menús</li>
              <li>🥦 Administración de ingredientes</li>
              <li>🏷️ Gestión de promociones</li>
              <li>👥 Control de usuarios</li>
              <li>📊 Estadísticas de ventas</li>
            </ul>
          </>
        )}

        {user.role === "ROLE_CHEF" && (
          <>
            <p>Como <strong>Chef</strong> podés:</p>
            <ul>
              <li>🍽️ Ver pedidos pendientes</li>
              <li>⏱️ Actualizar estados de preparación</li>
            </ul>
          </>
        )}

        <div style={buttonRowStyle}>
          {actionButtons.map(btn => (
            <a
            key={btn.href}
            href={btn.href}
            style={buttonStyle}
            onMouseEnter={(e) => {
              const el = e.currentTarget;
              el.style.transform = "translateY(-2px)";
              el.style.background = isDark ? "#3a3a3a" : "#f3f3f3";
              el.style.boxShadow = isDark
                ? "0 4px 10px rgba(255,255,255,0.12)"
                : "0 4px 10px rgba(0,0,0,0.2)";
            }}
            onMouseLeave={(e) => {
              const el = e.currentTarget;
              el.style.transform = "translateY(0)";
              el.style.background = isDark ? "#2d2d2d" : "#e8e8e8";
              el.style.boxShadow = isDark
                ? "0 2px 6px rgba(255,255,255,0.08)"
                : "0 2px 6px rgba(0,0,0,0.15)";
            }}>
            {btn.label}
            </a>
          ))}
        </div>
      </>
    );
  };

  return (
    <CommonLayout>
      <div style={cardStyle}>
        <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
              <img
                    src={logoFiuba}
                    alt="FIUBA Logo"
                    style={{
                      width: "80px",
                      height: "80px",
                      objectFit: "contain",
                      filter: "invert(36%) sepia(97%) saturate(2490%) hue-rotate(179deg) brightness(93%) contrast(101%)"
                    }}
                  />
                  <h1>👋 ¡Bienvenido/a al Comedor FIUBA!</h1>
          </div>
        {renderMessageByRole()}

        <hr style={{ margin: "2rem 0", opacity: isDark ? 0.3 : 0.6 }} />

        <h2>📬 Información de contacto</h2>
        <p>Si necesitás ayuda podés comunicarte con nosotros:</p>

        <ul style={{ lineHeight: "1.8" }}>
          <li>
            📍 <strong>Dirección:</strong> Av. Paseo Colón 850
          </li>
          <li>
            ✉️ <strong>Email:</strong> cafeteriafiuba@gmail.com
          </li>
          <li>
            📞 <strong>Teléfono:</strong> +54 11 5285-0604
          </li>
        </ul>

        <p style={{ marginTop: "2rem", fontSize: "0.9rem", opacity: 0.6 }}>
          © {new Date().getFullYear()} Comedor FIUBA — Facultad de Ingeniería (UBA)
        </p>
      </div>
    </CommonLayout>
  );
};
