import { supabase } from './supabase';
import {
  createLocalCategory,
  deleteLocalCategory,
  getLocalCategories,
  isLocalCategoryId,
  updateLocalCategory,
} from '../data/defaultCategories';
import {
  createDemoBudget,
  createDemoTransaction,
  deleteDemoBudget,
  deleteDemoTransaction,
  getDemoBudgets,
  getDemoCategoryAnalytics,
  getDemoDailyTrends,
  getDemoDashboardSummary,
  getDemoMonthlyAnalytics,
  getDemoRecentTransactions,
  getDemoTransactions,
  isDemoId,
  updateDemoBudget,
  updateDemoTransaction,
} from '../data/demoData';

const API_BASE =
  import.meta.env.VITE_API_BASE_URL ||
  (import.meta.env.PROD ? 'https://minijava1.onrender.com/api' : '/api');

async function getAuthHeaders() {
  const { data } = await supabase.auth.getSession();
  const token = data?.session?.access_token;
  if (!token) {
    throw new Error('Your session has expired. Please log in again.');
  }
  return {
    'Content-Type': 'application/json',
    Authorization: `Bearer ${token}`,
  };
}

async function request(path, options = {}) {
  const headers = await getAuthHeaders();
  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      ...headers,
      ...(options.headers || {}),
    },
  });

  if (res.status === 204) {
    return null;
  }

  const text = await res.text();
  const payload = text ? JSON.parse(text) : null;

  if (!res.ok) {
    const fieldMsg = payload?.fieldErrors
      ? Object.values(payload.fieldErrors).join(', ')
      : null;
    const message = fieldMsg || payload?.message || `Request failed (${res.status})`;
    const error = new Error(message);
    error.status = res.status;
    error.payload = payload;
    throw error;
  }

  return payload;
}

function toQueryString(params = {}) {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.set(key, String(value));
    }
  });
  const qs = search.toString();
  return qs ? `?${qs}` : '';
}

export const api = {
  // Profile
  getProfile: () => request('/profile'),
  updateProfile: (data) => request('/profile', { method: 'PUT', body: JSON.stringify(data) }),

  // Categories (with hardcoded fallback when backend returns empty or is unavailable)
  getCategories: async (type) => {
    try {
      const data = await request(`/categories${toQueryString({ type })}`);
      if (Array.isArray(data) && data.length > 0) {
        return data;
      }
      return getLocalCategories(type);
    } catch {
      return getLocalCategories(type);
    }
  },
  createCategory: async (data) => {
    try {
      return await request('/categories', { method: 'POST', body: JSON.stringify(data) });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return createLocalCategory(data);
    }
  },
  updateCategory: async (id, data) => {
    if (isLocalCategoryId(id)) {
      return updateLocalCategory(id, data);
    }
    try {
      return await request(`/categories/${id}`, { method: 'PUT', body: JSON.stringify(data) });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return updateLocalCategory(id, data);
    }
  },
  deleteCategory: async (id) => {
    if (isLocalCategoryId(id)) {
      return deleteLocalCategory(id);
    }
    try {
      return await request(`/categories/${id}`, { method: 'DELETE' });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return deleteLocalCategory(id);
    }
  },

  // Transactions (with demo fallback when backend is unavailable or empty)
  getTransactions: async (params) => {
    try {
      const data = await request(`/transactions${toQueryString(params)}`);
      if (data && Array.isArray(data.content) && data.content.length > 0) {
        return data;
      }
      return getDemoTransactions(params);
    } catch {
      return getDemoTransactions(params);
    }
  },
  createTransaction: async (data) => {
    if (isLocalCategoryId(data?.categoryId)) {
      return createDemoTransaction(data);
    }
    try {
      return await request('/transactions', { method: 'POST', body: JSON.stringify(data) });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return createDemoTransaction(data);
    }
  },
  updateTransaction: async (id, data) => {
    if (isDemoId(id) || isLocalCategoryId(data?.categoryId)) {
      return updateDemoTransaction(id, data);
    }
    try {
      return await request(`/transactions/${id}`, { method: 'PUT', body: JSON.stringify(data) });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return updateDemoTransaction(id, data);
    }
  },
  deleteTransaction: async (id) => {
    if (isDemoId(id)) {
      return deleteDemoTransaction(id);
    }
    try {
      return await request(`/transactions/${id}`, { method: 'DELETE' });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return deleteDemoTransaction(id);
    }
  },

  // Budgets (with demo fallback)
  getBudgets: async (month, year) => {
    try {
      const data = await request(`/budgets${toQueryString({ month, year })}`);
      if (Array.isArray(data) && data.length > 0) {
        return data;
      }
      return getDemoBudgets(month, year);
    } catch {
      return getDemoBudgets(month, year);
    }
  },
  createBudget: async (data) => {
    if (isLocalCategoryId(data?.categoryId)) {
      return createDemoBudget(data);
    }
    try {
      return await request('/budgets', { method: 'POST', body: JSON.stringify(data) });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return createDemoBudget(data);
    }
  },
  updateBudget: async (id, data) => {
    if (isDemoId(id) || isLocalCategoryId(data?.categoryId)) {
      return updateDemoBudget(id, data);
    }
    try {
      return await request(`/budgets/${id}`, { method: 'PUT', body: JSON.stringify(data) });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return updateDemoBudget(id, data);
    }
  },
  deleteBudget: async (id) => {
    if (isDemoId(id)) {
      return deleteDemoBudget(id);
    }
    try {
      return await request(`/budgets/${id}`, { method: 'DELETE' });
    } catch (err) {
      if (err.status && err.status < 500 && err.status !== 401 && err.status !== 403) {
        throw err;
      }
      return deleteDemoBudget(id);
    }
  },

  // Dashboard (with demo fallback)
  getDashboardSummary: async (month, year) => {
    try {
      const data = await request(`/dashboard/summary${toQueryString({ month, year })}`);
      if (data && (Number(data.totalIncome) > 0 || Number(data.totalExpenses) > 0 || (data.categoryExpenses && data.categoryExpenses.length > 0))) {
        return data;
      }
      return getDemoDashboardSummary(month, year);
    } catch {
      return getDemoDashboardSummary(month, year);
    }
  },
  getRecentTransactions: async () => {
    try {
      const data = await request('/dashboard/recent-transactions');
      if (Array.isArray(data) && data.length > 0) {
        return data;
      }
      return getDemoRecentTransactions();
    } catch {
      return getDemoRecentTransactions();
    }
  },

  // Analytics (with demo fallback)
  getMonthlyAnalytics: async (params) => {
    try {
      const data = await request(`/analytics/monthly${toQueryString(params)}`);
      if (Array.isArray(data) && data.some((d) => Number(d.income) > 0 || Number(d.expenses) > 0)) {
        return data;
      }
      return getDemoMonthlyAnalytics();
    } catch {
      return getDemoMonthlyAnalytics();
    }
  },
  getCategoryAnalytics: async (params) => {
    try {
      const data = await request(`/analytics/categories${toQueryString(params)}`);
      if (Array.isArray(data) && data.length > 0) {
        return data;
      }
      return getDemoCategoryAnalytics();
    } catch {
      return getDemoCategoryAnalytics();
    }
  },
  getDailyTrends: async (params) => {
    try {
      const data = await request(`/analytics/trends${toQueryString(params)}`);
      if (Array.isArray(data) && data.length > 0) {
        return data;
      }
      return getDemoDailyTrends();
    } catch {
      return getDemoDailyTrends();
    }
  },
};
