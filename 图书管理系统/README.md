# 图书管理系统

这是一个基于Java开发的图书管理系统，支持图书的增删改查等功能，并使用了集合、多线程和反射等Java技术。

## 系统功能

- 图书的添加、删除、更新和查询
- 根据书名和作者搜索图书
- 图书的入库和出库管理
- 线程安全的数据操作

## 技术栈

- Java SE
- MySQL数据库
- JDBC数据库连接

## 核心技术点

1. **数据库连接**：使用JDBC连接MySQL数据库
2. **集合框架**：使用ConcurrentHashMap存储图书缓存，保证线程安全
3. **多线程**：使用线程池异步处理图书添加操作
4. **反射技术**：使用反射机制动态更新图书对象的属性

## 数据库配置

系统默认使用以下数据库配置：
- 数据库URL：`jdbc:mysql://localhost:3306/library_system?useSSL=false&serverTimezone=UTC`
- 用户名：`root`
- 密码：`123456`

请确保您的MySQL数据库中已创建`library_system`数据库，或者修改`DatabaseConnection.java`文件中的数据库连接信息。

## 项目结构

```
├── DatabaseConnection.java  // 数据库连接类
├── Book.java                // 图书实体类
├── BookService.java         // 图书业务逻辑类
├── LibraryManagementSystem.java  // 系统主程序
└── LibrarySystemTest.java   // 测试类
```

## 在IntelliJ IDEA中导入项目

1. 打开IntelliJ IDEA
2. 选择 `File -> Open`
3. 浏览到项目所在文件夹并选择
4. 等待IDE导入项目
5. 确保已添加MySQL JDBC驱动到项目依赖

## 添加MySQL JDBC驱动

1. 右键点击项目，选择 `Open Module Settings` 或按 `F4`
2. 选择 `Libraries` 标签
3. 点击 `+` 按钮，选择 `From Maven...`
4. 搜索 `mysql:mysql-connector-java`
5. 选择最新版本，点击 `OK` 进行添加

## 运行系统

1. 确保MySQL服务器已启动
2. 运行 `LibraryManagementSystem.java` 主类
3. 按照控制台提示进行操作

## 测试系统

您可以运行 `LibrarySystemTest.java` 类来快速测试系统的主要功能。

## 注意事项

1. 使用前请确保已正确配置MySQL数据库连接
2. 如果修改了数据库连接信息，请重新运行程序以应用更改
3. 添加图书操作是异步的，请等待片刻后再查询新添加的图书