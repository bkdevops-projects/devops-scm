package com.tencent.devops.scm.api.pojo.webhook.git

import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.Issue
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * Issue事件
 */
data class IssueHook(
    val action: EventAction,
    val repo: GitScmServerRepository,
    override val eventType: String,
    val issue: Issue,
    val sender: User,
    // 扩展属性,提供者额外补充需要输出的变量
    override var extras: MutableMap<String, Any> = mutableMapOf(),
    // 默认分支最新提交
    var defaultBranchCommit: Commit? = null
) : Webhook {

    companion object {
        const val CLASS_TYPE = "issue"
    }

    override val systemEventType: ScmEventType
        get() = ScmEventType.ISSUE

    override fun repository(): GitScmServerRepository = repo

    override val userName = sender.username
}
