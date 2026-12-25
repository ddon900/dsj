package top.yogiczy.mytv.tv

import android.app.Application
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import top.yogiczy.mytv.core.data.AppData
import top.yogiczy.mytv.core.data.utils.Constants
import top.yogiczy.mytv.core.data.utils.Globals
import top.yogiczy.mytv.core.data.utils.SP

class MyTVApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        AppData.init(applicationContext)
        UnsafeTrustManager.enableUnsafeTrustManager()
        applyHotelDefaultsOnce()
    }

    /**
     * 酒店定制默认值一次性迁移。
     *
     * Configs 里改的默认值只对首次安装生效（SP 里没有该 key 时用默认值）。
     * 从旧版本升级上来的机器 SP 里已有旧值，会导致开关、EPG 源等定制不生效。
     * 这里用迁移版本号控制：仅当标记低于目标版本时强制写入定制值，之后不再覆盖用户的手动修改。
     */
    private fun applyHotelDefaultsOnce() {
        val migrationVersion = 6
        if (SP.getInt("hotel_defaults_migration", 0) >= migrationVersion) return

        SP.putBoolean("IPTV_CHANNEL_CHANGE_FLIP", true)      // 换台反转：开
        SP.putBoolean("UI_SHOW_EPG_PROGRAMME_PROGRESS", false) // 节目进度：关
        SP.putBoolean("UI_SHOW_CHANNEL_LOGO", false)          // 台标显示：关（台标不全，避免空白台标）
        SP.putBoolean("UI_USE_CLASSIC_PANEL_SCREEN", true)    // 经典选台界面：开

        // 6.02：默认源与备用源对调，升级上来的机器强制切到新默认源（jd.txt）
        SP.putString("IPTV_SOURCE_CURRENT", Json.encodeToString(Constants.IPTV_SOURCE_LIST.first()))

        // EPG 相关：老用户 SP 里可能存着失效的旧源/旧阈值，强制重置为内置有效源
        SP.putBoolean("EPG_ENABLE", true)
        SP.putInt("EPG_REFRESH_TIME_THRESHOLD", 0)            // 0=全天刷新（凌晨也有节目单）
        SP.putString("EPG_SOURCE_CURRENT", Json.encodeToString(Constants.EPG_SOURCE_LIST.first()))

        // 清除旧的 EPG 缓存（可能是失效源留下的空/损坏数据），强制重新拉取
        runCatching {
            Globals.cacheDir.listFiles { f -> f.name.startsWith("epg-") }
                ?.forEach { it.delete() }
        }

        SP.putInt("hotel_defaults_migration", migrationVersion)
    }
}
