# 峡谷战绩 · 演示网站

Java 17、Spring Boot、Thymeleaf 和 H2 内存数据库。本站账号不是王者荣耀官方账号；战绩均为虚构示例，未接入官方接口或真实数据。**服务重启后注册账号及内存数据丢失**，示例对局重新初始化。密码使用 BCrypt 哈希存储；演示服务不适合直接用于生产。

## 启动与使用

需要 JDK 17 和 Maven。在仓库根目录执行：

```sh
mvn spring-boot:run
```

打开 http://localhost:8080，选择“创建站内账号”，输入 3–32 位字母、数字或下划线账号及 8–72 字符密码（UTF-8 不超过 72 字节），注册后登录。默认显示“星河旅人”的 4 场示例对局、3 场胜利和 75% 胜率；也可搜索完整昵称“峡谷小队长”（2 场）或不存在的昵称查看空结果。查询按时间倒序；退出后须重新登录。无需预设账号，每次服务重启后需重新注册。

运行测试：`mvn test`。打包运行：`mvn package`，然后 `java -jar target/honor-records-1.0.0.jar`。

## Docker 启动

```sh
docker build -t honor-records .
docker run --rm -p 8080:8080 honor-records
```

浏览器打开 http://localhost:8080；停止时按 Ctrl+C。镜像构建时运行测试，Maven 默认使用 Maven Central，可通过 `--build-arg MAVEN_MIRROR_URL=<镜像地址>` 指定镜像源。
