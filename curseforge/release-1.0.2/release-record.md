# PasterDream Bug Fixes 1.0.2

- [CurseForge 文件 10759822](https://www.curseforge.com/minecraft/mc-mods/pasterdream-bug-fixes/files/10759822)，项目 1909314，主账号。上传接口返回 HTTP 200。
- Minecraft 1.20.1，Forge，Java 17，客户端和服务端。需要安装 PasterDream。
- SHA-256 为 `79039e59cb9e3820050e44d5c347602f5533005311302e543b099975a5b3ac92`
- 成品已核对全部 162 个 Mixin 的注册和类文件，映射与本次编译生成的文件一致。

- Existing single-player worlds now request the chunks for a missing underground shadow door together before placing it. This applies when one-time structure generation is enabled. Set `prefetchShadowDoor` to `false` in `config/pasterdreambugfix-common.toml` to turn it off.
- Added `thundercloudRetaliation` in the same file. Both types of thundercloud still retaliate by default. Turning it off keeps their lightning immunity and the protection against chain reactions.

---

- 已有单人存档需要补建地下暗影门时，会在放置前一次请求覆盖范围内的区块。此优化在开启固定结构仅生成一次时生效，可在 `config/pasterdreambugfix-common.toml` 中将 `prefetchShadowDoor` 设为 `false` 关闭。
- 同一配置文件新增 `thundercloudRetaliation`。普通雷云和高压雷云默认仍会反击。关闭反击后，雷击免疫和防连锁反击修复仍然生效。
