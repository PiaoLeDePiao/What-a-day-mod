# Chasm 模组 — 技术方案（plan）

## 1. 方案概述
NeoForge 1.21.1 模组 `chasm`：坐骑提速 / 强力胶强化 / 飞行药水 / 天坑结构 / 本地 mp3 背景音乐，五大功能全部 TOML 配置化。
设计原则：**零 mixin、零 Create 编译依赖**（Create 仅在 mods.toml 硬依赖声明，代码通过注册表按 ID 查找物品），把构建与运行风险压到最低。
交付：完整 Gradle 项目 + Windows 一键构建脚本（自动下载 JDK21）+ 中文教程；产物 jar 拷回手机放入 FCL mods。

## 2. 技术选型
- JDK 21；Gradle Wrapper 8.10；NeoGradle userdev 7.0.145；NeoForge 21.1.252；MC 1.21.1
- Create 6.0.10：mods.toml 硬依赖 `create`，版本范围 [6.0, 7)；代码不直接引用 Create 类
- mp3 解码：JLayer 1.0.1（javazoom，Maven Central），jarJar 打进 mod；播放走 LWJGL OpenAL 流式缓冲（兼容 FCL 的 Android 音频栈，不走 javax.sound）
- 配置：NeoForge ModConfigSpec（TOML），文件 config/chasm.toml，全中文注释

## 3. 关键调研结论（已逐一核实源码/文档）
- Create 6.0.10 SuperGlueItem 耐久走 hurtAndBreak → 受 max_damage 组件控制；
  NeoForge 21.1 提供 ModifyDefaultComponentsEvent（API 已核实）可改默认组件。
- Create 6.0.10 强力胶距离：主手 SuperGlueSelectionHandler、副手 SuperGlueHandler 均读
  `Attributes.BLOCK_INTERACTION_RANGE`（源码已核实）→ 提高该属性即可"无上限"；
  且强力胶右键被 Create 置 setUseBlock(FALSE)，不会引发其他远距离交互副作用。
- NeoForge 21.1.252 自带 neoforge:creative_flight 属性（>0 可飞），但飞行药水采用更可控的
  abilities 方案（tick 驱动），避免属性生命周期坑。
- 用户环境：FCL（Android）+ NeoForge 21.1.252 + Create 6.0.10；AttributeSetter 处于 .disabled 状态。

## 4. 模块设计
### FR-1 坐骑速度（config [mounts]）
EntityJoinLevelEvent → 对 10 种原版坐骑按配置倍率添加 add_multiplied_total 修饰器
（每种坐骑固定 UUID，amount = 倍率 - 1；倍率 1.0 视为关闭）。配置修改重进世界生效。

### FR-2 强力胶（config [glue]）
- ModifyDefaultComponentsEvent（mod 总线）：注册表里存在 create:super_glue 时
  → set MAX_DAMAGE = 配置值（默认 2147483647）。
- PlayerTickEvent：主/副手持有强力胶 → BLOCK_INTERACTION_RANGE 加修饰器（+reachBonus，默认 2000）；
  未持 → 移除修饰器（固定 UUID，防堆叠）。副作用仅存在于持胶期间。

### FR-3 飞行药水（config [potion]）
- FlightEffect extends MobEffect（有益、无粒子级可配；贴图用用户 Fly.png）。
- 飞行实现：PlayerTickEvent：hasEffect(FLIGHT) → abilities.mayfly=true 并同步；效果消失且非创造/旁观 → 还原。
- 注册：效果×1；药水 flight（36000t=30min）/ flight_long（144000t=2h）；物品：普通/喷溅/滞留×2 药水 + 药箭×2。
- 酿造：PotionBrewing.addMix(缓降药水, 幻翼膜, flight)；addMix(flight, 红石, flight_long)。
- 语言：zh_cn + en_us。

### FR-4 天坑（config [sinkhole]）—— 最大模块
- SinkholeStructure + StructureType；placement = RandomSpreadStructurePlacement
  （spacing 默认 8、separation 5、salt 固定；可配置）→ 频率约等于/低于远古城市。
- findGenerationPoint 覆写：
  * 出生点保护区（默认 100 区块）；
  * 海洋/大水域偏好：候选位置多次采样，按群系类别权重（ocean 默认 3.0）加权选择；
  * 尺寸重尾采样：lengthChunks = min + (max-min) * pow(rand, 3.0)，默认 6~24 区块，另小概率超大型；
  * 特大坑间距：lengthChunks > 阈值(16) 时检查周围 gap(24 区块) 内无其他天坑，否则弃选。
- 雕刻（SinkholeStart.generate，结构生成线程）：
  * 形状：极坐标 r(θ)=R·f(θ)·(1+噪声)，类型 circle/square/spindle/crack/irregular；
  * 深度：配置范围，边缘倾斜渐浅；小概率直达基岩上方；
  * 性能：整列全空的 16×16×16 section 直接替换为空节，仅边缘逐格 setBlockState(…,false)；
  * 崖壁：沿深度 3~6 层条带，按群系材质表（深板岩/玄武岩/平滑玄武岩/黑石/陶瓦(恶地)/砂岩(沙漠)）+3D 噪声凹凸；
  * 底部生态（群系选择、配置开关）：熔岩海+岩浆块+菌类 / 繁茂(发光浆果/垂滴叶/苔藓) / 幽匿 / 珊瑚水下 / 沙漠残迹(枯灌木/砂岩) / 雪地(雪+篝火地热+冰)；
  * 装饰（概率可配）：崖顶水瀑、藤蔓垂挂、沙柱倒挂、边缘碎石断层、悬空残骸平台+小屋骨架；
  * maxDistanceFromChunkCenter 覆写为配置最大半径×2（默认 640），保证跨区块结构完整生成。

### FR-5 背景音乐（config [music]）
- 客户端每 20tick 检查：启用 && 无正在播放 &&（原版音乐未播或允许重叠）&& 随机命中
  → 从 config/chasm/music/*.mp3 随机选曲 → JLayer 解码 → OpenAL 3 缓冲流式循环；
- 音量 = musicVolume × options.getSoundSourceVolume(MUSIC)；可配概率/最小最大间隔；
- 附带指令 /chasm music play|stop|skip 手动控制。

## 5. 文件结构
chasm-mod/
├─ build.gradle / settings.gradle / gradle.properties / gradle wrapper 文件
├─ build.bat（自动装 JDK21 + gradlew build）、build.sh
├─ README.md（中文教程）
└─ src/main/
   ├─ java/dev/chasm/chasm/
   │  ├─ Chasm.java（主类）、ChasmConfig.java
   │  ├─ mount/MountSpeedHandler.java
   │  ├─ glue/GlueHandler.java
   │  ├─ potion/FlightEffect.java、ChasmPotions.java、ChasmItems.java、FlightLogic.java
   │  ├─ sinkhole/SinkholeStructure.java、SinkholeStart.java、SinkholeShapes.java、SinkholeDecorator.java
   │  └─ music/ChasmMusic.java、Mp3Decoder.java、OpenAlPlayer.java
   └─ resources/
      ├─ META-INF/neoforge.mods.toml
      └─ assets/chasm/{lang/zh_cn.json, lang/en_us.json, textures/mob_effect/flight.png, textures/item/…, icon.png}

## 6. 验证方式
1. 云电脑：build.bat → gradlew build 成功 → build/libs/chasm-0.1.0.jar。
2. 手机 FCL：jar 放入 mods → 启动无崩溃 → config/chasm.toml 生成。
3. /locate chasm:sinkhole 定位天坑；飞行药水可酿造可饮用；强力胶超远程连接不耗耐久；
   music 目录放 mp3 后按概率播放；坐骑速度按配置变化。
4. 与现有 mods（Create 全家桶/JEI/Jade/Xaero/FTB/NetMusic）共存无冲突。

## 7. 风险与对策
- 云电脑网络限制：build.bat 内置 Adoptium JDK21 自动下载；NeoGradle 首次需拉约 200MB 依赖（README 说明）。
- Structure API 细节（findGenerationPoint 签名等）按 1.21.1 实现；若构建报错按错误信息修正。
- 大坑性能：section 级清空 + 生成线程，目标单坑数秒内完成。
- 音乐卡顿：按缓冲块分帧解码（每块约 0.5 秒），不在主线程做全曲解码。
- Create 未来版本变更：胶功能按注册表查找物品，不存在则跳过并日志提示，不会崩溃。

## 8. 里程碑
M1 项目骨架 + 配置 + 坐骑 + 强力胶（可构建）
M2 飞行药水
M3 天坑结构
M4 背景音乐
M5 打包、构建脚本与中文教程
