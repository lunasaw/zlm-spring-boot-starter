# zlm-spring-boot-starter 项目指引

## 协作入口

从需求推进到交付或接续已有任务时，用 [`$voglander-workflow`](.agents/skills/voglander-workflow/SKILL.md) 判断当前阶段、待确认项和下一步。单项任务直接按下方入口执行。

接需求、改契约、开发、评审、验收或交接时，先读本仓的[公共协作 Skill](.agents/skills/contract-collaboration/SKILL.md)，再读[本仓专业 Skill](.agents/skills/zlm-spring-boot-starter/SKILL.md)。即使工具未自动发现 Skill，也按相对路径读取。以当前候选为准，保留本仓兼容约束和必需检查。

- **契约先行。** HTTP 接口与 JSON Mock 先在 Apifox 评审，协议与 SDK 先锁定版本化契约。受影响的提供方和消费方确认版本、场景及 SHA-256 后再独立开发。
- **独立验收。** 使用本仓候选和隔离依赖，开发自验与独立 QA 分别留证。功能回放不做视觉验收，截图只供定位。仅用户明确要求时另做视觉复验。
- **跨仓交接。** 按公共模板逐仓记录完整提交 SHA、输入摘要、兼容范围、实跑与未测项、关联 PR 和回退版本。合并前确认检查通过和自动发布影响。合入、联调、发包、部署分别核对授权。

## 本仓边界

本仓负责ZLMediaKit 的 Spring Boot 集成，主要消费者包括Voglander 媒体接入和其他 Starter 使用者。保持 Starter 自动配置、REST 映射、Hook 事件和节点选择的兼容性。流媒体引擎、SDK 和平台业务分别验收。改动前核实 [使用说明](README.md)、[媒体接口目录](docs/ZLMediaKit-Api.md) 和实际调用点。模块、依赖和 Java 版本以当前 [POM](pom.xml) 为准。

按影响选择隔离 Mock 契约用例，保留正常、拒绝、异常和状态变化的证据。未获明确授权不发起真实设备访问、联调、收发媒体或压测。PR 和推送 `master` 只做 CI 构建与测试。Maven 发包和 Javadoc 部署分别由获得发布授权的人员从 `master` 手动触发。提交和交接中禁止写入凭据、真实设备标识和未脱敏的报文。
