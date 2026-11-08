import { SERVICES } from "../api/services";

export function LineTag({ service }) {
  const s = SERVICES[service];
  return (
    <span className="line-tag" style={{ "--c": `var(--line-${s.id})` }}>
      <i className="line-tag__dot" aria-hidden="true" />
      {s.name}, port {s.port}
    </span>
  );
}

/**
 * Shows which server(s) delivered a block of content.
 *   <ServedBy services={["student"]} />
 *   <ServedBy services={["student", "project"]} />  -> student asked project
 */
export default function ServedBy({ services }) {
  const [first, ...rest] = services;
  return (
    <p className="served-by">
      <span>From</span>
      <LineTag service={first} />
      {rest.map((id) => (
        <span key={id} className="served-by">
          <span>which asked</span>
          <LineTag service={id} />
        </span>
      ))}
    </p>
  );
}
