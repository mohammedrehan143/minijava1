export const CURRENCY_META = {
  INR: { symbol: '₹', locale: 'en-IN', name: 'Indian Rupee (INR)' },
  USD: { symbol: '$', locale: 'en-US', name: 'US Dollar (USD)' },
  EUR: { symbol: '€', locale: 'de-DE', name: 'Euro (EUR)' },
  GBP: { symbol: '£', locale: 'en-GB', name: 'British Pound (GBP)' },
  JPY: { symbol: '¥', locale: 'ja-JP', name: 'Japanese Yen (JPY)' },
  AUD: { symbol: 'A$', locale: 'en-AU', name: 'Australian Dollar (AUD)' },
  CAD: { symbol: 'C$', locale: 'en-CA', name: 'Canadian Dollar (CAD)' },
};

export function formatCurrency(value, currency = 'INR') {
  const num = Number(value ?? 0);
  const meta = CURRENCY_META[currency] || CURRENCY_META.INR;
  return new Intl.NumberFormat(meta.locale, {
    style: 'currency',
    currency,
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(Number.isNaN(num) ? 0 : num);
}

export function formatDate(dateString) {
  if (!dateString) return '';
  const date = new Date(`${dateString}T00:00:00`);
  return new Intl.DateTimeFormat('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(date);
}

export const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];

export function exportTransactionsToCsv(transactions, currency = 'INR') {
  const headers = ['Date', 'Title', 'Type', 'Category', `Amount (${currency})`, 'Description'];
  const escape = (val) => `"${String(val ?? '').replace(/"/g, '""')}"`;

  const rows = transactions.map((t) => [
    escape(t.transactionDate),
    escape(t.title),
    escape(t.type),
    escape(t.categoryName),
    escape(t.amount),
    escape(t.description || ''),
  ].join(','));

  const csv = [headers.join(','), ...rows].join('\n');
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', `transactions_${new Date().toISOString().slice(0, 10)}.csv`);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
