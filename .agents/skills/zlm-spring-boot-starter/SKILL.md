---
name: zlm-spring-boot-starter
description: 用于 ZLMediaKit Starter 的 REST 封装、Hook 回调、节点选择、Spring Boot 自动配置、离线验收和 SDK 交接。
---

# 媒体 Starter 专业流程

按[公共协作流程](../contract-collaboration/SKILL.md)明确调用方向，核对[接口目录](../../../docs/ZLMediaKit-Api.md)和[本仓配置](../../../README.md)。从仓库根工作，使用 JDK 17 与 Maven。

## 新环境依赖与基线

配合 `$voglander-workflow` 的公共预检，在本仓全新环境中按需补齐以下本仓专属依赖：

- **构建与校验**：JDK 17+、Maven 3.9+；仅涉及 REST/Hook 的 HTTP 接口或 JSON Mock 评审时按 `$voglander-workflow` 补齐 `apifox-cli@2.2.12` 与鉴权。
- **离线基线命令**：使用隔离本地 Maven 缓存安装本轮 Starter（`-Dgpg.skip=true -DskipTests install`）并在 [独立测试工程](../../../zlm-spring-boot-starter-test/pom.xml) 运行 `ApiCoverageTest` 与受影响的隔离用例；默认不启动真实 ZLM、FFmpeg、推流或外部平台。

## 契约与实现

- 区分平台调用 Starter、Starter 请求媒体节点、媒体节点反向发送 Hook。HTTP 和 JSON Mock 先在 Apifox 评审。记录版本、路径、方法、参数编码、状态码、业务错误、超时、重试、回调应答及写后查询。使用合成节点、流标识与脱敏地址，原始密钥和真实流地址不得入库。
- 在 `src/main/java/io/github/lunasaw/zlm` 中按职责核对 `ApiConstants`、`ZlmRestService`、`ZlmApiController`、配置和 Hook 处理器。保持参数与返回类型、配置前缀、默认值、Bean 条件、节点选择和回调兼容性。引擎能力与平台权限及业务编排分别归属。
- 对建流、停流和录制等操作，明确节点、vhost、app、stream 及会话的关联。验证重复回调、乱序、节点不可用、部分失败、资源回收和后续查询。不得以接口受理成功推定已收到或解码媒体。

## 独立验收与交接

1. 使用隔离 Maven 本地仓库或明确版本的测试制品。先安装本轮 Starter，再确认[独立测试工程](../../../zlm-spring-boot-starter-test/pom.xml)解析到相同版本、相同制品。示例中两条命令使用同一空目录作为 Maven 缓存，首次运行需要下载依赖。仅本地隔离安装跳过发布签名，不部署、不修改发布配置。

   ```sh
   cache=$(mktemp -d)
   mvn -B -Dmaven.repo.local="$cache" -Dgpg.skip=true -DskipTests install
   mvn -B -Dmaven.repo.local="$cache" -f zlm-spring-boot-starter-test/pom.xml -Dtest=ApiCoverageTest test
   ```

2. `ApiCoverageTest` 只核接口常量清单。按变更另选隔离用例，使用本地替身接收实际发出的请求并注入响应，检查映射、回调副作用、错误和状态回读。不要默认启动真实 ZLM、FFmpeg、推流、摄像机或平台。核对本轮 Surefire XML，构建时跳过测试不计验收。
3. 开发和独立 QA 分别记录提交、制品坐标与摘要、输入、选例、计数和未测项。功能回放不做视觉验收。交接平台时列出节点配置差异、旧版本兼容范围、升级和回退顺序。合入前核对[包发布](../../../.github/workflows/maven-publish.yml)及[Javadoc 发布](../../../.github/workflows/publish-javadoc.yml)的触发条件。

## 构建与发布

PR 和 `master` 推送仅执行只读 CI，在运行器本地安装 Starter 并校验接口清单。发布前另行确认授权、候选 SHA、版本和 CI 结果。在 Actions 中选择 `master`，按需手动运行 `CD - Publish Maven packages` 或 `CD - Publish Javadoc`，两者独立。合并不会自动发包。
