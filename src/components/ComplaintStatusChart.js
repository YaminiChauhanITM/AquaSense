const statusRows = [
  { label: "Pending", key: "pending", color: "pending" },
  { label: "Resolved", key: "resolved", color: "resolved" },
  { label: "Rejected", key: "rejected", color: "rejected" },
];

export default function ComplaintStatusChart({ counts = {} }) {
  const values = statusRows.map(({ key }) => Number(counts[key]) || 0);
  const maximum = Math.max(...values, 1);

  return (
    <section className="panel status-chart" aria-label="Complaint status chart">
      <h2>Complaint status</h2>
      {statusRows.map(({ label, key, color }) => {
        const value = Number(counts[key]) || 0;
        return (
          <div className="status-chart__row" key={key}>
            <span>{label}</span>
            <div className="status-chart__track" aria-hidden="true">
              <span
                className={`status-chart__bar status-chart__bar--${color}`}
                style={{ width: `${(value / maximum) * 100}%` }}
              />
            </div>
            <strong>{value}</strong>
          </div>
        );
      })}
    </section>
  );
}
