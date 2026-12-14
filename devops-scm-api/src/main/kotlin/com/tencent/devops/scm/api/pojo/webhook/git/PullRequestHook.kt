package com.tencent.devops.scm.api.pojo.webhook.git

import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Change
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.PullRequest
import com.tencent.devops.scm.api.pojo.Review
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * PR/MR 事件
 */
data class PullRequestHook(
    val action: EventAction,
    val repo: GitScmServerRepository,
    override val eventType: String,
    var pullRequest: PullRequest,
    // PR 创建者
    val sender: User,
    // PR源分支最后的commit信息
    val commit: Commit,
    // 变更的文件路径
    var changes: List<Change>,
    // 扩展属性,提供者额外补充需要输出的变量
    override val extras: MutableMap<String, Any> = mutableMapOf(),
    val skipCi: Boolean = false,
    // PR的评审信息
    var review: Review? = null
) : Webhook {

    companion object {
        const val CLASS_TYPE = "pull_request"
    }

    override val systemEventType: ScmEventType
        get() = ScmEventType.PULL_REQUEST

    override fun skipCi(): Boolean = skipCi

    override fun repository() = repo

    override val userName: String
        get() = sender.username
}
