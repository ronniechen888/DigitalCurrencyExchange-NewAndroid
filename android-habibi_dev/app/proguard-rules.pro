# Add project specific ProGuard rules here.

# ==================== 基本配置 ====================
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontskipnonpubliclibraryclassmembers
-dontpreverify
-verbose
-printmapping priguardMapping.txt
-optimizations !code/simplification/artithmetic,!field/*,!class/merging/*
-ignorewarnings
-dontoptimize

# ==================== 重要属性保留 ====================
-keepattributes Signature, InnerClasses, EnclosingMethod, Exceptions, Deprecated, SourceFile, LineNumberTable, *Annotation*
-renamesourcefileattribute TbsSdkJava

# ==================== Android 系统组件 ====================
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.backup.BackupAgentHelper
-keep public class * extends android.preference.Preference
-keep public class * extends android.view.View
-keep public class com.android.vending.licensing.ILicensingService

# 保留Activity中的点击事件方法
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

# ==================== ViewBinding 配置 ====================
# 保护 ViewBinding 生成的类
-keep class * implements androidx.viewbinding.ViewBinding
-keep class * extends androidx.viewbinding.ViewBinding {
    public static ** bind(android.view.View);
    public static ** inflate(android.view.LayoutInflater);
    public static ** inflate(android.view.LayoutInflater, android.view.ViewGroup, boolean);
}

# 保护生成的 Binding 类（根据你的包名调整）
-keep class com.bizzan.databinding.** { *; }

# ==================== 自定义控件和回调 ====================
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(***);
    *** get*();
}

# 保留回调函数
-keepclassmembers class * {
    void *(**On*Event);
}

# ==================== 枚举和序列化 ====================
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Parcelable 序列化
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Serializable 序列化
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ==================== R 文件 ====================
-keepclassmembers class **.R$* {
    *;
}

# ==================== Gson 配置 ====================
-keep class com.google.gson.** { *; }
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.stream.** { *; }

# TypeToken 保护
-keepclassmembers class * extends com.google.gson.TypeToken {
    <fields>;
    <methods>;
}

# 序列化/反序列化接口
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# 实体类保护
-keep class com.bizzan.entity.** { *; }
-keepclassmembers class com.bizzan.entity.** {
    public <init>();
}

# ==================== 网络库 ====================
# OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.ParametersAreNonnullByDefault

# Okio
-dontwarn okio.**
-keep public class org.codehaus.* { *; }
-keep public class java.nio.* { *; }

# ==================== 第三方库配置 ====================
# EventBus
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public enum com.bumptech.glide.load.resource.bitmap.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}

# XUtils
-keep class org.xutils.** { *; }

# LitePal 数据库
-dontwarn org.litepal.**
-keep class org.litepal.** { *; }
-keep enum org.litepal.**
-keep interface org.litepal.** { *; }
-keep public class * extends org.litepal.**
-keepclassmembers class * extends org.litepal.crud.DataSupport { *; }

# 权限库
-dontwarn com.yanzhenjie.permission.**

# Banner 库
-keep class com.youth.banner.** { *; }
-keep class com.stx.xhb.xbanner.** { *; }

# RecyclerView 适配器
-keep class com.chad.library.adapter.** { *; }
-keep public class * extends com.chad.library.adapter.base.BaseQuickAdapter
-keep public class * extends com.chad.library.adapter.base.BaseViewHolder
-keepclassmembers class **$** extends com.chad.library.adapter.base.BaseViewHolder {
    <init>(...);
}

# RecyclerView Swipe
-dontwarn com.yanzhenjie.recyclerview.swipe.**
-keep class com.yanzhenjie.recyclerview.swipe.** { *; }

# ==================== 沉浸式状态栏 ====================
# ImmersionBar 库
-keep class com.gyf.immersionbar.** { *; }
-keep public class * implements com.gyf.immersionbar.ImmersionCallback
-keepclassmembers class * {
    @com.gyf.immersionbar.annotation.* <methods>;
    @com.gyf.immersionbar.annotation.* <fields>;
}

# ==================== 统计分析 ====================
# 友盟
-keep class com.umeng.analytics.** { *; }
-keep class u.aly.** { *; }

# 百度统计
-keep class com.baidu.kirin.** { *; }
-keep class com.baidu.mobstat.** { *; }
-keep class com.baidu.bottom.** { *; }

# ==================== 其他 ====================
# Gif 加载
-keep public class pl.droidsonroids.gif.GifIOException { <init>(int); }
-keep class pl.droidsonroids.gif.GifInfoHandle { <init>(long,int,int,int); }

# 应用包整体保护（确保主要功能不被混淆）
-keep class com.bizzan.** { *; }