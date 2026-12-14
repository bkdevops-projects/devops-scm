# Changelog

# v1.0.0
## 2025-04-03
### 新增
- 初始化项目
- 新增工蜂提供者

# v1.0.1
## 2025-04-03
### 修复
- bug: 修复TGIT MR触发action变量异常 #14 [链接](https://github.com/bkdevops-projects/devops-scm/issues/14)

# v1.0.2
## 2025-04-24
### 修复
- bug: 修复Push事件引发的空指针异常 #16 [链接](https://github.com/bkdevops-projects/devops-scm/issues/16)

# v1.0.3
## 2025-05-20
### 修复
- bug: 增加异常错误码 #21 [链接](https://github.com/bkdevops-projects/devops-scm/issues/21)


# v1.1.0
## 2025-04-20
### 新增
- feat: 增加Gitee和TSvn服务提供者 #6 [链接](https://github.com/bkdevops-projects/devops-scm/issues/6)
- feat: devops-scm-api语言改成kotlin #30 [链接](https://github.com/bkdevops-projects/devops-scm/issues/30)

# v1.1.1
## 2025-07-31
### 修复
- bug: 修复sdk方法传参异常 #31 [链接](https://github.com/bkdevops-projects/devops-scm/issues/31)

# v1.1.2
## 2025-08-12
### 新增
- feat: Gitee支持OAuth授权 #33 [链接](https://github.com/bkdevops-projects/devops-scm/issues/33)

# v1.1.3
## 2025-08-12
### 修复
- bug: 修复Signature的email可为空 #38 [链接](https://github.com/bkdevops-projects/devops-scm/issues/38)

# v1.1.4
## 2025-08-21
### 修复
- bug: 修复创建TGIT 创建MR失败 #40 [链接](https://github.com/bkdevops-projects/devops-scm/issues/40)

# v1.1.5
## 2025-08-26
### 新增
- feat: Gitee 支持 check-run #35 [链接](https://github.com/bkdevops-projects/devops-scm/issues/35)

# v1.1.6
## 2025-11-21
### 新增
- feat: 支持bkCode代码源 #42  [链接](https://github.com/bkdevops-projects/devops-scm/issues/42)

# v1.1.7
## 2025-12-09
### 新增
- feat: Bkcode和Gitee代码源支持获取文件内容 #44  [链接](https://github.com/bkdevops-projects/devops-scm/issues/44)

# v1.1.8
## 2026-01-20
### 新增
- feat: Bkcode支持Commit Check #46  [链接](https://github.com/bkdevops-projects/devops-scm/issues/46)

# v1.1.9
## 2026-04-03
### 新增
- feat: TGit 解析Mr事件时补充label信息 #50  [链接](https://github.com/bkdevops-projects/devops-scm/issues/50)

# v1.1.10
## 2026-07-27
### 修复
- bug: BkCode access token类型鉴权错误 [链接](https://github.com/bkdevops-projects/devops-scm/issues/54)
- feat: BkCode 修改MR链接地址 [链接](https://github.com/bkdevops-projects/devops-scm/issues/52)

# v1.2.0
## 2026-08-25
### 修复
- feat: 支持gitlab代码源 [链接](https://github.com/bkdevops-projects/devops-scm/issues/57)

# v1.3.0
## 2026-12-14
### 优化
- perf: webhook 模型去掉事件描述和输出变量，增强器改为获取增量数据 #61 [链接](https://github.com/bkdevops-projects/devops-scm/issues/61)
