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

# Ktor Netty references these optional JVM-only integrations. Android uses the
# JDK SSL and logging fallbacks, so their classes are intentionally not bundled.
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep @interface com.google.gson.annotations.SerializedName { *; }
-keep class * extends androidx.work.InputMerger { public <init>(); }
-keep class io.netty.channel.socket.nio.NioServerSocketChannel { public <init>(); }
# Netty ChannelInitializer uses a runtime-inherited @Sharable annotation to
# allow Ktor's single initializer instance to serve multiple client sockets.
-keep class io.netty.channel.ChannelInitializer { *; }
-keep @io.netty.channel.ChannelHandler$Sharable class io.netty.channel.ChannelInitializer { *; }
-keep @interface io.netty.channel.ChannelHandler$Sharable { *; }
# Keep app classes and fields annotated with @SerializedName even when only
# instantiated reflectively by Gson (required under R8 full mode).
-keep class me.capcom.smsgateway.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
# Netty discovers these methods and channel handler type parameters by name.
-keepclassmembernames class io.netty.buffer.AbstractByteBufAllocator { *; }
-keepclassmembernames class io.netty.buffer.AdvancedLeakAwareByteBuf { *; }
-keep public class io.netty.util.ReferenceCountUtil { *; }
-keepnames class * extends io.netty.channel.ChannelInboundHandlerAdapter
-keepnames class * extends io.netty.channel.ChannelOutboundHandlerAdapter
-dontwarn io.netty.internal.tcnative.**
-dontwarn java.lang.management.**
-dontwarn org.apache.log4j.**
-dontwarn org.apache.logging.log4j.**
-dontwarn org.eclipse.jetty.npn.**
-dontwarn org.slf4j.impl.StaticLoggerBinder
-dontwarn reactor.blockhound.integration.BlockHoundIntegration
