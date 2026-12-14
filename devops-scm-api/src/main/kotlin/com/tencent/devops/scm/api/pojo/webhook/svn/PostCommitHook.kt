package com.tencent.devops.scm.api.pojo.webhook.svn

import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Change
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.svn.SvnScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * SVN提交后钩子
 */
data class PostCommitHook(
    val repo: SvnScmServerRepository,
    val changes: List<Change>,
    val message: String,
    val sender: User,
    override val eventType: String,
    override val extras: MutableMap<String, Any> = mutableMapOf(),
    val revision: Long,
    val commitTime: Long,
    val skipCi: Boolean = false
) : Webhook {

    companion object {
        const val CLASS_TYPE = "post_commit"
    }

    override val systemEventType: ScmEventType
        get() = ScmEventType.POST_COMMIT

    override fun repository() = repo

    override val userName = sender.name

    override fun skipCi(): Boolean = skipCi
}
