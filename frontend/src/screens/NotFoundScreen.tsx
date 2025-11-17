import React, { useEffect, useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import logoFiuba from "@/imgs/logo_fiuba.png";

const NotFoundScreen = () => {
  const [isDark, setIsDark] = useState(false);

  useEffect(() => {
    const mq = window.matchMedia("(prefers-color-scheme: dark)");
    setIsDark(mq.matches);

    const listener = (e: MediaQueryListEvent) => setIsDark(e.matches);
    mq.addEventListener("change", listener);
    return () => mq.removeEventListener("change", listener);
  }, []);

  const cardStyle: React.CSSProperties = {
    maxWidth: "800px",
    margin: "0 auto",
    padding: "2rem",
    borderRadius: "12px",
    transition: "0.3s",
    background: isDark ? "#1e1e1e" : "white",
    color: isDark ? "#f1f1f1" : "black",
    boxShadow: isDark
      ? "0 4px 12px rgba(255,255,255,0.08)"
      : "0 4px 12px rgba(0,0,0,0.1)",
    textAlign: "center",
  };

  const buttonStyle: React.CSSProperties = {
    padding: "10px 16px",
    borderRadius: "8px",
    border: "none",
    cursor: "pointer",
    textDecoration: "none",
    fontWeight: 600,
    background: isDark ? "#2d2d2d" : "#e8e8e8",
    color: isDark ? "white" : "black",
    boxShadow: isDark
      ? "0 2px 6px rgba(255,255,255,0.08)"
      : "0 2px 6px rgba(0,0,0,0.15)",
  };

  return (
    <CommonLayout>
      <div style={cardStyle}>
        <div style={{ display: "flex", alignItems: "center", gap: "12px", justifyContent: "center" }}>
          <img
            src={logoFiuba}
            alt="FIUBA Logo"
            style={{
              width: "72px",
              height: "72px",
              objectFit: "contain",
              filter: "invert(36%) sepia(97%) saturate(2490%) hue-rotate(179deg) brightness(93%) contrast(101%)"
            }}
          />
          <h1 style={{ margin: 0 }}>404 — Página no encontrada</h1>
        </div>

        <p style={{ marginTop: "1rem" }}>
          Parece que la URL que buscás no existe.
        </p>

        <div style={{ marginTop: "1.5rem" }}>
          <a href="/" style={buttonStyle}>Ir al inicio</a>
        </div>

        <p style={{ marginTop: "2rem", fontSize: "0.9rem", opacity: 0.6 }}>
          © {new Date().getFullYear()} Comedor FIUBA — Facultad de Ingeniería (UBA)
        </p>
      </div>
    </CommonLayout>
  );
};

export default NotFoundScreen;
