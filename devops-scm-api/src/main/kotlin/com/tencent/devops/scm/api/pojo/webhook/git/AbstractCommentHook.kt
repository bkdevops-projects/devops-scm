package com.tencent.devops.scm.api.pojo.webhook.git

import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.pojo.Comment
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * 抽象评论钩子基类
 */
abstract class AbstractCommentHook(
    open val action: EventAction,
    open val repo: GitScmServerRepository,
    override val eventType: String,
    open val comment: Comment,
    open val sender: User,
    // 扩展属性,提供者额外补充需要输出的变量
    override var extras: MutableMap<String, Any> = mutableMapOf(),
    // 默认分支最新提交
    open var defaultBranchCommit: Commit? = null
) : Webhook {

    override fun repository(): GitScmServerRepository = repo

    override val userName: String
        get() = sender.username
}
