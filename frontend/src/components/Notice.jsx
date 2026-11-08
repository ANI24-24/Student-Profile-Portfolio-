export default function Notice({ error, children, tone }) {
  if (!error && !children) return null;
  const kind = error ? "error" : tone || "ok";
  return (
    <p className={`notice notice--${kind}`} role={error ? "alert" : "status"}>
      {error ? error.message || String(error) : children}
    </p>
  );
}
