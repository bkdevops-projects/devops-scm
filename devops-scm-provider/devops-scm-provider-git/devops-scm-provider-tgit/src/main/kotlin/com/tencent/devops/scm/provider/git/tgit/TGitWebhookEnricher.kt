package com.tencent.devops.scm.provider.git.tgit

import com.tencent.devops.scm.api.WebhookEnricher
import com.tencent.devops.scm.api.constant.WebhookOutputCode.PIPELINE_GIT_MR_TAPD_ISSUES
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.repository.ScmProviderRepository
import com.tencent.devops.scm.api.pojo.repository.git.GitScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest
import com.tencent.devops.scm.sdk.tgit.TGitApiException
import com.tencent.devops.scm.sdk.tgit.TGitApiFactory
import com.tencent.devops.scm.sdk.tgit.enums.TGitPushOperationKind.UPDATE_NONFASTFORWORD
import com.tencent.devops.scm.sdk.tgit.enums.TGitTapdWorkType
import com.tencent.devops.scm.sdk.tgit.pojo.TGitProject
import org.slf4j.LoggerFactory

@SuppressWarnings("TooManyFunctions")
class TGitWebhookEnricher(private val apiFactory: TGitApiFactory) : WebhookEnricher {

    companion object {
        private val logger = LoggerFactory.getLogger(TGitApiException::class.java)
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
            ScmEventType.COMMIT_COMMENT,
            ScmEventType.ISSUE_COMMENT,
            ScmEventType.PULL_REQUEST_COMMENT -> fetchNoteDelta(repo, request, project, delta)
            ScmEventType.TAG -> request.tagName?.let { fetchTag(repo, it, delta) }
            else -> Unit
        }
        return delta
    }

    override fun verifyAccess(repository: ScmProviderRepository, request: WebhookDeltaRequest) {
        TGitApiTemplate.execute(repository, apiFactory) { repo, tGitApi ->
            tGitApi.projectApi.getProject(repo.projectIdOrPath)
            Unit
        }
    }

    private fun fetchServerRepository(repo: GitScmProviderRepository, delta: WebhookDelta): TGitProject {
        return TGitApiTemplate.execute(repo, apiFactory) { _, tGitApi ->
            tGitApi.projectApi.getProject(repo.projectIdOrPath).also { project ->
                delta.defaultBranch = project.defaultBranch
                delta.archived = project.archived
            }
        }
    }

    private fun fetchPullRequestDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        project: TGitProject,
        delta: WebhookDelta
    ) {
        val pullRequestId = request.pullRequestId ?: return
        TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
            val mergeRequest = tGitApi.mergeRequestApi
                    .getMergeRequestChanges(
                        repository.projectIdOrPath,
                        pullRequestId
                    )

            mergeRequest?.let {
                delta.changes = it.files?.map(TGitObjectConverter::convertChange) ?: listOf()
            }
        }
        fetchPullRequest(repository, pullRequestId, project, delta)
    }

    private fun fetchPushDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        if (UPDATE_NONFASTFORWORD.value != request.operationKind) return
        TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
            delta.changes = (tGitApi.repositoryFileApi.getFileChange(
                repository.projectIdOrPath,
                request.after,
                request.before,
                false,
                false,
                1,
                1000
            ) ?: listOf()).map(TGitObjectConverter::convertChange)
        }
    }

    private fun fetchNoteDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        project: TGitProject,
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
        project: TGitProject,
        delta: WebhookDelta
    ) {
        val pullRequestId = request.pullRequestId
        val reviewId = request.reviewId

        if (pullRequestId != null) {
            fetchPullRequest(repository, pullRequestId, project, delta)
        } else if (reviewId != null) {
            TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
                val commitReview = tGitApi.reviewApi.getCommitReview(
                    repository.projectIdOrPath,
                    reviewId
                )
                delta.reviewTitle = commitReview.title ?: ""
            }
        }
        fetchDefaultBranchCommit(repository, delta)
    }

    /**
     * 获取完整的MR及其评审信息
     */
    private fun fetchPullRequest(
        repository: GitScmProviderRepository,
        pullRequestId: Long,
        project: TGitProject,
        delta: WebhookDelta
    ) {
        TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
            val projectId = repository.projectIdOrPath
            val mergeRequest = tGitApi.mergeRequestApi.getMergeRequestById(projectId, pullRequestId)
            val review = tGitApi.reviewApi.getMergeRequestReview(projectId, pullRequestId)
            delta.review = review?.let { TGitObjectConverter.convertReview(it) }
            // 源仓库信息以webhook为准, 不需要额外查询fork仓库
            delta.pullRequest = mergeRequest?.let {
                TGitObjectConverter.convertPullRequest(it, null, project).copy(reviewers = delta.review?.reviewers)
            }
        }
    }

    private fun fetchDefaultBranchCommit(repository: GitScmProviderRepository, delta: WebhookDelta) {
        val defaultBranch = delta.defaultBranch ?: return
        TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
            tGitApi.commitsApi.getCommit(repository.projectIdOrPath, defaultBranch)?.let {
                delta.defaultBranchCommit = TGitObjectConverter.convertCommit(it)
            }
        }
    }

    private fun fillTapdWorkItemsVar(
        repository: GitScmProviderRepository,
        type: TGitTapdWorkType,
        iid: Long
    ): Map<String, String> {
        val extra = mutableMapOf<String, String>()
        TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
            val tapdWorkItems = tGitApi.projectApi.getTapdWrorkItems(
                repository.projectIdOrPath,
                type,
                iid,
                1,
                100
            )
            val tapdIds = tapdWorkItems?.joinToString(separator = ",") { it.tapdId.toString() }

            if (!tapdIds.isNullOrBlank() && type == TGitTapdWorkType.MR) {
                extra[PIPELINE_GIT_MR_TAPD_ISSUES] = tapdIds
            }
        }
        return extra
    }

    private fun fetchTag(repository: GitScmProviderRepository, tagName: String, delta: WebhookDelta) {
        TGitApiTemplate.execute(repository, apiFactory) { _, tGitApi ->
            val tag = tGitApi.tagsApi.getTag(
                repository.projectIdOrPath,
                tagName
            )
            tag?.let {
                delta.tagDescription = it.description ?: ""
            }
        }
    }
}
