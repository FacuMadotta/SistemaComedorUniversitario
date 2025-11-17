import { useEffect, useState, ChangeEvent } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { BASE_API_URL } from "@/config/app-query-client";
import { useAccessTokenGetter, useHandleResponse } from "@/services/TokenContext";
import {
  BarChart,
  Bar,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";

type ProductConsumption = { producto: string; cantidad_vendida: number };
type PeriodDemand = { periodo: string; pedidos: number };

type TooltipPayload = { name?: string; value?: number | string; color?: string };
type CustomTooltipProps = { active?: boolean; payload?: TooltipPayload[]; label?: string };

const CustomTooltip = ({ active, payload, label }: CustomTooltipProps) => {
  if (active && payload && payload.length) {
    return (
      <div
        style={{
          backgroundColor: "rgba(255, 255, 255, 0.9)",
          border: "1px solid #ccc",
          padding: "10px",
          borderRadius: "5px",
          color: "#333",
          minWidth: '120px',
        }}
      >
        <p style={{ margin: 0, fontWeight: 'bold' }}>{label}</p>
        {payload.map((p: TooltipPayload, index: number) => (
          <p key={index} style={{ margin: "5px 0 0 0", color: p.color }}>
            {p.name}: {p.value}
          </p>
        ))}
      </div>
    );
  }
  return null;
};

const padPeriodData = (data: PeriodDemand[]): PeriodDemand[] => {
  const dataMap = new Map<string, number>();
  data.forEach(d => {
    dataMap.set(d.periodo, d.pedidos);
  });

  const fullDayData: PeriodDemand[] = [];
  for (let i = 0; i < 24; i++) {
    const h1 = String(i).padStart(2, '0');
    const h2 = String((i + 1) % 24).padStart(2, '0');
    const periodLabel = (i === 23) ? `23:00-00:00` : `${h1}:00-${h2}:00`;
    const count = dataMap.get(periodLabel) ?? 0;
    
    fullDayData.push({
      periodo: periodLabel,
      pedidos: count
    });
  }
  
  return fullDayData;
};

const padDailyData = (data: PeriodDemand[], start: string, end: string): PeriodDemand[] => {
  const map = new Map<string, number>();
  data.forEach(d => map.set(d.periodo, d.pedidos));

  const startDate = new Date(start);
  const endDate = new Date(end);
  const result: PeriodDemand[] = [];

  for (let d = new Date(startDate); d <= endDate; d.setDate(d.getDate() + 1)) {
    const iso = d.toISOString().slice(0, 10);
    result.push({ periodo: iso, pedidos: map.get(iso) ?? 0 });
  }
  return result;
};


const StatsAdmin = () => {
  const [consumption, setConsumption] = useState<ProductConsumption[] | null>(
    null,
  );
  const [topProducts, setTopProducts] = useState<ProductConsumption[] | null>(
    null,
  );
  const [periods, setPeriods] = useState<PeriodDemand[] | null>(null);
  const [dailyDemand, setDailyDemand] = useState<PeriodDemand[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  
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

  const [startDate, setStartDate] = useState<string>(startDefault);
  const [endDate, setEndDate] = useState<string>(endDefault);

  const [validationError, setValidationError] = useState<string | null>(null);

  const getAccessToken = useAccessTokenGetter();
  const handleResponse = useHandleResponse();
  
  const hasNonZeroPedidos = (arr?: PeriodDemand[] | null) => {
    if (!arr || arr.length === 0) return false;
    return arr.some((p) => (p.pedidos ?? 0) > 0);
  };

  useEffect(() => {
    let mounted = true;

    async function loadAll(start: string, end: string) {
        try {
          const token = await getAccessToken();

          const qs = (base: string) => {
            const params = new URLSearchParams();
            if (start) params.set("from", start);
            if (end) params.set("to", end);
            return `${base}${params.toString() ? `?${params.toString()}` : ""}`;
          };

          const consumptionUrl = qs(`${BASE_API_URL}/stats/consumption`);
          const topUrl = new URL(`${BASE_API_URL}/stats/top-products`);
          if (start) topUrl.searchParams.set("from", start);
          if (end) topUrl.searchParams.set("to", end);
          topUrl.searchParams.set("n", "5");
          const periodsUrl = new URL(`${BASE_API_URL}/stats/periods`);
          periodsUrl.searchParams.set("period", "hour");
          if (start) periodsUrl.searchParams.set("from", start);
          if (end) periodsUrl.searchParams.set("to", end);
          const dailyPeriodsUrl = new URL(`${BASE_API_URL}/stats/periods`);
          dailyPeriodsUrl.searchParams.set("period", "day");
          if (start) dailyPeriodsUrl.searchParams.set("from", start);
          if (end) dailyPeriodsUrl.searchParams.set("to", end);

          const [resp1, resp2, resp3, resp4] = await Promise.all([
            fetch(consumptionUrl, {
              headers: { Authorization: `Bearer ${token}` },
            }),
            fetch(topUrl.toString(), {
              headers: { Authorization: `Bearer ${token}` },
            }),
            fetch(periodsUrl.toString(), {
              headers: { Authorization: `Bearer ${token}` },
            }),
            fetch(dailyPeriodsUrl.toString(), {
              headers: { Authorization: `Bearer ${token}` },
            }),
          ]);

          if (mounted) {
              if (resp1.status === 204) {
              setConsumption([]);
            } else {
              const d1 = await handleResponse<ProductConsumption[]>(resp1, (json) => json as ProductConsumption[]);
              setConsumption(Array.isArray(d1) ? d1 : []);
            }
          }
          if (mounted) {
            if (resp2.status === 204) {
              setTopProducts([]);
            } else {
              const d2 = await handleResponse<ProductConsumption[]>(resp2, (json) => json as ProductConsumption[]);
              setTopProducts(Array.isArray(d2) ? d2 : []);
            }
          }

          if (mounted) {
            if (resp3.status === 204) {
              setPeriods([]);
            } else {
              const d3 = await handleResponse<PeriodDemand[]>(resp3, (json) => json as PeriodDemand[]);
              const rawPeriods = Array.isArray(d3) ? d3 : [];
              
              if (rawPeriods.length === 0) {
                setPeriods([]);
              } else {
                const paddedPeriods = padPeriodData(rawPeriods);
                setPeriods(paddedPeriods);
              }
            }
          }

          if (mounted) {
            if (resp4.status === 204) {
              setDailyDemand([]);
            } else {
              const d4 = await handleResponse<PeriodDemand[]>(resp4, (json) => json as PeriodDemand[]);
              const rawDaily = Array.isArray(d4) ? d4 : [];
              const padded = (start && end && rawDaily.length > 0)
                ? padDailyData(rawDaily, start, end)
                : (rawDaily.length ? rawDaily : padDailyData([], start, end));
              setDailyDemand(padded);
            }
          }

        } catch (e: unknown) {
          console.error(e);
          if (mounted) setError(e instanceof Error ? e.message : String(e));
        }
      }
    
    if (startDate && endDate && startDate <= endDate) {
      setValidationError(null);
      setError(null);
      loadAll(startDate, endDate);
    } else {
      if (startDate && endDate && startDate > endDate) {
        setValidationError(
          "La fecha de inicio no puede ser posterior a la fecha de fin",
        );
      } else {
        setValidationError("Debe especificar ambas fechas (desde y hasta)");
      }

      setConsumption([]);
      setTopProducts([]);
      setPeriods([]);
      setDailyDemand([]);
    }

    return () => {
      mounted = false;
    };
  }, [getAccessToken, handleResponse, startDate, endDate]);

  return (
    <CommonLayout>
      <div style={{ 
        padding: 20,
        maxWidth: '1200px',
        margin: '0 auto',
        width: '100%',
        boxSizing: 'border-box'
      }}>
        <h2>Estadísticas</h2>
        {error && <div style={{ color: "red" }}>Error: {error}</div>}

        <div
          style={{
            display: "flex",
            gap: 12,
            alignItems: "flex-end",
            marginTop: 12,
          }}
        >
          <div>
            <label style={{ display: "block", fontSize: 12 }}>Desde</label>
            <input
              type="date"
              value={startDate}
              onChange={(e: ChangeEvent<HTMLInputElement>) =>
                setStartDate(e.target.value)
              }
            />
          </div>

          <div>
            <label style={{ display: "block", fontSize: 12 }}>Hasta</label>
            <input
              type="date"
              value={endDate}
              onChange={(e: ChangeEvent<HTMLInputElement>) =>
                setEndDate(e.target.value)
              }
            />
          </div>

        </div>

        {validationError && (
          <div style={{ color: "red", marginTop: 8 }}>{validationError}</div>
        )}

        <section style={{ marginTop: 20 }}>
          <h3>Consumo total por producto</h3>
          {!consumption ? (
            <div>Cargando...</div>
          ) : consumption.length === 0 ? (
            <div>No hay datos</div>
          ) : (
            <div
              style={{
                  width: "100%",
                  height: Math.max(320, consumption.length * 40),
                }}
            >
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={consumption}
                  layout="vertical"
                  margin={{
                    top: 5,
                    right: 30,
                    left: 120,
                    bottom: 5,
                  }}
                >
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis type="number" allowDecimals={false} />
                  <YAxis
                    dataKey="producto"
                    type="category"
                    width={110}
                    interval={0}
                  />
                  <Tooltip cursor={{ fill: 'rgba(200,200,200,0.3)' }} content={<CustomTooltip />} />
                  <Legend />
                  <Bar
                    dataKey="cantidad_vendida"
                    fill="#82ca9d"
                    name="Cantidad Vendida"
                    barSize={20}
                  />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </section>

        <section style={{ marginTop: 20 }}>
          <h3>Top 5 Productos Más Vendidos</h3>
          {!topProducts ? (
            <div>Cargando...</div>
          ) : topProducts.length === 0 ? (
            <div>No hay datos</div>
          ) : (
            <div
              style={{
                  width: "100%",
                  height: Math.max(320, topProducts.length * 40),
                }}
            >
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={topProducts}
                  layout="vertical"
                  margin={{
                    top: 5,
                    right: 30,
                    left: 120,
                    bottom: 5,
                  }}
                >
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis type="number" allowDecimals={false} />
                  <YAxis
                    dataKey="producto"
                    type="category"
                    width={110}
                    interval={0}
                  />
                  <Tooltip
                    cursor={{ fill: "rgba(200,200,200,0.3)" }}
                    content={<CustomTooltip />}
                  />
                  <Legend verticalAlign="bottom" align="center" />
                  <Bar
                    dataKey="cantidad_vendida"
                    fill="#8884d8"
                    name="Cantidad Vendida"
                    barSize={20}
                  />
                </BarChart>
              </ResponsiveContainer>
            </div>
          )}
        </section>

        <section style={{ marginTop: 20 }}>
          <h3>Ventas por día</h3>
          {!dailyDemand ? (
            <div>Cargando...</div>
          ) : !hasNonZeroPedidos(dailyDemand) ? (
            <div>No hay datos</div>
          ) : (
            <div style={{ width: "100%", height: 420 }}>
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={dailyDemand}
                  margin={{ top: 20, right: 30, left: 20, bottom: 70 }}
                >
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis
                    dataKey="periodo"
                    tickFormatter={(label) => {
                      try {
                        const s = String(label);
                        return `${s.slice(8,10)}/${s.slice(5,7)}/${s.slice(0,4)}`;
                      } catch {
                        return String(label);
                      }
                    }}
                    angle={-45}
                    textAnchor="end"
                    height={60}
                  />
                  <YAxis allowDecimals={false} />
                  <Tooltip content={<CustomTooltip />} />
                  <Bar
                    dataKey="pedidos"
                    fill="#82ca9d"
                    name="N° de Pedidos"
                    barSize={24}
                  />
                </BarChart>
              </ResponsiveContainer>
              <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', marginTop: -16 }}>
                <span style={{ width: 14, height: 14, background: '#82ca9d', display: 'inline-block', marginRight: 8 }} />
                <span style={{ color: '#82ca9d', fontWeight: 600 }}>N° de Pedidos</span>
              </div>
            </div>
          )}
        </section>

        <section style={{ marginTop: 20 }}>
          <h3>Períodos de mayor demanda (por hora)</h3>
          {!periods ? (
            <div>Cargando...</div>
          ) : !hasNonZeroPedidos(periods) ? (
            <div>No hay datos</div>
          ) : (
            <div style={{ width: "100%", height: 480 }}>
              <ResponsiveContainer width="100%" height="100%">
                <LineChart
                  data={periods} 
                  margin={{
                    top: 5,
                    right: 30,
                    left: 20,
                    bottom: 20,
                  }}
                >
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis
                    dataKey="periodo"
                    interval={1}
                    angle={-45}
                    textAnchor="end"
                    height={60}
                    tick={{ fontSize: 13 }}
                    tickFormatter={(label) => String(label).split("-")[0]}
                  />
                  <YAxis allowDecimals={false} />
                  <Tooltip content={<CustomTooltip />} />
                  <Legend />
                  <Line
                    type="linear" 
                    dataKey="pedidos"
                    stroke="#ff7300"
                    name="N° de Pedidos"
                    dot={false}
                    activeDot={{ r: 6 }} 
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}
        </section>
      </div>
    </CommonLayout>
  );
};

export default StatsAdmin;