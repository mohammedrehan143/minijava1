import { useCallback, useEffect, useState } from 'react';
import { Printer } from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { formatCurrency } from '../utils/formatters';
import {
  CategoryDonutChart,
  DailyTrendLineChart,
  IncomeExpenseBarChart,
  SpendingTrendAreaChart,
} from '../components/Charts/FinancialCharts';

const PRESETS = [
  { value: 'CURRENT_MONTH', label: 'Current Month' },
  { value: 'PREVIOUS_MONTH', label: 'Previous Month' },
  { value: 'LAST_3_MONTHS', label: 'Last 3 Months' },
  { value: 'LAST_6_MONTHS', label: 'Last 6 Months' },
  { value: 'CURRENT_YEAR', label: 'Current Year' },
  { value: 'CUSTOM', label: 'Custom Range' },
];

export default function Analytics() {
  const { currency } = useAuth();
  const toast = useToast();

  const [preset, setPreset] = useState('LAST_6_MONTHS');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');

  const [monthly, setMonthly] = useState([]);
  const [categories, setCategories] = useState([]);
  const [dailyTrends, setDailyTrends] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadAnalytics = useCallback(async () => {
    if (preset === 'CUSTOM' && (!startDate || !endDate)) return;
    setLoading(true);
    try {
      const params =
        preset === 'CUSTOM' ? { preset, startDate, endDate } : { preset };
      const [mData, cData, dData] = await Promise.all([
        api.getMonthlyAnalytics(params),
        api.getCategoryAnalytics(params),
        api.getDailyTrends(params),
      ]);
      setMonthly(mData || []);
      setCategories(cData || []);
      setDailyTrends(dData || []);
    } catch (err) {
      toast.error(err.message || 'Failed to load analytics.');
    } finally {
      setLoading(false);
    }
  }, [preset, startDate, endDate, toast]);

  useEffect(() => {
    loadAnalytics();
  }, [loadAnalytics]);

  const totalIncome = monthly.reduce((acc, m) => acc + Number(m.income || 0), 0);
  const totalExpenses = monthly.reduce((acc, m) => acc + Number(m.expenses || 0), 0);
  const totalSavings = totalIncome - totalExpenses;

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-slate-900 dark:text-white">
            Analytics &amp; Reports
          </h2>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Interactive financial breakdowns powered by live database records
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <select
            value={preset}
            onChange={(e) => setPreset(e.target.value)}
            className="rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-sm font-medium dark:border-slate-700 dark:bg-slate-900 dark:text-white"
          >
            {PRESETS.map((p) => (
              <option key={p.value} value={p.value}>
                {p.label}
              </option>
            ))}
          </select>

          {preset === 'CUSTOM' && (
            <>
              <input
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-900 dark:text-white"
              />
              <input
                type="date"
                value={endDate}
                onChange={(e) => setEndDate(e.target.value)}
                className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm dark:border-slate-700 dark:bg-slate-900 dark:text-white"
              />
            </>
          )}

          <button
            onClick={() => window.print()}
            className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200"
          >
            <Printer className="h-4 w-4" />
            Print Report
          </button>
        </div>
      </div>

      {/* Period Totals */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Period Income</p>
          <p className="mt-2 text-2xl font-bold text-emerald-600 tabular-nums dark:text-emerald-400">
            {formatCurrency(totalIncome, currency)}
          </p>
        </div>
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Period Expenses</p>
          <p className="mt-2 text-2xl font-bold text-rose-600 tabular-nums dark:text-rose-400">
            {formatCurrency(totalExpenses, currency)}
          </p>
        </div>
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <p className="text-xs font-medium text-slate-500 dark:text-slate-400">Net Savings</p>
          <p
            className={`mt-2 text-2xl font-bold tabular-nums ${
              totalSavings >= 0
                ? 'text-indigo-600 dark:text-indigo-400'
                : 'text-rose-600 dark:text-rose-400'
            }`}
          >
            {formatCurrency(totalSavings, currency)}
          </p>
        </div>
      </div>

      {loading ? (
        <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
          {[1, 2, 3, 4].map((i) => (
            <div key={i} className="h-80 animate-pulse rounded-2xl bg-slate-200 dark:bg-slate-800" />
          ))}
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
          <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
            <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
              Monthly Income vs Expense Comparison
            </h3>
            <IncomeExpenseBarChart data={monthly} currency={currency} />
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
            <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
              Savings &amp; Expense Trend
            </h3>
            <SpendingTrendAreaChart data={monthly} currency={currency} />
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
            <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
              Daily Cashflow Trend
            </h3>
            <DailyTrendLineChart data={dailyTrends} currency={currency} />
          </div>

          <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
            <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
              Category-wise Expense Analysis
            </h3>
            <CategoryDonutChart data={categories} currency={currency} />
          </div>
        </div>
      )}

      {/* Highest Spending Categories Table */}
      <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
        <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
          Highest Spending Categories
        </h3>
        {!categories.length ? (
          <p className="py-6 text-center text-xs text-slate-400">No expense categories recorded.</p>
        ) : (
          <div className="space-y-3">
            {categories.map((cat) => (
              <div key={cat.categoryId} className="flex items-center justify-between text-sm">
                <div className="flex items-center gap-2.5">
                  <span
                    className="h-3 w-3 rounded-full"
                    style={{ backgroundColor: cat.color || '#4F46E5' }}
                  />
                  <span className="font-medium text-slate-800 dark:text-slate-200">
                    {cat.categoryName}
                  </span>
                </div>
                <div className="flex items-center gap-4 tabular-nums">
                  <span className="text-xs text-slate-500 dark:text-slate-400">
                    {Number(cat.percentage).toFixed(1)}%
                  </span>
                  <span className="font-semibold text-slate-900 dark:text-white">
                    {formatCurrency(cat.amount, currency)}
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
