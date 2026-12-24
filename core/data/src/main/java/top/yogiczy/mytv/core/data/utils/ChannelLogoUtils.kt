package top.yogiczy.mytv.core.data.utils

import java.net.URLEncoder

/**
 * 频道台标 URL 生成。
 *
 * 台标图片托管在自建 Gitee 仓库 ddon900/hdtv 的 logos/ 目录。
 * 只用仓库内真实存在的文件名做匹配，避免拼出不存在的 URL 导致 404（台标不显示）。
 * 中文文件名做 UTF-8 百分号编码后再拼进 URL。
 */
object ChannelLogoUtils {
    private const val LOGO_BASE_URL = "https://gitee.com/ddon900/hdtv/raw/master/logos/"

    /** 台标库内真实文件名（不含 .png），来自 ddon900/hdtv 的 logos 目录 */
    private val LOGO_NAMES = setOf(
        "4K通用", "BRTV北京纪实", "CBN幸福剧场", "CBN每日影院", "CCTV1", "CCTV10",
        "CCTV11", "CCTV12", "CCTV13", "CCTV14", "CCTV15", "CCTV16",
        "CCTV17", "CCTV2", "CCTV3", "CCTV3D", "CCTV4", "CCTV4K",
        "CCTV4欧洲", "CCTV4美洲", "CCTV5", "CCTV5 ", "CCTV6", "CCTV7",
        "CCTV8", "CCTV8K", "CCTV9", "CHC动作电影", "CHC家庭影院", "CHC家庭电影",
        "CHC高清电影", "CIBN动作影院", "CIBN动画乐园", "CIBN古装剧场", "CIBN喜剧影院", "CIBN情感影院",
        "CIBN电影", "CIBN精品影院", "CIBN经典剧场", "FOX动作电影", "FOX家庭影院", "FOX家庭电影",
        "HKC体育", "HKC剧集", "HKC娱乐", "HKC经典电影", "IPTV4K", "IPTV军旅剧场",
        "IPTV古装剧场", "IPTV家庭剧场", "IPTV少儿动画", "IPTV怀旧剧场", "IPTV抗战剧场", "IPTV热播剧场",
        "IPTV电影", "IPTV相声小品", "IPTV经典剧场", "IPTV经典电影", "IPTV谍战剧场", "IPTV高清院线",
        "J亚洲电影", "J劲爆电影", "J喜剧电影", "J大众影视", "J怀旧电影", "NEWTV东北热剧",
        "NEWTV中国功夫", "NEWTV军事评论", "NEWTV军旅剧场", "NEWTV农业致富", "NEWTV动作电影", "NEWTV古装剧场",
        "NEWTV哒啵电竞", "NEWTV哒啵赛事", "NEWTV家庭剧场", "NEWTV怡伴健康", "NEWTV惊悚悬疑", "NEWTV明星大片",
        "NEWTV欢乐剧场", "NEWTV武博世界", "NEWTV海外剧场", "NEWTV潮妈辣婆", "NEWTV炫舞未来", "NEWTV爱情喜剧",
        "NEWTV精品体育", "NEWTV精品大剧", "NEWTV精品纪录", "NEWTV精品综合", "NEWTV精品萌宠", "NEWTV超级体育",
        "NEWTV超级电影", "NEWTV超级电视剧", "NEWTV超级综艺", "NEWTV金牌综艺", "NEWTV魅力黑龙江", "NEWTV黑莓动画",
        "NEWTV黑莓电影", "三沙卫视", "东南卫视", "东方卫视", "东方卫视4K", "东方影视",
        "东森亚洲卫视", "东风卫视", "云南卫视", "人间卫视", "兵团卫视", "内蒙古卫视",
        "农林卫视", "凤凰中文", "凤凰卫视中文", "凤凰卫视香港", "凤凰资讯", "凤凰香港",
        "北京4K超清", "北京卫视", "北京卫视4K", "北京科教", "北京纪实", "北京纪实科教",
        "北京纪实科教8K", "南方卫视", "厦门卫视", "古装剧场", "吉林卫视", "吉林延边卫视",
        "咪咕", "咪咕体育", "咪咕视频", "咪咕音乐", "哈尔滨娱乐", "哈尔滨少儿",
        "哈尔滨影视", "哈尔滨新闻综合", "哈尔滨生活", "哈尔滨都市资讯", "哒啵电竞", "哒啵赛事",
        "四川卫视", "四川卫视4K", "国兴卫视", "大湾区卫视", "天津卫视", "央视台球",
        "央视新闻", "央视春晚", "央视精品", "宁夏卫视", "安多卫视", "安徽卫视",
        "家庭剧场", "山东卫视", "山东教育卫视", "山西卫视", "广东4K", "广东4K超高清",
        "广东卫视", "广西卫视", "康巴卫视", "延边卫视", "新疆卫视", "星空卫视",
        "春晚", "江苏卫视", "江苏卫视4K", "江西卫视", "江西少儿", "河北卫视",
        "河南4K", "河南卫视", "浙江卫视", "浙江卫视4K", "浙江少儿", "海南卫视",
        "海南少儿", "海峡卫视", "深圳卫视", "深圳卫视4K", "深圳少儿", "湖北卫视",
        "湖南卫视", "湖南卫视4K", "湖南金鹰卡通", "湖南金鹰纪实", "澳亚卫视", "澳门卫视",
        "炫动卡通", "热播剧场", "热播剧场1", "热播电影", "甘肃卫视", "真4K",
        "睛彩广场舞", "睛彩竞技", "睛彩篮球", "睛彩羽毛球", "睛彩青少", "纪实人文",
        "纪实科教", "纪录片", "纯享4K", "苏州4K", "莲花卫视", "西藏卫视",
        "贵州卫视", "辽宁卫视", "重庆卫视", "金鹰卡通", "金鹰纪实", "陕西卫视",
        "青海卫视", "黑莓动画", "黑莓电影", "黑莓电竞", "黑龙江公共农村", "黑龙江卫视",
        "黑龙江少儿", "黑龙江影视", "黑龙江文体", "黑龙江新闻法治", "黑龙江都市",
    )

    /** 根据直播源频道名生成台标 URL；库内没有对应台标时返回 null */
    fun logoUrl(channelName: String): String? {
        val name = resolveName(channelName) ?: return null
        val encoded = runCatching { URLEncoder.encode(name, "UTF-8") }
            .getOrDefault(name)
            .replace("+", "%20")
        return "$LOGO_BASE_URL$encoded.png"
    }

    private fun resolveName(channelName: String): String? {
        val raw = channelName.trim()
        // 1. 原频道名直接命中（保护「央视新闻」这类会被归一化剥离后缀的名字）
        if (raw in LOGO_NAMES) return raw

        // 2. 归一化后命中（CCTV1综合 -> CCTV1、CCTV-1 -> CCTV1）
        val normalized = ChannelNameUtils.normalize(raw)
        if (normalized in LOGO_NAMES) return normalized

        // 3. 去掉结尾的 +（CCTV5+ -> CCTV5，台标库无带 + 的文件）
        val noPlus = normalized.replace("+", "").trim()
        if (noPlus in LOGO_NAMES) return noPlus

        // 4. 大小写不敏感兜底
        LOGO_NAMES.firstOrNull { it.equals(normalized, ignoreCase = true) }?.let { return it }

        return null
    }
}
