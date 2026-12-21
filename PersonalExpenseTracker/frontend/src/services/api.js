import { supabase } from './supabase';
import {
  createLocalCategory,
  deleteLocalCategory,
  getLocalCategories,
  isLocalCategoryId,
  updateLocalCategory,
} from '../data/defaultCategories';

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

  // Transactions
  getTransactions: (params) => request(`/transactions${toQueryString(params)}`),
  createTransaction: (data) => request('/transactions', { method: 'POST', body: JSON.stringify(data) }),
  updateTransaction: (id, data) => request(`/transactions/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteTransaction: (id) => request(`/transactions/${id}`, { method: 'DELETE' }),

  // Budgets
  getBudgets: (month, year) => request(`/budgets${toQueryString({ month, year })}`),
  createBudget: (data) => request('/budgets', { method: 'POST', body: JSON.stringify(data) }),
  updateBudget: (id, data) => request(`/budgets/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteBudget: (id) => request(`/budgets/${id}`, { method: 'DELETE' }),

  // Dashboard
  getDashboardSummary: (month, year) => request(`/dashboard/summary${toQueryString({ month, year })}`),
  getRecentTransactions: () => request('/dashboard/recent-transactions'),

  // Analytics
  getMonthlyAnalytics: (params) => request(`/analytics/monthly${toQueryString(params)}`),
  getCategoryAnalytics: (params) => request(`/analytics/categories${toQueryString(params)}`),
  getDailyTrends: (params) => request(`/analytics/trends${toQueryString(params)}`),
};
