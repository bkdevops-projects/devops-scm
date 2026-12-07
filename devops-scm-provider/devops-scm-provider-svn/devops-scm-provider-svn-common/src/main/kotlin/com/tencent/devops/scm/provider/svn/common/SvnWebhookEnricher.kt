package com.tencent.devops.scm.provider.svn.common

import com.tencent.devops.scm.api.WebhookEnricher
import com.tencent.devops.scm.api.pojo.repository.ScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest

open class SvnWebhookEnricher : WebhookEnricher {

    override fun enrich(repository: ScmProviderRepository, webhook: Webhook) = webhook

    override fun fetchDelta(repository: ScmProviderRepository, request: WebhookDeltaRequest) = WebhookDelta()

    override fun verifyAccess(repository: ScmProviderRepository, request: WebhookDeltaRequest) = Unit
}
