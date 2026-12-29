# 计算机课程个性化内容推荐系统

[99源码网首页](https://ym.maptoface.com/) · [GitHub](https://github.com/ouyangxiaobai/computer-course-recommender) · [Gitee](https://gitee.com/asdfasdasdfe/computer-course-recommender)

课程推荐模块根据用户参与的考试记录关联课程，结合不同用户的课程交集计算推荐结果。前台按课程、章节和小节组织内容，后台负责课程与考试维护。

## 追踪一次推荐请求

1. [CourseMapper.xml](src/main/resources/mappers/CourseMapper.xml) 中的 `getTopicIDlistByUserID` 从 exam_result 连接 exam、course_chapter 和 course，查出用户对应的课程编号。
2. [CourseController](src/main/java/com/superCode/controller/CourseController.java) 中的 `RecommendTopic` 构建用户与课程之间的关系，按共同课程计算用户相似度。
3. 建议用两个测试用户验证。让两人都完成同一门课的章节考试，再让其中一人完成另一门课的考试。对照查询结果检查候选课程。仅录入课程而没有考试记录时，缺少计算相似度所需的交互数据。

本项目与 [网络在线学习系统](https://github.com/ouyangxiaobai/online-coursework-boot) 共用部分教学模块，课程查询、服务层和前台页面有独立改动。

## 本地运行

准备 JDK 8、Maven 和 MySQL。导入下方脚本，在 [application.properties](src/main/resources/application.properties) 核对数据源和上下文路径，设置环境变量 `DB_USERNAME` 与 `DB_PASSWORD`。在项目根目录执行 `mvn clean compile`，从 IDE 启动 [platformApplication](src/main/java/com/superCode/platformApplication.java)。

默认访问 `http://localhost:8080/platform/`。如果 JSP 未加载，请检查工作目录和 [前台入口](src/main/webapp/index.jsp)。原视频、课件及上传目录未附带，请自行提供本地测试资源。

## 创建测试库

从仓库根目录启动 MySQL 客户端，在独立测试库执行 [建表脚本](schema.sql)。脚本包含 12 张表，不附带原始账号和业务记录。

~~~sql
CREATE DATABASE jsjkcnr CHARACTER SET utf8mb4;
USE jsjkcnr;
SOURCE schema.sql;
~~~

## 原项目运行截图

### 课程首页与推荐区

![课程首页与推荐区](docs/1.jpg)

### 课程卡片与分类

![课程卡片与分类](docs/2.jpg)

### 课程章节学习

![课程章节学习](docs/3.jpg)

### 教学后台列表

![教学后台列表](docs/4.jpg)

## 许可与运行说明

自有代码采用 [MIT](LICENSE) 许可，第三方代码及素材保留各自声明。截图来自原项目运行记录，安装步骤依据工程配置整理，未完成整套部署测试。
