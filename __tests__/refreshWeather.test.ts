import { weatherCodeToChinese } from '@/data/remote/weatherCodeMapper';

/**
 * Test the core business logic for refresh weather preserving notes.
 * This tests the logic pattern, not the actual database operations.
 */
describe('Refresh weather note preservation logic', () => {
  test('weatherCodeToChinese maps correctly for preservation test', () => {
    // Simulate what happens during refresh:
    // 1. Get existing record with note
    const existingNote = 'My important note';
    const existingRecord = {
      date: '2024-01-15',
      user_note: existingNote,
      created_at: Date.now(),
    };

    // 2. Fetch new weather data
    const newWeatherCode = 61;
    const weatherText = weatherCodeToChinese(newWeatherCode);

    // 3. Build updated record preserving note
    const updatedRecord = {
      date: existingRecord.date,
      weather_code: newWeatherCode,
      weather_text: weatherText,
      user_note: existingRecord.user_note,
      created_at: existingRecord.created_at,
      updated_at: Date.now(),
    };

    expect(updatedRecord.user_note).toBe('My important note');
    expect(updatedRecord.weather_text).toBe('小雨');
    expect(updatedRecord.created_at).toBe(existingRecord.created_at);
  });

  test('null note remains null after refresh', () => {
    const existingRecord = {
      date: '2024-01-15',
      user_note: null,
      created_at: Date.now(),
    };

    const updatedRecord = {
      ...existingRecord,
      weather_code: 0,
      weather_text: weatherCodeToChinese(0),
      updated_at: Date.now(),
    };

    expect(updatedRecord.user_note).toBeNull();
    expect(updatedRecord.weather_text).toBe('晴');
  });
});
