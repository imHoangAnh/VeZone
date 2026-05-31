export const market = {
  currency: "VND",
  locale: "en-US",
  timezone: "Asia/Ho_Chi_Minh",
} as const;

export function formatCurrency(amount: number) {
  return new Intl.NumberFormat(market.locale, {
    style: "currency",
    currency: market.currency,
    maximumFractionDigits: 0,
  }).format(amount);
}
