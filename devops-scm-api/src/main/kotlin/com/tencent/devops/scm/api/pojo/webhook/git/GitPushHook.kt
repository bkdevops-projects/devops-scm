package com.tencent.devops.scm.api.pojo.webhook.git

import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Change
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * Git推送事件
 */
data class GitPushHook(
    val action: EventAction,
    val ref: String,
    val baseRef: String? = null,
    val repo: GitScmServerRepository,
    override val eventType: String,
    val before: String,
    val after: String,
    /**
     * 提交信息
     *
     * 删除分支时,commit为空
     */
    val commit: Commit?,
    /**
     * 触发链接
     * 1. 当创建分支时,link为分支名链接, $homePage/tree/$branch
     * 2. 当提交时,link为提交链接, $homePage/commit/$commit
     * 3. 当删除分支时,link为仓库homePage, $homePage
     */
    val link: String,
    /**
     * push推送者
     */
    val sender: User,
    val commits: List<Commit> = emptyList(),
    var changes: List<Change> = emptyList(),
    val totalCommitsCount: Int = 0,
    override val extras: MutableMap<String, Any> = mutableMapOf(),
    val outputCommitIndexVar: Boolean = false,
    val skipCi: Boolean = false
) : Webhook {

    companion object {
        const val CLASS_TYPE = "git_push"
    }

    override val systemEventType: ScmEventType
        get() = ScmEventType.PUSH

    override fun repository() = repo

    override val userName = sender.username

    override fun skipCi(): Boolean = skipCi
}
