package top.yogiczy.mytv.tv.ui.screens.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 设置分类（酒店定制：隐藏预约/收藏/网络/调试；应用第4位；关于置底）
 */
enum class SettingsCategories(
    val icon: ImageVector,
    val title: String
) {
    IPTV(Icons.Default.LiveTv, "直播源"),
    EPG(Icons.Default.Menu, "节目单"),
    UI(Icons.Default.DisplaySettings, "界面"),
    APP(Icons.Default.Settings, "应用"),
    VIDEO_PLAYER(Icons.Default.SmartDisplay, "播放器"),
    LOG(Icons.Default.FormatListNumbered, "日志"),
    MORE(Icons.Default.CloudUpload, "推送"),
    ABOUT(Icons.Default.Info, "关于"),
}
