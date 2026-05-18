import {
  getFirstDayOffset,
  getDaysInMonthCount,
  formatDate,
  parseDate,
  getMonthTitle,
  addOneMonth,
  subOneMonth,
} from '@/shared/utils/dateUtils';

describe('DateUtils', () => {
  test('getDaysInMonthCount - January 2024 has 31 days', () => {
    expect(getDaysInMonthCount(2024, 1)).toBe(31);
  });

  test('getDaysInMonthCount - February 2024 has 29 days (leap year)', () => {
    expect(getDaysInMonthCount(2024, 2)).toBe(29);
  });

  test('getDaysInMonthCount - February 2023 has 28 days', () => {
    expect(getDaysInMonthCount(2023, 2)).toBe(28);
  });

  test('getFirstDayOffset - 2024-01-01 is Monday (offset 0)', () => {
    expect(getFirstDayOffset(2024, 1)).toBe(0);
  });

  test('getFirstDayOffset - 2024-02-01 is Thursday (offset 3)', () => {
    expect(getFirstDayOffset(2024, 2)).toBe(3);
  });

  test('addOneMonth', () => {
    const result = addOneMonth(2023, 12);
    expect(result.year).toBe(2024);
    expect(result.month).toBe(1);
  });

  test('subOneMonth', () => {
    const result = subOneMonth(2024, 1);
    expect(result.year).toBe(2023);
    expect(result.month).toBe(12);
  });

  test('formatDate', () => {
    const date = new Date(2024, 0, 15);
    expect(formatDate(date)).toBe('2024-01-15');
  });

  test('parseDate', () => {
    const date = parseDate('2024-01-15');
    expect(date.getFullYear()).toBe(2024);
    expect(date.getMonth()).toBe(0);
    expect(date.getDate()).toBe(15);
  });

  test('getMonthTitle', () => {
    expect(getMonthTitle(2024, 1)).toBe('2024年01月');
    expect(getMonthTitle(2024, 12)).toBe('2024年12月');
  });
});
