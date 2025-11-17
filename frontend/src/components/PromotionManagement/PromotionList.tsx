import React, { useEffect, useState} from "react";
import { Link } from "wouter";
import { Promotion } from "@/models/Promotion";
import { usePromotionList, usePromotionDelete } from "@/services/promotionService";

export const PromotionList: React.FC = () => {
  const { data, isLoading } = usePromotionList();
  const del = usePromotionDelete();
  const [isDark, setIsDark] = useState(false);

  useEffect(() => {
    const mq = window.matchMedia("(prefers-color-scheme: dark)");
    setIsDark(mq.matches);
    const listener = (e: MediaQueryListEvent) => setIsDark(e.matches);
    mq.addEventListener("change", listener);
    return () => mq.removeEventListener("change", listener);
  }, []);

  const handleDelete = async (id: number) => {
    if (!window.confirm("¿Eliminar promoción? Esta acción no se puede deshacer.")) return;
    try {
      await del.mutateAsync(id);
      alert("Promoción eliminada");
    } catch (e) {
      alert("Error eliminando promoción" + (e instanceof Error ? ": " + e.message : ""));
    }
  };

  const isActiveNow = (p: Promotion) => {
    const now = new Date();
    const startStr = (p as any).start_date ?? (p as any).startDate;
    const endStr = (p as any).end_date ?? (p as any).endDate;

    const parseYMD = (s?: string | null) => {
      if (!s) return null;
      const datePart = s.split("T")[0];
      const parts = datePart.split("-").map((x) => Number(x));
      if (parts.length !== 3) return null;
      return new Date(parts[0], parts[1] - 1, parts[2]);
    };

    const s = parseYMD(startStr);
    const e = parseYMD(endStr);
    if (!s || !e) return false;
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    return p.active && s <= today && today <= e;
  };

  if (isLoading) return <div>Cargando...</div>;
  if (!data) return <div>No hay promociones</div>;

  return (
    <div className="grid-container">
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 12 }}>
        <h2 className="grid-title" style={{ color: isDark ? "#f1f1f1" : "#333" }}>Promociones</h2>
        <Link href="/promotions/new">
          <button className="secondary-button">Crear promoción</button>
        </Link>
      </div>

      <div className="items-grid">
        {data.map((p) => (
          <div key={p.id} className="grid-item" style={{background: isDark ? "#1e1e1e" : "#fff", color: isDark ? "#f1f1f1" : "#333", boxShadow: isDark ? "0 4px 12px rgba(255,255,255,0.08)" : "0 4px 12px rgba(0,0,0,0.1)",}}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: 8, flexWrap: "wrap" }}>
              <div style={{ flex: 1, minWidth: 0 }}>
                <h3 className="item-title">{p.name}</h3>
                <div style={{ fontSize: "0.85rem", marginTop: 8 }}>
                  <div><strong>Vigencia:</strong> {(() => {
                    const parseYMD = (s?: string | null) => {
                      if (!s) return null;
                      const datePart = s.split("T")[0];
                      const parts = datePart.split("-").map((x) => Number(x));
                      if (parts.length !== 3) return null;
                      return new Date(parts[0], parts[1] - 1, parts[2]);
                    };
                    const sd = parseYMD((p as any).start_date ?? (p as any).startDate);
                    const ed = parseYMD((p as any).end_date ?? (p as any).endDate);
                    return `${sd ? sd.toLocaleDateString() : "-"} - ${ed ? ed.toLocaleDateString() : "-"}`;
                  })()}</div>
                  {isActiveNow(p) ? <div style={{ marginTop: 6 }}><span className="availability-badge availability-available">Vigente</span></div> : null}
                </div>
                {((p.products ?? []).length > 0) && <div style={{ marginTop: 8, color: '#666', fontSize: '0.9rem' }}><strong>Productos:</strong> {(p.products ?? []).map((pr) => pr.name).join(", ")}</div>}
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: 8, flex: '0 0 auto' }}>
                <Link href={`/promotions/${p.id}`}>
                  <button className="primary-button" style={{ padding: '0.5rem 0.9rem' }}>Editar</button>
                </Link>
                <button className="danger-button" onClick={() => handleDelete(p.id)}>Eliminar</button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default PromotionList;
