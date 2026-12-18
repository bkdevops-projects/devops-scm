package com.tencent.devops.scm.provider.svn.tsvn

import com.tencent.devops.scm.api.WebhookParser
import com.tencent.devops.scm.api.exception.WebhookVerifyException
import com.tencent.devops.scm.api.pojo.HookRequest
import com.tencent.devops.scm.api.pojo.User
import com.tencent.devops.scm.api.pojo.webhook.Webhook
import com.tencent.devops.scm.api.pojo.webhook.svn.PostCommitHook
import com.tencent.devops.scm.api.util.SvnUtils
import com.tencent.devops.scm.provider.svn.tsvn.enums.TSvnEventType
import com.tencent.devops.scm.sdk.common.util.ScmJsonUtil
import com.tencent.devops.scm.sdk.tsvn.TSvnConstants.HOOK_SOURCE_TYPE
import com.tencent.devops.scm.sdk.tsvn.TSvnConstants.TEST_HOOK_SOURCE_TYPE_VALUE
import com.tencent.devops.scm.sdk.tsvn.pojo.TSvnPostCommitEvent
import org.slf4j.LoggerFactory
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

class TSvnWebhookParser : WebhookParser {

    companion object {
        private val logger = LoggerFactory.getLogger(TSvnWebhookParser::class.java)
    }

    override fun parse(request: HookRequest): PostCommitHook? {
        val skipCi = skipCi(request)
        return when (request.headerValue("X-Event")) {
            "Svn Post Commit" -> parsePostCommitHook(request.body, skipCi)
            else -> null
        }
    }

    override fun parse(request: HookRequest, secretProvider: (String) -> String?): Webhook? {
        val webhook = parse(request) ?: return null
        val secret = secretProvider(SvnUtils.getSvnProjectName(webhook.repo.httpUrl))
        if (secret.isNullOrBlank()) throw WebhookVerifyException("Webhook secret is missing")
        if (!verify(request, secret)) throw WebhookVerifyException("Webhook token verification failed")
        return webhook
    }

    override fun verify(request: HookRequest, secretToken: String?): Boolean {
        if (secretToken.isNullOrEmpty()) return true
        val supplied = request.headerValue("X-Token") ?: return false
        return MessageDigest.isEqual(
            secretToken.toByteArray(StandardCharsets.UTF_8),
            supplied.toByteArray(StandardCharsets.UTF_8)
        )
    }

    private fun parsePostCommitHook(body: String, skipCi: Boolean): PostCommitHook {
        val src = ScmJsonUtil.fromJson(body, TSvnPostCommitEvent::class.java)
        return with(src) {
            PostCommitHook(
                repo = TSvnObjectConverter.convertRepository(repository, projectId, repName),
                revision = revision,
                message = message,
                changes = files?.map { TSvnObjectConverter.convertChange(it) }?: listOf(),
                commitTime = commitTime,
                sender = User(
                    id = userId,
                    name = userName,
                    email = userEmail,
                    username = userName
                ),
                eventType = TSvnEventType.POST_COMMIT.name,
                skipCi = skipCi
            )
        }
    }

    /**
     * 测试hook无需触发CI
     */
    private fun skipCi(request: HookRequest): Boolean {
        return TEST_HOOK_SOURCE_TYPE_VALUE == request.headerValue(HOOK_SOURCE_TYPE)
    }
}
