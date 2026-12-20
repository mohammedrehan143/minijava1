import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowDownLeft,
  ArrowRight,
  ArrowUpRight,
  Flame,
  PiggyBank,
  Plus,
  TrendingUp,
  Wallet,
} from 'lucide-react';
import { api } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { formatCurrency, MONTHS } from '../utils/formatters';
import SummaryCard from '../components/SummaryCard';
import TransactionTable from '../components/TransactionTable';
import TransactionModal from '../components/TransactionModal';
import BudgetProgress from '../components/BudgetProgress';
import {
  CategoryDonutChart,
  IncomeExpenseBarChart,
  SpendingTrendAreaChart,
} from '../components/Charts/FinancialCharts';

export default function Dashboard() {
  const { currency } = useAuth();
  const toast = useToast();

  const now = new Date();
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [year, setYear] = useState(now.getFullYear());
  const [summary, setSummary] = useState(null);
  const [recentTransactions, setRecentTransactions] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    try {
      const [sumRes, recentRes, catRes] = await Promise.allSettled([
        api.getDashboardSummary(month, year),
        api.getRecentTransactions(),
        api.getCategories(),
      ]);
      if (sumRes.status === 'fulfilled') setSummary(sumRes.value);
      if (recentRes.status === 'fulfilled') setRecentTransactions(recentRes.value || []);
      if (catRes.status === 'fulfilled') setCategories(catRes.value || []);

      const firstError = [sumRes, recentRes, catRes].find((r) => r.status === 'rejected');
      if (firstError) {
        toast.error(firstError.reason?.message || 'Failed to load some dashboard data.');
      }
    } finally {
      setLoading(false);
    }
  }, [month, year, toast]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const handleAddTransaction = async (payload) => {
    setSaving(true);
    try {
      await api.createTransaction(payload);
      toast.success('Transaction added.');
      setModalOpen(false);
      loadDashboard();
    } catch (err) {
      toast.error(err.message || 'Could not save transaction.');
    } finally {
      setSaving(false);
    }
  };

  const exceededBudgets = (summary?.budgetUtilization || []).filter((b) => b.status === 'EXCEEDED');
  const warningBudgets = (summary?.budgetUtilization || []).filter((b) => b.status === 'WARNING');

  return (
    <div className="space-y-6">
      {/* Header & Month Selector */}
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-slate-900 dark:text-white">
            Financial Overview
          </h2>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            {MONTHS[month - 1]} {year} summary and real-time analytics
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <select
            value={month}
            onChange={(e) => setMonth(Number(e.target.value))}
            className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-medium text-slate-700 outline-none focus:border-indigo-500 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200"
          >
            {MONTHS.map((m, idx) => (
              <option key={m} value={idx + 1}>
                {m}
              </option>
            ))}
          </select>

          <select
            value={year}
            onChange={(e) => setYear(Number(e.target.value))}
            className="rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-medium text-slate-700 outline-none focus:border-indigo-500 dark:border-slate-700 dark:bg-slate-900 dark:text-slate-200"
          >
            {[now.getFullYear() - 1, now.getFullYear(), now.getFullYear() + 1].map((y) => (
              <option key={y} value={y}>
                {y}
              </option>
            ))}
          </select>

          <button
            onClick={() => setModalOpen(true)}
            className="inline-flex items-center gap-1.5 rounded-xl bg-navy-900 px-4 py-2 text-sm font-semibold text-white shadow-xs transition-colors hover:bg-navy-800 dark:bg-indigo-600 dark:hover:bg-indigo-500"
          >
            <Plus className="h-4 w-4" />
            Add Transaction
          </button>
        </div>
      </div>

      {/* Budget Alert Banner */}
      {(exceededBudgets.length > 0 || warningBudgets.length > 0) && (
        <div
          className={`flex items-start gap-3 rounded-2xl border p-4 ${
            exceededBudgets.length > 0
              ? 'border-rose-200 bg-rose-50 text-rose-900 dark:border-rose-900/70 dark:bg-rose-950/50 dark:text-rose-200'
              : 'border-amber-200 bg-amber-50 text-amber-900 dark:border-amber-900/70 dark:bg-amber-950/50 dark:text-amber-200'
          }`}
        >
          <AlertTriangle className="mt-0.5 h-5 w-5 shrink-0" />
          <div className="flex-1 text-sm">
            {exceededBudgets.length > 0 ? (
              <p>
                <strong>Budget Exceeded:</strong>{' '}
                {exceededBudgets.map((b) => b.categoryName).join(', ')} exceeded 100% of the
                allocated monthly budget.
              </p>
            ) : (
              <p>
                <strong>Budget Warning:</strong>{' '}
                {warningBudgets.map((b) => b.categoryName).join(', ')} reached 75%+ of the monthly
                limit.
              </p>
            )}
          </div>
          <Link to="/budgets" className="text-xs font-semibold underline">
            Review Budgets
          </Link>
        </div>
      )}

      {/* 4 Summary Cards */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <SummaryCard
          title="Total Income"
          value={formatCurrency(summary?.totalIncome, currency)}
          subtitle={`${MONTHS[month - 1]} ${year}`}
          icon={ArrowDownLeft}
          tone="income"
          loading={loading}
        />
        <SummaryCard
          title="Total Expenses"
          value={formatCurrency(summary?.totalExpenses, currency)}
          subtitle={`${MONTHS[month - 1]} ${year}`}
          icon={ArrowUpRight}
          tone="expense"
          loading={loading}
        />
        <SummaryCard
          title="Available Balance"
          value={formatCurrency(summary?.availableBalance, currency)}
          subtitle="Cumulative net balance"
          icon={Wallet}
          tone="analytics"
          loading={loading}
        />
        <SummaryCard
          title="Remaining Monthly Budget"
          value={formatCurrency(summary?.remainingMonthlyBudget, currency)}
          subtitle={`Allocated: ${formatCurrency(summary?.totalAllocatedBudget, currency)}`}
          icon={PiggyBank}
          tone={Number(summary?.remainingMonthlyBudget) < 0 ? 'warning' : 'neutral'}
          loading={loading}
        />
      </div>

      {/* Secondary Insights Row */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex items-center gap-3.5">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-rose-50 text-rose-600 dark:bg-rose-950/60 dark:text-rose-400">
              <Flame className="h-5 w-5" />
            </div>
            <div>
              <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
                Highest Spending Category
              </p>
              <p className="mt-0.5 text-base font-semibold text-slate-900 dark:text-white">
                {summary?.highestSpendingCategory || 'None'}
              </p>
            </div>
          </div>
          <span className="text-lg font-bold text-rose-600 tabular-nums dark:text-rose-400">
            {formatCurrency(summary?.highestSpendingAmount, currency)}
          </span>
        </div>

        <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <div className="flex items-center gap-3.5">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600 dark:bg-emerald-950/60 dark:text-emerald-400">
              <TrendingUp className="h-5 w-5" />
            </div>
            <div>
              <p className="text-xs font-medium text-slate-500 dark:text-slate-400">
                Monthly Savings Summary
              </p>
              <p className="mt-0.5 text-base font-semibold text-slate-900 dark:text-white">
                {Number(summary?.monthlySavings) >= 0 ? 'Net Surplus' : 'Net Deficit'}
              </p>
            </div>
          </div>
          <span
            className={`text-lg font-bold tabular-nums ${
              Number(summary?.monthlySavings) >= 0
                ? 'text-emerald-600 dark:text-emerald-400'
                : 'text-rose-600 dark:text-rose-400'
            }`}
          >
            {formatCurrency(summary?.monthlySavings, currency)}
          </span>
        </div>
      </div>

      {/* Charts Grid */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
            Income vs Expenses (Last 6 Months)
          </h3>
          <IncomeExpenseBarChart data={summary?.monthlyTrend || []} currency={currency} />
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
            Category-wise Expense Breakdown
          </h3>
          <CategoryDonutChart data={summary?.categoryExpenses || []} currency={currency} />
        </div>
      </div>

      {/* Spending Trend + Budget Utilization */}
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900 lg:col-span-2">
          <h3 className="mb-4 text-sm font-semibold text-slate-900 dark:text-white">
            Monthly Spending &amp; Savings Trend
          </h3>
          <SpendingTrendAreaChart data={summary?.monthlyTrend || []} currency={currency} />
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 dark:border-slate-800 dark:bg-slate-900">
          <div className="mb-4 flex items-center justify-between">
            <h3 className="text-sm font-semibold text-slate-900 dark:text-white">
              Budget Utilization
            </h3>
            <Link
              to="/budgets"
              className="inline-flex items-center gap-1 text-xs font-medium text-indigo-600 hover:underline dark:text-indigo-400"
            >
              Manage <ArrowRight className="h-3 w-3" />
            </Link>
          </div>

          {!summary?.budgetUtilization?.length ? (
            <p className="py-12 text-center text-xs text-slate-400">
              No budgets configured for {MONTHS[month - 1]}.
            </p>
          ) : (
            <div className="space-y-4">
              {summary.budgetUtilization.slice(0, 5).map((b) => (
                <div key={b.id} className="space-y-1.5">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-medium text-slate-700 dark:text-slate-200">
                      {b.categoryName}
                    </span>
                    <span className="font-semibold tabular-nums text-slate-600 dark:text-slate-300">
                      {Number(b.percentageUtilized).toFixed(0)}%
                    </span>
                  </div>
                  <BudgetProgress percentage={b.percentageUtilized} status={b.status} />
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Recent Transactions */}
      <div className="rounded-2xl border border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
        <div className="flex items-center justify-between border-b border-slate-100 px-5 py-4 dark:border-slate-800">
          <h3 className="text-sm font-semibold text-slate-900 dark:text-white">
            Recent Transactions
          </h3>
          <Link
            to="/transactions"
            className="inline-flex items-center gap-1 text-xs font-medium text-indigo-600 hover:underline dark:text-indigo-400"
          >
            View All <ArrowRight className="h-3 w-3" />
          </Link>
        </div>
        <TransactionTable
          transactions={recentTransactions}
          currency={currency}
          loading={loading}
          compact
        />
      </div>

      <TransactionModal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        onSubmit={handleAddTransaction}
        categories={categories}
        saving={saving}
      />
    </div>
  );
}
