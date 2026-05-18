import { useCallback, useEffect, useState } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  FlatList,
  ActivityIndicator,
  Alert,
} from 'react-native';
import { useRouter } from 'expo-router';
import { colors } from '@/shared/theme/colors';
import {
  getFirstDayOffset,
  getDaysInMonthCount,
  formatDate,
  getMonthTitle,
  addOneMonth,
  subOneMonth,
  isToday,
} from '@/shared/utils/dateUtils';
import { getMonthlyWeatherRepo } from '@/data/repositories/weatherRepository';
import { loadSettings } from '@/data/local/settings';
import { WeatherRecord } from '@/domain/models/weather';

interface DayItem {
  day: number | null;
  dateStr: string | null;
  isToday: boolean;
  weather: WeatherRecord | null;
}

export default function CalendarScreen() {
  const router = useRouter();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [days, setDays] = useState<DayItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadMonth = useCallback(async (y: number, m: number) => {
    setLoading(true);
    setError(null);
    try {
      const result = await getMonthlyWeatherRepo(y, m);
      const weatherMap = new Map<string, WeatherRecord>();
      if (result.ok) {
        result.data.forEach((r) => weatherMap.set(r.date, r));
      } else {
        setError(result.message);
      }

      const offset = getFirstDayOffset(y, m);
      const daysCount = getDaysInMonthCount(y, m);
      const items: DayItem[] = [];

      for (let i = 0; i < offset; i++) {
        items.push({ day: null, dateStr: null, isToday: false, weather: null });
      }
      for (let d = 1; d <= daysCount; d++) {
        const dateStr = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
        items.push({
          day: d,
          dateStr,
          isToday: isToday(dateStr),
          weather: weatherMap.get(dateStr) ?? null,
        });
      }

      setDays(items);
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadMonth(year, month);
  }, [year, month, loadMonth]);

  const goPrev = () => {
    const prev = subOneMonth(year, month);
    setYear(prev.year);
    setMonth(prev.month);
  };

  const goNext = () => {
    const nxt = addOneMonth(year, month);
    setYear(nxt.year);
    setMonth(nxt.month);
  };

  const onDayPress = (dateStr: string) => {
    router.push(`/detail/${dateStr}`);
  };

  const weekdays = ['一', '二', '三', '四', '五', '六', '日'];

  return (
    <View style={styles.container}>
      {/* Month header */}
      <View style={styles.monthHeader}>
        <TouchableOpacity onPress={goPrev} style={styles.arrowBtn}>
          <Text style={styles.arrowText}>{'<'}</Text>
        </TouchableOpacity>
        <Text style={styles.monthTitle}>{getMonthTitle(year, month)}</Text>
        <TouchableOpacity onPress={goNext} style={styles.arrowBtn}>
          <Text style={styles.arrowText}>{'>'}</Text>
        </TouchableOpacity>
      </View>

      {/* Weekday header */}
      <View style={styles.weekdayRow}>
        {weekdays.map((w) => (
          <View key={w} style={styles.weekdayCell}>
            <Text style={styles.weekdayText}>{w}</Text>
          </View>
        ))}
      </View>

      {/* Error */}
      {error && (
        <View style={styles.errorBox}>
          <Text style={styles.errorText}>{error}</Text>
        </View>
      )}

      {/* Grid */}
      {loading ? (
        <ActivityIndicator size="large" style={{ marginTop: 40 }} />
      ) : (
        <FlatList
          data={days}
          numColumns={7}
          keyExtractor={(_, i) => String(i)}
          renderItem={({ item }) => {
            if (item.day === null) {
              return <View style={styles.dayCell} />;
            }
            const hasNote = !!item.weather?.userNote;
            const weatherText = item.weather?.weatherText;
            const tempMax = item.weather?.temperatureMax;
            const tempMin = item.weather?.temperatureMin;

            return (
              <TouchableOpacity
                style={[
                  styles.dayCell,
                  item.isToday && styles.todayCell,
                ]}
                onPress={() => item.dateStr && onDayPress(item.dateStr)}
              >
                <Text
                  style={[
                    styles.dayText,
                    item.isToday && styles.todayText,
                  ]}
                >
                  {item.day}
                </Text>
                {weatherText && (
                  <Text style={styles.weatherText} numberOfLines={1}>
                    {weatherText}
                  </Text>
                )}
                {tempMax !== null && tempMax !== undefined && tempMin !== null && tempMin !== undefined && (
                  <Text style={styles.tempText} numberOfLines={1}>
                    {Math.round(tempMax)}/{Math.round(tempMin)}°
                  </Text>
                )}
                {hasNote && <View style={styles.noteDot} />}
              </TouchableOpacity>
            );
          }}
        />
      )}

      {/* Settings button */}
      <TouchableOpacity
        style={styles.settingsBtn}
        onPress={() => router.push('/settings')}
      >
        <Text style={styles.settingsBtnText}>设置</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.background },
  monthHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 12,
  },
  arrowBtn: { padding: 8 },
  arrowText: { fontSize: 22, color: colors.primary },
  monthTitle: { fontSize: 20, fontWeight: 'bold', color: colors.text },
  weekdayRow: { flexDirection: 'row', paddingHorizontal: 4 },
  weekdayCell: { flex: 1, alignItems: 'center', paddingVertical: 4 },
  weekdayText: { fontSize: 13, color: colors.textSecondary },
  errorBox: {
    backgroundColor: '#FFEBEE',
    margin: 8,
    padding: 8,
    borderRadius: 4,
  },
  errorText: { color: colors.error, fontSize: 13 },
  dayCell: {
    flex: 1,
    aspectRatio: 0.75,
    margin: 1,
    alignItems: 'center',
    paddingTop: 4,
    borderRadius: 4,
  },
  todayCell: {
    backgroundColor: colors.todayBg,
    borderWidth: 1,
    borderColor: colors.todayBorder,
  },
  dayText: { fontSize: 14, color: colors.text },
  todayText: { fontWeight: 'bold' },
  weatherText: { fontSize: 8, color: colors.primary, marginTop: 1 },
  tempText: { fontSize: 7, color: colors.textSecondary, marginTop: 1 },
  noteDot: {
    width: 5,
    height: 5,
    borderRadius: 2.5,
    backgroundColor: colors.noteDot,
    position: 'absolute',
    bottom: 3,
    right: 3,
  },
  settingsBtn: {
    position: 'absolute',
    top: 12,
    right: 16,
    padding: 6,
    backgroundColor: colors.primary,
    borderRadius: 4,
  },
  settingsBtnText: { color: '#fff', fontSize: 13 },
});
