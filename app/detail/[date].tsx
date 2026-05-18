import { useEffect, useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  ActivityIndicator,
  Alert,
} from 'react-native';
import { useLocalSearchParams, useRouter, Stack } from 'expo-router';
import { colors } from '@/shared/theme/colors';
import {
  getWeatherByDateRepo,
  refreshWeatherByDate,
  saveNoteRepo,
} from '@/data/repositories/weatherRepository';
import { loadSettings } from '@/data/local/settings';
import { WeatherRecord } from '@/domain/models/weather';

export default function DetailScreen() {
  const { date } = useLocalSearchParams<{ date: string }>();
  const router = useRouter();
  const [record, setRecord] = useState<WeatherRecord | null>(null);
  const [note, setNote] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const loadWeather = async () => {
    if (!date) return;
    setLoading(true);
    setError(null);
    try {
      const settings = await loadSettings();
      const result = await getWeatherByDateRepo(
        date,
        settings.latitude,
        settings.longitude,
        settings.cityName
      );
      if (result.ok) {
        setRecord(result.data);
        setNote(result.data.userNote ?? '');
      } else {
        setError(result.message);
      }
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  const doRefresh = async () => {
    if (!date) return;
    setLoading(true);
    setError(null);
    try {
      const settings = await loadSettings();
      const result = await refreshWeatherByDate(
        date,
        settings.latitude,
        settings.longitude,
        settings.cityName
      );
      if (result.ok) {
        setRecord(result.data);
        // Preserve current note if user has edited
        if (!note) {
          setNote(result.data.userNote ?? '');
        }
      } else {
        setError(result.message);
      }
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  const doSaveNote = async () => {
    if (!date) return;
    setSaving(true);
    try {
      const result = await saveNoteRepo(date, note);
      if (result.ok) {
        Alert.alert('提示', '备注已保存');
        if (record) {
          setRecord({ ...record, userNote: note });
        }
      } else {
        Alert.alert('错误', result.message);
      }
    } catch (e: any) {
      Alert.alert('错误', e.message);
    } finally {
      setSaving(false);
    }
  };

  useEffect(() => {
    loadWeather();
  }, [date]);

  if (loading && !record) {
    return (
      <View style={styles.center}>
        <ActivityIndicator size="large" />
      </View>
    );
  }

  if (error && !record) {
    return (
      <View style={styles.center}>
        <Text style={styles.errorText}>{error}</Text>
        <TouchableOpacity style={styles.retryBtn} onPress={loadWeather}>
          <Text style={styles.retryBtnText}>重试</Text>
        </TouchableOpacity>
      </View>
    );
  }

  if (!record) {
    return (
      <View style={styles.center}>
        <Text>无数据</Text>
      </View>
    );
  }

  return (
    <>
      <Stack.Screen
        options={{
          title: '天气详情',
          headerRight: () => (
            <TouchableOpacity onPress={doRefresh} style={{ marginRight: 8 }}>
              <Text style={{ color: '#fff', fontSize: 14 }}>刷新</Text>
            </TouchableOpacity>
          ),
        }}
      />
      <ScrollView style={styles.container}>
        {/* Date and city */}
        <View style={styles.headerSection}>
          <Text style={styles.dateText}>{record.date}</Text>
          <Text style={styles.cityText}>{record.cityName}</Text>
        </View>

        {/* Weather card */}
        <View style={styles.card}>
          <Text style={styles.weatherMain}>{record.weatherText}</Text>
          <View style={styles.divider} />

          {record.temperatureMax !== null && (
            <DetailRow label="最高温度" value={`${Math.round(record.temperatureMax)}℃`} />
          )}
          {record.temperatureMin !== null && (
            <DetailRow label="最低温度" value={`${Math.round(record.temperatureMin)}℃`} />
          )}
          {record.temperatureAvg !== null && (
            <DetailRow label="平均温度" value={`${Math.round(record.temperatureAvg)}℃`} />
          )}
          {record.precipitation !== null && (
            <DetailRow label="降水量" value={`${record.precipitation} mm`} />
          )}
          {record.humidity !== null && (
            <DetailRow label="湿度" value={`${Math.round(record.humidity)}%`} />
          )}
          {record.windSpeed !== null && (
            <DetailRow label="风速" value={`${record.windSpeed} km/h`} />
          )}
          {record.pressure !== null && (
            <DetailRow label="气压" value={`${Math.round(record.pressure)} hPa`} />
          )}

          <View style={styles.divider} />
          <Text style={styles.sourceText}>数据来源: {record.source}</Text>
        </View>

        {/* Note section */}
        <View style={styles.card}>
          <Text style={styles.noteTitle}>备注</Text>
          <TextInput
            style={styles.noteInput}
            value={note}
            onChangeText={setNote}
            placeholder="添加今日备注..."
            multiline
            numberOfLines={4}
            textAlignVertical="top"
          />
          <TouchableOpacity
            style={[styles.saveBtn, saving && styles.saveBtnDisabled]}
            onPress={doSaveNote}
            disabled={saving}
          >
            <Text style={styles.saveBtnText}>
              {saving ? '保存中...' : '保存备注'}
            </Text>
          </TouchableOpacity>
        </View>
      </ScrollView>
    </>
  );
}

function DetailRow({ label, value }: { label: string; value: string }) {
  return (
    <View style={styles.detailRow}>
      <Text style={styles.detailLabel}>{label}</Text>
      <Text style={styles.detailValue}>{value}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.background, padding: 16 },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center' },
  errorText: { color: colors.error, fontSize: 16, marginBottom: 16 },
  retryBtn: {
    backgroundColor: colors.primary,
    paddingHorizontal: 24,
    paddingVertical: 10,
    borderRadius: 6,
  },
  retryBtnText: { color: '#fff', fontSize: 15 },
  headerSection: { marginBottom: 16 },
  dateText: { fontSize: 24, fontWeight: 'bold', color: colors.text },
  cityText: { fontSize: 16, color: colors.textSecondary, marginTop: 4 },
  card: {
    backgroundColor: colors.surface,
    borderRadius: 8,
    padding: 16,
    marginBottom: 16,
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 2,
  },
  weatherMain: { fontSize: 28, fontWeight: 'bold', color: colors.primary },
  divider: { height: 1, backgroundColor: colors.border, marginVertical: 12 },
  detailRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 6,
  },
  detailLabel: { fontSize: 15, color: colors.textSecondary },
  detailValue: { fontSize: 15, color: colors.text },
  sourceText: { fontSize: 12, color: colors.textSecondary },
  noteTitle: { fontSize: 17, fontWeight: '600', color: colors.text, marginBottom: 8 },
  noteInput: {
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 6,
    padding: 10,
    minHeight: 100,
    fontSize: 15,
    color: colors.text,
  },
  saveBtn: {
    backgroundColor: colors.primary,
    paddingVertical: 10,
    borderRadius: 6,
    alignItems: 'center',
    marginTop: 12,
    alignSelf: 'flex-end',
    paddingHorizontal: 20,
  },
  saveBtnDisabled: { opacity: 0.6 },
  saveBtnText: { color: '#fff', fontSize: 15 },
});
