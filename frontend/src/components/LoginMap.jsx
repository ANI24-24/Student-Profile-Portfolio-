import { useEffect, useRef, useState } from "react";
import { subscribeToTraffic } from "../api/client";
import { useHealth } from "../api/health";
import { SERVICE_LIST } from "../api/services";
import { Packet, prefersReducedMotion } from "./LineMap";

// Compact version of the service map for the login screen.
// The Accounts line (user-service, 8082) is the one a sign-in travels on.
const ROW_Y = [46, 106, 166, 226];
const TRUNK_Y = [118, 130, 142, 154];
const START_X = 64;
const SPLIT_X = 150;
const STATION_X = 318;

function linePath(i) {
  const dy = Math.abs(ROW_Y[i] - TRUNK_Y[i]);
  return `M ${START_X} ${TRUNK_Y[i]} H ${SPLIT_X} L ${SPLIT_X + dy} ${ROW_Y[i]} H ${STATION_X}`;
}

function shortStatus(h) {
  if (h.status === "online") return `online, ${h.ms} ms`;
  if (h.status === "offline") return "offline";
  if (h.status === "degraded") return "database down";
  return "checking";
}

/**
 * phase: "idle" | "typing" | "sending" | "success" | "error"
 */
export default function LoginMap({ phase }) {
  const health = useHealth();
  const pathRefs = useRef(SERVICE_LIST.map(() => ({ current: null })));
  const [packets, setPackets] = useState([]);

  useEffect(
    () =>
      subscribeToTraffic((event) => {
        if (event.phase === "out" && event.service === "user" && !prefersReducedMotion()) {
          setPackets((p) => [...p, event]);
        }
      }),
    []
  );

  const userIndex = SERVICE_LIST.findIndex((s) => s.id === "user");

  return (
    <svg className={`login-map login-map--${phase}`} viewBox="0 0 560 270" role="img" aria-label="Status of the four Portline servers">
      {SERVICE_LIST.map((s, i) => {
        const h = health[s.id];
        return (
          <path
            key={s.id}
            ref={(el) => (pathRefs.current[i].current = el)}
            d={linePath(i)}
            className={[
              "login-map__line",
              s.id === "user" && "login-map__line--user",
              h.status === "offline" && "login-map__line--offline",
            ]
              .filter(Boolean)
              .join(" ")}
            stroke={`var(--line-${s.id})`}
          />
        );
      })}

      <rect className="login-map__browser" x="30" y="104" width="36" height="64" rx="18" />
      <text className="login-map__small" x="48" y="194" textAnchor="middle">
        You
      </text>

      {packets.map((p) => (
        <Packet
          key={p.id}
          pathRef={pathRefs.current[userIndex]}
          color="var(--line-user)"
          start={START_X}
          onDone={() => setPackets((list) => list.filter((x) => x.id !== p.id))}
        />
      ))}

      {SERVICE_LIST.map((s, i) => {
        const h = health[s.id];
        return (
          <g
            key={s.id}
            className={`login-map__station login-map__station--${s.id} login-map__station--${h.status}`}
            style={{ "--c": `var(--line-${s.id})`, "--delay": `${i * 110}ms` }}
          >
            <circle className="login-map__ring" cx={STATION_X} cy={ROW_Y[i]} r="11" />
            <text className="login-map__title" x={STATION_X + 26} y={ROW_Y[i] - 1}>
              {s.title}
            </text>
            <text className="login-map__small" x={STATION_X + 26} y={ROW_Y[i] + 17}>
              port {s.port},{" "}
              <tspan className={`login-map__status login-map__status--${h.status}`}>{shortStatus(h)}</tspan>
            </text>
          </g>
        );
      })}
    </svg>
  );
}
