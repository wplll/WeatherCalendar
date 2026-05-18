const BASE_URL = 'https://api.open-meteo.com';

const DAILY_PARAMS =
  'weather_code,temperature_2m_max,temperature_2m_min,temperature_2m_mean,precipitation_sum,relative_humidity_2m_mean,wind_speed_10m_max,surface_pressure_mean';

interface DailyData {
  time: string[];
  weather_code: (number | null)[];
  temperature_2m_max: (number | null)[];
  temperature_2m_min: (number | null)[];
  temperature_2m_mean: (number | null)[];
  precipitation_sum: (number | null)[];
  relative_humidity_2m_mean: (number | null)[];
  wind_speed_10m_max: (number | null)[];
  surface_pressure_mean: (number | null)[];
}

export interface ForecastResponse {
  latitude: number;
  longitude: number;
  timezone?: string;
  daily?: DailyData;
}

export interface WeatherApiData {
  weatherCode: number | null;
  temperatureMax: number | null;
  temperatureMin: number | null;
  temperatureAvg: number | null;
  precipitation: number | null;
  humidity: number | null;
  windSpeed: number | null;
  pressure: number | null;
}

/**
 * Fetch forecast weather (today and future)
 */
export async function fetchForecast(
  latitude: number,
  longitude: number,
  startDate: string,
  endDate: string
): Promise<ForecastResponse> {
  const url = `${BASE_URL}/v1/forecast?latitude=${latitude}&longitude=${longitude}&daily=${DAILY_PARAMS}&timezone=auto&start_date=${startDate}&end_date=${endDate}`;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error(`Forecast API error: ${response.status}`);
  }
  return response.json();
}

/**
 * Fetch historical weather (past dates)
 */
export async function fetchHistorical(
  latitude: number,
  longitude: number,
  startDate: string,
  endDate: string
): Promise<ForecastResponse> {
  const url = `${BASE_URL}/v1/archive?latitude=${latitude}&longitude=${longitude}&daily=${DAILY_PARAMS}&timezone=auto&start_date=${startDate}&end_date=${endDate}`;
  const response = await fetch(url);
  if (!response.ok) {
    throw new Error(`Historical API error: ${response.status}`);
  }
  return response.json();
}

/**
 * Extract weather data from API response for a single day
 */
export function extractWeatherData(response: ForecastResponse): WeatherApiData | null {
  const daily = response.daily;
  if (!daily || daily.time.length === 0) {
    return null;
  }
  return {
    weatherCode: daily.weather_code[0] ?? null,
    temperatureMax: daily.temperature_2m_max[0] ?? null,
    temperatureMin: daily.temperature_2m_min[0] ?? null,
    temperatureAvg: daily.temperature_2m_mean[0] ?? null,
    precipitation: daily.precipitation_sum[0] ?? null,
    humidity: daily.relative_humidity_2m_mean[0] ?? null,
    windSpeed: daily.wind_speed_10m_max[0] ?? null,
    pressure: daily.surface_pressure_mean[0] ?? null,
  };
}
