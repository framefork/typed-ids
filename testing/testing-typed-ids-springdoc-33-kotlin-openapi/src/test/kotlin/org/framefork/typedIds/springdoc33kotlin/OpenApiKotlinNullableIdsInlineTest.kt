package org.framefork.typedIds.springdoc33kotlin

import org.assertj.core.api.Assertions.assertThat
import org.framefork.typedIds.bigint.ObjectBigIntId
import org.framefork.typedIds.uuid.ObjectUuid
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import java.util.UUID

/**
 * springdoc makes the properties with a `Type?` nullable, and must treat an inline typed id like a [Long] and a [UUID].
 */
@SpringBootTest(
    classes = [OpenApiKotlinNullableIdsInlineTest.Application::class],
    properties = [
        "framefork.typed-ids.openapi.as-ref=false",
        "springdoc.api-docs.path=/api-docs",
    ],
    webEnvironment = SpringBootTest.WebEnvironment.MOCK,
)
@AutoConfigureMockMvc
class OpenApiKotlinNullableIdsInlineTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun openApi31() {
        val document = openApiDocument(mockMvc, "3.1")
        assertIdsEqualRawTypes(document)

        assertThat(idBodyProperty(document, "nullableId").path("type")).isEqualTo(json("""["integer", "null"]"""))
        assertThat(idBodyProperty(document, "nullableUuid").path("type")).isEqualTo(json("""["string", "null"]"""))
        assertThat(idBodyProperty(document, "plainId").path("type")).isEqualTo(json("\"integer\""))
    }

    @Nested
    @TestPropertySource(properties = ["springdoc.api-docs.version=openapi_3_0"])
    inner class OpenApi30 {

        @Autowired
        private lateinit var nestedMockMvc: MockMvc

        @Test
        fun openApi30() {
            val document = openApiDocument(nestedMockMvc, "3.0")
            assertIdsEqualRawTypes(document)

            assertThat(idBodyProperty(document, "nullableId").path("nullable").asBoolean()).isTrue()
            assertThat(idBodyProperty(document, "nullableUuid").path("nullable").asBoolean()).isTrue()
            assertThat(idBodyProperty(document, "plainId").has("nullable")).isFalse()
        }
    }

    private fun openApiDocument(mockMvc: MockMvc, version: String): JsonNode {
        val document = json(mockMvc.perform(get("/api-docs")).andReturn().response.contentAsString)
        assertThat(document.path("openapi").asString()).startsWith(version)
        return document
    }

    private fun assertIdsEqualRawTypes(document: JsonNode) {
        val raw = document.path("paths").path("/raw").path("post")
        assertThat(raw.path("parameters").size()).isEqualTo(2)
        assertThat(comparable(document.path("paths").path("/id").path("post"))).isEqualTo(comparable(raw))

        val schemas = document.path("components").path("schemas")
        assertThat(schemas.has("RawBody")).isTrue()
        assertThat(comparable(schemas.path("IdBody"))).isEqualTo(comparable(schemas.path("RawBody")))
    }

    private fun comparable(node: JsonNode): JsonNode {
        val copy = json(node.toString().replace("RawBody", "IdBody").replace("raw-controller", "id-controller"))
        removeWhatOnlyTypedIdsHave(copy)
        return copy
    }

    private fun removeWhatOnlyTypedIdsHave(node: JsonNode) {
        if (node is ObjectNode) {
            node.remove("operationId")
            if (node.path("description").asString("").startsWith("ID of type ")) {
                node.remove(listOf("description", "minLength", "maxLength"))
            }
        }
        node.forEach { removeWhatOnlyTypedIdsHave(it) }
    }

    private fun idBodyProperty(document: JsonNode, name: String): JsonNode =
        document.path("components").path("schemas").path("IdBody").path("properties").path(name)

    private fun json(json: String): JsonNode = JsonMapper().readTree(json)

    @SpringBootApplication(proxyBeanMethods = false)
    @Import(RawController::class, IdController::class)
    class Application

    @RestController
    class RawController {

        @PostMapping("/raw")
        fun post(@RequestParam nullableParam: Long?, @RequestParam plainParam: Long, @RequestBody body: RawBody): RawBody = body
    }

    @RestController
    class IdController {

        @PostMapping("/id")
        fun post(@RequestParam nullableParam: ItemId?, @RequestParam plainParam: ItemId, @RequestBody body: IdBody): IdBody = body
    }

    data class RawBody(val nullableId: Long?, val plainId: Long, val nullableUuid: UUID?, val nullableItems: List<Long?>, val nullableList: List<UUID>?)

    data class IdBody(val nullableId: ItemId?, val plainId: ItemId, val nullableUuid: UserId?, val nullableItems: List<ItemId?>, val nullableList: List<UserId>?)

    class ItemId private constructor(inner: Long) : ObjectBigIntId<ItemId>(inner) {
        companion object {
            @JvmStatic
            fun from(value: Long): ItemId = fromLong(::ItemId, value)
        }
    }

    class UserId private constructor(inner: UUID) : ObjectUuid<UserId>(inner) {
        companion object {
            @JvmStatic
            fun from(value: UUID): UserId = fromUuid(::UserId, value)
        }
    }
}
