import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import { subscribeToTraffic } from "../api/client";
import { useHealth } from "../api/health";
import { SERVICE_LIST } from "../api/services";

// Geometry of the map (SVG user units). Lines leave the browser side by side,
// fan out at 45 degrees, and end at one station per microservice.
const ROW_Y = [48, 110, 172, 234];
const TRUNK_Y = [123, 135, 147, 159];
const START_X = 92;
const SPLIT_X = 290;
const STATION_X = 680;
const PACKET_MS = 650;

function linePath(i) {
  const dy = Math.abs(ROW_Y[i] - TRUNK_Y[i]);
  return `M ${START_X} ${TRUNK_Y[i]} H ${SPLIT_X} L ${SPLIT_X + dy} ${ROW_Y[i]} H ${STATION_X}`;
}

export const prefersReducedMotion = () =>
  typeof window !== "undefined" && window.matchMedia("(prefers-reduced-motion: reduce)").matches;

function statusText(h) {
  if (h.status === "online") return `online, answered in ${h.ms} ms`;
  if (h.status === "degraded") return "running, database unreachable";
  if (h.status === "offline") return "offline";
  return "checking";
}

/** A dot that travels along one line from the browser to the station. */
export function Packet({ pathRef, color, onDone, start = START_X }) {
  const dot = useRef(null);
  const done = useRef(onDone);
  done.current = onDone;

  useEffect(() => {
    const path = pathRef.current;
    if (!path || !dot.current) {
      done.current();
      return undefined;
    }
    const length = path.getTotalLength();
    let frame;
    const start = performance.now();
    const step = (now) => {
      const t = Math.min(1, (now - start) / PACKET_MS);
      const eased = t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
      const point = path.getPointAtLength(eased * length);
      dot.current?.setAttribute("cx", point.x);
      dot.current?.setAttribute("cy", point.y);
      if (t < 1) frame = requestAnimationFrame(step);
      else done.current();
    };
    frame = requestAnimationFrame(step);
    return () => cancelAnimationFrame(frame);
  }, [pathRef]);
  return <circle ref={dot} r="6" fill={color} stroke="var(--surface)" strokeWidth="2.5" cx={start} />;
}

export default function LineMap() {
  const health = useHealth();
  const navigate = useNavigate();
  const pathRefs = useRef(SERVICE_LIST.map(() => ({ current: null })));
  const [packets, setPackets] = useState([]);
  const [pulses, setPulses] = useState([]);
  const [drawn, setDrawn] = useState(false);

  useEffect(() => {
    const t = setTimeout(() => setDrawn(true), 1300);
    return () => clearTimeout(t);
  }, []);

  useEffect(
    () =>
      subscribeToTraffic((event) => {
        if (event.phase === "out" && !prefersReducedMotion()) {
          setPackets((p) => [...p, event]);
        }
        if (event.phase === "back") {
          setPulses((p) => [...p, event]);
          setTimeout(() => setPulses((p) => p.filter((x) => x.id !== event.id)), 750);
        }
      }),
    []
  );

  const removePacket = (id) => setPackets((p) => p.filter((x) => x.id !== id));

  return (
    <>
      <svg
        className="map__svg"
        viewBox="0 0 1120 290"
        role="img"
        aria-label="Map of the four microservices and whether each one is online"
      >
        {SERVICE_LIST.map((s, i) => {
          const h = health[s.id];
          const cls = [
            "map-line",
            !drawn && "map-line--draw",
            h.status === "checking" && "map-line--checking",
            h.status === "offline" && "map-line--offline",
          ]
            .filter(Boolean)
            .join(" ");
          return (
            <path
              key={s.id}
              ref={(el) => (pathRefs.current[i].current = el)}
              d={linePath(i)}
              pathLength="1"
              className={cls}
              stroke={`var(--line-${s.id})`}
              style={{ animationDelay: `${i * 90}ms` }}
            />
          );
        })}

        {/* Student Service calls Project Service directly (internal API key) */}
        <path className="map-interchange" d={`M ${STATION_X} ${ROW_Y[0] + 14} V ${ROW_Y[1] - 14}`} />
        <text className="map-label" x={STATION_X - 14} y={(ROW_Y[0] + ROW_Y[1]) / 2 + 5} textAnchor="end">
          8081 calls 8083 with the internal key
        </text>

        {/* The browser running the React app */}
        <rect className="map-browser" x="56" y="107" width="40" height="68" rx="20" />
        <text className="map-label map-label--strong" x="76" y="205" textAnchor="middle">
          Your browser
        </text>
        <text className="map-label" x="76" y="224" textAnchor="middle">
          React on port 5173
        </text>

        {packets.map((p) => {
          const i = SERVICE_LIST.findIndex((s) => s.id === p.service);
          return (
            <Packet
              key={p.id}
              pathRef={pathRefs.current[i]}
              color={`var(--line-${p.service})`}
              onDone={() => removePacket(p.id)}
            />
          );
        })}

        {SERVICE_LIST.map((s, i) => {
          const h = health[s.id];
          const pulse = pulses.find((p) => p.service === s.id);
          const go = () => navigate(s.route);
          return (
            <g
              key={s.id}
              className={`map-station map-station--${h.status}`}
              role="link"
              tabIndex={0}
              aria-label={`${s.title}: ${s.name} on port ${s.port}, ${statusText(h)}`}
              onClick={go}
              onKeyDown={(e) => (e.key === "Enter" || e.key === " ") && (e.preventDefault(), go())}
            >
              {pulse && (
                <circle
                  key={pulse.id}
                  className="map-pulse"
                  cx={STATION_X}
                  cy={ROW_Y[i]}
                  r="12"
                  stroke={pulse.ok ? `var(--line-${s.id})` : "var(--danger)"}
                />
              )}
              <circle className="map-station__ring" cx={STATION_X} cy={ROW_Y[i]} r="12" />
              <rect x={STATION_X - 20} y={ROW_Y[i] - 26} width="420" height="52" fill="transparent" />
              <text className="map-station__title" x={STATION_X + 28} y={ROW_Y[i] - 2}>
                {s.title}
              </text>
              <text className="map-station__detail" x={STATION_X + 28} y={ROW_Y[i] + 18}>
                {s.name} on port {s.port},{" "}
                <tspan className={`map-station__status--${h.status === "degraded" ? "offline" : h.status}`}>
                  {statusText(h)}
                </tspan>
              </text>
            </g>
          );
        })}
      </svg>

      {/* Same information as a list on narrow screens */}
      <ul className="map-list">
        {SERVICE_LIST.map((s) => {
          const h = health[s.id];
          return (
            <li key={s.id} className={h.status === "offline" ? "is-offline" : ""} style={{ "--c": `var(--line-${s.id})` }}>
              <span className="map-list__station" aria-hidden="true" />
              <a href={s.route} onClick={(e) => (e.preventDefault(), navigate(s.route))}>
                {s.title}
              </a>
              <p className="small muted">
                {s.name} on port {s.port},{" "}
                <span className={h.status === "online" ? "status--online" : h.status === "offline" ? "status--offline" : ""}>
                  {statusText(h)}
                </span>
              </p>
            </li>
          );
        })}
      </ul>
    </>
  );
}
