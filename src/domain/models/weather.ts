/**
 * WeatherRecord - domain model matching the original Kotlin model
 */
export interface WeatherRecord {
  date: string;
  cityName: string;
  weatherText: string;
  temperatureMax: number | null;
  temperatureMin: number | null;
  temperatureAvg: number | null;
  precipitation: number | null;
  humidity: number | null;
  windSpeed: number | null;
  pressure: number | null;
  userNote: string | null;
  source: string;
}

export interface AppSettings {
  cityName: string;
  latitude: number;
  longitude: number;
  autoRecord: boolean;
}

export const DEFAULT_SETTINGS: AppSettings = {
  cityName: 'Tokyo',
  latitude: 35.6762,
  longitude: 139.6503,
  autoRecord: true,
};
