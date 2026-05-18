/**
 * WMO weather code to Chinese text mapping
 * Matches the original Kotlin WeatherCodeMapper exactly
 * Reference: https://open-meteo.com/en/docs
 */
export function weatherCodeToChinese(code: number): string {
  switch (code) {
    case 0:
      return '晴';
    case 1:
      return '大部晴朗';
    case 2:
      return '局部多云';
    case 3:
      return '多云';
    case 45:
    case 48:
      return '雾';
    case 51:
      return '小毛毛雨';
    case 53:
      return '中毛毛雨';
    case 55:
      return '大毛毛雨';
    case 56:
    case 57:
      return '冻毛毛雨';
    case 61:
      return '小雨';
    case 63:
      return '中雨';
    case 65:
      return '大雨';
    case 66:
    case 67:
      return '冻雨';
    case 71:
      return '小雪';
    case 73:
      return '中雪';
    case 75:
      return '大雪';
    case 77:
      return '雪粒';
    case 80:
      return '小阵雨';
    case 81:
      return '中阵雨';
    case 82:
      return '大阵雨';
    case 85:
      return '小阵雪';
    case 86:
      return '大阵雪';
    case 95:
      return '雷暴';
    case 96:
    case 99:
      return '雷暴伴冰雹';
    default:
      return '未知';
  }
}
