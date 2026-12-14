package com.tencent.devops.scm.provider.git.gitlab

import com.tencent.devops.scm.api.WebhookEnricher
import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.repository.ScmProviderRepository
import com.tencent.devops.scm.api.pojo.repository.git.GitScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest
import com.tencent.devops.scm.sdk.gitlab.GitlabApiFactory

@Suppress("TooManyFunctions")
class GitlabWebhookEnricher(private val apiFactory: GitlabApiFactory) : WebhookEnricher {
    override fun fetchDelta(repository: ScmProviderRepository, request: WebhookDeltaRequest): WebhookDelta {
        require(repository is GitScmProviderRepository) { "GitLab requires GitScmProviderRepository" }
        val delta = WebhookDelta()
        fetchRepository(repository, request, delta)
        when (request.systemEventType) {
            ScmEventType.PULL_REQUEST -> fetchPullRequest(repository, request, delta)
            ScmEventType.PUSH -> fetchPush(repository, request, delta)
            ScmEventType.ISSUE -> fetchDefaultBranchCommit(repository, request, delta)
            ScmEventType.COMMIT_COMMENT,
            ScmEventType.ISSUE_COMMENT,
            ScmEventType.PULL_REQUEST_COMMENT -> fetchComment(repository, request, delta)
            ScmEventType.TAG -> fetchTag(repository, request, delta)
            else -> Unit
        }
        return delta
    }

    override fun verifyAccess(repository: ScmProviderRepository, request: WebhookDeltaRequest) {
        require(repository is GitScmProviderRepository) { "GitLab requires GitScmProviderRepository" }
        GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
            api.projectsApi.getProject(repo.projectIdOrPath)
            Unit
        }
    }

    private fun fetchRepository(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        if (request.defaultBranch != null && !request.httpUrl.isNullOrBlank() && request.archived != null) {
            return
        }
        GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
            val project = api.projectsApi.getProject(repo.projectIdOrPath)
            delta.defaultBranch = project.defaultBranch
            delta.archived = project.archived
            if (request.httpUrl.isNullOrBlank()) delta.httpUrl = project.httpUrlToRepo.orEmpty()
        }
    }

    private fun fetchPullRequest(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        val pullRequestNumber = request.pullRequestNumber ?: return
        GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
            val mr = api.mergeRequestsApi.getMergeRequestChanges(
                repo.projectIdOrPath,
                pullRequestNumber.toLong()
            )
            check(mr.overflow != true) {
                "GitLab merge request changes overflow; complete changes are unavailable"
            }
            if (!request.hasChanges) {
                delta.changes = mr.changes.orEmpty().map(GitlabObjectConverter::convertChange)
            }
            // 仓库信息以webhook为准
            delta.pullRequest = GitlabObjectConverter.convertPullRequest(mr, null, null)
        }
    }

    private fun fetchPush(repository: GitScmProviderRepository, request: WebhookDeltaRequest, delta: WebhookDelta) {
        if (!needsPushApi(request)) return
        val needsCommit = !request.hasCommitMessage
        val needsChanges = needsPushChanges(request)

        GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
            if (needsChanges) {
                val compare = api.commitsApi.compare(repo.projectIdOrPath, request.before, request.after, true)
                check(!compare.isCompareTimeout) {
                    "GitLab commit comparison timed out; complete changes are unavailable"
                }
                delta.changes = compare.diffs.orEmpty().map(GitlabObjectConverter::convertChange)
            }

            if (needsCommit) {
                val commit = api.commitsApi.getCommit(repo.projectIdOrPath, request.after)
                delta.commit = GitlabObjectConverter.convertCommit(commit)
            }
        }
    }

    private fun fetchComment(repository: GitScmProviderRepository, request: WebhookDeltaRequest, delta: WebhookDelta) {
        fetchDefaultBranchCommit(repository, request, delta)
        val pullRequestNumber = request.pullRequestNumber
        if (request.systemEventType == ScmEventType.PULL_REQUEST_COMMENT &&
            pullRequestNumber != null &&
            pullRequestNumber > 0
        ) {
            GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
                val mr = api.mergeRequestsApi.getMergeRequest(repo.projectIdOrPath, pullRequestNumber.toLong())
                delta.pullRequest = GitlabObjectConverter.convertPullRequest(mr, null, null)
            }
        }
    }

    private fun fetchTag(repository: GitScmProviderRepository, request: WebhookDeltaRequest, delta: WebhookDelta) {
        if (request.action == EventAction.DELETE) return
        val tagName = request.tagName ?: return
        GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
            val tag = api.tagsApi.getTag(repo.projectIdOrPath, tagName)
            delta.tagDescription = tag.message.orEmpty()
        }
    }

    private fun fetchDefaultBranchCommit(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        val defaultBranch = (delta.defaultBranch ?: request.defaultBranch) ?: return
        GitlabApiTemplate.execute(repository, apiFactory) { repo, api ->
            val commit = api.commitsApi.getCommit(repo.projectIdOrPath, defaultBranch)
            delta.defaultBranchCommit = GitlabObjectConverter.convertCommit(commit)
        }
    }

    private fun needsPushApi(request: WebhookDeltaRequest): Boolean {
        if (request.action == EventAction.DELETE || request.after == ZERO_SHA) return false
        return !request.hasCommitMessage || needsPushChanges(request)
    }

    // Commit entries are a useful fallback, but GitLab may truncate them. Compare the full range when authorized.
    private fun needsPushChanges(request: WebhookDeltaRequest) =
        request.action == EventAction.PUSH_FILE && request.before != ZERO_SHA

    companion object {
        private const val ZERO_SHA = "0000000000000000000000000000000000000000"
    }
}
