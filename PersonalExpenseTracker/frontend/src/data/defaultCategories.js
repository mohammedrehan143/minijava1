const STORAGE_KEY = 'pet_fallback_categories';

export const DEFAULT_CATEGORIES = [
  // Income Categories
  { id: '00000000-0000-4000-8000-000000000001', name: 'Salary', type: 'INCOME', color: '#10B981', icon: 'Briefcase' },
  { id: '00000000-0000-4000-8000-000000000002', name: 'Freelancing', type: 'INCOME', color: '#059669', icon: 'Laptop' },
  { id: '00000000-0000-4000-8000-000000000003', name: 'Business', type: 'INCOME', color: '#0D9488', icon: 'Building2' },
  { id: '00000000-0000-4000-8000-000000000004', name: 'Investments', type: 'INCOME', color: '#0284C7', icon: 'TrendingUp' },
  { id: '00000000-0000-4000-8000-000000000005', name: 'Other Income', type: 'INCOME', color: '#6366F1', icon: 'PlusCircle' },

  // Expense Categories
  { id: '00000000-0000-4000-8000-000000000006', name: 'Food', type: 'EXPENSE', color: '#EF4444', icon: 'Utensils' },
  { id: '00000000-0000-4000-8000-000000000007', name: 'Transportation', type: 'EXPENSE', color: '#F97316', icon: 'Car' },
  { id: '00000000-0000-4000-8000-000000000008', name: 'Shopping', type: 'EXPENSE', color: '#EC4899', icon: 'ShoppingBag' },
  { id: '00000000-0000-4000-8000-000000000009', name: 'Education', type: 'EXPENSE', color: '#8B5CF6', icon: 'GraduationCap' },
  { id: '00000000-0000-4000-8000-000000000010', name: 'Entertainment', type: 'EXPENSE', color: '#A855F7', icon: 'Film' },
  { id: '00000000-0000-4000-8000-000000000011', name: 'Healthcare', type: 'EXPENSE', color: '#14B8A6', icon: 'HeartPulse' },
  { id: '00000000-0000-4000-8000-000000000012', name: 'Bills', type: 'EXPENSE', color: '#F59E0B', icon: 'Receipt' },
  { id: '00000000-0000-4000-8000-000000000013', name: 'Rent', type: 'EXPENSE', color: '#64748B', icon: 'Home' },
  { id: '00000000-0000-4000-8000-000000000014', name: 'Travel', type: 'EXPENSE', color: '#3B82F6', icon: 'Plane' },
  { id: '00000000-0000-4000-8000-000000000015', name: 'Other Expenses', type: 'EXPENSE', color: '#71717A', icon: 'MoreHorizontal' },
];

export function isLocalCategoryId(id) {
  return typeof id === 'string' && (id.startsWith('00000000-0000-4000-8000-') || id.startsWith('local-'));
}

function readLocalCategories() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed;
      }
    }
  } catch {
    // Ignore storage errors and fall back to defaults
  }
  return [...DEFAULT_CATEGORIES];
}

function writeLocalCategories(categories) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(categories));
  } catch {
    // Ignore storage errors
  }
}

export function getLocalCategories(type) {
  const all = readLocalCategories();
  if (!type) return all;
  const normalized = type.toUpperCase();
  return all.filter((c) => c.type === normalized);
}

export function createLocalCategory({ name, type, color, icon }) {
  const all = readLocalCategories();
  const normalizedType = (type || 'EXPENSE').toUpperCase();
  const trimmedName = (name || '').trim();

  if (all.some((c) => c.type === normalizedType && c.name.toLowerCase() === trimmedName.toLowerCase())) {
    throw new Error(`Category '${trimmedName}' already exists for ${normalizedType}`);
  }

  const created = {
    id: `local-${Date.now()}`,
    name: trimmedName,
    type: normalizedType,
    color: color || '#4F46E5',
    icon: icon || 'Tag',
    createdAt: new Date().toISOString(),
  };

  writeLocalCategories([...all, created]);
  return created;
}

export function updateLocalCategory(id, { name, type, color, icon }) {
  const all = readLocalCategories();
  const index = all.findIndex((c) => c.id === id);
  if (index === -1) {
    throw new Error('Category not found.');
  }

  const normalizedType = (type || all[index].type).toUpperCase();
  const trimmedName = (name || all[index].name).trim();

  if (
    all.some(
      (c) =>
        c.id !== id &&
        c.type === normalizedType &&
        c.name.toLowerCase() === trimmedName.toLowerCase()
    )
  ) {
    throw new Error(`Category '${trimmedName}' already exists for ${normalizedType}`);
  }

  const updated = {
    ...all[index],
    name: trimmedName,
    type: normalizedType,
    color: color || all[index].color,
    icon: icon || all[index].icon,
  };

  const next = [...all];
  next[index] = updated;
  writeLocalCategories(next);
  return updated;
}

export function deleteLocalCategory(id) {
  const all = readLocalCategories();
  const next = all.filter((c) => c.id !== id);
  writeLocalCategories(next);
  return null;
}
