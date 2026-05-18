import { useEffect, useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ScrollView,
  Switch,
  Alert,
} from 'react-native';
import { useRouter, Stack } from 'expo-router';
import { colors } from '@/shared/theme/colors';
import { loadSettings, saveSettings } from '@/data/local/settings';
import { AppSettings, DEFAULT_SETTINGS } from '@/domain/models/weather';

export default function SettingsScreen() {
  const router = useRouter();
  const [cityName, setCityName] = useState(DEFAULT_SETTINGS.cityName);
  const [latitude, setLatitude] = useState(DEFAULT_SETTINGS.latitude.toString());
  const [longitude, setLongitude] = useState(DEFAULT_SETTINGS.longitude.toString());
  const [autoRecord, setAutoRecord] = useState(DEFAULT_SETTINGS.autoRecord);

  useEffect(() => {
    loadSettings().then((s) => {
      setCityName(s.cityName);
      setLatitude(s.latitude.toString());
      setLongitude(s.longitude.toString());
      setAutoRecord(s.autoRecord);
    });
  }, []);

  const handleSave = async () => {
    const lat = parseFloat(latitude);
    const lon = parseFloat(longitude);
    if (isNaN(lat) || isNaN(lon)) {
      Alert.alert('错误', '请输入有效的经纬度');
      return;
    }
    await saveSettings({
      cityName,
      latitude: lat,
      longitude: lon,
      autoRecord,
    });
    Alert.alert('提示', '设置已保存', [
      { text: '确定', onPress: () => router.back() },
    ]);
  };

  return (
    <>
      <Stack.Screen options={{ title: '设置' }} />
      <ScrollView style={styles.container}>
        {/* City */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>默认城市</Text>
          <TextInput
            style={styles.input}
            value={cityName}
            onChangeText={setCityName}
            placeholder="城市名称"
          />
        </View>

        {/* Location */}
        <View style={styles.section}>
          <Text style={styles.sectionTitle}>位置坐标</Text>
          <View style={styles.row}>
            <TextInput
              style={[styles.input, styles.halfInput]}
              value={latitude}
              onChangeText={setLatitude}
              placeholder="纬度"
              keyboardType="decimal-pad"
            />
            <TextInput
              style={[styles.input, styles.halfInput]}
              value={longitude}
              onChangeText={setLongitude}
              placeholder="经度"
              keyboardType="decimal-pad"
            />
          </View>
          <Text style={styles.hint}>
            默认: Tokyo ({DEFAULT_SETTINGS.latitude}, {DEFAULT_SETTINGS.longitude})
          </Text>
        </View>

        {/* Auto record */}
        <View style={styles.section}>
          <View style={styles.switchRow}>
            <View style={{ flex: 1 }}>
              <Text style={styles.sectionTitle}>自动记录天气</Text>
              <Text style={styles.hint}>每天自动记录当日天气数据</Text>
            </View>
            <Switch
              value={autoRecord}
              onValueChange={setAutoRecord}
              trackColor={{ true: colors.primary }}
            />
          </View>
        </View>

        {/* Save button */}
        <TouchableOpacity style={styles.saveBtn} onPress={handleSave}>
          <Text style={styles.saveBtnText}>保存设置</Text>
        </TouchableOpacity>

        {/* Info card */}
        <View style={styles.infoCard}>
          <Text style={styles.infoTitle}>数据来源</Text>
          <Text style={styles.infoText}>
            天气数据由 Open-Meteo API 提供，支持全球历史和预报天气数据。
          </Text>
          <Text style={styles.infoVersion}>版本：2.0.0</Text>
        </View>
      </ScrollView>
    </>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: colors.background, padding: 16 },
  section: { marginBottom: 24 },
  sectionTitle: { fontSize: 16, fontWeight: '600', color: colors.text, marginBottom: 8 },
  input: {
    borderWidth: 1,
    borderColor: colors.border,
    borderRadius: 6,
    padding: 10,
    fontSize: 15,
    backgroundColor: colors.surface,
    color: colors.text,
  },
  row: { flexDirection: 'row', gap: 8 },
  halfInput: { flex: 1 },
  hint: { fontSize: 12, color: colors.textSecondary, marginTop: 4 },
  switchRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  saveBtn: {
    backgroundColor: colors.primary,
    paddingVertical: 14,
    borderRadius: 6,
    alignItems: 'center',
    marginBottom: 24,
  },
  saveBtnText: { color: '#fff', fontSize: 16, fontWeight: '600' },
  infoCard: {
    backgroundColor: colors.surface,
    borderRadius: 8,
    padding: 16,
    marginBottom: 40,
    elevation: 1,
  },
  infoTitle: { fontSize: 16, fontWeight: '600', color: colors.text, marginBottom: 8 },
  infoText: { fontSize: 14, color: colors.textSecondary, lineHeight: 20 },
  infoVersion: { fontSize: 12, color: colors.textSecondary, marginTop: 8 },
});
