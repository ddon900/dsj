package top.yogiczy.mytv.tv.utlis

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 全局语音指令总线：
 * ApiBroadcastReceiver / MainActivity 将 HDP 协议指令写入此处，
 * MainContent（频道列表就绪后）消费并执行换台。
 */
object VoiceCommandBus {

    sealed interface Command {
        data class SwitchChannel(val number: Int) : Command
        /** 电视家协议：按 channel_id（如 cctv1 / hunan）切台，channelName 为同名兜底 */
        data class SwitchById(val channelId: String, val channelName: String? = null) : Command
        /** 电视家协议：按频道名（如 CCTV-1综合）切台 */
        data class SwitchByName(val channelName: String) : Command
        object NextChannel : Command
        object PrevChannel : Command
        object Exit : Command
    }

    private val _commands = MutableStateFlow<List<Command>>(emptyList())
    val commands: StateFlow<List<Command>> = _commands.asStateFlow()

    fun push(command: Command) {
        _commands.value = _commands.value + command
    }

    fun consumeAll(): List<Command> {
        val list = _commands.value
        _commands.value = emptyList()
        return list
    }
}
