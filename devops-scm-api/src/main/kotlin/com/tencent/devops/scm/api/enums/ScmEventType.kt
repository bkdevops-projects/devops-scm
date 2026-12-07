package com.tencent.devops.scm.api.enums

/**
 * scm通用事件类型
 */
enum class ScmEventType(val value: String) {
    ISSUE("issue"),
    ISSUE_COMMENT("issue_comment"),
    PULL_REQUEST("pull_request"),
    PULL_REQUEST_COMMENT("pull_request_comment"),
    PUSH("push"),
    TAG("tag"),
    PULL_REQUEST_REVIEW("pull_request_review"),
    POST_COMMIT("post_commit"),
    COMMIT_COMMENT("commit_comment"),
    NOTE("comment"); // 评论事件

    companion object {
        fun parse(value: String): ScmEventType? {
            return values().firstOrNull { it.value == value }
        }
    }
}
