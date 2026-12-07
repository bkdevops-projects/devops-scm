package com.tencent.devops.scm.api.pojo.webhook.git

import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.PullRequest
import com.tencent.devops.scm.api.pojo.Review
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * 代码评审事件
 */
data class PullRequestReviewHook(
    var action: EventAction,
    var repo: GitScmServerRepository,
    override val eventType: String,
    var pullRequest: PullRequest? = null,
    var review: Review,
    var sender: User,
    // 扩展属性,提供者额外补充需要输出的变量
    override var extras: MutableMap<String, Any> = mutableMapOf(),
    // 默认分支最新提交
    var defaultBranchCommit: Commit? = null
) : Webhook {

    companion object {
        const val CLASS_TYPE = "pull_request_review"
    }

    override val systemEventType: ScmEventType
        get() = ScmEventType.PULL_REQUEST_REVIEW

    override fun repository() = repo

    override val userName = sender.name
}
