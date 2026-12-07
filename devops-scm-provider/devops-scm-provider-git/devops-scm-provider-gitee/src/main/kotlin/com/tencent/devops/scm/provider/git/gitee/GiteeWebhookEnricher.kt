package com.tencent.devops.scm.provider.git.gitee

import com.tencent.devops.scm.api.WebhookEnricher
import com.tencent.devops.scm.api.enums.EventAction
import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.pojo.Commit
import com.tencent.devops.scm.api.pojo.repository.ScmProviderRepository
import com.tencent.devops.scm.api.pojo.repository.git.GitScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest
import com.tencent.devops.scm.sdk.gitee.GiteeApiFactory

class GiteeWebhookEnricher(private val apiFactory: GiteeApiFactory) : WebhookEnricher {

    override fun fetchDelta(repository: ScmProviderRepository, request: WebhookDeltaRequest): WebhookDelta {
        val repo = repository as GitScmProviderRepository
        val delta = WebhookDelta()
        when (request.systemEventType) {
            ScmEventType.PULL_REQUEST -> fetchPullRequestDelta(repo, request, delta)
            ScmEventType.PUSH -> fetchPushDelta(repo, request, delta)
            else -> Unit
        }
        return delta
    }

    override fun verifyAccess(repository: ScmProviderRepository, request: WebhookDeltaRequest) {
        GiteeApiTemplate.execute(repository as GitScmProviderRepository, apiFactory) { repo, giteeApi ->
            giteeApi.projectApi.getProject(repo.projectIdOrPath)
            Unit
        }
    }

    private fun fetchPushDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        if (request.action == EventAction.PUSH_FILE) {
            GiteeApiTemplate.execute(repository, apiFactory) { _, giteeApi ->
                val commitCompare = giteeApi.fileApi.commitCompare(
                    repository.projectIdOrPath,
                    request.before,
                    request.after,
                    false
                )
                delta.changes = GiteeObjectConverter.convertCompare(commitCompare)
            }
        }
    }

    private fun fetchPullRequestDelta(
        repository: GitScmProviderRepository,
        request: WebhookDeltaRequest,
        delta: WebhookDelta
    ) {
        val pullRequestNumber = request.pullRequestNumber ?: return
        GiteeApiTemplate.execute(repository, apiFactory) { _, giteeApi ->
            // 填充文件变更列表
            val pullRequestDiffs = giteeApi.pullRequestApi.listChanges(
                repository.projectIdOrPath,
                pullRequestNumber.toLong()
            )
            delta.changes = pullRequestDiffs.map { GiteeObjectConverter.convertChange(it) }

            // 填充最后提交信息
            request.commitSha?.let { sha ->
                val commit = giteeApi.commitApi.getCommit(
                    repository.projectIdOrPath,
                    sha
                )
                delta.commit = Commit(
                    sha = sha,
                    message = commit.commit?.message ?: "",
                    author = GiteeObjectConverter.convertSignature(commit.author)
                )
            }

            giteeApi.pullRequestApi.getPullRequest(
                repository.projectIdOrPath,
                pullRequestNumber.toLong()
            )?.let {
                delta.pullRequest = GiteeObjectConverter.convertPullRequest(it)
            }
        }
    }
}
