# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# 语音协议接收端与指令总线（release 混淆下必须保留）
-keep class com.morequick.player.Voice { *; }
-keep class com.hdpfans.app.receiver.ApiBroadcastReceiver { *; }
-keep class top.yogiczy.mytv.tv.utlis.VoiceCommandBus { *; }
-keep class top.yogiczy.mytv.tv.utlis.VoiceCommandBus$* { *; }
-keep class top.yogiczy.mytv.tv.utlis.HdpIiyService { *; }
-keep class top.yogiczy.mytv.tv.utlis.HdpChannelRegistry { *; }
-keep class top.yogiczy.mytv.tv.utlis.HdpIiyService$HdpChannelEntry { *; }
