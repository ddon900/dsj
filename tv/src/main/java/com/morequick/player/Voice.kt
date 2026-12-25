package com.morequick.player

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import top.yogiczy.mytv.tv.utlis.VoiceCommandBus

/**
 * 小微语音（com.cvte.tv.xwspeech）电视家显式 Intent 兼容入口（兜底）。
 *
 * 反汇编实证（xwspeech.apk / DianShiJiaApi.kt，La/a/a/a/d/e/h/a.smali）：
 * - h/c（com.morequick.player）适配器发显式 Intent：
 *     component = com.morequick.player/com.morequick.player.Voice
 *     flags     = 0x10000000 (FLAG_ACTIVITY_NEW_TASK)
 *     extras    = command("live"|"next"|"prev"),
 *                 channel_name（如 "CCTV-13新闻"）,
 *                 channel_id（如 "cctv13"）,
 *                 from("com.cvte.tv.xwspeech")
 * - 4 个 com.dianshijia.*.player.* action 在 xwspeech 中只是接口方法返回值，
 *   从未被 sendBroadcast，因此仅作兜底保留。
 *
 * 本应用（applicationId = hdpfans.com）的主语音路径是 HDP 适配器定向广播
 * hdpfans.intent.action.API -> ApiBroadcastReceiver；本 Activity 仅作兼容兜底。
 * 只负责解析并写入 VoiceCommandBus，随后无 extras 拉起 MainActivity，
 * 由 MainContent 在频道列表就绪后消费，天然支持冷启动积压命令。
 */
class Voice : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handle(intent)
        launchMainAndFinish()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handle(intent)
        launchMainAndFinish()
    }

    private fun handle(intent: Intent?) {
        if (intent == null) return
        Log.i(TAG, "onIntent action=${intent.action}")
        val extras = intent.extras
        if (extras != null) {
            val sb = StringBuilder("extras: {")
            for (key in extras.keySet()) {
                sb.append("\"").append(key).append("\"=").append(extras.get(key)).append(", ")
            }
            sb.append("}")
            Log.i(TAG, sb.toString())
        }

        val command = parse(intent)
        if (command == null) {
            Log.w(TAG, "未能解析语音指令")
            return
        }
        Log.i(TAG, "push command=$command")
        VoiceCommandBus.push(command)
    }

    private fun parse(intent: Intent): VoiceCommandBus.Command? {
        val cmd = intent.getStringExtra("command")?.lowercase()
        if (cmd != null) {
            return when (cmd) {
                "live" -> {
                    val id = intent.getStringExtra("channel_id")?.trim()
                    val name = intent.getStringExtra("channel_name")?.trim()
                    when {
                        !id.isNullOrBlank() -> VoiceCommandBus.Command.SwitchById(id, name)
                        !name.isNullOrBlank() -> VoiceCommandBus.Command.SwitchByName(name)
                        else -> null
                    }
                }
                "next" -> VoiceCommandBus.Command.NextChannel
                "prev", "previous" -> VoiceCommandBus.Command.PrevChannel
                else -> null
            }
        }

        // 广播 action 兜底（与 ApiBroadcastReceiver 一致）
        return when (intent.action) {
            "com.dianshijia.tvlive2.player.PlayChannelId",
            "com.dianshijia.newlive.player.PlayChannelId" -> {
                val id = firstExtra(intent, ID_KEYS) ?: return null
                VoiceCommandBus.Command.SwitchById(id, firstExtra(intent, NAME_KEYS))
            }
            "com.dianshijia.tvlive2.player.PlayChannelName",
            "com.dianshijia.newlive.player.PlayChannelName" -> {
                val name = firstExtra(intent, NAME_KEYS) ?: return null
                VoiceCommandBus.Command.SwitchByName(name)
            }
            "com.dianshijia.tvlive2.player.NextChannel",
            "com.dianshijia.newlive.player.NextChannel" -> VoiceCommandBus.Command.NextChannel
            "com.dianshijia.tvlive2.player.PreChannel",
            "com.dianshijia.newlive.player.PreChannel" -> VoiceCommandBus.Command.PrevChannel
            else -> null
        }
    }

    private fun firstExtra(intent: Intent, keys: List<String>): String? {
        for (key in keys) {
            val v = intent.extras?.get(key) ?: continue
            val s = when (v) {
                is Int -> v.toString()
                is Long -> v.toString()
                is String -> v
                else -> v.toString()
            }.trim()
            if (s.isNotEmpty()) return s
        }
        return null
    }

    /** 拉起主界面时绝对不要带 extras，否则 MainActivity 会重复 push 导致换两次台 */
    private fun launchMainAndFinish() {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(launch)
        }
        finish()
    }

    companion object {
        private const val TAG = "VoiceReceiver"
        private val ID_KEYS = listOf("channel_id", "channelId", "ChannelId", "id")
        private val NAME_KEYS = listOf("channel_name", "channelName", "ChannelName", "name")
    }
}
