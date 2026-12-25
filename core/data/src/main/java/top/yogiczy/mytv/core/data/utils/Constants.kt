package top.yogiczy.mytv.core.data.utils

import top.yogiczy.mytv.core.data.entities.epgsource.EpgSource
import top.yogiczy.mytv.core.data.entities.epgsource.EpgSourceList
import top.yogiczy.mytv.core.data.entities.iptvsource.IptvSource
import top.yogiczy.mytv.core.data.entities.iptvsource.IptvSourceList

/**
 * 常量
 */
object Constants {
    /**
     * 应用 标题
     */
    const val APP_TITLE = "酒店直播"

    /**
     * 应用 代码仓库
     */
    const val APP_REPO = "https://github.com/ddon900/MyTV"

    /**
     * IPTV直播源
     * 第一项为默认源（jd.txt 酒店源），第二项为备用源（zb.txt，可在设置页切换）
     */
    val IPTV_SOURCE_LIST = IptvSourceList(
        listOf(
            IptvSource(
                name = "默认直播源",
                url = "https://gitee.com/ddon900/al/raw/master/jd.txt",
            ),
            IptvSource(
                name = "备用直播源",
                url = "https://gitee.com/ddon900/zby/raw/master/zb.txt",
            ),
        )
    )

    /**
     * IPTV源缓存时间（毫秒）
     */
    const val IPTV_SOURCE_CACHE_TIME = 1000 * 60 * 60 * 24L // 24小时

    /**
     * 节目单来源
     * cn-tv-epg（janpin）Gitee 国内镜像：每日更新、含当日节目单，
     * display-name 规范（首个为纯 CCTV1/湖南卫视 等），与直播源归一化后精确匹配，国内直连。
     */
    val EPG_SOURCE_LIST = EpgSourceList(
        listOf(
            EpgSource(
                name = "默认节目单",
                url = "https://gitee.com/janpin/cn-tv-epg/releases/download/data/epg.xml",
            ),
        )
    )

    /**
     * 节目单刷新时间阈值（小时）
     */
    const val EPG_REFRESH_TIME_THRESHOLD = 0 // 0=全天刷新；酒店住客随时看电视，凌晨也要有节目单

    /**
     * Git最新版本信息（Gitee 发行版，国内直连可用）
     * 发布新版本时在 gitee.com/ddon900/hdtv 创建 Release：
     * tag 用 v 开头（如 v2.6.9），APK 作为附件上传。
     */
    val GIT_RELEASE_LATEST_URL = mapOf(
        "stable" to "https://gitee.com/api/v5/repos/ddon900/hdtv/releases/latest",
        "beta" to "https://gitee.com/api/v5/repos/ddon900/hdtv/releases/latest",
    )

    /**
     * GitHub加速代理地址
     */
    const val GITHUB_PROXY = "https://ghp.ci/"

    /**
     * HTTP请求重试次数
     */
    const val HTTP_RETRY_COUNT = 10L

    /**
     * HTTP请求重试间隔时间（毫秒）
     */
    const val HTTP_RETRY_INTERVAL = 3000L

    /**
     * 播放器 userAgent
     */
    const val VIDEO_PLAYER_USER_AGENT = "ExoPlayer"

    /**
     * 播放器加载超时
     */
    const val VIDEO_PLAYER_LOAD_TIMEOUT = 1000L * 15 // 15秒

    /**
     * 日志历史最大保留条数
     */
    const val LOG_HISTORY_MAX_SIZE = 50

    /**
     * 界面 临时频道界面显示时间
     */
    const val UI_TEMP_CHANNEL_SCREEN_SHOW_DURATION = 1500L // 1.5秒

    /**
     * 界面 超时未操作自动关闭界面
     */
    const val UI_SCREEN_AUTO_CLOSE_DELAY = 1000L * 15 // 15秒

    /**
     * 界面 时间显示前后范围
     */
    const val UI_TIME_SCREEN_SHOW_DURATION = 1000L * 30 // 前后30秒
}