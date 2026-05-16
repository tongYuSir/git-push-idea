# Issue Link Push IDEA Plugin

## 功能特点

- **账号初始化**：安全存储 DevOps 用户名和密文密码。
- **关联推送**：
    - 自动获取 DevOps 产品及未完成任务/Bug。
    - 规范化 Commit Message：`<type>:<subject> scrum -e <id> -h:<hours> -s:<progress>`。
    - 自动执行 `git commit --amend` 和 `git push`。
- **工时登记**：Push 成功后自动将工时同步到 DevOps 系统。

## 安装与开发

### 环境要求

- JDK 17
- IntelliJ IDEA 2023.2+

### 构建方法

1. 在项目根目录执行：
   ```bash
   ./gradlew buildPlugin
   ```
2. 构建生成的安装包位于：`build/distributions/issue-link-push-1.0.0.zip`。

### 安装方法

1. 打开 IDEA 设置：`Settings > Plugins`。
2. 点击齿轮图标，选择 `Install Plugin from Disk...`。
3. 选择生成的 `.zip` 文件安装。

## 使用说明

1. **初始化**：点击 `Tools > Issue Link Push > 初始化 DevOps 账号`。
2. **推送**：在 Git 提交记录上点击右键或使用 `Vcs > Issue Link Push > 关联 DevOps 任务并推送`。
