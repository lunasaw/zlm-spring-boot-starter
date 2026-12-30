# ZLMediaKit Starter 启动说明

本仓库为 Spring Boot 提供 ZLMediaKit REST、Hook 和节点选择能力。运行 [Voglander 后端](https://github.com/lunasaw/voglander/blob/dev/STARTUP.md)时由后端 JVM 加载 Starter。媒体服务由站点启用的内置或外部 MediaServer 提供，后端使用已发布依赖时无需在本仓库启动进程。

## 在本机安装和核对 SDK

使用 JDK 17、Maven 3.9+，从本仓库根目录执行。仅在调整 SDK 或运行本仓库示例时需要本地安装。

```bash
java -version
mvn -version
mvn -B -Dgpg.skip=true -DskipTests install
mvn -B -f zlm-spring-boot-starter-test/pom.xml -Dtest=ApiCoverageTest test
```

根工程和[独立测试工程](zlm-spring-boot-starter-test/pom.xml)当前版本同为 `1.0.12`。核对 `ApiCoverageTest` 执行数大于零且无失败或跳过。该用例只检查接口常量覆盖，无需真实媒体服务。使用隔离 Maven 缓存时，以上两条命令和消费方构建应传入相同的 `-Dmaven.repo.local`。

## 可选的示例应用

需要独立调试 Spring 装配时，从仓库根目录启动 [ZlmApplicationTest](zlm-spring-boot-starter-test/src/main/java/io/github/lunasaw/zlm/ZlmApplicationTest.java)。下方命令先禁用节点访问，避免连接未配置的媒体服务。

```bash
mvn -B -f zlm-spring-boot-starter-test/pom.xml spring-boot:run \
  '-Dspring-boot.run.arguments=--server.address=127.0.0.1 --server.port=8081 --zlm.enable=false'
```

确认 Spring 日志出现 `Started ZlmApplicationTest`。Ctrl+C 停止。要调试真实节点，先确认有权使用的测试节点已启动，按[配置说明](README.md)设置 `zlm.nodes` 的节点标识、地址和密钥，再移除 `--zlm.enable=false`。不要提交密钥。

## 端口归属

| 用途 | 默认或示例值 |
| --- | --- |
| 独立示例应用 | HTTP `8081`，开发配置中的媒体节点示例为 `127.0.0.1:9092` |
| Voglander 单机后端 | HTTP `19818`，启用内置节点后 ZLM HTTP `28082`、RTSP `28554` |
| 设备模拟器 | 按其独立启动说明指定 ZLM HTTP `29190`、RTP `29191` |

示例应用不会替平台创建媒体节点、录像或业务任务。接入时先验证媒体进程及 API 可达，再检查 Hook 回调和真实播放。接口清单见 [ZLM API 目录](docs/ZLMediaKit-Api.md)。
