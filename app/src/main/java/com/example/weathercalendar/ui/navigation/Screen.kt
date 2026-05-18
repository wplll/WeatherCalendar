package com.example.weathercalendar.ui.navigation

/**
 * 导航路由定义
 */
sealed class Screen(val route: String) {
    /** 日历首页 */
    data object Calendar : Screen("calendar")

    /** 日期详情页，携带日期参数 */
    data object Detail : Screen("detail/{date}") {
        fun createRoute(date: String): String = "detail/$date"
    }

    /** 设置页 */
    data object Settings : Screen("settings")
}
