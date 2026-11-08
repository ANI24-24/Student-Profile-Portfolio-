// Portline mark: a station ring sitting on two lines.
export default function Logo({ size = 30 }) {
  return (
    <svg width={size} height={size * 0.73} viewBox="0 0 30 22" aria-hidden="true" className="logo">
      <rect x="0" y="4" width="30" height="6" rx="3" fill="var(--line-student)" />
      <rect x="0" y="12" width="30" height="6" rx="3" fill="var(--line-user)" />
      <circle cx="15" cy="11" r="8.5" fill="var(--surface)" stroke="var(--ink)" strokeWidth="4" />
    </svg>
  );
}
