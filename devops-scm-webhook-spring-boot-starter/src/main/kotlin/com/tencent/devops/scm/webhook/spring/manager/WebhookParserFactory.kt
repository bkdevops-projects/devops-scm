package com.tencent.devops.scm.webhook.spring.manager

import com.tencent.devops.scm.api.WebhookParser

interface WebhookParserFactory {

    /**
     * 判断是否支持该源码提供者
     *
     * @param providerCode 源码提供者编码, ScmProviderCodes的name
     * @return 是否支持
     */
    fun support(providerCode: String): Boolean

    /**
     * 获取webhook解析器
     *
     * @return webhook解析器
     */
    fun parser(): WebhookParser
}
