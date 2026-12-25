package top.yogiczy.mytv.tv.utlis

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import top.yogiczy.mytv.tv.utlis.VoiceCommandBus.Command

/**
 * 小微语音 HDP 适配器所依赖的频道表 AIDL 服务。
 *
 * 反汇编实证（xwspeech.apk / HdpTvLive.kt + Hdiy$Stub.smali）：
 * - 小微按前台包名匹配到 hdpfans.com 适配器后，喊「中央5」会先
 *   bindService(action="hdpfans.com.aidl.Hdiy", package="hdpfans.com")，
 *   调用 transaction 4 = getAllChannelInfo() 取频道表，
 *   再按 channelName → channelNum 发 hdpfans.intent.action.API 广播。
 * - 没有这个服务时，小微 bind 失败，按名换台直接丢弃；
 *   而「上一个台 / 下一个台」直接发 INTENT_API_LAST/NEXT_CHANNEL，
 *   不依赖频道表，所以表现为「只能上下台、喊中央5没反应」。
 *
 * 节目表键值严格沿用真正 HDP 的 12 键结构（assets/cctv.json / 基准节目表.json）：
 *   urllist, num, id, name, area, itemid, pinyin, quality, huibo, epgid, weigh, type
 * 其中缺失 pinyin / epgid / huibo 的 9 键版本会导致语音按名匹配失效（昨天伪 HDP 已验证）。
 * 为兼容小微的 HdpBean（Gson 字段 channelNum / channelName），每条额外附带这两个键；
 * num / id / channelNum 均按当前已加载直播源实时对齐，切换默认/备用源后序号依然准确。
 */
class HdpIiyService : Service() {

    private val binder = object : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            when (code) {
                INTERFACE_TOKEN -> {
                    reply?.writeString(INTERFACE_DESC)
                    return true
                }

                TRANSACTION_GET_ALL_CHANNEL_INFO -> {
                    data.enforceInterface(INTERFACE_DESC)
                    reply?.writeNoException()
                    reply?.writeString(buildChannelInfo())
                    return true
                }

                TRANSACTION_GET_NAME_BY_NUM -> {
                    data.enforceInterface(INTERFACE_DESC)
                    val num = data.readInt()
                    val names = HdpChannelRegistry.channelNames
                    val name = names.getOrNull(num - 1).orEmpty()
                    reply?.writeNoException()
                    reply?.writeString(name)
                    return true
                }

                TRANSACTION_CHANGE_NUM -> {
                    data.enforceInterface(INTERFACE_DESC)
                    val num = data.readInt()
                    if (num > 0) {
                        Log.i(TAG, "AIDL ChangeNum=$num")
                        VoiceCommandBus.push(Command.SwitchChannel(num))
                        packageManager.getLaunchIntentForPackage(packageName)?.let {
                            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(it)
                        }
                    }
                    reply?.writeNoException()
                    return true
                }

                TRANSACTION_INSERT_DIY_LIST -> {
                    data.enforceInterface(INTERFACE_DESC)
                    data.readString()
                    data.readString()
                    reply?.writeNoException()
                    reply?.writeInt(0)
                    return true
                }
            }
            return super.onTransact(code, data, reply, flags)
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    /** 从真正 HDP 的 12 键基准节目表构建 name -> 完整条目 映射 */
    private fun loadBaseChannels(): Map<String, JSONObject> {
        val map = HashMap<String, JSONObject>()
        runCatching {
            assets.open("hdp_base_channels.json").use { input ->
                val text = input.bufferedReader().readText()
                val live = JSONObject(text).getJSONArray("live")
                for (i in 0 until live.length()) {
                    val item = live.getJSONObject(i)
                    val name = item.optString("name")
                    if (name.isNotBlank()) map[name] = item
                }
            }
        }.onFailure { Log.w(TAG, "loadBaseChannels failed: ${it.message}") }
        Log.i(TAG, "base 12-key channels=${map.size}")
        return map
    }

    private fun buildChannelInfo(): String {
        val names = HdpChannelRegistry.channelNames
        val baseByName = loadBaseChannels()
        val result = JSONArray()
        val seen = HashSet<String>()

        fun addEntry(num: Int, name: String, baseName: String? = null) {
            if (name.isBlank() || !seen.add(name)) return
            val base = baseByName[baseName ?: name]
            val obj = JSONObject()
            if (base != null) {
                // 完整保留真正 HDP 的 12 个键值（含 pinyin / epgid / huibo）
                for (key in base.keys()) obj.put(key, base.get(key))
            } else {
                obj.put("urllist", JSONArray())
                obj.put("area", if (name.startsWith("CCTV")) "中央" else "卫视")
                obj.put("itemid", 1)
                obj.put("pinyin", pinyinOf(name))
                obj.put("quality", "HD")
                obj.put("huibo", JSONObject.NULL)
                obj.put("epgid", JSONObject.NULL)
                obj.put("weigh", 36550 + num)
                obj.put("type", 1)
            }
            // 序号与当前直播源严格对齐
            obj.put("num", num)
            obj.put("id", num)
            obj.put("name", name)
            // 小微 HdpBean 解析所需键（Gson 无 @SerializedName）
            obj.put("channelNum", num)
            obj.put("channelName", name)
            result.put(obj)
        }

        names.forEachIndexed { idx, name -> addEntry(idx + 1, name) }

        // 小微 ASR 词典特殊替换名（g.smali / d.smali）：对齐到当前源中的真实序号
        val aliasTargets = mapOf(
            "CCTV1" to listOf("CCTV-1综合", "CCTV1综合"),
            "CCTV2" to listOf("CCTV-2财经", "CCTV2财经"),
            "CCTV3" to listOf("CCTV-3综艺", "CCTV3综艺"),
            "CCTV4" to listOf("CCTV-4中文国际", "CCTV4中文国际"),
            "CCTV5" to listOf("CCTV-5体育", "CCTV5体育"),
            "CCTV6" to listOf("CCTV-6电影", "CCTV6电影"),
            "CCTV7" to listOf("CCTV-7国防军事", "CCTV7国防军事"),
            "CCTV8" to listOf("CCTV-8电视剧", "CCTV8电视剧"),
            "CCTV9" to listOf("CCTV-9纪录", "CCTV9纪录"),
            "CCTV10" to listOf("CCTV-10科教", "CCTV10科教"),
            "CCTV11" to listOf("CCTV-11戏曲", "CCTV11戏曲"),
            "CCTV12" to listOf("CCTV-12社会与法", "CCTV12社会与法"),
            "CCTV13" to listOf("CCTV新闻", "CCTV-13新闻", "CCTV13新闻", "CCTV-13 新闻"),
            "CCTV14" to listOf("CCTV少儿", "CCTV-14少儿", "CCTV14少儿", "CCTV-14 少儿"),
            "CCTV15" to listOf("CCTV音乐", "CCTV-15音乐", "CCTV15音乐", "CCTV-15 音乐"),
            "CCTV16" to listOf("CCTV-16奥林匹克", "CCTV16奥林匹克", "CCTV-16 奥林匹克"),
            "CCTV17" to listOf("CCTV17农业农村", "CCTV-17农业农村", "CCTV-17 农业农村"),
            "CCTV5+" to listOf("CCTV5+体育赛事", "CCTV-5+体育赛事", "CCTV5＋"),
        )
        val numByName = names.mapIndexed { idx, name -> name to (idx + 1) }.toMap()
        aliasTargets.forEach { (target, aliases) ->
            val num = numByName[target] ?: return@forEach
            aliases.forEach { alias -> addEntry(num, alias, alias) }
        }

        val json = result.toString()
        Log.i(TAG, "getAllChannelInfo channels=${names.size} entries=${result.length()} keys=12+2")
        return json
    }

    private fun pinyinOf(name: String): String {
        val ascii = name.lowercase().filter { it in 'a'..'z' || it in '0'..'9' }
        return ascii.ifBlank { name.lowercase() }
    }

    companion object {
        private const val TAG = "HdpIiyService"
        private const val INTERFACE_DESC = "hdp.http.Hdiy"
        private const val INTERFACE_TOKEN = 0x5f4e5446
        private const val TRANSACTION_INSERT_DIY_LIST = 1
        private const val TRANSACTION_GET_NAME_BY_NUM = 2
        private const val TRANSACTION_CHANGE_NUM = 3
        private const val TRANSACTION_GET_ALL_CHANNEL_INFO = 4
    }
}

/** 当前已加载直播源的频道名列表（1-based 序号即 ChannelNum） */
object HdpChannelRegistry {
    @Volatile
    var channelNames: List<String> = emptyList()
}
