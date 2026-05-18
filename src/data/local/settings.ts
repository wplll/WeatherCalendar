import AsyncStorage from '@react-native-async-storage/async-storage';
import { AppSettings, DEFAULT_SETTINGS } from '@/domain/models/weather';

const KEYS = {
  CITY_NAME: 'settings_city_name',
  LATITUDE: 'settings_latitude',
  LONGITUDE: 'settings_longitude',
  AUTO_RECORD: 'settings_auto_record',
};

export async function loadSettings(): Promise<AppSettings> {
  const [city, lat, lon, auto] = await AsyncStorage.multiGet([
    KEYS.CITY_NAME,
    KEYS.LATITUDE,
    KEYS.LONGITUDE,
    KEYS.AUTO_RECORD,
  ]);
  return {
    cityName: city[1] ?? DEFAULT_SETTINGS.cityName,
    latitude: lat[1] ? parseFloat(lat[1]) : DEFAULT_SETTINGS.latitude,
    longitude: lon[1] ? parseFloat(lon[1]) : DEFAULT_SETTINGS.longitude,
    autoRecord: auto[1] === null ? DEFAULT_SETTINGS.autoRecord : auto[1] === 'true',
  };
}

export async function saveSettings(settings: AppSettings): Promise<void> {
  await AsyncStorage.multiSet([
    [KEYS.CITY_NAME, settings.cityName],
    [KEYS.LATITUDE, settings.latitude.toString()],
    [KEYS.LONGITUDE, settings.longitude.toString()],
    [KEYS.AUTO_RECORD, settings.autoRecord.toString()],
  ]);
}
