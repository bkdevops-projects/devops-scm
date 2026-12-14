package com.tencent.devops.scm.provider.git.tgit

import com.tencent.devops.scm.api.pojo.HookRequest
import com.tencent.devops.scm.api.pojo.webhook.git.CommitCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.GitPushHook
import com.tencent.devops.scm.api.pojo.webhook.git.IssueCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestCommentHook
import com.tencent.devops.scm.api.pojo.webhook.git.PullRequestHook
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import java.io.File

class TGitWebhookParserTest {

    private val webhookParser = TGitWebhookParser()

    @Test
    fun testGitPushHook() {
        val filePath = this::class.java.classLoader.getResource("tgit_push_event.json")?.file
            ?: throw IllegalStateException("资源文件未找到")
        val payload = File(filePath).readText(Charsets.UTF_8)

        val headers = mapOf(
            "X-Event" to "Push Hook",
            "X-Event-Type" to "git_push",
            "X-Source-Type" to "Project"
        )


        val request = HookRequest(
            headers = headers,
            body = payload
        )

        val webhook = webhookParser.parse(request) as GitPushHook
        assertPushFields(webhook)

        Assertions.assertEquals(
            "git@git.code.tencent.com:mingshewhe/webhook_test3.git",
            webhook.repository().sshUrl
        )
        Assertions.assertEquals(
            "https://git.code.tencent.com/mingshewhe/webhook_test3",
            webhook.repository().webUrl
        )

        Assertions.assertEquals(
            "b8bb3fccda519efb57d2ffab7e7771983e8ef02f",
            webhook.commit?.sha
        )
        Assertions.assertEquals(
            "提交测试2",
            webhook.commit?.message
        )
        Assertions.assertEquals(
            "https://git.code.tencent.com/mingshewhe/webhook_test3/commit/b8bb3fccda519efb57d2ffab7e7771983e8ef02f",
            webhook.commit?.link
        )
        Assertions.assertEquals(
            "mingshewhe",
            webhook.commit?.author?.name
        )
        Assertions.assertEquals(
            "wx_a56dc86ef0f74feda385d4818e7c5cda@git.code.tencent.com",
            webhook.commit?.author?.email
        )
    }

    private fun assertPushFields(webhook: GitPushHook) {
        Assertions.assertEquals("mingshewhe", webhook.sender.username)
        Assertions.assertEquals("45a21e3370488d9e59215f64654ba96bbb5d1da9", webhook.before)
        Assertions.assertEquals("b8bb3fccda519efb57d2ffab7e7771983e8ef02f", webhook.after)
        Assertions.assertEquals("master", webhook.ref)
        Assertions.assertEquals("130762", webhook.repo.id.toString())
        Assertions.assertEquals("https://git.code.tencent.com/mingshewhe/webhook_test3.git", webhook.repo.httpUrl)
    }

    @Test
    fun testGitPullRequestHook() {
        val filePath = this::class.java.classLoader.getResource("tgit_mr_event.json")?.file
            ?: throw IllegalStateException("资源文件未找到")
        val payload = File(filePath).readText(Charsets.UTF_8)

        val headers = mapOf(
            "X-Event" to "Merge Request Hook",
            "X-Event-Type" to "merge_request",
            "X-Source-Type" to "Project"
        )

        val request = HookRequest(
            headers = headers,
            body = payload
        )

        val webhook = webhookParser.parse(request) as PullRequestHook
        println(webhook)
    }

    @Test
    fun commitNote() {
        val eventFiles = mapOf(
            "tgit_commit_note_event.json" to CommitCommentHook::class,
            "tgit_review_note_event.json" to PullRequestCommentHook::class,
            "tgit_issue_note_event.json" to IssueCommentHook::class
        )

        val headers = mapOf(
            "X-Event" to "Note Hook",
            "X-Event-Type" to "note",
            "X-Source-Type" to "Project"
        )
        eventFiles.forEach {(fileName, cls) ->
            val filePath = this::class.java.classLoader.getResource(fileName)?.file
                ?: throw IllegalStateException("资源文件[$fileName]未找到")
            val payload = File(filePath).readText(Charsets.UTF_8)

            val request = HookRequest(
                headers = headers,
                body = payload
            )
            println("========================================================================")
            val webhook = cls.java.cast(webhookParser.parse(request))
            webhook.extras.forEach { t, u ->
                println("${cls.java.simpleName}|$t=$u")
            }
        }
    }
}
