# nsuk-npc-mute

作者：yjysay21

给 NSUK《新：模拟大都市》1.21.1 NeoForge 版加一个 NPC 一键静音按钮的纯客户端附属模组。非官方作品，与 NSUK 作者无关。

## 功能

- 打开 NSUK 配置界面（标题「Sim-U-Kraft 配置」那个窗口），标题栏右侧有一个小喇叭按钮。
- 点一下：NPC 语音静音，喇叭上画红 X，正在播放的 NPC 语音也会立刻停掉。
- 再点一下：恢复 NPC 语音，喇叭显示声波。
- 鼠标悬停按钮会提示当前状态。
- 静音状态保存在 `config/nsukmute.properties`，重启游戏后保持。

## 静音范围

只静音 NSUK 的 NPC 语音，也就是 `simukraft:npc.*` 声音事件：闲聊、打招呼、早安/晚安、建造、吃饭、受伤、生病、雇佣、逃跑、打哈欠等男女/婴儿语音。

不静音：NSUK 的界面音、方块音、音乐、金币声，以及原版和其他模组的声音。NPC 干活时的原版方块声（比如挖掘、放置）不在静音范围内。

## 安装

1. Minecraft 1.21.1 + NeoForge 21.1.x。
2. 把本模组 jar 和 NSUK 1.21.1 版、LDLib2 一起放进 `mods` 文件夹。
3. 纯客户端模组：单人、联机都能用，服务器不用装，也不影响其他玩家听到的声音。
4. 没装 NSUK 时本模组不会报错，只是按钮和静音都不会生效。

## 构建

需要 JDK 21。项目自带 Gradle wrapper：

```bash
./gradlew build
```

产物在 `build/libs/` 下。目标版本：Minecraft 1.21.1、NeoForge 21.1.238、ModDevGradle 2.0.141、Parchment 2024.11.17。

## 实现说明

- 不依赖 NSUK 或 LDLib2 的类，不改 NSUK 本体。配置界面按标题翻译键 `gui.simukraft.config.title` 识别，按钮用 NeoForge 的 `ScreenEvent.Render.Post` 绘制、`ScreenEvent.MouseButtonPressed.Pre` 处理点击，位置按 NSUK 配置窗口的尺寸算法贴在标题栏右侧。
- 静音在客户端拦截 `PlaySoundEvent`：静音开启时丢弃 `simukraft:npc.*` 声音，服务端照常播放，其他玩家不受影响。

## 许可证

MIT，见 `LICENSE`。
