package com.tencent.devops.scm.api.pojo.webhook

import com.tencent.devops.scm.api.pojo.Change
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.PullRequest
import com.tencent.devops.scm.api.pojo.Review

/**
 * webhook增量信息, 通过调用API接口获取, 与webhook合并后得到完整的webhook
 *
 * 字段为null表示不需要修改webhook对应的值
 */
data class WebhookDelta(
    // 服务端代码库信息
    var defaultBranch: String? = null,
    var archived: Boolean? = null,
    var httpUrl: String? = null,
    // 变更文件
    var changes: List<Change>? = null,
    // 推送事件替换整个提交信息; PR事件只更新提交的message和author
    var commit: Commit? = null,
    // 通过API获取的PR详情, 合并时保留webhook中的仓库信息
    var pullRequest: PullRequest? = null,
    // PR的评审信息
    var review: Review? = null,
    var reviewTitle: String? = null,
    // 默认分支最新提交
    var defaultBranchCommit: Commit? = null,
    var tagDescription: String? = null,
    // 提供者额外补充需要输出的变量
    val extras: MutableMap<String, Any> = mutableMapOf()
)
