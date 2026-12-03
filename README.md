# 王者荣耀战绩 · 演示网站

使用 Java 17、Spring Boot、Thymeleaf 和 H2 内存数据库展示虚构战绩。所有玩家和对局均为示例，**没有接入官方接口或真实玩家数据**，不能查询真实账号；重启后数据恢复初始状态。

## 启动

需要 JDK 17 和 Maven 3.6.3 或更高版本。在仓库根目录执行：

```sh
mvn spring-boot:run
```

浏览器打开 http://localhost:8080。首页默认展示“星河旅人”的 4 场示例对局、3 场胜利和 75% 胜率。输入完整示例昵称“星河旅人”或“峡谷小队长”查询。昵称前后空格会被忽略，英文大小写不敏感；搜索结果按对局时间倒序展示。也可以点击首页示例昵称。

运行测试：`mvn test`。打包运行：`mvn package`，然后执行 `java -jar target/honor-records-1.0.0.jar`。

## Docker 启动

需要 Docker。构建镜像并启动容器：

```sh
docker build -t honor-records .
docker run --rm -p 8080:8080 honor-records
```

打开 http://localhost:8080；停止时按 Ctrl+C。构建时 Maven 默认使用 Maven Central，如需可访问的镜像源，可在 `docker build` 中传入 `--build-arg MAVEN_MIRROR_URL=<镜像地址>`。镜像构建会运行测试。

当前仅支持演示数据的精确昵称查询；内存数据库不持久化，也不提供登录、真实战绩同步或官方排名。未来若要接入真实数据，需要确认官方提供的接口、账号及授权条件；本项目尚未实现相关接入。
