export default function SummaryCard({ title, value, subtitle, icon: Icon, tone = 'neutral', loading = false }) {
  const toneStyles = {
    income: 'bg-emerald-50 text-emerald-600 dark:bg-emerald-950/60 dark:text-emerald-400',
    expense: 'bg-rose-50 text-rose-600 dark:bg-rose-950/60 dark:text-rose-400',
    analytics: 'bg-indigo-50 text-indigo-600 dark:bg-indigo-950/60 dark:text-indigo-400',
    warning: 'bg-amber-50 text-amber-600 dark:bg-amber-950/60 dark:text-amber-400',
    neutral: 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300',
  };

  if (loading) {
    return (
      <div className="animate-pulse rounded-2xl border border-slate-200 bg-white p-5 shadow-xs dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center justify-between">
          <div className="h-4 w-24 rounded bg-slate-200 dark:bg-slate-800" />
          <div className="h-9 w-9 rounded-xl bg-slate-200 dark:bg-slate-800" />
        </div>
        <div className="mt-4 h-7 w-32 rounded bg-slate-200 dark:bg-slate-800" />
        <div className="mt-2 h-3 w-28 rounded bg-slate-100 dark:bg-slate-800/60" />
      </div>
    );
  }

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs transition-shadow hover:shadow-sm dark:border-slate-800 dark:bg-slate-900">
      <div className="flex items-center justify-between">
        <span className="text-sm font-medium text-slate-500 dark:text-slate-400">{title}</span>
        {Icon && (
          <div className={`flex h-9 w-9 items-center justify-center rounded-xl ${toneStyles[tone] || toneStyles.neutral}`}>
            <Icon className="h-4 w-4" />
          </div>
        )}
      </div>
      <div className="mt-3 text-2xl font-bold tracking-tight text-slate-900 tabular-nums dark:text-white">
        {value}
      </div>
      {subtitle && (
        <p className="mt-1.5 text-xs text-slate-500 dark:text-slate-400">{subtitle}</p>
      )}
    </div>
  );
}
