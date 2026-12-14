package com.tencent.devops.scm.provider.git.gitlab

import com.tencent.devops.scm.api.constant.WebhookOutputCode.BK_REPO_GIT_MANUAL_UNLOCK
import com.tencent.devops.scm.api.constant.WebhookOutputCode.BK_REPO_GIT_WEBHOOK_MR_ACTION
import com.tencent.devops.scm.api.constant.WebhookOutputCode.PIPELINE_GIT_ACTION

/**
 * gitlab平台特有的变量, 通用的事件变量由调用方根据webhook生成
 */
object GitlabObjectToMapConverter {
    fun convertPullRequest(action: String, gitAction: String): MutableMap<String, Any> = mutableMapOf(
        BK_REPO_GIT_WEBHOOK_MR_ACTION to action,
        PIPELINE_GIT_ACTION to gitAction,
        BK_REPO_GIT_MANUAL_UNLOCK to false
    )

    fun convertNote(): MutableMap<String, Any> = mutableMapOf(
        BK_REPO_GIT_MANUAL_UNLOCK to false
    )
}
