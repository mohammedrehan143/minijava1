import { DEFAULT_CATEGORIES, getLocalCategories } from './defaultCategories';

const TX_STORAGE_KEY = 'pet_demo_transactions_v3';
const BUDGET_STORAGE_KEY = 'pet_demo_budgets_v3';

function pad2(n) {
  return String(n).padStart(2, '0');
}

function formatIsoDate(year, month, day) {
  const maxDay = new Date(year, month, 0).getDate();
  return `${year}-${pad2(month)}-${pad2(Math.min(day, maxDay))}`;
}

function shiftMonth(year, month, delta) {
  const d = new Date(year, month - 1 + delta, 1);
  return { year: d.getFullYear(), month: d.getMonth() + 1 };
}

function buildInitialTransactions() {
  const now = new Date();
  const y = now.getFullYear();
  const m = now.getMonth() + 1;
  const prev1 = shiftMonth(y, m, -1);
  const prev2 = shiftMonth(y, m, -2);
  const prev3 = shiftMonth(y, m, -3);
  const prev4 = shiftMonth(y, m, -4);
  const prev5 = shiftMonth(y, m, -5);

  const catByName = Object.fromEntries(DEFAULT_CATEGORIES.map((c) => [c.name, c]));
  const tx = (id, title, amount, type, catName, date, description) => {
    const c = catByName[catName] || DEFAULT_CATEGORIES[0];
    return {
      id,
      title,
      amount,
      type,
      categoryId: c.id,
      categoryName: c.name,
      categoryColor: c.color,
      categoryIcon: c.icon,
      description,
      transactionDate: date,
    };
  };

  return [
    // Current month
    tx('demo-tx-1', 'Monthly Salary', 40000, 'INCOME', 'Salary', formatIsoDate(y, m, 1), 'Primary monthly payroll'),
    tx('demo-tx-2', 'UI/UX Freelance Project', 13300, 'INCOME', 'Freelancing', formatIsoDate(y, m, 6), 'Landing page & design system'),
    tx('demo-tx-3', 'Dividend Payout', 1500, 'INCOME', 'Investments', formatIsoDate(y, m, 10), 'Quarterly equity dividends'),
    tx('demo-tx-4', 'Apartment Rent', 10000, 'EXPENSE', 'Rent', formatIsoDate(y, m, 2), 'Monthly house rent'),
    tx('demo-tx-5', 'Groceries & Dining', 3200, 'EXPENSE', 'Food', formatIsoDate(y, m, 4), 'Weekly supermarket & cafes'),
    tx('demo-tx-6', 'Electricity & Internet', 1800, 'EXPENSE', 'Bills', formatIsoDate(y, m, 5), 'Fiber broadband & power bill'),
    tx('demo-tx-7', 'Metro & Cab Commute', 1200, 'EXPENSE', 'Transportation', formatIsoDate(y, m, 8), 'Daily office commute'),
    tx('demo-tx-8', 'Running Shoes & Apparel', 1800, 'EXPENSE', 'Shopping', formatIsoDate(y, m, 11), 'Weekend mall shopping'),
    tx('demo-tx-9', 'Health Checkup & Pharmacy', 900, 'EXPENSE', 'Healthcare', formatIsoDate(y, m, 13), 'Annual wellness check'),
    tx('demo-tx-10', 'Movie & Streaming', 700, 'EXPENSE', 'Entertainment', formatIsoDate(y, m, 15), 'Subscriptions & cinema'),
    tx('demo-tx-11', 'Online Course Renewal', 1200, 'EXPENSE', 'Education', formatIsoDate(y, m, 17), 'Cloud architecture certification'),
    tx('demo-tx-12', 'Weekend Road Trip', 1600, 'EXPENSE', 'Travel', formatIsoDate(y, m, 19), 'Fuel & hotel stay'),

    // Previous 5 months for rich trend charts
    tx('demo-tx-101', 'Monthly Salary', 40000, 'INCOME', 'Salary', formatIsoDate(prev1.year, prev1.month, 1), 'Monthly payroll'),
    tx('demo-tx-102', 'Freelance Retainer', 3000, 'INCOME', 'Freelancing', formatIsoDate(prev1.year, prev1.month, 12), 'Monthly consulting'),
    tx('demo-tx-103', 'Apartment Rent', 10000, 'EXPENSE', 'Rent', formatIsoDate(prev1.year, prev1.month, 2), 'Monthly rent'),
    tx('demo-tx-104', 'Food & Groceries', 3500, 'EXPENSE', 'Food', formatIsoDate(prev1.year, prev1.month, 9), 'Groceries & dining'),
    tx('demo-tx-105', 'Bills & Utilities', 1700, 'EXPENSE', 'Bills', formatIsoDate(prev1.year, prev1.month, 14), 'Utilities'),
    tx('demo-tx-106', 'Shopping', 2100, 'EXPENSE', 'Shopping', formatIsoDate(prev1.year, prev1.month, 18), 'Electronics & clothes'),

    tx('demo-tx-201', 'Monthly Salary', 40000, 'INCOME', 'Salary', formatIsoDate(prev2.year, prev2.month, 1), 'Monthly payroll'),
    tx('demo-tx-202', 'Apartment Rent', 10000, 'EXPENSE', 'Rent', formatIsoDate(prev2.year, prev2.month, 2), 'Monthly rent'),
    tx('demo-tx-203', 'Food & Dining', 3000, 'EXPENSE', 'Food', formatIsoDate(prev2.year, prev2.month, 11), 'Groceries'),
    tx('demo-tx-204', 'Flight Booking', 2500, 'EXPENSE', 'Travel', formatIsoDate(prev2.year, prev2.month, 16), 'Holiday travel'),

    tx('demo-tx-301', 'Monthly Salary', 40000, 'INCOME', 'Salary', formatIsoDate(prev3.year, prev3.month, 1), 'Monthly payroll'),
    tx('demo-tx-302', 'Bonus & Side Project', 5000, 'INCOME', 'Business', formatIsoDate(prev3.year, prev3.month, 15), 'Side project'),
    tx('demo-tx-303', 'Apartment Rent', 10000, 'EXPENSE', 'Rent', formatIsoDate(prev3.year, prev3.month, 2), 'Monthly rent'),
    tx('demo-tx-304', 'Food & Groceries', 3200, 'EXPENSE', 'Food', formatIsoDate(prev3.year, prev3.month, 10), 'Groceries'),
    tx('demo-tx-305', 'Commute & Fuel', 1300, 'EXPENSE', 'Transportation', formatIsoDate(prev3.year, prev3.month, 20), 'Fuel'),

    tx('demo-tx-401', 'Monthly Salary', 38000, 'INCOME', 'Salary', formatIsoDate(prev4.year, prev4.month, 1), 'Monthly payroll'),
    tx('demo-tx-402', 'Apartment Rent', 10000, 'EXPENSE', 'Rent', formatIsoDate(prev4.year, prev4.month, 2), 'Monthly rent'),
    tx('demo-tx-403', 'Food & Groceries', 3100, 'EXPENSE', 'Food', formatIsoDate(prev4.year, prev4.month, 8), 'Groceries'),
    tx('demo-tx-404', 'Bills & Shopping', 2800, 'EXPENSE', 'Shopping', formatIsoDate(prev4.year, prev4.month, 19), 'Home items'),

    tx('demo-tx-501', 'Monthly Salary', 38000, 'INCOME', 'Salary', formatIsoDate(prev5.year, prev5.month, 1), 'Monthly payroll'),
    tx('demo-tx-502', 'Apartment Rent', 10000, 'EXPENSE', 'Rent', formatIsoDate(prev5.year, prev5.month, 2), 'Monthly rent'),
    tx('demo-tx-503', 'Food & Dining', 3300, 'EXPENSE', 'Food', formatIsoDate(prev5.year, prev5.month, 14), 'Groceries'),
    tx('demo-tx-504', 'Healthcare', 1200, 'EXPENSE', 'Healthcare', formatIsoDate(prev5.year, prev5.month, 22), 'Dental visit'),
  ];
}

function buildInitialBudgets() {
  const catByName = Object.fromEntries(DEFAULT_CATEGORIES.map((c) => [c.name, c]));
  return [
    { id: 'demo-b-1', categoryId: catByName.Food.id, allocatedAmount: 10000 },
    { id: 'demo-b-2', categoryId: catByName.Rent.id, allocatedAmount: 10000 },
    { id: 'demo-b-3', categoryId: catByName.Shopping.id, allocatedAmount: 4500 },
    { id: 'demo-b-4', categoryId: catByName.Transportation.id, allocatedAmount: 4000 },
    { id: 'demo-b-5', categoryId: catByName.Bills.id, allocatedAmount: 4000 },
  ];
}

function readTransactions() {
  try {
    const raw = localStorage.getItem(TX_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) return parsed;
    }
  } catch {
    // ignore
  }
  const initial = buildInitialTransactions();
  try {
    localStorage.setItem(TX_STORAGE_KEY, JSON.stringify(initial));
  } catch {
    // ignore
  }
  return initial;
}

function writeTransactions(list) {
  try {
    localStorage.setItem(TX_STORAGE_KEY, JSON.stringify(list));
  } catch {
    // ignore
  }
}

function readBudgets() {
  try {
    const raw = localStorage.getItem(BUDGET_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) return parsed;
    }
  } catch {
    // ignore
  }
  const initial = buildInitialBudgets();
  try {
    localStorage.setItem(BUDGET_STORAGE_KEY, JSON.stringify(initial));
  } catch {
    // ignore
  }
  return initial;
}

function writeBudgets(list) {
  try {
    localStorage.setItem(BUDGET_STORAGE_KEY, JSON.stringify(list));
  } catch {
    // ignore
  }
}

export function isDemoId(id) {
  return typeof id === 'string' && id.startsWith('demo-');
}

export function getDemoTransactions(params = {}) {
  let list = [...readTransactions()];
  const { search, type, categoryId, startDate, endDate, sortBy = 'transactionDate', sortDir = 'desc', page = 0, size = 15 } = params;

  if (search) {
    const q = search.toLowerCase();
    list = list.filter(
      (t) =>
        t.title.toLowerCase().includes(q) ||
        (t.description || '').toLowerCase().includes(q) ||
        t.categoryName.toLowerCase().includes(q)
    );
  }
  if (type) list = list.filter((t) => t.type === type);
  if (categoryId) list = list.filter((t) => t.categoryId === categoryId);
  if (startDate) list = list.filter((t) => t.transactionDate >= startDate);
  if (endDate) list = list.filter((t) => t.transactionDate <= endDate);

  list.sort((a, b) => {
    const dir = sortDir === 'asc' ? 1 : -1;
    if (sortBy === 'amount') return (Number(a.amount) - Number(b.amount)) * dir;
    return a.transactionDate.localeCompare(b.transactionDate) * dir;
  });

  const totalElements = list.length;
  const totalPages = Math.max(1, Math.ceil(totalElements / size));
  const start = page * size;
  const content = list.slice(start, start + size);

  return { content, number: page, totalPages, totalElements };
}

export function getDemoRecentTransactions() {
  return [...readTransactions()]
    .sort((a, b) => b.transactionDate.localeCompare(a.transactionDate))
    .slice(0, 6);
}

export function createDemoTransaction(payload) {
  const amount = Number(payload.amount);
  if (!Number.isFinite(amount) || amount <= 0 || amount > 1000000) {
    throw new Error('Transaction amount must be between ₹0.01 and ₹10,00,000.');
  }
  const cats = getLocalCategories();
  const cat = cats.find((c) => c.id === payload.categoryId) || DEFAULT_CATEGORIES[0];
  const created = {
    id: `demo-tx-${Date.now()}`,
    title: payload.title,
    amount,
    type: payload.type,
    categoryId: cat.id,
    categoryName: cat.name,
    categoryColor: cat.color,
    categoryIcon: cat.icon,
    description: payload.description || '',
    transactionDate: payload.transactionDate,
  };
  writeTransactions([created, ...readTransactions()]);
  return created;
}

export function updateDemoTransaction(id, payload) {
  const amount = Number(payload.amount);
  if (!Number.isFinite(amount) || amount <= 0 || amount > 1000000) {
    throw new Error('Transaction amount must be between ₹0.01 and ₹10,00,000.');
  }
  const list = readTransactions();
  const idx = list.findIndex((t) => t.id === id);
  if (idx === -1) throw new Error('Transaction not found.');
  const cats = getLocalCategories();
  const cat = cats.find((c) => c.id === payload.categoryId) || DEFAULT_CATEGORIES[0];
  const updated = {
    ...list[idx],
    ...payload,
    amount,
    categoryId: cat.id,
    categoryName: cat.name,
    categoryColor: cat.color,
    categoryIcon: cat.icon,
  };
  const next = [...list];
  next[idx] = updated;
  writeTransactions(next);
  return updated;
}

export function deleteDemoTransaction(id) {
  writeTransactions(readTransactions().filter((t) => t.id !== id));
  return null;
}

export function getDemoBudgets(month, year) {
  const now = new Date();
  const m = Number(month || now.getMonth() + 1);
  const y = Number(year || now.getFullYear());
  const prefix = `${y}-${pad2(m)}`;

  const monthExpenses = readTransactions().filter(
    (t) => t.type === 'EXPENSE' && t.transactionDate.startsWith(prefix)
  );
  const cats = getLocalCategories();

  return readBudgets().map((b) => {
    const cat = cats.find((c) => c.id === b.categoryId) || DEFAULT_CATEGORIES.find((c) => c.id === b.categoryId) || DEFAULT_CATEGORIES[5];
    const spentAmount = monthExpenses
      .filter((t) => t.categoryId === b.categoryId)
      .reduce((acc, t) => acc + Number(t.amount), 0);
    const allocatedAmount = Number(b.allocatedAmount);
    const remainingAmount = allocatedAmount - spentAmount;
    const percentageUtilized = allocatedAmount > 0 ? (spentAmount / allocatedAmount) * 100 : 0;
    const status = percentageUtilized >= 100 ? 'EXCEEDED' : percentageUtilized >= 75 ? 'WARNING' : 'NORMAL';

    return {
      id: b.id,
      categoryId: cat.id,
      categoryName: cat.name,
      categoryColor: cat.color,
      categoryIcon: cat.icon,
      allocatedAmount,
      spentAmount,
      remainingAmount,
      percentageUtilized,
      status,
      month: m,
      year: y,
    };
  });
}

export function createDemoBudget(payload) {
  const list = readBudgets();
  if (list.some((b) => b.categoryId === payload.categoryId)) {
    throw new Error('A budget already exists for this category.');
  }
  const created = {
    id: `demo-b-${Date.now()}`,
    categoryId: payload.categoryId,
    allocatedAmount: Number(payload.amount),
  };
  writeBudgets([...list, created]);
  return created;
}

export function updateDemoBudget(id, payload) {
  const list = readBudgets();
  const next = list.map((b) =>
    b.id === id ? { ...b, categoryId: payload.categoryId, allocatedAmount: Number(payload.amount) } : b
  );
  writeBudgets(next);
  return next.find((b) => b.id === id);
}

export function deleteDemoBudget(id) {
  writeBudgets(readBudgets().filter((b) => b.id !== id));
  return null;
}

const MONTH_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

export function getDemoMonthlyAnalytics() {
  const now = new Date();
  const y = now.getFullYear();
  const m = now.getMonth() + 1;
  const allTx = readTransactions();

  const result = [];
  for (let i = 5; i >= 0; i--) {
    const target = shiftMonth(y, m, -i);
    const prefix = `${target.year}-${pad2(target.month)}`;
    const monthTx = allTx.filter((t) => t.transactionDate.startsWith(prefix));
    const income = monthTx.filter((t) => t.type === 'INCOME').reduce((s, t) => s + Number(t.amount), 0);
    const expenses = monthTx.filter((t) => t.type === 'EXPENSE').reduce((s, t) => s + Number(t.amount), 0);
    result.push({
      label: `${MONTH_SHORT[target.month - 1]} ${String(target.year).slice(-2)}`,
      income,
      expenses,
      savings: income - expenses,
    });
  }
  return result;
}

export function getDemoCategoryAnalytics(month, year) {
  const allTx = readTransactions();
  let expenses = allTx.filter((t) => t.type === 'EXPENSE');
  if (month && year) {
    const prefix = `${year}-${pad2(month)}`;
    expenses = expenses.filter((t) => t.transactionDate.startsWith(prefix));
  }

  const total = expenses.reduce((s, t) => s + Number(t.amount), 0);
  const grouped = new Map();
  for (const t of expenses) {
    const existing = grouped.get(t.categoryId) || {
      categoryId: t.categoryId,
      categoryName: t.categoryName,
      color: t.categoryColor,
      amount: 0,
    };
    existing.amount += Number(t.amount);
    grouped.set(t.categoryId, existing);
  }

  return Array.from(grouped.values())
    .map((c) => ({ ...c, percentage: total > 0 ? (c.amount / total) * 100 : 0 }))
    .sort((a, b) => b.amount - a.amount);
}

export function getDemoDailyTrends() {
  const allTx = readTransactions();
  const byDate = new Map();
  for (const t of allTx) {
    const entry = byDate.get(t.transactionDate) || { date: t.transactionDate, income: 0, expenses: 0 };
    if (t.type === 'INCOME') entry.income += Number(t.amount);
    else entry.expenses += Number(t.amount);
    byDate.set(t.transactionDate, entry);
  }
  return Array.from(byDate.values()).sort((a, b) => a.date.localeCompare(b.date));
}

export function getDemoDashboardSummary(month, year) {
  const now = new Date();
  const m = Number(month || now.getMonth() + 1);
  const y = Number(year || now.getFullYear());
  const prefix = `${y}-${pad2(m)}`;
  const allTx = readTransactions();
  const monthTx = allTx.filter((t) => t.transactionDate.startsWith(prefix));

  const totalIncome = monthTx.filter((t) => t.type === 'INCOME').reduce((s, t) => s + Number(t.amount), 0);
  const totalExpenses = monthTx.filter((t) => t.type === 'EXPENSE').reduce((s, t) => s + Number(t.amount), 0);
  const allIncome = allTx.filter((t) => t.type === 'INCOME').reduce((s, t) => s + Number(t.amount), 0);
  const allExpenses = allTx.filter((t) => t.type === 'EXPENSE').reduce((s, t) => s + Number(t.amount), 0);

  const budgets = getDemoBudgets(m, y);
  const totalAllocatedBudget = budgets.reduce((s, b) => s + Number(b.allocatedAmount), 0);
  const totalBudgetSpent = budgets.reduce((s, b) => s + Number(b.spentAmount), 0);
  const categoryExpenses = getDemoCategoryAnalytics(m, y);
  const topCat = categoryExpenses[0];

  return {
    totalIncome,
    totalExpenses,
    availableBalance: allIncome - allExpenses,
    totalAllocatedBudget,
    remainingMonthlyBudget: totalAllocatedBudget - totalBudgetSpent,
    highestSpendingCategory: topCat?.categoryName || 'None',
    highestSpendingAmount: topCat?.amount || 0,
    monthlySavings: totalIncome - totalExpenses,
    monthlyTrend: getDemoMonthlyAnalytics(),
    categoryExpenses,
    budgetUtilization: budgets,
  };
}
