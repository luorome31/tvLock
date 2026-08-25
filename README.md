# TV 管控 · tvLock

> 面向 Android 7 电视的家长管控应用：为每个 App 设置「允许使用的时间区间」，区间之外打开即弹出锁屏，需用遥控器方向键输入随当前时间动态生成的密码才能解锁。

## 功能特性

- **按 App 独立管控**：为电视上的每个应用单独设置多个每日允许时间区间（如 09:00–12:00、14:00–17:00）。
- **动态密码解锁**：密码非固定，而是根据当前小时实时生成的一段方向键序列，每小时自动更换。
- **到期立即锁屏**：使用中时间越过区间边界，立即弹出全屏锁屏打断。
- **双机制防绕过**：无障碍服务实时检测 + 设备所有者（Device Owner）防卸载、防禁用、强制自动时间。
- **纯框架实现**：无 AndroidX、无第三方运行时依赖，体积极小、适配 Android 7.0+。

## 工作原理

| 机制 | 作用 |
| --- | --- |
| **无障碍服务**（`AppMonitorService`） | 实时监听前台窗口切换，被限 App 一旦打开立即弹锁屏 |
| **设备所有者**（`DeviceAdminReceiver`） | 防卸载、防禁用无障碍服务、`setAutoTimeRequired` 强制网络时间（杜绝改时钟作弊） |
| **边界闹钟**（`AlarmManager.setExact`） | 在最近的区间边界精确唤醒一次，实现「使用中到期立即锁屏」 |

> **说明**：Android 7 无 root 无法真正「阻止」应用启动。本应用的方案是**检测启动 → 立即用全屏锁屏覆盖**，这是家长管控类应用在免 root 环境下的标准做法。

## 动态密码规则

密码 = 当前小时（24 小时制 0–23）转 **5 位二进制**，再逐位映射为方向键：

- 位 `1` → **→**（右键）
- 位 `0` → **↑**（上键）
- 高位在前，共按 5 个键

| 时间 | 二进制 | 方向键序列 |
| --- | --- | --- |
| 00 点 | `00000` | ↑ ↑ ↑ ↑ ↑ |
| 08 点 | `01000` | ↑ → ↑ ↑ ↑ |
| 16 点 | `10000` | → ↑ ↑ ↑ ↑ |
| 23 点 | `10111` | → ↑ → → → |

这条规律本身就是管理员知道的「秘密」——不知道规律的孩子即使看到时钟也算不出密码。

## 构建

**环境要求**

- JDK 17+
- Android SDK（platform 34、build-tools 34）
- 已通过 `local.properties` 配置 `sdk.dir`，或设置 `ANDROID_HOME`

```bash
# 运行单元测试
./gradlew test

# 构建 Debug APK
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

## 部署与配置

```bash
# 1. 安装
adb install app/build/outputs/apk/debug/app-debug.apk

# 2. 设为设备所有者（需设备处于无账号状态，一次性）
adb shell dpm set-device-owner com.tvlck.lock/.DeviceAdminReceiver

# 3. 手动开启无障碍服务
#    设置 → 无障碍 → TV 管控 → 开启
```

> 若设备已有账号或需重新配置，先移除既有管理员：
> `adb shell dpm remove-active-admin com.tvlck.lock/.DeviceAdminReceiver`

## 使用

1. 从电视桌面启动 **「TV 管控」**，按当前小时对应的方向键序列进入管控台。
2. 选择应用 → **添加允许区间**（依次选择开始、结束时间），或 **清空规则**。
3. 未设置规则的应用默认不受限；被限应用在区间外打开即弹锁屏，输对当前小时密码即解锁（本次会话放行至离开该应用）。

## 项目结构

```
tvLock/
├── app/src/main/java/com/tvlck/lock/
│   ├── model/
│   │   ├── Direction.kt              # 方向键枚举 + 位映射
│   │   └── TimeInterval.kt           # 每日时间区间 [start, end)
│   ├── DynamicPasswordGenerator.kt   # 动态密码（纯函数）
│   ├── RuleStore.kt                  # 规则存储与判定（纯逻辑可测）
│   ├── TimeUtil.kt                   # 时刻与边界计算
│   ├── LockSession.kt                # 跨组件共享状态
│   ├── LockController.kt             # 锁屏判定 + 边界闹钟
│   ├── AppMonitorService.kt          # 无障碍服务（实时检测）
│   ├── BoundaryReceiver.kt           # 边界闹钟接收器
│   ├── LockActivity.kt               # 全屏锁屏 + 密码输入
│   ├── AdminSettingsActivity.kt      # 管控台
│   ├── AppListProvider.kt            # 电视应用枚举
│   └── DeviceAdminReceiver.kt        # 设备所有者
└── app/src/test/java/com/tvlck/lock/  # JUnit 单元测试
```

## 测试

核心逻辑（密码生成、区间边界、多区间判定、闹钟边界计算）均为纯函数，可直接单测：

```bash
./gradlew test
```

## 已知限制与路线图

- **启动瞬间可能有一瞬闪屏**：先启动后覆盖，无法在免 root 下真正阻止。后续可用无障碍 overlay 直接覆盖消除。
- **不支持跨午夜区间**（如 22:00–02:00）：当前要求 `start < end`，可扩展。
- **不拦截 Home 键**：孩子可回桌面，但任何被限 App 一打开仍会锁。可选 kiosk 模式增强。
- **手动白名单**、**真正挂起（`setPackagesSuspended`）** 等可后续加入。
