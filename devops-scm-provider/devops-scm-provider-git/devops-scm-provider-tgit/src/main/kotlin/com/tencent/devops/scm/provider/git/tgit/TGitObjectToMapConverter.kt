package com.tencent.devops.scm.provider.git.tgit

import com.tencent.devops.scm.api.constant.WebhookOutputCode.BK_REPO_GIT_MANUAL_UNLOCK
import com.tencent.devops.scm.api.constant.WebhookOutputCode.PIPELINE_GIT_ACTION
import com.tencent.devops.scm.api.constant.WebhookOutputCode.PIPELINE_GIT_MR_ACTION
import com.tencent.devops.scm.sdk.tgit.pojo.webhook.TGitEventMergeRequest
import com.tencent.devops.scm.sdk.tgit.pojo.webhook.TGitMergeRequestEvent
import com.tencent.devops.scm.sdk.tgit.pojo.webhook.TGitNoteEvent

/**
 * TGitObject 转换成 Map
 *
 * 只输出工蜂特有的变量, 能从webhook模型中获取的变量由使用方根据模型组装
 */
object TGitObjectToMapConverter {

    /**
     * 获取 merge request 事件特有参数
     */
    fun convertMergeRequestEvent(mergeRequestEvent: TGitMergeRequestEvent): MutableMap<String, Any> {
        val params = mutableMapOf<String, Any>()
        mergeRequestEvent.objectAttributes?.let { attr ->
            params[BK_REPO_GIT_MANUAL_UNLOCK] = mergeRequestEvent.manualUnlock
            params[PIPELINE_GIT_MR_ACTION] = attr.action
            params[PIPELINE_GIT_ACTION] = attr.action
        }
        return params
    }

    /**
     * 获取评论事件中 merge request 特有参数
     */
    fun convertMergeRequestEvent(eventMergeRequest: TGitEventMergeRequest): Map<String, Any> {
        return mapOf(PIPELINE_GIT_MR_ACTION to (eventMergeRequest.action ?: ""))
    }

    fun convertNoteEvent(src: TGitNoteEvent): MutableMap<String, Any> {
        val params = mutableMapOf<String, Any>()
        params[BK_REPO_GIT_MANUAL_UNLOCK] = false
        src.mergeRequest?.let {
            params[PIPELINE_GIT_MR_ACTION] = it.action ?: ""
        }
        return params
    }
}
