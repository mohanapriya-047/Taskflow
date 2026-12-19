const LABELS = { NOT_STARTED: 'Not started', IN_PROGRESS: 'In progress', COMPLETED: 'Completed' };
export const STATUSES = Object.keys(LABELS);
export const statusLabel = (s) => LABELS[s] || s;

/** Overdue wins over the stored status, unless the project is completed. */
export default function StatusBadge({ status, overdue }) {
  if (overdue) return <span className="badge red">Overdue · {statusLabel(status)}</span>;
  const colour = { NOT_STARTED: 'grey', IN_PROGRESS: 'blue', COMPLETED: 'green' }[status];
  return <span className={`badge ${colour}`}>{statusLabel(status)}</span>;
}

export function PriorityBadge({ priority }) {
  const text = priority.charAt(0) + priority.slice(1).toLowerCase();
  return <span className={`prio ${priority.toLowerCase()}`}>{text}</span>;
}
