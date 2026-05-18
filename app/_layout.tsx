import { useEffect } from 'react';
import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import {
  registerBackgroundSync,
  startupSync,
} from '@/features/background-sync';

export default function RootLayout() {
  useEffect(() => {
    // Register background sync task
    registerBackgroundSync();
    // Perform startup sync as fallback
    startupSync();
  }, []);

  return (
    <>
      <StatusBar style="light" />
      <Stack
        screenOptions={{
          headerStyle: { backgroundColor: '#1976D2' },
          headerTintColor: '#fff',
          headerTitleStyle: { fontWeight: 'bold' },
        }}
      >
        <Stack.Screen
          name="index"
          options={{ title: '天气日历' }}
        />
        <Stack.Screen
          name="detail/[date]"
          options={{ title: '天气详情' }}
        />
        <Stack.Screen
          name="settings"
          options={{ title: '设置', presentation: 'modal' }}
        />
      </Stack>
    </>
  );
}
