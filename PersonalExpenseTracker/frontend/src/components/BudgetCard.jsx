import { AlertTriangle, CheckCircle2, Edit2, Trash2, XCircle } from 'lucide-react';
import BudgetProgress from './BudgetProgress';
import { formatCurrency } from '../utils/formatters';
import { CategoryIcon } from '../utils/iconMap';

export default function BudgetCard({ budget, currency = 'INR', onEdit, onDelete }) {
  const statusBadge = {
    NORMAL: {
      label: 'On Track',
      cls: 'bg-emerald-50 text-emerald-700 border-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-300 dark:border-emerald-800',
      Icon: CheckCircle2,
    },
    WARNING: {
      label: 'Approaching Limit',
      cls: 'bg-amber-50 text-amber-700 border-amber-200 dark:bg-amber-950/60 dark:text-amber-300 dark:border-amber-800',
      Icon: AlertTriangle,
    },
    EXCEEDED: {
      label: 'Budget Exceeded',
      cls: 'bg-rose-50 text-rose-700 border-rose-200 dark:bg-rose-950/60 dark:text-rose-300 dark:border-rose-800',
      Icon: XCircle,
    },
  }[budget.status] || {
    label: 'On Track',
    cls: 'bg-slate-100 text-slate-700 border-slate-200',
    Icon: CheckCircle2,
  };

  const StatusIcon = statusBadge.Icon;
  const isNegativeRemaining = Number(budget.remainingAmount) < 0;

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs dark:border-slate-800 dark:bg-slate-900">
      <div className="flex items-start justify-between gap-3">
        <div className="flex items-center gap-3">
          <div
            className="flex h-10 w-10 items-center justify-center rounded-xl text-white"
            style={{ backgroundColor: budget.categoryColor || '#4F46E5' }}
          >
            <CategoryIcon name={budget.categoryIcon} className="h-5 w-5" />
          </div>
          <div>
            <h3 className="text-sm font-semibold text-slate-900 dark:text-white">
              {budget.categoryName}
            </h3>
            <span
              className={`mt-1 inline-flex items-center gap-1 rounded-full border px-2 py-0.5 text-[11px] font-medium ${statusBadge.cls}`}
            >
              <StatusIcon className="h-3 w-3" />
              {statusBadge.label}
            </span>
          </div>
        </div>

        {(onEdit || onDelete) && (
          <div className="flex items-center gap-1">
            {onEdit && (
              <button
                onClick={() => onEdit(budget)}
                className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800 dark:hover:text-slate-200"
                title="Edit budget"
              >
                <Edit2 className="h-4 w-4" />
              </button>
            )}
            {onDelete && (
              <button
                onClick={() => onDelete(budget)}
                className="rounded-lg p-1.5 text-slate-400 hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-950/50 dark:hover:text-rose-400"
                title="Delete budget"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            )}
          </div>
        )}
      </div>

      <div className="mt-4">
        <div className="mb-1.5 flex items-center justify-between text-xs">
          <span className="text-slate-500 dark:text-slate-400">
            Spent{' '}
            <strong className="font-semibold text-slate-900 tabular-nums dark:text-white">
              {formatCurrency(budget.spentAmount, currency)}
            </strong>{' '}
            of{' '}
            <span className="tabular-nums">{formatCurrency(budget.allocatedAmount, currency)}</span>
          </span>
          <span className="font-semibold text-slate-700 tabular-nums dark:text-slate-200">
            {Number(budget.percentageUtilized).toFixed(1)}%
          </span>
        </div>

        <BudgetProgress percentage={budget.percentageUtilized} status={budget.status} />

        <div className="mt-2.5 flex items-center justify-between text-xs">
          <span className="text-slate-500 dark:text-slate-400">Remaining</span>
          <span
            className={`font-semibold tabular-nums ${
              isNegativeRemaining
                ? 'text-rose-600 dark:text-rose-400'
                : 'text-emerald-600 dark:text-emerald-400'
            }`}
          >
            {formatCurrency(budget.remainingAmount, currency)}
          </span>
        </div>
      </div>
    </div>
  );
}
