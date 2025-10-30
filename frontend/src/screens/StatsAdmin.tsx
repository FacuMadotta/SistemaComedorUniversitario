import { useEffect, useState, ChangeEvent } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { BASE_API_URL } from "@/config/app-query-client";
import { useAccessTokenGetter, useHandleResponse } from "@/services/TokenContext";

type ProductConsumption = { producto: string; cantidad_vendida: number };
type PeriodDemand = { periodo: string; pedidos: number };

const StatsAdmin = () => {
  const [consumption, setConsumption] = useState<ProductConsumption[] | null>(null);
  const [topProducts, setTopProducts] = useState<ProductConsumption[] | null>(null);
  const [periods, setPeriods] = useState<PeriodDemand[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [startDate, setStartDate] = useState<string | null>(null);
  const [endDate, setEndDate] = useState<string | null>(null);
  const [validationError, setValidationError] = useState<string | null>(null);

  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();

  useEffect(() => {
    let mounted = true;

    // default: last 7 days
    const today = new Date();
    const dd = String(today.getDate()).padStart(2, "0");
    const mm = String(today.getMonth() + 1).padStart(2, "0");
    const yyyy = today.getFullYear();
    const endDefault = `${yyyy}-${mm}-${dd}`;
    const startObj = new Date();
    startObj.setDate(startObj.getDate() - 6);
    const sdd = String(startObj.getDate()).padStart(2, "0");
    const smm = String(startObj.getMonth() + 1).padStart(2, "0");
    const syyyy = startObj.getFullYear();
    const startDefault = `${syyyy}-${smm}-${sdd}`;

    // initialize date pickers if not set
    if (!startDate) setStartDate(startDefault);
    if (!endDate) setEndDate(endDefault);

    async function loadAll(start?: string | null, end?: string | null) {
      try {
        const token = await getAccessToken();

        const qs = (base: string) => {
          const params = new URLSearchParams();
          if (start) params.set("from", start);
          if (end) params.set("to", end);
          return `${base}${params.toString() ? `?${params.toString()}` : ""}`;
        };

        // build URLs
        const consumptionUrl = qs(`${BASE_API_URL}/stats/consumption`);
  const topUrl = new URL(`${BASE_API_URL}/stats/top-products`);
  if (start) topUrl.searchParams.set("from", start);
  if (end) topUrl.searchParams.set("to", end);
        topUrl.searchParams.set("n", "5");
        const periodsUrl = new URL(`${BASE_API_URL}/stats/periods`);
        periodsUrl.searchParams.set("period", "hour");
  if (start) periodsUrl.searchParams.set("from", start);
  if (end) periodsUrl.searchParams.set("to", end);

        // fetch all in parallel so UI updates together
        const [resp1, resp2, resp3] = await Promise.all([
          fetch(consumptionUrl, { headers: { Authorization: `Bearer ${token}` } }),
          fetch(topUrl.toString(), { headers: { Authorization: `Bearer ${token}` } }),
          fetch(periodsUrl.toString(), { headers: { Authorization: `Bearer ${token}` } }),
        ]);

        // consumption
        if (mounted) {
          if (resp1.status === 204) {
            setConsumption([]);
          } else {
            const d1 = await handleResponse<any>(resp1, (json) => json as any);
            setConsumption(Array.isArray(d1) ? (d1 as ProductConsumption[]) : []);
          }
        }

        // top products
        if (mounted) {
          if (resp2.status === 204) {
            setTopProducts([]);
          } else {
            const d2 = await handleResponse<any>(resp2, (json) => json as any);
            setTopProducts(Array.isArray(d2) ? (d2 as ProductConsumption[]) : []);
          }
        }

        // periods
        if (mounted) {
          if (resp3.status === 204) {
            setPeriods([]);
          } else {
            const d3 = await handleResponse<any>(resp3, (json) => json as any);
            setPeriods(Array.isArray(d3) ? (d3 as PeriodDemand[]) : []);
          }
        }
      } catch (e: any) {
        console.error(e);
        if (mounted) setError(String(e.message ?? e));
      }
    }

    // load with defaults on mount
    loadAll(startDate ?? startDefault, endDate ?? endDefault);

    return () => {
      mounted = false;
    };
  }, [getAccessToken, handleResponse]);

  // apply handler cuando el admin selecciona un rango y presiona aplicar
  const applyRange = async () => {
    setError(null);
    if (!startDate || !endDate) {
      setValidationError("Debe seleccionar ambas fechas");
      return;
    }
    if (startDate > endDate) {
      setValidationError("La fecha de inicio no puede ser posterior a la fecha de fin");
      return;
    }
    setValidationError(null);

    try {
      const token = await getAccessToken();

      

      // build urls
  const consumptionUrl = `${BASE_API_URL}/stats/consumption?from=${startDate}&to=${endDate}`;
  const topUrl = new URL(`${BASE_API_URL}/stats/top-products`);
  topUrl.searchParams.set("from", startDate);
  topUrl.searchParams.set("to", endDate);
      topUrl.searchParams.set("n", "5");
      const periodsUrl = new URL(`${BASE_API_URL}/stats/periods`);
      periodsUrl.searchParams.set("period", "hour");
  periodsUrl.searchParams.set("from", startDate);
  periodsUrl.searchParams.set("to", endDate);

      // fetch in parallel and normalize responses
      const [resp1, resp2, resp3] = await Promise.all([
        fetch(consumptionUrl, { headers: { Authorization: `Bearer ${token}` } }),
        fetch(topUrl.toString(), { headers: { Authorization: `Bearer ${token}` } }),
        fetch(periodsUrl.toString(), { headers: { Authorization: `Bearer ${token}` } }),
      ]);

      if (resp1.status === 204) {
        setConsumption([]);
      } else {
        const d1 = await handleResponse<any>(resp1, (json) => json as any);
        setConsumption(Array.isArray(d1) ? (d1 as ProductConsumption[]) : []);
      }

      if (resp2.status === 204) {
        setTopProducts([]);
      } else {
        const d2 = await handleResponse<any>(resp2, (json) => json as any);
        setTopProducts(Array.isArray(d2) ? (d2 as ProductConsumption[]) : []);
      }

      if (resp3.status === 204) {
        setPeriods([]);
      } else {
        const d3 = await handleResponse<any>(resp3, (json) => json as any);
        setPeriods(Array.isArray(d3) ? (d3 as PeriodDemand[]) : []);
      }
    } catch (e: any) {
      console.error(e);
      setError(String(e.message ?? e));
    }
  };

  return (
    <CommonLayout>
      <div style={{ padding: 20 }}>
        <h2>Estadísticas</h2>
        {error && <div style={{ color: "red" }}>Error: {error}</div>}

        <div style={{ display: "flex", gap: 12, alignItems: "flex-end", marginTop: 12 }}>
          <div>
            <label style={{ display: "block", fontSize: 12 }}>Desde</label>
            <input
              type="date"
              value={startDate ?? ""}
              onChange={(e: ChangeEvent<HTMLInputElement>) => setStartDate(e.target.value)}
            />
          </div>

          <div>
            <label style={{ display: "block", fontSize: 12 }}>Hasta</label>
            <input
              type="date"
              value={endDate ?? ""}
              onChange={(e: ChangeEvent<HTMLInputElement>) => setEndDate(e.target.value)}
            />
          </div>

          <div>
            <button onClick={applyRange}>Aplicar</button>
          </div>
        </div>

        {validationError && <div style={{ color: "red", marginTop: 8 }}>{validationError}</div>}

        <section>
          <h3>Consumo total por producto</h3>
          {!consumption ? (
            <div>Cargando...</div>
          ) : consumption.length === 0 ? (
            <div>No hay datos</div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Producto</th>
                  <th>Cantidad vendida</th>
                </tr>
              </thead>
              <tbody>
                {consumption.map((r, i) => (
                  <tr key={i}>
                    <td>{r.producto}</td>
                    <td>{r.cantidad_vendida}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>

        <section style={{ marginTop: 20 }}>
          <h3>Top productos</h3>
          {!topProducts ? (
            <div>Cargando...</div>
          ) : topProducts.length === 0 ? (
            <div>No hay datos</div>
          ) : (
            <ol>
              {topProducts.map((p, i) => (
                <li key={i}>{p.producto} — {p.cantidad_vendida}</li>
              ))}
            </ol>
          )}
        </section>

        <section style={{ marginTop: 20 }}>
          <h3>Períodos de mayor demanda (por hora)</h3>
          {!periods ? (
            <div>Cargando...</div>
          ) : periods.length === 0 ? (
            <div>No hay datos</div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Período</th>
                  <th>Pedidos</th>
                </tr>
              </thead>
              <tbody>
                {periods.map((p, i) => (
                  <tr key={i}>
                    <td>{p.periodo}</td>
                    <td>{p.pedidos}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>
      </div>
    </CommonLayout>
  );
};

export default StatsAdmin;
