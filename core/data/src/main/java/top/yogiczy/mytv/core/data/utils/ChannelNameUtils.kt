package top.yogiczy.mytv.core.data.utils

/**
 * 频道名归一化，仅用于 EPG 与直播源的匹配，不改变界面显示的名称。
 *
 * 处理大小写、连字符（半角/全角）、空格、下划线、常见后缀，以及 plus/+ 写法差异。
 * 例：CCTV-1综合 / CCTV－1 / cctv 1 -> CCTV1；CCTV5plus -> CCTV5+
 */
object ChannelNameUtils {
    private val separatorRegex = Regex("[\\s\\-－—–_·]")

    /**
     * 归一化时要剥离的频道名后缀。
     *
     * 直播源（尤其酒店源 zb.php）的央视频道带中文栏目后缀，如
     * 「CCTV1综合」「CCTV2财经」「CCTV5体育」「CCTV13新闻」，而 EPG 里是纯
     * 「CCTV1」「CCTV2」…；不剥离就会匹配失败、显示「暂无节目单」。
     * 注意保留 "+"（CCTV5+），故体育赛事后缀单独处理，且 CCTV5+ 归一化后仍为 CCTV5+。
     */
    private val suffixRegex = Regex(
        "(综合|高清|标清|超清|频道|中文国际|国防军事|社会与法|农业农村|" +
            "体育赛事|体育|电视剧|纪录|电影|新闻|财经|综艺|科教|戏曲|少儿|音乐|" +
            "HD|SD)$"
    )

    /**
     * 归一化时保留的精准标识：命中这些时不去掉 4K（如 CCTV4K 是独立频道，不能并到 CCTV4）。
     */
    private val keep4kNames = setOf("CCTV4K", "CCTV8K")

    fun normalize(name: String): String {
        var result = name.trim().uppercase()
            .replace(separatorRegex, "")
            .replace("PLUS", "+")

        // 可能有连续后缀，如「综合高清」
        while (true) {
            val stripped = suffixRegex.replace(result, "")
            if (stripped == result) break
            result = stripped
        }

        // 去掉「4K」后缀，使「浙江卫视4K」可匹配 EPG 的「浙江卫视」。
        // 但 CCTV4K / CCTV8K 是独立频道，保留不处理。
        if (result.endsWith("4K") && result !in keep4kNames) {
            result = result.removeSuffix("4K")
        }

        return result
    }
}
