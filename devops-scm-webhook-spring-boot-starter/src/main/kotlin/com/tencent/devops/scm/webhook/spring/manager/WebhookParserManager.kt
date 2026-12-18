package com.tencent.devops.scm.webhook.spring.manager

import com.tencent.devops.scm.api.WebhookParser
import com.tencent.devops.scm.api.pojo.HookRequest
import com.tencent.devops.scm.api.pojo.webhook.Webhook

class WebhookParserManager(
    private val parserFactories: List<WebhookParserFactory>
) {

    fun supports(providerCode: String): Boolean = parserFactories.any { it.support(providerCode) }

    fun parser(providerCode: String): WebhookParser {
        return parserFactories.firstOrNull { it.support(providerCode) }?.parser()
            ?: throw UnsupportedOperationException("webhook parser is not supported for provider $providerCode")
    }

    fun parse(providerCode: String, request: HookRequest): Webhook? = parser(providerCode).parse(request)

    fun parse(providerCode: String, request: HookRequest, secretProvider: (String) -> String?): Webhook? =
        parser(providerCode).parse(request, secretProvider)

    fun verify(providerCode: String, request: HookRequest, secretToken: String?): Boolean =
        parser(providerCode).verify(request, secretToken)
}
