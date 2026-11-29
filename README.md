# 花弓箭影 (Floral Shadow)

面向 **Minecraft 26.3 (Fabric)** 的奇幻花艺远程武器模组，核心武器为「落芳弓」，包含五大花神核心、专属灵花与萃花台、缀花囊弹药系统、凝露修复体系以及花神祭坛仪式。

## 开发环境要求
- **JDK**: Java 25 (`JAVA_HOME` 已指向 `E:\Develop\JDK`)
- **Minecraft**: `26.3`（原生无混淆）
- **Fabric Loader**: `0.20.1`
- **Fabric Loom**: `1.19.6`
- **Fabric API**: `0.167.0+26.3`

## 常用 Gradle 命令

```powershell
# 生成/刷新 DataGen 资源文件（语言、标签、配方、模型等）
.\gradlew runDatagen

# 启动开发客户端测试
.\gradlew runClient

# 启动专属服务端测试联机与端分离
.\gradlew runServer

# 生成原版源码（方便在 IDEA 中查阅 MC 26.3 源码）
.\gradlew genSources

# 打包最终模组 JAR（输出在 build/libs/）
.\gradlew build
```
