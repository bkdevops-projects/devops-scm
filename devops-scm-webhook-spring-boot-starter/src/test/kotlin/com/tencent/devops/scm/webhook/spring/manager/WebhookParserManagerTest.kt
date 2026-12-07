package com.tencent.devops.scm.webhook.spring.manager

import com.tencent.devops.scm.api.enums.ScmProviderCodes
import com.tencent.devops.scm.api.pojo.HookRequest
import com.tencent.devops.scm.provider.git.tgit.TGitWebhookParser
import com.tencent.devops.scm.webhook.spring.config.ScmWebhookConfiguration
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WebhookParserManagerTest {
    private val manager = with(ScmWebhookConfiguration()) {
        webhookParserManager(
            listOf(
                tGitWebhookParserFactory(),
                tSvnWebhookParserFactory(),
                giteeWebhookParserFactory(),
                gitlabWebhookParserFactory(),
                bkCodeWebhookParserFactory()
            )
        )
    }

    @Test
    fun `finds parser by provider code name`() {
        assertTrue(manager.parser(ScmProviderCodes.TGIT.name) is TGitWebhookParser)
    }

    @Test
    fun `supports all built-in webhook providers`() {
        ScmProviderCodes.values().filter { it != ScmProviderCodes.GITHUB }.forEach {
            assertTrue(manager.supports(it.name), "provider ${it.name} should be supported")
        }
        assertFalse(manager.supports(ScmProviderCodes.GITHUB.name))
        assertFalse(manager.supports(ScmProviderCodes.TGIT.value))
    }

    @Test
    fun `rejects unsupported provider`() {
        assertThrows(UnsupportedOperationException::class.java) {
            manager.parse(ScmProviderCodes.GITHUB.name, HookRequest(emptyMap(), "{}"))
        }
    }
}
