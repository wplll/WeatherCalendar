import { WeatherRecord } from '@/domain/models/weather';
import {
  getWeatherByDate,
  getWeatherRecordsBetween,
  insertOrUpdateWeather,
  updateNote,
} from '@/data/local/database';
import {
  fetchForecast,
  fetchHistorical,
  extractWeatherData,
} from '@/data/remote/weatherApi';
import { weatherCodeToChinese } from '@/data/remote/weatherCodeMapper';
import { format, parseISO, isBefore, startOfDay } from 'date-fns';

export type Result<T> =
  | { ok: true; data: T }
  | { ok: false; message: string };

function toRecord(row: Awaited<ReturnType<typeof getWeatherByDate>>): WeatherRecord {
  if (!row) throw new Error('Row is null');
  return {
    date: row.date,
    cityName: row.city_name,
    weatherText: row.weather_text ?? '未知',
    temperatureMax: row.temperature_max,
    temperatureMin: row.temperature_min,
    temperatureAvg: row.temperature_avg,
    precipitation: row.precipitation,
    humidity: row.humidity,
    windSpeed: row.wind_speed,
    pressure: row.pressure,
    userNote: row.user_note,
    source: row.source,
  };
}

export async function getWeatherByDateRepo(
  date: string,
  latitude: number,
  longitude: number,
  cityName: string
): Promise<Result<WeatherRecord>> {
  try {
    const local = await getWeatherByDate(date);
    if (local) {
      return { ok: true, data: toRecord(local) };
    }
    return refreshWeatherByDate(date, latitude, longitude, cityName);
  } catch (e: any) {
    return { ok: false, message: `获取天气数据失败: ${e.message}` };
  }
}

export async function getMonthlyWeatherRepo(
  year: number,
  month: number
): Promise<Result<WeatherRecord[]>> {
  try {
    const startDate = format(new Date(year, month - 1, 1), 'yyyy-MM-dd');
    const endDate = format(new Date(year, month, 0), 'yyyy-MM-dd');
    const rows = await getWeatherRecordsBetween(startDate, endDate);
    return { ok: true, data: rows.map(toRecord) };
  } catch (e: any) {
    return { ok: false, message: `获取月度数据失败: ${e.message}` };
  }
}

export async function refreshWeatherByDate(
  date: string,
  latitude: number,
  longitude: number,
  cityName: string
): Promise<Result<WeatherRecord>> {
  try {
    const targetDate = parseISO(date);
    const today = startOfDay(new Date());
    const isHistorical = isBefore(targetDate, today);

    const response = isHistorical
      ? await fetchHistorical(latitude, longitude, date, date)
      : await fetchForecast(latitude, longitude, date, date);

    const data = extractWeatherData(response);
    if (!data) {
      return { ok: false, message: 'API 返回数据为空' };
    }

    // Preserve existing note
    const existing = await getWeatherByDate(date);
    const existingNote = existing?.user_note ?? null;
    const now = Date.now();

    const weatherText =
      data.weatherCode !== null ? weatherCodeToChinese(data.weatherCode) : '未知';

    await insertOrUpdateWeather({
      date,
      latitude,
      longitude,
      city_name: cityName,
      weather_code: data.weatherCode,
      weather_text: weatherText,
      temperature_max: data.temperatureMax,
      temperature_min: data.temperatureMin,
      temperature_avg: data.temperatureAvg,
      precipitation: data.precipitation,
      humidity: data.humidity,
      wind_speed: data.windSpeed,
      pressure: data.pressure,
      source: isHistorical ? 'historical' : 'forecast',
      user_note: existingNote,
      created_at: existing?.created_at ?? now,
      updated_at: now,
    });

    const updated = await getWeatherByDate(date);
    return { ok: true, data: toRecord(updated!) };
  } catch (e: any) {
    return { ok: false, message: `获取天气数据失败: ${e.message}` };
  }
}

export async function saveNoteRepo(
  date: string,
  note: string
): Promise<Result<void>> {
  try {
    await updateNote(date, note);
    return { ok: true, data: undefined };
  } catch (e: any) {
    return { ok: false, message: `保存备注失败: ${e.message}` };
  }
}
