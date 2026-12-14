package com.tencent.devops.scm.api.pojo.webhook

import com.tencent.devops.scm.api.constant.WebhookOutputCode.BK_REPO_GIT_WEBHOOK_PUSH_OPERATION_KIND
import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.PullRequest
import com.tencent.devops.scm.api.pojo.repository.git.GitScmServerRepository
import com.tencent.devops.scm.api.pojo.webhook.git.CommitCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.GitPushHook
import com.tencent.devops.scm.api.pojo.webhook.git.GitTagHook
import com.tencent.devops.scm.api.pojo.webhook.git.IssueCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.IssueHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestReviewHook

/**
 * webhook增量请求
 *
 * 只包含获取增量信息需要的ID, 不包含完整的webhook, 用于减少服务间传输的数据量
 */
data class WebhookDeltaRequest(
    // 平台自己的事件类型
    val eventType: String? = null,
    // 系统事件类型
    val systemEventType: ScmEventType? = null,
    val action: EventAction? = null,
    // 服务端代码库信息, webhook中已有时可以减少接口调用
    val defaultBranch: String? = null,
    val archived: Boolean? = null,
    val httpUrl: String? = null,
    val webUrl: String? = null,
    // PR/MR
    val pullRequestId: Long? = null,
    val pullRequestNumber: Int? = null,
    val sourceBranch: String? = null,
    val targetBranch: String? = null,
    // 提交
    val before: String? = null,
    val after: String? = null,
    val commitSha: String? = null,
    val operationKind: String? = null,
    // webhook是否已经包含变更文件
    val hasChanges: Boolean = false,
    // webhook是否已经包含提交信息
    val hasCommitMessage: Boolean = false,
    // 评审
    val reviewId: Long? = null,
    // 标签
    val tagName: String? = null
) {
    companion object {
        fun from(webhook: Webhook): WebhookDeltaRequest {
            val repo = webhook.repository() as? GitScmServerRepository
            val request = WebhookDeltaRequest(
                eventType = webhook.eventType,
                systemEventType = webhook.systemEventType,
                defaultBranch = repo?.defaultBranch,
                archived = repo?.archived,
                httpUrl = repo?.httpUrl,
                webUrl = repo?.webUrl
            )
            return when (webhook) {
                is GitPushHook -> request.copy(
                    action = webhook.action,
                    before = webhook.before,
                    after = webhook.after,
                    commitSha = webhook.commit?.sha,
                    operationKind = webhook.extras[BK_REPO_GIT_WEBHOOK_PUSH_OPERATION_KIND] as? String,
                    hasChanges = webhook.changes.isNotEmpty(),
                    hasCommitMessage = webhook.commit?.message?.isNotBlank() == true
                )

                is GitTagHook -> request.copy(action = webhook.action, tagName = webhook.ref.name)

                is PullRequestHook -> request.withPullRequest(webhook.pullRequest).copy(
                    action = webhook.action,
                    commitSha = webhook.commit.sha,
                    hasChanges = webhook.changes.isNotEmpty(),
                    hasCommitMessage = webhook.commit.message.isNotBlank()
                )

                is IssueHook -> request.copy(action = webhook.action)

                is CommitCommentHook -> request.copy(action = webhook.action, commitSha = webhook.commit.sha)

                is IssueCommentHook -> request.copy(action = webhook.action)

                is PullRequestCommentHook -> request.withPullRequest(webhook.pullRequest).copy(
                    action = webhook.action
                )

                is PullRequestReviewHook -> request.withPullRequest(webhook.pullRequest).copy(
                    action = webhook.action,
                    reviewId = webhook.review.id
                )

                else -> request
            }
        }

        private fun WebhookDeltaRequest.withPullRequest(pullRequest: PullRequest?): WebhookDeltaRequest {
            pullRequest ?: return this
            return copy(
                pullRequestId = pullRequest.id,
                pullRequestNumber = pullRequest.number,
                sourceBranch = pullRequest.sourceRef.name,
                targetBranch = pullRequest.targetRef.name
            )
        }
    }
}
