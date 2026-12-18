package com.tencent.devops.scm.api

import com.tencent.devops.scm.api.exception.WebhookVerifyException
import com.tencent.devops.scm.api.pojo.HookRequest
import com.tencent.devops.scm.api.pojo.webhook.Webhook

/**
 * Webhook解析器接口
 */
interface WebhookParser {
    /**
     * 解析webhook请求
     * @param request 请求对象
     * @return 解析后的webhook信息
     */
    fun parse(request: HookRequest): Webhook?

    /**
     * 各平台解析事件后按仓库标识获取密钥并校验，不支持的事件返回 null。
     * @throws WebhookVerifyException 必需的密钥缺失或校验失败
     */
    fun parse(request: HookRequest, secretProvider: (externalId: String) -> String?): Webhook?

    /**
     * 验证webhook合法性
     * @param request 请求体
     * @param secretToken 签名token
     * @return 验证结果
     */
    fun verify(request: HookRequest, secretToken: String?): Boolean
}
