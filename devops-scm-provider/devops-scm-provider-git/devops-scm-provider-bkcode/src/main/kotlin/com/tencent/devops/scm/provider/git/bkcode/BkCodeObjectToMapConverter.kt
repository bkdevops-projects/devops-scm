package com.tencent.devops.scm.provider.git.bkcode

import com.tencent.devops.scm.api.constant.WebhookOutputCode.BK_REPO_GIT_MANUAL_UNLOCK
import com.tencent.devops.scm.api.constant.WebhookOutputCode.PIPELINE_GIT_ACTION
import com.tencent.devops.scm.api.constant.WebhookOutputCode.PIPELINE_GIT_MR_ACTION
import com.tencent.devops.scm.provider.git.utils.CollectionUtils.putMultipleKeys
import com.tencent.devops.scm.sdk.bkcode.pojo.webhook.BkCodeMergeRequestEvent

/**
 * BkCode 平台特有的触发参数, 通用的事件变量由调用方根据webhook生成
 */
object BkCodeObjectToMapConverter {

    /**
     * 获取 merge request 基础触发参数
     */
    fun convertMergeRequestEvent(mergeRequestEvent: BkCodeMergeRequestEvent): MutableMap<String, Any> {
        val params = mutableMapOf<String, Any>()
        params.putMultipleKeys(
            mergeRequestEvent.action ?: "",
            setOf(
                PIPELINE_GIT_MR_ACTION,
                PIPELINE_GIT_ACTION
            )
        )
        return params
    }

    fun convertNoteEvent(): MutableMap<String, Any> = mutableMapOf(
        BK_REPO_GIT_MANUAL_UNLOCK to false
    )
}
