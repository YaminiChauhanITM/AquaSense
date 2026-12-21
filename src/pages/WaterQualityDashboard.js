import { useEffect, useState } from "react";
import {
  CategoryScale,
  Chart as ChartJS,
  Filler,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip,
} from "chart.js";
import { Line } from "react-chartjs-2";
import { api } from "../api";
import { useAuth } from "../AuthContext";

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Filler, Tooltip);

const parameters = [
  { id: "ph", label: "pH", unit: "pH", key: "ph", range: "Reference range: 6.5 - 8.5" },
  { id: "tds", label: "Total dissolved solids", unit: "mg/L", key: "totalDissolvedSolids", range: "Reference value: 500 mg/L" },
  { id: "turbidity", label: "Turbidity", unit: "NTU", key: "turbidity", range: "Reference value: 5 NTU" },
  { id: "temperature", label: "Temperature", unit: "°C", key: "temperature", range: "Recorded in °C" },
];

function qualityStatus(parameter, value) {
  if (parameter.id === "ph") return value >= 6.5 && value <= 8.5 ? "Safe" : "Warning";
  if (parameter.id === "tds") return value <= 500 ? "Safe" : value <= 1000 ? "Warning" : "Critical";
  if (parameter.id === "turbidity") return value <= 5 ? "Safe" : value <= 10 ? "Warning" : "Critical";
  return value <= 30 ? "Safe" : "Warning";
}

function ReadingChart({ parameter, history }) {
  const chartReadings = [...history].reverse();
  return (
    <div className="monitor-chart">
      <Line
        data={{
          labels: chartReadings.map((item) => new Date(item.measuredAt).toLocaleDateString()),
          datasets: [{
            data: chartReadings.map((item) => item[parameter.key]),
            borderColor: "#087ea4",
            backgroundColor: "rgba(8, 126, 164, 0.12)",
            fill: true,
            tension: 0.35,
            pointRadius: 2,
          }],
        }}
        options={{
          responsive: true,
          maintainAspectRatio: false,
          plugins: { legend: { display: false }, tooltip: { intersect: false } },
          scales: { x: { grid: { display: false } }, y: { beginAtZero: false } },
        }}
        aria-label={`${parameter.label} recorded readings chart`}
        role="img"
      />
    </div>
  );
}

export default function WaterQualityDashboard() {
  const { user } = useAuth();
  const [readings, setReadings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [message, setMessage] = useState("");
  const [form, setForm] = useState({
    location: "",
    ph: "",
    totalDissolvedSolids: "",
    turbidity: "",
    temperature: "",
  });
  const canRecord = user?.role === "ADMIN" || user?.role === "WATER_OFFICER";

  const loadReadings = async () => {
    setLoading(true);
    setLoadError("");
    try {
      const { data } = await api.get("/water-quality/readings");
      setReadings(data);
    } catch (error) {
      setLoadError(error.response?.data?.message || "Could not load recorded readings.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReadings();
  }, []);

  const submitReading = async (event) => {
    event.preventDefault();
    setMessage("");
    try {
      await api.post("/water-quality/readings", {
        ...form,
        ph: Number(form.ph),
        totalDissolvedSolids: Number(form.totalDissolvedSolids),
        turbidity: Number(form.turbidity),
        temperature: Number(form.temperature),
      });
      setForm({ location: "", ph: "", totalDissolvedSolids: "", turbidity: "", temperature: "" });
      setMessage("Reading saved.");
      await loadReadings();
    } catch (error) {
      setMessage(error.response?.data?.message || "Could not save reading.");
    }
  };

  const latest = readings[0];
  return (
    <main className="monitoring-page">
      <header className="monitoring-header">
        <div>
          <span className="eyebrow">Water monitoring</span>
          <h1>Water quality overview</h1>
          <p>Manually recorded readings from local sampling points.</p>
        </div>
        <span className="demo-badge">MANUAL READINGS</span>
      </header>

      <section className="demo-notice" aria-label="Demo data notice">
        <strong>No physical sensors are connected.</strong>
        <span> Readings are entered manually and are not a water-safety certification.</span>
      </section>

      <p className="monitoring-updated">
        {latest ? <>Latest sample: <time>{new Date(latest.measuredAt).toLocaleString()}</time> at <span>{latest.location}</span></> : "No readings have been recorded yet."}
      </p>

      {loadError && <p className="aqua-error" role="alert">{loadError}</p>}
      {loading ? <p className="aqua-loading">Loading readings...</p> : readings.length > 0 && (
        <section className="monitoring-grid" aria-label="Recorded water quality parameters">
          {parameters.map((parameter) => {
            const value = latest[parameter.key];
            const status = qualityStatus(parameter, Number(value));
            return <article className="monitor-card" key={parameter.id}>
            <div className="monitor-card__heading">
              <div>
                <h2>{parameter.label}</h2>
                <p>{parameter.range}</p>
              </div>
              <span className={`quality-status quality-status--${status.toLowerCase()}`}>
                {status}
              </span>
            </div>
            <p className="monitor-reading">
              <strong>{value}</strong> <span>{parameter.unit}</span>
            </p>
            <h3>Recorded history</h3>
            <ReadingChart parameter={parameter} history={readings} />
          </article>
          })}
        </section>
      )}
      {!loading && readings.length === 0 && <div className="empty-state">Submit a manual sample to start the reading history.</div>}

      {canRecord && <section className="panel">
        <h2>Record a manual reading</h2>
        <form className="aqua-form" onSubmit={submitReading}>
          <label>Sampling location<input value={form.location} onChange={(event) => setForm({ ...form, location: event.target.value })} maxLength="150" required /></label>
          <label>pH<input type="number" min="0" max="14" step="0.01" value={form.ph} onChange={(event) => setForm({ ...form, ph: event.target.value })} required /></label>
          <label>Total dissolved solids (mg/L)<input type="number" min="0" step="0.01" value={form.totalDissolvedSolids} onChange={(event) => setForm({ ...form, totalDissolvedSolids: event.target.value })} required /></label>
          <label>Turbidity (NTU)<input type="number" min="0" step="0.01" value={form.turbidity} onChange={(event) => setForm({ ...form, turbidity: event.target.value })} required /></label>
          <label>Temperature (°C)<input type="number" min="-10" max="100" step="0.01" value={form.temperature} onChange={(event) => setForm({ ...form, temperature: event.target.value })} required /></label>
          {message && <p className="aqua-message" role="status">{message}</p>}
          <button className="primary-button">Save reading</button>
        </form>
      </section>}
      <p className="monitoring-footnote">
        Reference indicators are illustrative only. Use certified laboratory testing for water-safety decisions.
      </p>
    </main>
  );
}
