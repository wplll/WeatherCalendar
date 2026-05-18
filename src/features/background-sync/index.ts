import * as BackgroundFetch from 'expo-background-fetch';
import * as TaskManager from 'expo-task-manager';
import { loadSettings } from '@/data/local/settings';
import { refreshWeatherByDate } from '@/data/repositories/weatherRepository';
import { formatDate } from '@/shared/utils/dateUtils';

const TASK_NAME = 'DAILY_WEATHER_SYNC';

TaskManager.defineTask(TASK_NAME, async () => {
  try {
    const settings = await loadSettings();
    if (!settings.autoRecord) {
      return BackgroundFetch.BackgroundFetchResult.NoData;
    }

    const today = formatDate(new Date());
    const result = await refreshWeatherByDate(
      today,
      settings.latitude,
      settings.longitude,
      settings.cityName
    );

    return result.ok
      ? BackgroundFetch.BackgroundFetchResult.NewData
      : BackgroundFetch.BackgroundFetchResult.Failed;
  } catch {
    return BackgroundFetch.BackgroundFetchResult.Failed;
  }
});

export async function registerBackgroundSync(): Promise<void> {
  try {
    const status = await BackgroundFetch.getStatusAsync();
    if (
      status === BackgroundFetch.BackgroundFetchStatus.Denied ||
      status === BackgroundFetch.BackgroundFetchStatus.Restricted
    ) {
      return;
    }

    const isRegistered = await TaskManager.isTaskRegisteredAsync(TASK_NAME);
    if (isRegistered) return;

    await BackgroundFetch.registerTaskAsync(TASK_NAME, {
      minimumInterval: 60 * 60, // 1 hour minimum
      stopOnTerminate: false,
      startOnBoot: true,
    });
  } catch {
    // Silently fail - background sync is best-effort
  }
}

export async function unregisterBackgroundSync(): Promise<void> {
  try {
    const isRegistered = await TaskManager.isTaskRegisteredAsync(TASK_NAME);
    if (isRegistered) {
      await BackgroundFetch.unregisterTaskAsync(TASK_NAME);
    }
  } catch {
    // Silently fail
  }
}

/**
 * Startup sync - called when app launches
 * This is the fallback for when background fetch doesn't run reliably
 */
export async function startupSync(): Promise<void> {
  try {
    const settings = await loadSettings();
    if (!settings.autoRecord) return;

    const today = formatDate(new Date());
    await refreshWeatherByDate(
      today,
      settings.latitude,
      settings.longitude,
      settings.cityName
    );
  } catch {
    // Silent fail - this is a best-effort background task
  }
}
