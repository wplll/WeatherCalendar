import { weatherCodeToChinese } from '@/data/remote/weatherCodeMapper';

describe('WeatherCodeMapper', () => {
  test('clear sky returns 晴', () => {
    expect(weatherCodeToChinese(0)).toBe('晴');
  });

  test('mainly clear returns 大部晴朗', () => {
    expect(weatherCodeToChinese(1)).toBe('大部晴朗');
  });

  test('partly cloudy returns 局部多云', () => {
    expect(weatherCodeToChinese(2)).toBe('局部多云');
  });

  test('overcast returns 多云', () => {
    expect(weatherCodeToChinese(3)).toBe('多云');
  });

  test('fog returns 雾', () => {
    expect(weatherCodeToChinese(45)).toBe('雾');
    expect(weatherCodeToChinese(48)).toBe('雾');
  });

  test('light rain returns 小雨', () => {
    expect(weatherCodeToChinese(61)).toBe('小雨');
  });

  test('moderate rain returns 中雨', () => {
    expect(weatherCodeToChinese(63)).toBe('中雨');
  });

  test('heavy rain returns 大雨', () => {
    expect(weatherCodeToChinese(65)).toBe('大雨');
  });

  test('light snow returns 小雪', () => {
    expect(weatherCodeToChinese(71)).toBe('小雪');
  });

  test('thunderstorm returns 雷暴', () => {
    expect(weatherCodeToChinese(95)).toBe('雷暴');
  });

  test('unknown code returns 未知', () => {
    expect(weatherCodeToChinese(999)).toBe('未知');
  });

  test('negative code returns 未知', () => {
    expect(weatherCodeToChinese(-1)).toBe('未知');
  });
});
