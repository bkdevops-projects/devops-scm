package com.tencent.devops.scm.webhook.spring.manager

import com.tencent.devops.scm.api.WebhookParser
import com.tencent.devops.scm.api.enums.ScmProviderCodes

class DefaultWebhookParserFactory(
    private val providerCode: ScmProviderCodes,
    private val parser: WebhookParser
) : WebhookParserFactory {

    override fun support(providerCode: String): Boolean = this.providerCode.name == providerCode

    override fun parser(): WebhookParser = parser
}
