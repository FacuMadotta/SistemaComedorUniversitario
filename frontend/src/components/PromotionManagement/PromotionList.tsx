import React from "react";
import { Link } from "wouter";
import { Promotion } from "@/models/Promotion";
import { usePromotionList, usePromotionDelete } from "@/services/promotionService";

export const PromotionList: React.FC = () => {
  const { data, isLoading } = usePromotionList();
  const del = usePromotionDelete();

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
    const s = new Date((p as any).start_date ?? (p as any).startDate);
    const e = new Date((p as any).end_date ?? (p as any).endDate);
    return p.active && s <= now && now <= e;
  };

  if (isLoading) return <div>Loading...</div>;
  if (!data) return <div>No hay promociones</div>;

  return (
    <div>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <h2>Promociones</h2>
        <Link href="/promotions/new">
          <button>Crear promoción</button>
        </Link>
      </div>

      <table style={{ width: "100%", borderCollapse: "collapse" }}>
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Tipo</th>
            <th>Vigencia</th>
            <th>Activa</th>
            <th>Productos</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {data.map((p) => (
            <tr key={p.id} style={{ borderTop: "1px solid #ddd" }}>
              <td>{p.name}</td>
              <td>{(p as any).type ?? ""}</td>
              <td>
                {new Date((p as any).start_date ?? (p as any).startDate).toLocaleDateString()} - {new Date((p as any).end_date ?? (p as any).endDate).toLocaleDateString()}
                {" "}
                {isActiveNow(p) ? <strong style={{ color: "green" }}> (Vigente)</strong> : null}
              </td>
              <td>{p.active ? "Sí" : "No"}</td>
              <td>{(p.products ?? []).map((pr) => pr.name).join(", ")}</td>
              <td>
                <Link href={`/promotions/${p.id}`}>
                  <button>Editar</button>
                </Link>
                <button onClick={() => handleDelete(p.id)} style={{ marginLeft: 8 }}>
                  Eliminar
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default PromotionList;
