package com.tencent.devops.scm.api

import com.tencent.devops.scm.api.exception.UnAuthorizedScmApiException
import com.tencent.devops.scm.api.pojo.repository.ScmProviderRepository
import com.tencent.devops.scm.api.pojo.webhook.Webhook
import com.tencent.devops.scm.api.pojo.webhook.WebhookDelta
import com.tencent.devops.scm.api.pojo.webhook.WebhookDeltaRequest
import com.tencent.devops.scm.api.util.WebhookDeltaMerger

/**
 * Webhook增强器接口
 */
interface WebhookEnricher {
    /**
     * 通过调用API接口补充webhook信息
     * @param repository 代码库信息
     * @param webhook WebhookService.parse解析的对象
     * @return 增强后的webhook信息
     * @throws UnAuthorizedScmApiException 当授权信息失效或没有权限时抛出
     */
    @Throws(UnAuthorizedScmApiException::class)
    fun enrich(repository: ScmProviderRepository, webhook: Webhook): Webhook =
        WebhookDeltaMerger.merge(webhook, fetchDelta(repository, WebhookDeltaRequest.from(webhook)))

    /**
     * 通过调用API接口获取webhook增量信息
     * @param repository 代码库信息
     * @param request 增量请求, 通过WebhookDeltaRequest.from(webhook)生成
     * @return 增量信息, 通过WebhookDeltaMerger.merge与webhook合并
     * @throws UnAuthorizedScmApiException 当授权信息失效或没有权限时抛出
     */
    @Throws(UnAuthorizedScmApiException::class)
    fun fetchDelta(repository: ScmProviderRepository, request: WebhookDeltaRequest): WebhookDelta {
        throw UnsupportedOperationException("webhook delta is not supported")
    }

    /**
     * 校验代码库授权能否访问代码库项目信息, 不获取增量信息
     * @param repository 代码库信息
     * @param request 增量请求
     * @throws UnAuthorizedScmApiException 当授权信息失效或没有权限时抛出
     */
    @Throws(UnAuthorizedScmApiException::class)
    fun verifyAccess(repository: ScmProviderRepository, request: WebhookDeltaRequest) {
        throw UnsupportedOperationException("webhook access verification is not supported")
    }
}
