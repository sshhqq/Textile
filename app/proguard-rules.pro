# Textile release 混淆规则
# 数据模型：org.json 手写解析按字段名取 JSON，不依赖反射，
# 但保留 data 包避免枚举/数据类被误删或改名影响收藏存储等逻辑。
-keep class com.hengqi.textile.data.** { *; }
-keep enum com.hengqi.textile.** { *; }

# Compose / AndroidX 自带 consumer rules，这里只补通用安全项：
# 保留入口 Activity（Manifest 已引用，R8 默认保留，显式声明更稳妥）
-keep class com.hengqi.textile.MainActivity { *; }

# Kotlin 元数据与协程（lifecycle/coroutines 运行时可能用到）
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# org.json 为系统内置实现，手写解析不依赖反射，无需 keep；
# 仅避免对可选类的警告中断构建。
-dontwarn org.json.**
