package top.yogiczy.mytv.tv

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.tv.material3.Surface
import com.hdpfans.app.receiver.ApiBroadcastReceiver
import top.yogiczy.mytv.tv.ui.App
import top.yogiczy.mytv.tv.ui.theme.MyTVTheme
import top.yogiczy.mytv.tv.utlis.HttpServer
import top.yogiczy.mytv.tv.utlis.VoiceCommandBus
import top.yogiczy.mytv.tv.utlis.VoiceCommandBus.Command
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, window.decorView).let { insetsController ->
                insetsController.hide(WindowInsetsCompat.Type.statusBars())
                insetsController.hide(WindowInsetsCompat.Type.navigationBars())
                insetsController.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }

            // 屏幕常亮
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

            MyTVTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    App(
                        onBackPressed = {
                            finish()
                            exitProcess(0)
                        },
                    )
                }
            }
        }

        HttpServer.start(applicationContext)

        handleVoiceIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleVoiceIntent(intent)
    }

    /**
     * 兼容电视家/ HDP 协议：startActivity 拉起 MainActivity 时携带的语音指令 extras。
     * 小微可能直接 startActivity 带频道 extras（如 morequick.player 的模式），也可能走广播。
     */
    private fun handleVoiceIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        Log.i("VoiceReceiver", "MainActivity handleVoiceIntent action=$action")

        // 广播已由 ApiBroadcastReceiver 处理；这里只处理 startActivity 带 extras 的情况
        // 小微电视家协议（command=live|next|prev）兜底
        intent.getStringExtra("command")?.lowercase()?.let { voiceCmd ->
            val voiceCommand: Command? = when (voiceCmd) {
                "live" -> {
                    val id = findExtraString(intent, ApiBroadcastReceiver.EXTRA_ID_KEYS)?.trim()
                    val name = findExtraString(intent, ApiBroadcastReceiver.EXTRA_NAME_KEYS)?.trim()
                    when {
                        !id.isNullOrBlank() -> Command.SwitchById(id, name)
                        !name.isNullOrBlank() -> Command.SwitchByName(name)
                        else -> null
                    }
                }
                "next" -> Command.NextChannel
                "prev", "previous" -> Command.PrevChannel
                else -> null
            }
            if (voiceCommand != null) {
                Log.i("VoiceReceiver", "MainActivity push command=$voiceCommand")
                VoiceCommandBus.push(voiceCommand)
            }
            return
        }

        // 若 action 是电视家协议或 HDP 协议，则直接解析 extras
        val cmd: Command? = when (action) {
            ApiBroadcastReceiver.ACTION_PLAY_CHANNEL_ID -> {
                val id = findExtraString(intent, ApiBroadcastReceiver.EXTRA_ID_KEYS)
                if (id.isNullOrBlank()) null else Command.SwitchById(id.trim())
            }
            ApiBroadcastReceiver.ACTION_PLAY_CHANNEL_NAME -> {
                val name = findExtraString(intent, ApiBroadcastReceiver.EXTRA_NAME_KEYS)
                    ?: findExtraString(intent, ApiBroadcastReceiver.EXTRA_ID_KEYS)
                if (name.isNullOrBlank()) null else Command.SwitchByName(name.trim())
            }
            ApiBroadcastReceiver.ACTION_NEXT_CHANNEL -> Command.NextChannel
            ApiBroadcastReceiver.ACTION_PREV_CHANNEL -> Command.PrevChannel
            ApiBroadcastReceiver.ACTION_HDP_API, ACTION_START -> {
                val num = intent.getIntExtra("ChannelNum", -1)
                when {
                    num > 0 -> Command.SwitchChannel(num)
                    intent.getBooleanExtra("INTENT_API_NEXT_CHANNEL", false) -> Command.NextChannel
                    intent.getBooleanExtra("INTENT_API_LAST_CHANNEL", false) -> Command.PrevChannel
                    intent.getBooleanExtra("INTENT_API_EXIT", false) -> Command.Exit
                    else -> null
                }
            }
            // 普通 LAUNCHER 拉起，无指令
            else -> null
        }

        if (cmd != null) {
            Log.i("VoiceReceiver", "MainActivity push command=$cmd")
            VoiceCommandBus.push(cmd)
        }
    }

    private fun findExtraString(intent: Intent, keys: List<String>): String? {
        for (k in keys) {
            if (intent.hasExtra(k)) {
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

private const val ACTION_START = "com.hdpfans.live.start"
