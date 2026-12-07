package com.tencent.devops.scm.api.util

import com.tencent.devops.scm.api.pojo.PullRequest
import com.tencent.devops.scm.api.pojo.Reference
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.git.AbstractCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.GitPushHook
import com.tencent.devops.scm.api.pojo.webhook.git.GitTagHook
import com.tencent.devops.scm.api.pojo.webhook.git.IssueHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestReviewHook

/**
 * 将webhook增量信息合并到webhook
 */
object WebhookDeltaMerger {

    /**
     * 合并增量信息, 推送事件替换提交信息时返回新的对象, 其他事件直接修改并返回原对象
     */
    fun merge(webhook: Webhook, delta: WebhookDelta): Webhook {
        mergeRepository(webhook, delta)
        webhook.extras.putAll(delta.extras)
        return when (webhook) {
            is PullRequestHook -> webhook.apply {
                delta.changes?.let { changes = it }
                delta.commit?.let {
                    commit.message = it.message
                    commit.author = it.author
                }
                delta.pullRequest?.let { pullRequest = mergePullRequest(pullRequest, it) }
                delta.review?.let { review = it }
            }

            is GitPushHook -> {
                delta.changes?.let { webhook.changes = it }
                delta.commit?.let { webhook.copy(commit = it, link = it.link) } ?: webhook
            }

            is GitTagHook -> webhook.apply {
                delta.tagDescription?.let { description = it }
            }

            is IssueHook -> webhook.apply {
                delta.defaultBranchCommit?.let { defaultBranchCommit = it }
            }

            is PullRequestCommentHook -> webhook.apply {
                delta.defaultBranchCommit?.let { defaultBranchCommit = it }
                delta.pullRequest?.let { detail ->
                    pullRequest = pullRequest?.let { mergePullRequest(it, detail) } ?: detail
                }
                // 评审评论自带评审信息, 只有PR评论才需要补充
                if (review == null) review = delta.review
            }

            is AbstractCommentHook -> webhook.apply {
                delta.defaultBranchCommit?.let { defaultBranchCommit = it }
            }

            is PullRequestReviewHook -> webhook.apply {
                delta.defaultBranchCommit?.let { defaultBranchCommit = it }
                delta.pullRequest?.let { detail ->
                    pullRequest = pullRequest?.let { mergePullRequest(it, detail) } ?: detail
                }
                delta.reviewTitle?.let { review.title = it }
                // 评审状态以事件为准, 只补充评审人
                delta.review?.reviewers?.let { review = review.copy(reviewers = it) }
            }

            else -> webhook
        }
    }

    private fun mergeRepository(webhook: Webhook, delta: WebhookDelta) {
        val repo = webhook.repository() as? GitScmServerRepository ?: return
        delta.defaultBranch?.let { repo.defaultBranch = it }
        delta.archived?.let { repo.archived = it }
        delta.httpUrl?.let { repo.httpUrl = it }
    }

    /**
     * 以API获取的PR详情为准, API不返回的仓库信息和合并信息保留webhook中的值
     */
    private fun mergePullRequest(origin: PullRequest, detail: PullRequest) = detail.copy(
        number = if (detail.number > 0) detail.number else origin.number,
        title = detail.title.ifBlank { origin.title },
        link = detail.link.ifBlank { origin.link },
        sha = origin.sha ?: detail.sha,
        ref = origin.ref ?: detail.ref,
        sourceRepo = origin.sourceRepo,
        targetRepo = origin.targetRepo,
        targetRef = mergeRef(origin.targetRef, detail.targetRef),
        sourceRef = mergeRef(origin.sourceRef, detail.sourceRef),
        mergeType = origin.mergeType ?: detail.mergeType,
        mergeCommitSha = origin.mergeCommitSha ?: detail.mergeCommitSha,
        author = detail.author ?: origin.author,
        created = detail.created ?: origin.created,
        updated = detail.updated ?: origin.updated,
        labels = detail.labels ?: origin.labels,
        description = detail.description ?: origin.description,
        milestone = detail.milestone ?: origin.milestone,
        baseCommit = detail.baseCommit ?: origin.baseCommit,
        assignee = detail.assignee ?: origin.assignee,
        sourceCommit = detail.sourceCommit ?: origin.sourceCommit,
        targetCommit = detail.targetCommit ?: origin.targetCommit,
        reviewers = detail.reviewers ?: origin.reviewers
    )

    private fun mergeRef(origin: Reference, detail: Reference) = Reference(
        name = detail.name.ifBlank { origin.name },
        sha = origin.sha.ifBlank { detail.sha },
        linkUrl = origin.linkUrl.ifBlank { detail.linkUrl },
        path = origin.path ?: detail.path
    )
}
