export default function BudgetProgress({ percentage = 0, status = 'NORMAL' }) {
  const clamped = Math.min(Math.max(Number(percentage) || 0, 0), 100);

  const barColor =
    status === 'EXCEEDED'
      ? 'bg-rose-500'
      : status === 'WARNING'
        ? 'bg-amber-500'
        : 'bg-emerald-500';

  return (
    <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
      <div
        className={`h-full rounded-full transition-all duration-300 ${barColor}`}
        style={{ width: `${clamped}%` }}
      />
    </div>
  );
}
