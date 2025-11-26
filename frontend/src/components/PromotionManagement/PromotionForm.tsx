import React, { useEffect, useRef, useState } from "react";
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

  const [isDark, setIsDark] = useState(false);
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

  // temp editor for adding new conditions to the list
  const [tempCondition, setTempCondition] = useState<{
    condition_type: string;
    condition_value?: string;
    amount?: number | null;
    week_day?: number | null;
  }>({ condition_type: "", condition_value: undefined, amount: null, week_day: null });

  const [editingConditionIndex, setEditingConditionIndex] = useState<number | null>(null);

  const [benefit, setBenefit] = useState<{
    benefit_type: string;
    value: string;
    target_product_id?: number | null;  
    target_category?: string | null;
  }>({ benefit_type: "", value: "0", target_product_id: null });
  const [initializing, setInitializing] = useState(false);
  const productSelectRef = useRef<HTMLSelectElement | null>(null);

  useEffect(() => {
    const mq = window.matchMedia("(prefers-color-scheme: dark)");
    setIsDark(mq.matches);
    const listener = (e: MediaQueryListEvent) => setIsDark(e.matches);
    mq.addEventListener("change", listener);
    return () => mq.removeEventListener("change", listener);
  }, []);

  useEffect(() => {
    if (editingId && promotionQuery.data) {
      setInitializing(true);
      const p = promotionQuery.data;
      setName(p.name);
      setDescription((p as any).description ?? "");
      // p.start_date expected as YYYY-MM-DD or ISO date string
      setStartDate((p as any).start_date?.split?.("T")?.[0] ?? (p as any).start_date ?? "");
      setEndDate((p as any).end_date?.split?.("T")?.[0] ?? (p as any).end_date ?? "");
  setActive(p.active ?? true);
      if ((p as any).type) {
        setType((p as any).type);
      } else if ((p as any).benefits) {
        const bt = (p as any).benefits.benefit_type;
        if (bt === "BUY_X_GET_Y_FREE") setType("2x1");
        else if (bt === "PERCENTAGE_DISCOUNT" || bt === "FIXED_AMOUNT_DISCOUNT") setType("porcentaje");
        else if (bt === "PRODUCT_DISCOUNT") setType("porcentaje_producto");
      }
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
          target_category: (p as any).benefits.target_category ?? null,
        });
      }
      setTimeout(() => setInitializing(false), 0);
    }
  }, [editingId, promotionQuery.data]);

  const showCondition = (c: { condition_type: string; condition_value?: string; amount?: number | null; week_day?: number | null; }) => {
    if (!c || !c.condition_type) return '';
    const type = c.condition_type;
    if (type === 'MINIMUM_QUANTITY') {
      const menu = menus?.find((m) => String(m.id) === String(c.condition_value));
      if (menu) return `Cantidad mínima: ${c.amount ?? ''} × ${menu.name}`;
      return `Cantidad mínima: ${c.amount ?? ''}`;
    }
    if (type === 'MINIMUM_AMOUNT') return `Monto mínimo: ${c.amount ?? ''}`;
    if (type === 'SPECIFIC_DAY') {
      const days = [null, 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado', 'Domingo'];
      return `Día específico: ${days[c.week_day ?? 0] ?? c.week_day}`;
    }
    if (type === 'CATEGORY_COUNT') return `Cantidad en categoría "${c.condition_value ?? ''}": ${c.amount ?? ''}`;
    if (type === 'FIUBA_MAIL') return 'Solo mails @fi.uba.ar';
    if (type === 'AFTER_HOURS') return `Desde la hora: ${c.amount ?? ''}`;
    return type;
  };

  useEffect(() => {
    if (initializing) return;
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

  // Clear incompatible target fields when benefit type changes
  useEffect(() => {
    if (benefit.benefit_type === "FREE_CATEGORY_ITEM") {
      // ensure no product id is sent
      setBenefit((b) => ({ ...b, target_product_id: null }));
    } else if (benefit.benefit_type === "BUY_X_GET_Y_FREE") {
      // ensure no target category is sent
      setBenefit((b) => ({ ...b, target_category: null }));
    } else {
      // for other benefit types, clear both optional fields
      setBenefit((b) => ({ ...b, target_product_id: b.target_product_id ?? null, target_category: b.target_category ?? null }));
    }
  }, [benefit.benefit_type]);

  const validate = (): string | null => {
    if (!name) return "Nombre requerido";
    if (name.trim().length > 50) return "El nombre no puede superar los 50 caracteres";
    if (!startDate || !endDate) return "Fechas requeridas";
    const parseYMD = (s?: string) => {
      if (!s) return null;
      const datePart = String(s).split("T")[0];
      const parts = datePart.split("-").map((x) => Number(x));
      if (parts.length !== 3 || parts.some(isNaN)) return null;
      return new Date(parts[0], parts[1] - 1, parts[2]);
    };

    const sd = parseYMD(startDate);
    const ed = parseYMD(endDate);
    if (!sd || !ed) return "Fechas inválidas";
    if (sd > ed) return "La fecha de inicio no puede ser mayor que la fecha de fin";
    if ((description ?? "").trim().length > 100) return "La descripción no puede superar los 100 caracteres";
    if (type === "porcentaje_producto") {
      const domSelected = productSelectRef.current?.value ? Number(productSelectRef.current.value) : null;
      if (!benefit.target_product_id && !domSelected) return "Seleccione un producto objetivo para la promoción por porcentaje";
      if (!benefit.value || Number(benefit.value) <= 0) return "Ingrese un porcentaje mayor a 0";
      if (Number(benefit.value) > 100) return "El porcentaje no puede ser mayor a 100";
    }

    // For percentage discounts on total amount
    if (benefit.benefit_type === "PERCENTAGE_DISCOUNT") {
      if (!benefit.value || Number(benefit.value) <= 0) return "Ingrese un porcentaje mayor a 0";
      if (Number(benefit.value) > 100) return "El porcentaje no puede ser mayor a 100";
    }
    // Require target product only when the benefit is a buy X get Y free on a specific product
    if (benefit.benefit_type === "BUY_X_GET_Y_FREE") {
      const domSelected = productSelectRef.current?.value ? Number(productSelectRef.current.value) : null;
      if (!benefit.target_product_id && !domSelected) return "Seleccione un producto objetivo para la promoción 2x1";
      if (!benefit.value || Number(benefit.value) <= 0) return "Ingrese la cantidad de unidades gratis mayor a 0";
    }
    if (conditions) {
      // Normalize and validate numeric `amount` values safely (treat "" as null)
      for (let i = 0; i < conditions.length; i++) {
        const c = conditions[i];
        const needsAmount = c.condition_type === "MINIMUM_QUANTITY" || c.condition_type === "CATEGORY_COUNT" || c.condition_type === "MINIMUM_AMOUNT";
        const raw = c.amount;
        const hasRaw = raw !== null && raw !== undefined && String(raw) !== "";
        const numeric = hasRaw ? Number(raw) : null;

        if (needsAmount && (numeric === null || isNaN(numeric))) return `Condición ${i + 1} (${c.condition_type}): ingrese una cantidad válida`;
        // Allow 0 for AFTER_HOURS (hour can be 0). For other amount-requiring conditions, must be > 0.
        if (numeric !== null && !isNaN(numeric) && needsAmount && numeric <= 0) return `Condición ${i + 1} (${c.condition_type}): ingrese una cantidad mayor a 0 (valor actual: ${numeric})`;
        if (c.condition_type === "SPECIFIC_DAY" && (c.week_day === null || c.week_day === undefined)) return `Condición ${i + 1} (SPECIFIC_DAY): seleccione un día específico`;
        if (c.condition_type === "AFTER_HOURS") {
          if (numeric === null || isNaN(numeric) || numeric < 0 || numeric > 24) return `Condición ${i + 1} (AFTER_HOURS): ingrese una hora válida (0-24)`;
        }
        if (c.condition_type === "MINIMUM_QUANTITY" && !c.condition_value) return `Condición ${i + 1} (MINIMUM_QUANTITY): seleccione un producto objetivo`;
        if (c.condition_type === "CATEGORY_COUNT" && !c.condition_value) return `Condición ${i + 1} (CATEGORY_COUNT): ingrese una categoría objetivo`;
      }
    }
    if (benefit.benefit_type === "FREE_CATEGORY_ITEM") {
      if (!benefit.target_category) return "Ingrese la categoría objetivo para el beneficio de producto gratis por categoría";
      if (!benefit.value || Number(benefit.value) <= 0) return "Ingrese una cantidad de unidades gratis mayor a 0";
    }
    return null;
  };

  const handleSubmit = async (e?: React.FormEvent) => {
    e?.preventDefault();
    const v = validate();
    if (v) return alert(v);

    const buildBenefitsPayload = () => {
      if (!benefit || !benefit.benefit_type) return undefined;
      const domSelected = productSelectRef.current?.value ? Number(productSelectRef.current.value) : null;
      const effectiveTarget = benefit.target_product_id ?? domSelected ?? null;

      const base: any = {
        benefit_type: benefit.benefit_type,
        value: benefit.value ? Number(benefit.value) : 0,
      };
      if (benefit.benefit_type === "BUY_X_GET_Y_FREE") {
        base.target_product_id = effectiveTarget;
      }
      if (benefit.benefit_type === "FREE_CATEGORY_ITEM") {
        base.target_category = benefit.target_category ?? null;
      }
      if (benefit.benefit_type === "PRODUCT_DISCOUNT") {
        base.target_product_id = effectiveTarget;
      }
      return base;
    };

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
            amount: c.amount !== undefined && c.amount !== null && String(c.amount) !== "" ? Number(c.amount) : null,
            week_day: c.week_day ?? null,
          }))
        : undefined,
      benefits: buildBenefitsPayload(),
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
      benefits: buildBenefitsPayload(),
    };

    console.log("Submitting promotion payload benefits:", buildBenefitsPayload());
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
    <div className="form-container" style={{ maxWidth: 900, margin: '0 auto', alignContent: 'center', background: isDark ? "#1e1e1e" : "#fff"}}>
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
          <h4 style={{ marginBottom: 8, color: isDark ? "#fff" : "#333" }}>Condición</h4>
          <div style={{ display: "flex", gap: 16, flexWrap: "wrap", alignItems: "center", justifyContent: "center" }}>
            <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }}
              value={tempCondition.condition_type ?? ""}
              onChange={(e) => setTempCondition({ ...tempCondition, condition_type: e.target.value })}
            >
              <option value="">-- ninguno --</option>
              <option value="MINIMUM_QUANTITY">Cantidad mínima producto</option>
              <option value="MINIMUM_AMOUNT">Monto mínimo</option>
              <option value="SPECIFIC_DAY">Día específico</option>
              <option value="CATEGORY_COUNT">Cantidad por categoría</option>
              <option value="FIUBA_MAIL">Mail FIUBA</option>
              <option value="AFTER_HOURS">Después de la hora</option>
            </select>

            {tempCondition.condition_type === "MINIMUM_QUANTITY" && (
              <>
                <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={tempCondition.condition_value ?? ""} onChange={(e) => setTempCondition({ ...tempCondition, condition_value: e.target.value })}>
                  <option value="">-- ninguno --</option>
                  {menus?.map((m) => (
                    <option key={m.id} value={String(m.id)}>
                      {m.name}
                    </option>
                  ))}
                </select>
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" min="0" placeholder="Cantidad mínima" value={tempCondition.amount ?? ""} onChange={(e) => {
                  const v = e.target.value ? Number(e.target.value) : null;
                  setTempCondition({ ...tempCondition, amount: v !== null ? Math.max(0, v) : null });
                }} />
              </>
            )}

            {tempCondition.condition_type === "MINIMUM_AMOUNT" && (
              <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} type="number" min="0" step="0.01" placeholder="Monto mínimo" value={tempCondition.amount ?? ""} onChange={(e) => {
                const v = e.target.value ? Number(e.target.value) : null;
                setTempCondition({ ...tempCondition, amount: v !== null ? Math.max(0, v) : null });
              }} />
            )}

            {tempCondition.condition_type === "SPECIFIC_DAY" && (
              <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={tempCondition.week_day ?? ""} onChange={(e) => setTempCondition({ ...tempCondition, week_day: e.target.value ? Number(e.target.value) : null })}>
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

            {tempCondition.condition_type === "CATEGORY_COUNT" && (
              <>
                <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} placeholder="Categoría objetivo" value={tempCondition.condition_value ?? ""} onChange={(e) => setTempCondition({ ...tempCondition, condition_value: e.target.value })} />
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" min="0" placeholder="Cantidad mínima" value={tempCondition.amount ?? ""} onChange={(e) => {
                  const v = e.target.value ? Number(e.target.value) : null;
                  setTempCondition({ ...tempCondition, amount: v !== null ? Math.max(0, v) : null });
                }} />
              </>
            )}

            {tempCondition.condition_type === "AFTER_HOURS" && (
              <>
                <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} type="number" min="0" max="24" placeholder="Hora (0-24)" value={tempCondition.amount ?? ""} onChange={(e) => {
                  const v = e.target.value ? Number(e.target.value) : null;
                  setTempCondition({ ...tempCondition, amount: v !== null ? Math.max(0, Math.min(24, v)) : null });
                }} />
              </>
            )}

            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <button
                type="button"
                className="secondary-button"
                onClick={() => {
                  if (!tempCondition.condition_type) return alert('Seleccione un tipo de condición antes de agregar');
                  if (editingConditionIndex !== null && editingConditionIndex >= 0 && editingConditionIndex < conditions.length) {
                    const next = [...conditions];
                    next[editingConditionIndex] = tempCondition;
                    setConditions(next);
                    setEditingConditionIndex(null);
                  } else {
                    setConditions([...conditions, tempCondition]);
                  }

                  setTempCondition({ condition_type: "", condition_value: undefined, amount: null, week_day: null });
                }}
              >
                {editingConditionIndex !== null ? "Confirmar edición" : "Agregar condición"}
              </button>

              {editingConditionIndex !== null && (
                <button
                  type="button"
                  className="secondary-button"
                  onClick={() => {
                    setEditingConditionIndex(null);
                    setTempCondition({ condition_type: "", condition_value: undefined, amount: null, week_day: null });
                  }}
                >
                  Cancelar
                </button>
              )}
            </div>
          </div>

          {conditions.length > 0 && (
            <div style={{ marginTop: 12 }}>
              <h5 style={{ marginBottom: 8 }}>Condiciones añadidas</h5>
              <ul style={{ listStyle: 'none', padding: 0, margin: 0 }}>
                {conditions.map((c, idx) => (
                  <li key={idx} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '6px 0' }}>
                    <div style={{ color: '#333' }}>
                      <span>{showCondition(c)}</span>
                    </div>
                    <div style={{ display: 'flex', gap: 8 }}>
                      <button
                        type="button"
                        className="secondary-button"
                        onClick={() => {
                          // populate editor with existing condition
                          setTempCondition({
                            condition_type: c.condition_type,
                            condition_value: c.condition_value,
                            amount: c.amount ?? null,
                            week_day: c.week_day ?? null,
                          });
                          setEditingConditionIndex(idx);
                        }}
                      >
                        Editar
                      </button>
                      <button type="button" className="danger-button" onClick={() => {
                        setConditions(conditions.filter((_, i) => i !== idx));
                        if (editingConditionIndex !== null) {
                          if (editingConditionIndex === idx) {
                            setEditingConditionIndex(null);
                            setTempCondition({ condition_type: "", condition_value: undefined, amount: null, week_day: null });
                          } else if (editingConditionIndex > idx) {
                            setEditingConditionIndex(editingConditionIndex - 1);
                          }
                        }
                      }}>Eliminar</button>
                    </div>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>

        <div style={{ marginTop: 12 }}>
          <h4 style={{ marginBottom: 8, color: isDark ? "#fff" : "#333" }}>Beneficio</h4>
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
              {/* Additional benefit: free item from a category (only for 2x1 promotions) */}
              {type === "2x1" && <option value="FREE_CATEGORY_ITEM">Producto gratis por categoría</option>}
            </select>

            {(benefit.benefit_type === "PERCENTAGE_DISCOUNT" || benefit.benefit_type === "PRODUCT_DISCOUNT") && (
              <>
                {benefit.benefit_type === "PRODUCT_DISCOUNT" && (
                  <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={benefit.target_product_id ?? ""} onChange={(e) => {
                    const val = e.target.value ? Number(e.target.value) : null;
                    setBenefit((b) => ({ ...b, target_product_id: val }));
                  }}>
                    <option value="">-- ninguno --</option>
                    {menus?.map((m) => (
                      <option key={m.id} value={m.id}>
                        {m.name}
                      </option>
                    ))}
                  </select>
                )}
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" min="0" max="100" step="0.01" placeholder="% Descuento" value={benefit.value} onChange={(e) => {
                  const raw = e.target.value;
                  const num = Number(raw);
                  if (raw === "" || isNaN(num)) {
                    setBenefit((b) => ({ ...b, value: raw }));
                  } else {
                    const clamped = Math.min(100, Math.max(0, num));
                    setBenefit((b) => ({ ...b, value: String(clamped) }));
                  }
                }} />
              </>
            )}

            {benefit.benefit_type === "FIXED_AMOUNT_DISCOUNT" && (
              <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} type="number" min="0" step="0.01" placeholder="Valor a descontar" value={benefit.value} onChange={(e) => {
                const raw = e.target.value;
                const num = Number(raw);
                setBenefit((b) => ({ ...b, value: raw !== "" && !isNaN(num) && num < 0 ? "0" : raw }));
              }} />
            )}

            {benefit.benefit_type === "BUY_X_GET_Y_FREE" && (
              <>
                <select className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} value={benefit.target_product_id ?? ""} onChange={(e) => {
                  const val = e.target.value ? Number(e.target.value) : null;
                  setBenefit((b) => ({ ...b, target_product_id: val }));
                }}>
                  <option value="">-- ninguno --</option>
                  {menus?.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.name}
                    </option>
                  ))}
                </select>
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" min="0" placeholder="Unidades gratis" value={benefit.value} onChange={(e) => {
                  const raw = e.target.value;
                  const num = Number(raw);
                  setBenefit((b) => ({ ...b, value: raw !== "" && !isNaN(num) && num < 0 ? "0" : raw }));
                }} />
              </>
            )}

            {benefit.benefit_type === "FREE_CATEGORY_ITEM" && (
              <>
                <input className="form-input" style={{ minWidth: 220, flex: '0 0 220px' }} placeholder="Categoría objetivo" value={benefit.target_category ?? ""} onChange={(e) => setBenefit((b) => ({ ...b, target_category: e.target.value ?? null }))} />
                <input className="form-input" style={{ minWidth: 160, flex: '0 0 160px' }} type="number" min="0" placeholder="Unidades gratis" value={benefit.value} onChange={(e) => {
                  const raw = e.target.value;
                  const num = Number(raw);
                  setBenefit((b) => ({ ...b, value: raw !== "" && !isNaN(num) && num < 0 ? "0" : raw }));
                }} />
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
