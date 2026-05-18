import {
  format,
  startOfMonth,
  endOfMonth,
  getDay,
  addMonths,
  subMonths,
  isToday as fnsIsToday,
  parseISO,
  isSameDay,
  getDaysInMonth,
} from 'date-fns';

/**
 * Get the first day offset for a month (Monday-based, 0=Monday)
 * Matches the original Kotlin logic:
 * (firstDayOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
 */
export function getFirstDayOffset(year: number, month: number): number {
  const firstDay = new Date(year, month - 1, 1);
  // getDay: 0=Sunday, 1=Monday, ..., 6=Saturday
  // We need Monday=0, so: (getDay + 6) % 7
  return (firstDay.getDay() + 6) % 7;
}

export function getDaysInMonthCount(year: number, month: number): number {
  return getDaysInMonth(new Date(year, month - 1));
}

export function formatDate(date: Date): string {
  return format(date, 'yyyy-MM-dd');
}

export function parseDate(dateStr: string): Date {
  return parseISO(dateStr);
}

export function isToday(dateStr: string): boolean {
  return fnsIsToday(parseISO(dateStr));
}

export function isSameDayStr(a: string, b: string): boolean {
  return isSameDay(parseISO(a), parseISO(b));
}

export function getMonthTitle(year: number, month: number): string {
  return `${year}年${String(month).padStart(2, '0')}月`;
}

export function addOneMonth(year: number, month: number): { year: number; month: number } {
  const d = addMonths(new Date(year, month - 1, 1), 1);
  return { year: d.getFullYear(), month: d.getMonth() + 1 };
}

export function subOneMonth(year: number, month: number): { year: number; month: number } {
  const d = subMonths(new Date(year, month - 1, 1), 1);
  return { year: d.getFullYear(), month: d.getMonth() + 1 };
}
