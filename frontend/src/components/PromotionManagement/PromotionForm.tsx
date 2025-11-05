import React, { useEffect, useState } from "react";
import { useMenuList } from "@/services/menuService";
import { usePromotionCreate, useEditPromotion, usePromotion } from "@/services/promotionService";
import { PromotionCreateRequest, PromotionUpdateRequest } from "@/models/Promotion";

type Props = {
  id?: string | number;
  onSaved?: () => void;
};

export const PromotionForm: React.FC<Props> = ({ id, onSaved }) => {
  const editingId = id ? Number(id) : undefined;
  const { data: menus } = useMenuList();
  const promotionQuery = usePromotion(editingId ?? "");

  const create = usePromotionCreate();
  const update = useEditPromotion();

  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [type, setType] = useState<"2x1" | "porcentaje" | "porcentaje_producto">("2x1");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [active, setActive] = useState(true);

  const [conditions, setConditions] = useState<{
    condition_type: string;
    condition_value?: string;
    amount?: number | null;
    week_day?: number | null;
  }[]>([]);

  const [benefit, setBenefit] = useState<{
    benefit_type: string;
    value: string;
    target_product_id?: number | null;  
  }>({ benefit_type: "", value: "0", target_product_id: null });

  useEffect(() => {
    if (editingId && promotionQuery.data) {
      const p = promotionQuery.data;
      setName(p.name);
      setDescription((p as any).description ?? "");
      // p.start_date expected as YYYY-MM-DD or ISO date string
      setStartDate((p as any).start_date?.split?.("T")?.[0] ?? (p as any).start_date ?? "");
      setEndDate((p as any).end_date?.split?.("T")?.[0] ?? (p as any).end_date ?? "");
  setActive(p.active ?? true);
      // Attempt to map existing conditions/benefits if returned by backend
      if ((p as any).conditions) {
        setConditions((p as any).conditions.map((c: any) => ({
          condition_type: c.condition_type,
          condition_value: c.condition_value,
          amount: c.amount ?? null,
          week_day: c.week_day ?? null,
        })));
      }
      if ((p as any).benefits) {
        setBenefit({
          benefit_type: (p as any).benefits.benefit_type,
          value: String((p as any).benefits.value ?? "0"),
          target_product_id: (p as any).benefits.target_product_id ?? null,
        });
      }
    }
  }, [editingId, promotionQuery.data]);

  useEffect(() => {
    if (type === "2x1") {
      setBenefit((b) => {
        if (b.benefit_type !== "BUY_X_GET_Y_FREE") {
          return { ...b, benefit_type: "BUY_X_GET_Y_FREE", value: "0", target_product_id: null };
        }
        return b;
      });
    } else if (type === "porcentaje") {
      // default to percentage discount for total amount promotions
      setBenefit((b) => {
        if (b.benefit_type !== "PERCENTAGE_DISCOUNT") {
          return { ...b, benefit_type: "PERCENTAGE_DISCOUNT", value: "0", target_product_id: null };
        }
        return b;
      });
    } else if (type === "porcentaje_producto") {
      // product percentage should map to PRODUCT_DISCOUNT token
      setBenefit((b) => {
        if (b.benefit_type !== "PRODUCT_DISCOUNT") {
          return { ...b, benefit_type: "PRODUCT_DISCOUNT", value: "0", target_product_id: null };
        }
        return b;
      });
    } else {
      setBenefit((b) =>
        b.benefit_type === "BUY_X_GET_Y_FREE" || (b.benefit_type === "PERCENTAGE_DISCOUNT" && type !== "porcentaje") ? { ...b, benefit_type: "", value: "0", target_product_id: null } : b
      );
    }
  }, [type]);

  const validate = (): string | null => {
    if (!name) return "Nombre requerido";
    if (name.trim().length > 50) return "El nombre no puede superar los 50 caracteres";
    if (!startDate || !endDate) return "Fechas requeridas";
    if (new Date(startDate) > new Date(endDate)) return "Fecha inicio mayor a fin";
    if ((description ?? "").trim().length > 100) return "La descripción no puede superar los 100 caracteres";
    if (type === "porcentaje_producto") {
      if (!benefit.target_product_id) return "Seleccione un producto objetivo para la promoción por porcentaje";
      if (!benefit.value || Number(benefit.value) <= 0) return "Ingrese un porcentaje mayor a 0";
    }
    if (type === "2x1" || benefit.benefit_type === "BUY_X_GET_Y_FREE") {
      if (!benefit.target_product_id) return "Seleccione un producto objetivo para la promoción 2x1";
      if (!benefit.value || Number(benefit.value) <= 0) return "Ingrese la cantidad de unidades gratis mayor a 0";
    }
    return null;
  };

  const handleSubmit = async (e?: React.FormEvent) => {
    e?.preventDefault();
    const v = validate();
    if (v) return alert(v);

    const createPayload: PromotionCreateRequest = {
      name,
      description,
      start_date: startDate,
      end_date: endDate,
      active,
      conditions: conditions.length
        ? conditions.map((c) => ({
            condition_type: c.condition_type,
            condition_value: c.condition_value ?? null,
            amount: c.amount ?? null,
            week_day: c.week_day ?? null,
          }))
        : undefined,
      benefits: benefit && benefit.benefit_type ? {
        benefit_type: benefit.benefit_type,
        value: benefit.value ? Number(benefit.value) : 0,
        target_product_id: benefit.target_product_id ?? null,
      } : undefined,
    };

    const updatePayload: PromotionUpdateRequest = {
      name,
      description,
      start_date: startDate,
      end_date: endDate,
      active,
      conditions: conditions.length
        ? conditions.map((c) => ({
            condition_type: c.condition_type,
            condition_value: c.condition_value ?? null,
            amount: c.amount ?? null,
            week_day: c.week_day ?? null,
          }))
        : undefined,
      benefits: benefit && benefit.benefit_type ? {
        benefit_type: benefit.benefit_type,
        value: benefit.value ? Number(benefit.value) : 0,
        target_product_id: benefit.target_product_id ?? null,
      } : undefined,
    };

    try {
      if (editingId) {
        await update.mutateAsync({ id: editingId, payload: updatePayload });
        alert("Promoción actualizada");
      } else {
        if (!window.confirm("Confirmar creación de promoción?")) return;
        await create.mutateAsync(createPayload);
        alert("Promoción creada");
      }
      onSaved?.();
    } catch (err) {
      alert("Error guardando la promoción" + (err instanceof Error ? ": " + err.message : ""));
    }
  };

  return (
    <div className="form-container" style={{ maxWidth: 900, margin: '0 auto', alignContent: 'center' }}>
      <h2 className="form-title" style={{ textAlign: 'center', margin: '0 auto'}}>{editingId ? "Editar promoción" : "Crear promoción"}</h2>
      <form onSubmit={handleSubmit} className="centered-form">
        <div className="form-group">
          <label className="form-label">Nombre</label>
          <input className="form-input" maxLength={50} value={name} onChange={(e) => setName(e.target.value)} />
        </div>

        <div className="form-group">
          <label className="form-label">Descripción</label>
          <textarea className="form-textarea" maxLength={100} value={description} onChange={(e) => setDescription(e.target.value)} />
        </div>

        <div className="form-group">
          <label className="form-label">Tipo de promoción</label>
          <select className="form-input" value={type} onChange={(e) => setType(e.target.value as any)}>
            <option value="2x1">Producto gratis</option>
            <option value="porcentaje">Monto total (fijo / porcentaje)</option>
            <option value="porcentaje_producto">Porcentaje por producto</option>
          </select>
        </div>

        <div style={{ display: "flex", gap: 12, justifyContent: "space-between", flexWrap: "wrap" }}>
          <div className="form-group" style={{ flex: 1, minWidth: 220 }}>
            <label className="form-label">Fecha inicio</label>
            <input className="form-input" type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </div>
          <div className="form-group" style={{ flex: 1, minWidth: 220 }}>
            <label className="form-label">Fecha fin</label>
            <input className="form-input" type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </div>
          <div className="form-group" style={{ display: "flex", alignItems: "center", justifyContent: "center", minWidth: 160 }}>
            <br />
            <label className="checkbox-label">
              <input className="form-checkbox" type="checkbox" checked={active} onChange={(e) => setActive(e.target.checked)} /> Activa
            </label>
          </div>
        </div>

        <div style={{ marginTop: 12 }}>
          <h4 style={{ marginBottom: 8, color: '#333' }}>Condición</h4>
          <div style={{ display: "flex", gap: 16, flexWrap: "wrap", alignItems: "center", justifyContent: "center" }}>
            <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }}
              value={conditions[0]?.condition_type ?? ""}
              onChange={(e) => {
                const newType = e.target.value;
                setConditions([{ ...(conditions[0] ?? {}), condition_type: newType }]);
              }}
            >
              <option value="">-- ninguno --</option>
              <option value="MINIMUM_QUANTITY">Cantidad mínima producto</option>
              <option value="MINIMUM_AMOUNT">Monto mínimo</option>
              <option value="SPECIFIC_DAY">Día específico</option>
              <option value="CATEGORY_COUNT">Cantidad por categoría</option>
            </select>

            {conditions[0]?.condition_type === "MINIMUM_QUANTITY" && (
              <>
                <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={conditions[0]?.condition_value ?? ""} onChange={(e) => setConditions([{ ...(conditions[0] ?? {}), condition_value: e.target.value }])}>
                  <option value="">-- ninguno --</option>
                  {menus?.map((m) => (
                    <option key={m.id} value={String(m.id)}>
                      {m.name}
                    </option>
                  ))}
                </select>
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" placeholder="Cantidad mínima" value={conditions[0]?.amount ?? ""} onChange={(e) => setConditions([{ ...(conditions[0] ?? {}), amount: e.target.value ? Number(e.target.value) : null }])} />
              </>
            )}

            {conditions[0]?.condition_type === "MINIMUM_AMOUNT" && (
              <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} type="number" step="0.01" placeholder="Monto mínimo" value={conditions[0]?.amount ?? ""} onChange={(e) => setConditions([{ ...(conditions[0] ?? {}), amount: e.target.value ? Number(e.target.value) : null }])} />
            )}

            {conditions[0]?.condition_type === "SPECIFIC_DAY" && (
              <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={conditions[0]?.week_day ?? ""} onChange={(e) => setConditions([{ ...(conditions[0] ?? {}), week_day: e.target.value ? Number(e.target.value) : null }])}>
                <option value="">-- ninguno --</option>
                <option value={1}>Lunes</option>
                <option value={2}>Martes</option>
                <option value={3}>Miércoles</option>
                <option value={4}>Jueves</option>
                <option value={5}>Viernes</option>
                <option value={6}>Sábado</option>
                <option value={7}>Domingo</option>
              </select>
            )}

            {conditions[0]?.condition_type === "CATEGORY_COUNT" && (
              <>
                <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} placeholder="Categoría objetivo" value={conditions[0]?.condition_value ?? ""} onChange={(e) => setConditions([{ ...(conditions[0] ?? {}), condition_value: e.target.value }])} />
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" placeholder="Cantidad mínima" value={conditions[0]?.amount ?? ""} onChange={(e) => setConditions([{ ...(conditions[0] ?? {}), amount: e.target.value ? Number(e.target.value) : null }])} />
              </>
            )}
          </div>
        </div>

        <div style={{ marginTop: 12 }}>
          <h4 style={{ marginBottom: 8, color: '#333' }}>Beneficio</h4>
          <div style={{ display: "flex", gap: 16, flexWrap: "wrap", alignItems: "center", justifyContent: "center" }}>
            <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={benefit.benefit_type} onChange={(e) => setBenefit((b) => ({ ...b, benefit_type: e.target.value }))}>
              {type === "porcentaje" && (
                <>
                  <option value="PERCENTAGE_DISCOUNT">Porcentaje (monto total)</option>
                  <option value="FIXED_AMOUNT_DISCOUNT">Monto fijo</option>
                </>
              )}
              {type === "porcentaje_producto" && <option value="PRODUCT_DISCOUNT">Porcentaje (por producto)</option>}
              {type === "2x1" && <option value="BUY_X_GET_Y_FREE">Producto gratis</option>}
            </select>

            {(benefit.benefit_type === "PERCENTAGE_DISCOUNT" || benefit.benefit_type === "PRODUCT_DISCOUNT") && (
              <>
                {benefit.benefit_type === "PRODUCT_DISCOUNT" && (
                  <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={benefit.target_product_id ?? ""} onChange={(e) => setBenefit((b) => ({ ...b, target_product_id: e.target.value ? Number(e.target.value) : null }))}>
                    <option value="">-- ninguno --</option>
                    {menus?.map((m) => (
                      <option key={m.id} value={m.id}>
                        {m.name}
                      </option>
                    ))}
                  </select>
                )}
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" step="0.01" placeholder="% Descuento" value={benefit.value} onChange={(e) => setBenefit((b) => ({ ...b, value: e.target.value }))} />
              </>
            )}

            {benefit.benefit_type === "FIXED_AMOUNT_DISCOUNT" && (
              <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} type="number" step="0.01" placeholder="Valor a descontar" value={benefit.value} onChange={(e) => setBenefit((b) => ({ ...b, value: e.target.value }))} />
            )}

            {benefit.benefit_type === "BUY_X_GET_Y_FREE" && (
              <>
                <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={benefit.target_product_id ?? ""} onChange={(e) => setBenefit((b) => ({ ...b, target_product_id: e.target.value ? Number(e.target.value) : null }))}>
                  <option value="">-- ninguno --</option>
                  {menus?.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.name}
                    </option>
                  ))}
                </select>
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" placeholder="Unidades gratis" value={benefit.value} onChange={(e) => setBenefit((b) => ({ ...b, value: e.target.value }))} />
              </>
            )}
          </div>
        </div>

        <div className="button-container">
          <button type="submit" className="primary-button">{editingId ? "Actualizar" : "Crear"}</button>
        </div>
      </form>
    </div>
  );
};

export default PromotionForm;
