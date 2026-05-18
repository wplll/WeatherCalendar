import * as SQLite from 'expo-sqlite';

let db: SQLite.SQLiteDatabase | null = null;

export async function getDatabase(): Promise<SQLite.SQLiteDatabase> {
  if (db) return db;
  db = await SQLite.openDatabaseAsync('weather_calendar.db');
  await db.execAsync(`
    CREATE TABLE IF NOT EXISTS weather_records (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      date TEXT NOT NULL UNIQUE,
      latitude REAL NOT NULL,
      longitude REAL NOT NULL,
      city_name TEXT NOT NULL,
      weather_code INTEGER,
      weather_text TEXT,
      temperature_max REAL,
      temperature_min REAL,
      temperature_avg REAL,
      precipitation REAL,
      humidity REAL,
      wind_speed REAL,
      pressure REAL,
      source TEXT NOT NULL,
      user_note TEXT,
      created_at INTEGER NOT NULL,
      updated_at INTEGER NOT NULL
    );
    CREATE INDEX IF NOT EXISTS idx_weather_date ON weather_records(date);
  `);
  return db;
}

export interface WeatherRecordRow {
  id: number;
  date: string;
  latitude: number;
  longitude: number;
  city_name: string;
  weather_code: number | null;
  weather_text: string | null;
  temperature_max: number | null;
  temperature_min: number | null;
  temperature_avg: number | null;
  precipitation: number | null;
  humidity: number | null;
  wind_speed: number | null;
  pressure: number | null;
  source: string;
  user_note: string | null;
  created_at: number;
  updated_at: number;
}

export async function getWeatherByDate(date: string): Promise<WeatherRecordRow | null> {
  const db = await getDatabase();
  const row = await db.getFirstAsync<WeatherRecordRow>(
    'SELECT * FROM weather_records WHERE date = ? LIMIT 1',
    [date]
  );
  return row ?? null;
}

export async function getWeatherRecordsBetween(
  startDate: string,
  endDate: string
): Promise<WeatherRecordRow[]> {
  const db = await getDatabase();
  return db.getAllAsync<WeatherRecordRow>(
    'SELECT * FROM weather_records WHERE date BETWEEN ? AND ? ORDER BY date',
    [startDate, endDate]
  );
}

export async function insertOrUpdateWeather(
  record: Omit<WeatherRecordRow, 'id'>
): Promise<void> {
  const db = await getDatabase();
  const existing = await getWeatherByDate(record.date);
  if (existing) {
    await db.runAsync(
      `UPDATE weather_records SET
        latitude = ?, longitude = ?, city_name = ?,
        weather_code = ?, weather_text = ?,
        temperature_max = ?, temperature_min = ?, temperature_avg = ?,
        precipitation = ?, humidity = ?, wind_speed = ?, pressure = ?,
        source = ?, user_note = ?, updated_at = ?
      WHERE date = ?`,
      [
        record.latitude,
        record.longitude,
        record.city_name,
        record.weather_code,
        record.weather_text,
        record.temperature_max,
        record.temperature_min,
        record.temperature_avg,
        record.precipitation,
        record.humidity,
        record.wind_speed,
        record.pressure,
        record.source,
        record.user_note,
        record.updated_at,
        record.date,
      ]
    );
  } else {
    await db.runAsync(
      `INSERT INTO weather_records (
        date, latitude, longitude, city_name,
        weather_code, weather_text,
        temperature_max, temperature_min, temperature_avg,
        precipitation, humidity, wind_speed, pressure,
        source, user_note, created_at, updated_at
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [
        record.date,
        record.latitude,
        record.longitude,
        record.city_name,
        record.weather_code,
        record.weather_text,
        record.temperature_max,
        record.temperature_min,
        record.temperature_avg,
        record.precipitation,
        record.humidity,
        record.wind_speed,
        record.pressure,
        record.source,
        record.user_note,
        record.created_at,
        record.updated_at,
      ]
    );
  }
}

export async function updateNote(date: string, note: string): Promise<void> {
  const db = await getDatabase();
  await db.runAsync(
    'UPDATE weather_records SET user_note = ?, updated_at = ? WHERE date = ?',
    [note, Date.now(), date]
  );
}
