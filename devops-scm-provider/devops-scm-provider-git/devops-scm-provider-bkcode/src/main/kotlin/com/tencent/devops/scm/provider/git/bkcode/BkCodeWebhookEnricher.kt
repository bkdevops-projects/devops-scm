package com.tencent.devops.scm.provider.git.bkcode

import com.tencent.devops.scm.api.WebhookEnricher
import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.repository.ScmProviderRepository
import com.tencent.devops.scm.api.pojo.repository.git.GitScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest
import com.tencent.devops.scm.sdk.bkcode.BkCodeApiException
import com.tencent.devops.scm.sdk.bkcode.BkCodeApiFactory
import com.tencent.devops.scm.sdk.bkcode.enums.BkCodeDiffFileRevRange
import com.tencent.devops.scm.sdk.bkcode.pojo.BkCodeRepositoryDetail
import org.slf4j.LoggerFactory

@SuppressWarnings("TooManyFunctions")
class BkCodeWebhookEnricher(private val apiFactory: BkCodeApiFactory) : WebhookEnricher {

    companion object {
        private val logger = LoggerFactory.getLogger(BkCodeApiException::class.java)
    }

    override fun fetchDelta(repository: ScmProviderRepository, request: WebhookDeltaRequest): WebhookDelta {
        val repo = repository as GitScmProviderRepository
        val delta = WebhookDelta()
        val project = fetchServerRepository(repo, delta)
        when (request.systemEventType) {
            ScmEventType.PULL_REQUEST -> fetchPullRequestDelta(repo, request, project, delta)
            ScmEventType.PUSH -> fetchPushDelta(repo, request, delta)
            ScmEventType.ISSUE -> fetchDefaultBranchCommit(repo, delta)
            ScmEventType.PULL_REQUEST_REVIEW -> fetchPullRequestReviewDelta(repo, request, project, delta)
            ScmEventType.ISSUE_COMMENT,
            ScmEventType.PULL_REQUEST_COMMENT -> fetchNoteDelta(repo, request, project, delta)
            ScmEventType.TAG -> request.tagName?.let { fetchTag(repo, it, delta) }
            else -> Unit
        }
        return delta
    }

    override fun verifyAccess(repository: ScmProviderRepository, request: WebhookDeltaRequest) {
        BkCodeApiTemplate.execute(repository, apiFactory) { repo, bkCodeApi ->
            bkCodeApi.projectApi.getProject(repo.projectIdOrPath)
            Unit
        }
    }

    private fun fetchServerRepository(repo: GitScmProviderRepository, delta: WebhookDelta): BkCodeRepositoryDetail {
        return BkCodeApiTemplate.execute(repo, apiFactory) { _, bkCodeApi ->
            bkCodeApi.projectApi.getProject(repo.projectIdOrPath).also { project ->
                delta.defaultBranch = project.defaultBranch
            }
        }
    }

    private fun fetchPullRequestDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        project: BkCodeRepositoryDetail,
        delta: WebhookDelta
    ) {
        val pullRequestNumber = request.pullRequestNumber ?: return
        BkCodeApiTemplate.execute(repository, apiFactory) { _, bkCodeApi ->
            val mergeRequest = bkCodeApi.mergeRequestApi.getMergeRequestByNumber(
                repository.projectIdOrPath,
                pullRequestNumber
            )
            // 对比MR变更信息
            val compare = bkCodeApi.commitApi.compare(
                repository.projectIdOrPath,
                mergeRequest.baseCommitId,
                mergeRequest.headCommitId,
                BkCodeDiffFileRevRange.DOUBLE_DOT,
                false
            )
            compare.diffFiles?.map {
                BkCodeObjectConverter.convertChange(it)
            }?.let {
                delta.changes = it
            }
            delta.pullRequest = BkCodeObjectConverter.convertPullRequest(mergeRequest, null, project)
        }
    }

    private fun fetchPushDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        if (request.action != EventAction.PUSH_FILE) return
        BkCodeApiTemplate.execute(repository, apiFactory) { _, bkCodeApi ->
            delta.changes = (bkCodeApi.commitApi.compare(
                repository.projectIdOrPath,
                request.before,
                request.after,
                BkCodeDiffFileRevRange.DOUBLE_DOT,
                false
            ).diffFiles ?: listOf()).map(BkCodeObjectConverter::convertChange)
        }
    }

    private fun fetchNoteDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        project: BkCodeRepositoryDetail,
        delta: WebhookDelta
    ) {
        fetchDefaultBranchCommit(repository, delta)
        val pullRequestId = request.pullRequestId
        if (request.systemEventType == ScmEventType.PULL_REQUEST_COMMENT && pullRequestId != null) {
            fetchPullRequest(repository, pullRequestId, project, delta)
        }
    }

    private fun fetchPullRequestReviewDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        project: BkCodeRepositoryDetail,
        delta: WebhookDelta
    ) {
        request.pullRequestId?.let { fetchPullRequest(repository, it, project, delta) }
        fetchDefaultBranchCommit(repository, delta)
    }

    private fun fetchPullRequest(
        repository: GitScmProviderRepository,
        pullRequestId: Long,
        project: BkCodeRepositoryDetail,
        delta: WebhookDelta
    ) {
        BkCodeApiTemplate.execute(repository, apiFactory) { _, bkCodeApi ->
            bkCodeApi.mergeRequestApi.getMergeRequestById(repository.projectIdOrPath, pullRequestId)?.let {
                delta.pullRequest = BkCodeObjectConverter.convertPullRequest(it, null, project)
            }
        }
    }

    private fun fetchDefaultBranchCommit(repository: GitScmProviderRepository, delta: WebhookDelta) {
        val defaultBranch = delta.defaultBranch ?: return
        BkCodeApiTemplate.execute(repository, apiFactory) { _, bkCodeApi ->
            bkCodeApi.commitApi.getCommit(repository.projectIdOrPath, defaultBranch)?.let {
                delta.defaultBranchCommit = BkCodeObjectConverter.convertCommit(it)
            }
        }
    }

    private fun fetchTag(repository: GitScmProviderRepository, tagName: String, delta: WebhookDelta) {
        BkCodeApiTemplate.execute(repository, apiFactory) { _, bkCodeApi ->
            bkCodeApi.tagApi.getTag(repository.projectIdOrPath, tagName)?.let {
                delta.tagDescription = it.desc ?: ""
            }
        }
    }
}
