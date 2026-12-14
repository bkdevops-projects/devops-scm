package com.tencent.devops.scm.webhook.spring.config

import com.tencent.devops.scm.api.enums.ScmProviderCodes
import com.tencent.devops.scm.provider.git.bkcode.BkCodeWebhookParser
import com.tencent.devops.scm.provider.git.gitee.GiteeWebhookParser
import com.tencent.devops.scm.provider.git.gitlab.GitlabWebhookParser
import com.tencent.devops.scm.provider.git.tgit.TGitWebhookParser
import com.tencent.devops.scm.provider.svn.tsvn.TSvnWebhookParser
import com.tencent.devops.scm.webhook.spring.manager.DefaultWebhookParserFactory
import com.tencent.devops.scm.webhook.spring.manager.WebhookParserFactory
import com.tencent.devops.scm.webhook.spring.manager.WebhookParserManager
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ScmWebhookConfiguration {

    @Bean
    @ConditionalOnMissingBean(WebhookParserManager::class)
    fun webhookParserManager(parserFactories: List<WebhookParserFactory>) = WebhookParserManager(parserFactories)

    @Bean
    @ConditionalOnMissingBean(name = ["tGitWebhookParserFactory"])
    fun tGitWebhookParserFactory(): WebhookParserFactory =
        DefaultWebhookParserFactory(ScmProviderCodes.TGIT, TGitWebhookParser())

    @Bean
    @ConditionalOnMissingBean(name = ["tSvnWebhookParserFactory"])
    fun tSvnWebhookParserFactory(): WebhookParserFactory =
        DefaultWebhookParserFactory(ScmProviderCodes.TSVN, TSvnWebhookParser())

    @Bean
    @ConditionalOnMissingBean(name = ["giteeWebhookParserFactory"])
    fun giteeWebhookParserFactory(): WebhookParserFactory =
        DefaultWebhookParserFactory(ScmProviderCodes.GITEE, GiteeWebhookParser())

    @Bean
    @ConditionalOnMissingBean(name = ["gitlabWebhookParserFactory"])
    fun gitlabWebhookParserFactory(): WebhookParserFactory =
        DefaultWebhookParserFactory(ScmProviderCodes.GITLAB, GitlabWebhookParser())

    @Bean
    @ConditionalOnMissingBean(name = ["bkCodeWebhookParserFactory"])
    fun bkCodeWebhookParserFactory(): WebhookParserFactory =
        DefaultWebhookParserFactory(ScmProviderCodes.BKCODE, BkCodeWebhookParser())
}
