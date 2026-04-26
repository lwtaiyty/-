# 云南省企业就业失业数据采集系统

> Yunnan Enterprise Employment Data Collection System

## 项目概述

本系统是云南省企业就业失业数据采集管理的Web应用系统，实现企业、市、省三级用户的数据采集、审核、汇总、分析全流程线上化管理。

**开发团队**: 软工第六组  
**开发周期**: 14周  
**技术栈**: Spring Boot + MyBatis + MySQL + Thymeleaf

## 功能模块

### 1. 企业用户模块
- 企业信息修改与备案上报
- 就业失业数据填报（含多选减少类型）
- 历史数据查询
- 密码修改

### 2. 市用户模块
- 辖区内企业数据审核（通过/退回）
- 通知发布管理
- 密码修改

### 3. 省用户模块
- 企业备案管理（审核、查询）
- 报表管理（终审、上报）
- 数据汇总与导出
- 多维分析与图表分析
- 通知发布/浏览
- 系统管理（用户、调查期、监控）
- 操作日志查看

### 4. 公共模块
- 登录/退出
- 通知浏览
- 密码修改

## 项目结构

```
employment-data-collection/
├── pom.xml                          # Maven配置
├── README.md                        # 项目说明
├── sql/
│   └── init.sql                     # 数据库初始化脚本
└── src/
    └── main/
        ├── java/com/yunnan/employment/
        │   ├── EmploymentApplication.java    # 启动类
        │   ├── config/                        # 配置类
        │   ├── controller/                    # 控制器
        │   │   ├── LoginController.java       # 登录
        │   │   ├── EnterpriseController.java   # 企业用户
        │   │   ├── CityController.java         # 市用户
        │   │   ├── ProvinceController.java     # 省用户
        │   │   └── CommonController.java       # 公共
        │   ├── service/                       # 服务层
        │   ├── mapper/                        # MyBatis接口
        │   ├── model/                         # 实体类
        │   ├── interceptor/                   # 拦截器
        │   └── util/                          # 工具类
        └── resources/
            ├── application.yml               # 应用配置
            ├── mapper/                        # MyBatis XML
            └── templates/                     # Thymeleaf模板
                ├── login.html
                ├── enterprise/                # 企业用户页面
                ├── city/                      # 市用户页面
                ├── province/                  # 省用户页面
                └── common/                    # 公共页面
```

## 环境要求

- JDK 1.8+
- MySQL 8.0+
- Maven 3.6+

## 快速开始

### 1. 数据库配置

创建数据库并执行初始化脚本：

```bash
mysql -u root -p < sql/init.sql
```

或手动创建：

```sql
CREATE DATABASE employment_db DEFAULT CHARACTER SET utf8mb4;
USE employment_db;
-- 执行 sql/init.sql 中的内容
```

### 2. 修改配置文件

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/employment_db?useUnicode=true&characterEncoding=utf-8
    username: root
    password: your_password
```

### 3. 编译运行

```bash
# 编译项目
mvn clean package -DskipTests

# 运行项目
java -jar target/employment-data-collection-1.0.0.jar
```

### 4. 访问系统

打开浏览器访问: http://localhost:8080/employment

## 测试账号

| 用户类型 | 用户名 | 密码 | 说明 |
|---------|--------|------|------|
| 省用户 | admin | Admin123 | 系统管理员 |
| 市用户 | kunming_admin | Admin123 | 昆明市管理员 |
| 市用户 | qujing_admin | Admin123 | 曲靖市管理员 |
| 企业用户 | enterprise001 | Admin123 | 昆明制药厂 |
| 企业用户 | enterprise002 | Admin123 | 曲靖矿业公司 |

## 核心功能说明

### 数据填报流程

1. **企业用户**登录系统，填报就业失业数据
2. 选择调查期，填写建档期和调查期就业人数
3. 如就业人数减少，选择减少类型（多选）
4. 保存数据后提交上报
5. **市用户**审核通过后上报至省用户
6. **省用户**进行终审，审核通过后进入汇总库

### 多选减少类型

根据需求变更（CR-001），就业人数减少类型支持多选：
- 关闭破产
- 停业整顿
- 经济性裁员
- 业务转移
- 自然减员
- 正常解除或终止劳动合同
- 国际因素变化影响
- 自然灾害
- 重大事件影响
- 其他

### 密码安全

- 密码采用MD5加密存储
- 密码需包含字母+数字，长度≥8位
- 连续5次密码错误，账号锁定30分钟
- 省用户可解锁账号

## 数据库表结构

| 表名 | 说明 |
|------|------|
| sys_user | 系统用户表 |
| enterprise | 企业备案信息表 |
| data_report | 就业失业数据填报表 |
| reduction_type | 就业人数减少类型表(多选) |
| survey_period | 调查期表 |
| notice | 通知公告表 |
| region | 地区编码表 |
| reason_category | 就业失业原因分类表 |
| operation_log | 操作日志表 |
| login_log | 登录日志表 |

## Git使用说明

### 初始化Git仓库

```bash
cd 就业数据采集系统
git init
git add .
git commit -m "Initial commit: 云南省企业就业失业数据采集系统框架"
```

### 提交规范

```
feat: 新功能
fix: 修复bug
docs: 文档更新
style: 代码格式
refactor: 重构
test: 测试
chore: 构建/工具
```

### 分支管理

- main: 主分支
- dev: 开发分支
- feature/*: 功能分支

## 部署说明

### JAR部署

```bash
java -jar employment-data-collection-1.0.0.jar --spring.datasource.password=your_password
```

### Docker部署

```dockerfile
FROM openjdk:8-jdk-alpine
COPY target/employment-data-collection-1.0.0.jar /app/app.jar
WORKDIR /app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## 后续扩展

- [ ] 集成ECharts实现图表分析
- [ ] 实现Excel导入导出功能
- [ ] 增加数据备份功能
- [ ] 实现与国家失业监测系统接口对接
- [ ] 增加移动端支持
- [ ] 实现Redis缓存优化性能

## 许可说明

本项目仅供学习使用，不可用于商业用途。

---

**开发团队**: 软工第六组  
**开发日期**: 2026年4月
