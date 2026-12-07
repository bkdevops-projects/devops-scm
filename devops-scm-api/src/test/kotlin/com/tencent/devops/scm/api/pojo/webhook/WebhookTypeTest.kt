package com.tencent.devops.scm.api.pojo.webhook

import com.fasterxml.jackson.annotation.JsonSubTypes
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WebhookTypeTest {

    @Test
    fun `webhook subtype names are unique`() {
        val names = Webhook::class.java.getAnnotation(JsonSubTypes::class.java).value.map { it.name }

        assertEquals(names.size, names.toSet().size, "duplicate webhook subtype names: $names")
    }
}
