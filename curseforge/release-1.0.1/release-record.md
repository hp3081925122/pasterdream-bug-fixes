# PasterDream Bug Fixes 1.0.1 发布记录

## 项目信息
- **Project Name**: `PasterDream Bug Fixes`
- **CurseForge Project ID**: `1909314`（主账号 `hp12138` / `primary`）
- **CurseForge Slug**: `pasterdream-bug-fixes`
- **项目页面**: https://www.curseforge.com/minecraft/mc-mods/pasterdream-bug-fixes
- **Authors Console 管理页**: https://authors.curseforge.com/#/projects/1909314/general
- **GitHub 源码（Source）**: https://github.com/hp3081925122/pasterdream-bug-fixes
- **GitHub 反馈（Issues）**: https://github.com/hp3081925122/pasterdream-bug-fixes/issues

## 文件上传记录
| 版本 | 目标环境 | 显示名 | File ID | SHA-256 | 状态 | 链接 |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- |
| `1.0.1` | `1.20.1` Forge（Client & Server，Java 17） | `1.20.1-Forge-PasterDream Bug Fixes-1.0.1` | `10706148` | `67295b6dee0e230ba08b9327519a90b146f3d5f905fd2a938f4cf19b52dc9d3c` | `accepted; approval not checked`（已接收待审核） | https://www.curseforge.com/minecraft/mc-mods/pasterdream-bug-fixes/files/10706148 |

- **必选依赖（`requiredDependency`）**: `pasterdream`（PasterDream）
- **离线校验**: `check_refmap.py` 通过（Mixin 配置 1 份，refmap `pasterdreambugfix.refmap.json`）
- **主要更新**:
  - 固定世界结构（地下暗影门、出生点梦境裂隙、暗影出生点）改为按维度持久化一次性生成，兼容旧存档核心方块识别，新增配置项 `worldStructuresOnce`（默认 `true`）。
  - 恢复 PasterDream beta0.4.2 中融梦宝箱二阶/三阶震动的稀有战利品掉落，新增配置项 `restoreMeltdreamChestLoot`（默认 `true`）。
