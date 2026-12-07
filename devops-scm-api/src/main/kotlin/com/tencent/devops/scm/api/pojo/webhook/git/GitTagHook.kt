package com.tencent.devops.scm.api.pojo.webhook.git

import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.Reference
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * Git标签事件
 */
data class GitTagHook(
    val ref: Reference,
    val repo: GitScmServerRepository,
    override var eventType: String,
    val action: EventAction,
    val sender: User,
    val commit: Commit?,
    val createFrom: String? = null,
    override val extras: MutableMap<String, Any> = mutableMapOf(),
    // 标签描述
    var description: String? = null
) : Webhook {

    companion object {
        const val CLASS_TYPE = "git_tag"
    }

    override val systemEventType: ScmEventType
        get() = ScmEventType.TAG

    override fun repository(): GitScmServerRepository = repo

    override val userName = sender.username
}
