package com.tencent.devops.scm.provider.git.tgit

import com.tencent.devops.scm.api.enums.ScmEventType
import com.tencent.devops.scm.api.exception.UnAuthorizedScmApiException
import com.tencent.devops.scm.api.pojo.HookRequest
import com.tencent.devops.scm.api.pojo.auth.PersonalAccessTokenScmAuth
import com.tencent.devops.scm.api.pojo.repository.git.GitScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest
import com.tencent.devops.scm.api.pojo.webhook.git.GitPushHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestHook
import com.tencent.devops.scm.sdk.tgit.TGitApi
import com.tencent.devops.scm.sdk.tgit.TGitApiException
import com.tencent.devops.scm.sdk.tgit.TGitApiFactory
import com.tencent.devops.scm.sdk.tgit.TGitCommitsApi
import com.tencent.devops.scm.sdk.tgit.TGitMergeRequestApi
import com.tencent.devops.scm.sdk.tgit.TGitProjectApi
import com.tencent.devops.scm.sdk.tgit.TGitRepositoryFileApi
import com.tencent.devops.scm.sdk.tgit.TGitReviewApi
import com.tencent.devops.scm.sdk.tgit.pojo.TGitAuthor
import com.tencent.devops.scm.sdk.tgit.pojo.TGitMergeRequest
import com.tencent.devops.scm.sdk.tgit.pojo.TGitProject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.Mockito.`when`
import java.util.Date

class TGitWebhookEnricherTest {
    private val parser = TGitWebhookParser()
    private val repository = GitScmProviderRepository(
        projectIdOrPath = "mingshewhe/webhook_test3",
        auth = PersonalAccessTokenScmAuth("token")
    )

    @Test
    fun `fetches pull request delta without mutating webhook`() {
        val mocks = apiMocks()
        val hook = parseFixture("tgit_mr_event.json", "Merge Request Hook", "merge_request") as PullRequestHook
        `when`(mocks.mergeRequests.getMergeRequestById(repository.projectIdOrPath, hook.pullRequest.id))
            .thenReturn(
                TGitMergeRequest().apply {
                    id = hook.pullRequest.id
                    iid = hook.pullRequest.number
                    title = "MR from API"
                    sourceBranch = hook.pullRequest.sourceRef.name
                    targetBranch = hook.pullRequest.targetRef.name
                    sourceProjectId = hook.pullRequest.sourceRepo.id
                    targetProjectId = hook.pullRequest.targetRepo.id
                    author = TGitAuthor().apply {
                        id = 1L
                        username = "dev"
                        name = "dev"
                        email = "dev@example.com"
                    }
                    createdAt = Date(0)
                    updatedAt = Date(1000)
                }
            )
        val originalTitle = hook.pullRequest.title

        val request = WebhookDeltaRequest.from(hook)
        val delta = TGitWebhookEnricher(mocks.factory).fetchDelta(repository, request)

        assertEquals(ScmEventType.PULL_REQUEST, request.systemEventType)
        assertEquals("MERGE_REQUEST", request.eventType)
        assertEquals(hook.pullRequest.id, request.pullRequestId)
        assertEquals("master", delta.defaultBranch)
        assertEquals("MR from API", delta.pullRequest?.title)
        assertEquals(originalTitle, hook.pullRequest.title)
        verify(mocks.mergeRequests).getMergeRequestChanges(repository.projectIdOrPath, hook.pullRequest.id)
    }

    @Test
    fun `verifies access by fetching project only`() {
        val mocks = apiMocks()
        val hook = parseFixture("tgit_mr_event.json", "Merge Request Hook", "merge_request") as PullRequestHook

        TGitWebhookEnricher(mocks.factory).verifyAccess(repository, WebhookDeltaRequest.from(hook))

        verify(mocks.projects).getProject(repository.projectIdOrPath)
        verifyNoMoreInteractions(mocks.projects)
        verifyNoInteractions(mocks.mergeRequests, mocks.commits, mocks.reviews)
    }

    @Test
    fun `fast forward push only fetches repository info`() {
        val mocks = apiMocks()
        val hook = parseFixture("tgit_push_event.json", "Push Hook", "git_push") as GitPushHook

        val delta = TGitWebhookEnricher(mocks.factory).fetchDelta(repository, WebhookDeltaRequest.from(hook))

        assertEquals("master", delta.defaultBranch)
        assertNull(delta.changes)
        assertTrue(delta.extras.isEmpty())
        verifyNoInteractions(mocks.files)
    }

    @Test
    fun `verify access rejects unauthorized credentials`() {
        val mocks = apiMocks()
        val hook = parseFixture("tgit_mr_event.json", "Merge Request Hook", "merge_request") as PullRequestHook
        `when`(mocks.projects.getProject(repository.projectIdOrPath))
            .thenThrow(TGitApiException(401, "unauthorized"))

        val exception = assertThrows(UnAuthorizedScmApiException::class.java) {
            TGitWebhookEnricher(mocks.factory).verifyAccess(repository, WebhookDeltaRequest.from(hook))
        }
        assertEquals(401, exception.statusCode)
    }

    private fun apiMocks(): ApiMocks {
        val factory = mock(TGitApiFactory::class.java)
        val api = mock(TGitApi::class.java)
        val projects = mock(TGitProjectApi::class.java)
        val commits = mock(TGitCommitsApi::class.java)
        val mergeRequests = mock(TGitMergeRequestApi::class.java)
        val reviews = mock(TGitReviewApi::class.java)
        val files = mock(TGitRepositoryFileApi::class.java)
        `when`(factory.fromAuthProvider(any())).thenReturn(api)
        `when`(api.projectApi).thenReturn(projects)
        `when`(api.commitsApi).thenReturn(commits)
        `when`(api.mergeRequestApi).thenReturn(mergeRequests)
        `when`(api.reviewApi).thenReturn(reviews)
        `when`(api.repositoryFileApi).thenReturn(files)
        `when`(projects.getProject(repository.projectIdOrPath)).thenReturn(
            TGitProject().apply {
                name = "webhook_test3"
                defaultBranch = "master"
                archived = false
                httpsUrlToRepo = "https://git.example.com/mingshewhe/webhook_test3.git"
                sshUrlToRepo = "git@git.example.com:mingshewhe/webhook_test3.git"
                webUrl = "https://git.example.com/mingshewhe/webhook_test3"
            }
        )
        return ApiMocks(factory, projects, commits, mergeRequests, reviews, files)
    }

    private fun parseFixture(name: String, event: String, eventType: String) = parser.parse(
        HookRequest(
            mapOf("X-Event" to event, "X-Event-Type" to eventType, "X-Source-Type" to "Project"),
            requireNotNull(javaClass.classLoader.getResource(name)).readText()
        )
    )

    private data class ApiMocks(
        val factory: TGitApiFactory,
        val projects: TGitProjectApi,
        val commits: TGitCommitsApi,
        val mergeRequests: TGitMergeRequestApi,
        val reviews: TGitReviewApi,
        val files: TGitRepositoryFileApi
    )
}
