# CrazyWorldCup Backend

## 技术栈

- Java 8
- Spring Boot 2.7.x
- MyBatis-Plus
- MySQL
- Redis
- Maven

## 项目结构

- `controller`：接口控制层
- `service`：业务服务层
- `domain`：DTO / VO / Entity
- `config`：框架配置
- `common`：通用响应、异常、工具类

## 启动方式

```bash
mvn spring-boot:run
```

数据库初始化顺序：

1. 执行 `src/main/resources/db/schema.sql`
2. 执行 `src/main/resources/db/data-qatar-2022.sql`
3. 如果数据库是旧版本升级上来的，再额外执行一次 `src/main/resources/db/migration-admin-auth.sql`

说明：

- 主键使用 MyBatis-Plus `ASSIGN_ID`，由服务端生成雪花 ID，不依赖数据库自增
- `migration-admin-auth.sql` 只用于旧库补齐管理员登录相关字段
- 旧数据里如果游客账号没有 `password_hash`，需要补密码后才能走当前密码登录体系

## 访问地址

- 后端端口：`6545`
- 接口基础路径：`http://127.0.0.1:6545/api`
- Swagger：`http://127.0.0.1:6545/api/swagger-ui.html`

## 默认账号

- 默认管理员用户名：`admin`
- 默认管理员密码：`123456`
- 默认管理员昵称：`系统管理员`
- 测试数据中的默认用户密码：`123456`

管理员账号信息写在测试数据 SQL 里，不在应用配置文件里。

## 当前登录体系

当前前端已开放的登录相关能力：

- 普通用户注册
- 普通用户昵称 + 密码登录
- 普通用户找回密码
- 管理员用户名 + 密码登录

后端接口如下：

- `POST /auth/register`：普通用户注册，注册成功后默认为游客角色
- `POST /auth/login`：普通用户使用昵称 + 密码登录
- `POST /auth/forgot-password`：普通用户通过昵称 + 已绑定手机号或邮箱重置密码
- `POST /auth/admin-login`：管理员登录
- `GET /auth/me`：获取当前登录用户信息
- `POST /auth/change-password`：当前已登录用户修改自己的密码
- `POST /auth/logout`：退出登录

普通用户注册规则：

- 必填：`nickname`、`password`
- `phone` 和 `email` 至少填写一个
- `phone`、`email` 在系统内保持唯一

找回密码规则：

- 目前还没有接入短信验证码和邮件验证码
- 现阶段通过 `nickname` + 已绑定 `phone` 或 `email` 完成基础找回
- 该能力当前只面向普通用户

改密规则：

- 普通用户和管理员都支持登录后修改自己的密码
- 改密时必须校验当前密码

## 密码存储规则

所有密码统一使用：

`SM3(password + ":" + userId + ":crazy-world-cup")`

说明：

- 密码不是明文存储
- 哈希值与用户 ID 绑定，同一明文密码在不同用户下得到的结果不同
- 测试数据导入和运行时注册都使用同一套规则

## 前端目录

- 前端项目目录：`../CrazyWorldCupWeb`

启动命令：

```bash
npm install
npm run dev
```

- 访问地址：`http://127.0.0.1:5173`
