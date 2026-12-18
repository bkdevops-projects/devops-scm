package com.tencent.devops.scm.spring.properties

import com.tencent.devops.scm.api.enums.WebhookSecretType

/**
 * webhook 属性
 */
data class WebhookProperties(
    // webhook 鉴权类型
    var secretType: WebhookSecretType? = null,
    // APP 模式由代码源管理的密文，解析器通过 secretProvider 获取解密结果。
    var encryptedSecret: String? = null
)