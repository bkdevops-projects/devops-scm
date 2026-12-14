package com.tencent.devops.scm.api.exception

/**
 * 认证失败异常（HTTP 401/403）
 * 用于处理以下情况：
 * 1. 无效的访问令牌
 * 2. 过期的访问凭证
 * 3. 未提供认证信息
 * 4. 权限范围不足
 *
 * statusCode 保留源端返回的状态码, 401表示凭证无效或过期, 403表示凭证有效但没有权限
 */
class UnAuthorizedScmApiException : ScmApiException {
    constructor(message: String?) : super(message, 401)

    constructor(message: String?, statusCode: Int) : super(message, statusCode)

    constructor(message: String?, cause: Throwable?) : super(message, cause)
}
