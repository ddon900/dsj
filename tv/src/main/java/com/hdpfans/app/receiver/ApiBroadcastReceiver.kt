package com.hdpfans.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import top.yogiczy.mytv.tv.utlis.VoiceCommandBus

/**
 * 电视家 / HDP 语音协议接收端（本应用 applicationId = hdpfans.com）。
 * 小微按前台包名匹配 HDP 适配器后，定向发
 *   hdpfans.intent.action.API -> hdpfans.com/com.hdpfans.app.receiver.ApiBroadcastReceiver
 *   extras: ChannelNum(int) 或 INTENT_API_NEXT_CHANNEL / INTENT_API_LAST_CHANNEL / INTENT_API_EXIT
 * 这是本应用的主路径；同时兼容 tvlive2 / newlive 两套 4 action 广播与 command 语音指令。
 */
class ApiBroadcastReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "VoiceReceiver"

        // 电视家协议 actions（tvlive2 + newlive）
        const val ACTION_PLAY_CHANNEL_ID = "com.dianshijia.tvlive2.player.PlayChannelId"
        const val ACTION_PLAY_CHANNEL_NAME = "com.dianshijia.tvlive2.player.PlayChannelName"
        const val ACTION_NEXT_CHANNEL = "com.dianshijia.tvlive2.player.NextChannel"
        const val ACTION_PREV_CHANNEL = "com.dianshijia.tvlive2.player.PreChannel"

        private val ALL_PLAY_ID = listOf(
            ACTION_PLAY_CHANNEL_ID,
            "com.dianshijia.newlive.player.PlayChannelId",
        )
        private val ALL_PLAY_NAME = listOf(
            ACTION_PLAY_CHANNEL_NAME,
            "com.dianshijia.newlive.player.PlayChannelName",
        )
        private val ALL_NEXT = listOf(
            ACTION_NEXT_CHANNEL,
            "com.dianshijia.newlive.player.NextChannel",
        )
        private val ALL_PREV = listOf(
            ACTION_PREV_CHANNEL,
            "com.dianshijia.newlive.player.PreChannel",
        )

        // 电视家 extras keys（含可能的变体）
        val EXTRA_ID_KEYS = listOf("channel_id", "channelId", "ChannelId", "id", "channel_num", "ChannelNum")
        val EXTRA_NAME_KEYS = listOf("channel_name", "channelName", "ChannelName", "name", "ChannelNameText")

        // 旧 HDP 协议
        const val ACTION_HDP_API = "hdpfans.intent.action.API"
        const val EXTRA_HDP_CHANNEL_NUM = "ChannelNum"
        const val EXTRA_HDP_NEXT = "INTENT_API_NEXT_CHANNEL"
        const val EXTRA_HDP_LAST = "INTENT_API_LAST_CHANNEL"
        const val EXTRA_HDP_EXIT = "INTENT_API_EXIT"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "onReceive action=${intent.action}")
        logExtras(intent)

        val command = parseIntent(intent)
        if (command != null) {
            Log.i(TAG, "parsed command=$command")
            VoiceCommandBus.push(command)

            // 保证应用被拉到前台（命令在总线中等待 UI 消费）
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            launch?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (launch != null) context.startActivity(launch)
        } else {
            Log.w(TAG, "未能解析指令")
        }
    }

    private fun logExtras(intent: Intent) {
        val extras = intent.extras ?: run {
            Log.i(TAG, "extras=null")
            return
        }
        val sb = StringBuilder("extras: {")
        for (key in extras.keySet()) {
            sb.append("\"").append(key).append("\"=").append(extras.get(key)).append(", ")
        }
        sb.append("}")
        Log.i(TAG, sb.toString())
    }

    private fun parseIntent(intent: Intent): VoiceCommandBus.Command? {
        // 小微显式/广播指令均可带 command=live|next|prev
        intent.getStringExtra("command")?.lowercase()?.let { cmd ->
            return when (cmd) {
                "live" -> {
                    val id = findExtraString(intent, EXTRA_ID_KEYS)
                    val name = findExtraString(intent, EXTRA_NAME_KEYS)
                    when {
                        !id.isNullOrBlank() -> VoiceCommandBus.Command.SwitchById(id.trim(), name?.trim())
                        !name.isNullOrBlank() -> VoiceCommandBus.Command.SwitchByName(name.trim())
                        else -> null
                    }
                }
                "next" -> VoiceCommandBus.Command.NextChannel
                "prev", "previous" -> VoiceCommandBus.Command.PrevChannel
                else -> null
            }
        }

        val action = intent.action
        return when {
            action in ALL_PLAY_ID -> {
                val id = findExtraString(intent, EXTRA_ID_KEYS)
                if (id.isNullOrBlank()) null
                else VoiceCommandBus.Command.SwitchById(id.trim(), findExtraString(intent, EXTRA_NAME_KEYS)?.trim())
            }

            action in ALL_PLAY_NAME -> {
                val name = findExtraString(intent, EXTRA_NAME_KEYS)
                    ?: findExtraString(intent, EXTRA_ID_KEYS)
                if (name.isNullOrBlank()) null
                else VoiceCommandBus.Command.SwitchByName(name.trim())
            }

            action in ALL_NEXT -> VoiceCommandBus.Command.NextChannel
            action in ALL_PREV -> VoiceCommandBus.Command.PrevChannel
            action == ACTION_HDP_API -> parseHdpIntent(intent)
            else -> null
        }
    }

    private fun parseHdpIntent(intent: Intent): VoiceCommandBus.Command? {
        val num = intent.getIntExtra(EXTRA_HDP_CHANNEL_NUM, -1)
        if (num > 0) return VoiceCommandBus.Command.SwitchChannel(num)
        return when {
            intent.getBooleanExtra(EXTRA_HDP_NEXT, false) -> VoiceCommandBus.Command.NextChannel
            intent.getBooleanExtra(EXTRA_HDP_LAST, false) -> VoiceCommandBus.Command.PrevChannel
            intent.getBooleanExtra(EXTRA_HDP_EXIT, false) -> VoiceCommandBus.Command.Exit
            else -> null
        }
    }

    private fun findExtraString(intent: Intent, keys: List<String>): String? {
        for (k in keys) {
            if (intent.hasExtra(k)) {
                // 可能是 int 也可能是 string
                val v = intent.extras?.get(k)
                return when (v) {
                    is Int -> v.toString()
                    is Long -> v.toString()
                    is String -> v
                    else -> v?.toString()
                }
            }
        }
        return null
    }
}
