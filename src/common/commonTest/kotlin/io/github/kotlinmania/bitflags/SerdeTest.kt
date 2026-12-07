// port-lint: tests external/serde.rs
package io.github.kotlinmania.bitflags

import io.github.kotlinmania.bitflags.external.deserialize
import io.github.kotlinmania.bitflags.external.serialize
import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.Visitor
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.SerializeMap
import io.github.kotlinmania.serdecore.ser.SerializeSeq
import io.github.kotlinmania.serdecore.ser.SerializeStruct
import io.github.kotlinmania.serdecore.ser.SerializeStructVariant
import io.github.kotlinmania.serdecore.ser.SerializeTuple
import io.github.kotlinmania.serdecore.ser.SerializeTupleStruct
import io.github.kotlinmania.serdecore.ser.SerializeTupleVariant
import io.github.kotlinmania.serdecore.ser.Serializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private sealed class Token {
    data class Str(
        val value: String,
    ) : Token()

    data class Bits(
        val value: ULong,
    ) : Token()
}

private class TokenSerializer(
    private val humanReadable: Boolean,
) : Serializer<Token> {
    private fun unsupported(): SerdeResult<Token> =
        SerdeResult.failure(SerdeError.custom("unsupported serializer token"))

    override fun isHumanReadable(): Boolean = humanReadable

    override fun serializeStr(v: String): SerdeResult<Token> = SerdeResult.success(Token.Str(v))

    override fun collectStr(value: Any): SerdeResult<Token> = SerdeResult.success(Token.Str(value.toString()))

    override fun serializeU64(v: ULong): SerdeResult<Token> = SerdeResult.success(Token.Bits(v))

    override fun serializeU32(v: UInt): SerdeResult<Token> = SerdeResult.success(Token.Bits(v.toULong()))

    override fun serializeBool(v: Boolean): SerdeResult<Token> = unsupported()

    override fun serializeI8(v: Byte): SerdeResult<Token> = unsupported()

    override fun serializeI16(v: Short): SerdeResult<Token> = unsupported()

    override fun serializeI32(v: Int): SerdeResult<Token> = unsupported()

    override fun serializeI64(v: Long): SerdeResult<Token> = unsupported()

    override fun serializeU8(v: UByte): SerdeResult<Token> = unsupported()

    override fun serializeU16(v: UShort): SerdeResult<Token> = unsupported()

    override fun serializeF32(v: Float): SerdeResult<Token> = unsupported()

    override fun serializeF64(v: Double): SerdeResult<Token> = unsupported()

    override fun serializeChar(v: Char): SerdeResult<Token> = unsupported()

    override fun serializeBytes(v: ByteArray): SerdeResult<Token> = unsupported()

    override fun serializeNone(): SerdeResult<Token> = unsupported()

    override fun <T : Serialize> serializeSome(value: T): SerdeResult<Token> = unsupported()

    override fun serializeUnit(): SerdeResult<Token> = unsupported()

    override fun serializeUnitStruct(name: String): SerdeResult<Token> = unsupported()

    override fun serializeUnitVariant(
        name: String,
        variantIndex: UInt,
        variant: String,
    ): SerdeResult<Token> = unsupported()

    override fun <T : Serialize> serializeNewtypeStruct(
        name: String,
        value: T,
    ): SerdeResult<Token> = unsupported()

    override fun <T : Serialize> serializeNewtypeVariant(
        name: String,
        variantIndex: UInt,
        variant: String,
        value: T,
    ): SerdeResult<Token> = unsupported()

    override fun serializeSeq(len: Int?): SerdeResult<SerializeSeq<Token>> =
        SerdeResult.failure(SerdeError.custom("unsupported"))

    override fun serializeTuple(len: Int): SerdeResult<SerializeTuple<Token>> =
        SerdeResult.failure(SerdeError.custom("unsupported"))

    override fun serializeTupleStruct(
        name: String,
        len: Int,
    ): SerdeResult<SerializeTupleStruct<Token>> = SerdeResult.failure(SerdeError.custom("unsupported"))

    override fun serializeTupleVariant(
        name: String,
        variantIndex: UInt,
        variant: String,
        len: Int,
    ): SerdeResult<SerializeTupleVariant<Token>> = SerdeResult.failure(SerdeError.custom("unsupported"))

    override fun serializeMap(len: Int?): SerdeResult<SerializeMap<Token>> =
        SerdeResult.failure(SerdeError.custom("unsupported"))

    override fun serializeStruct(
        name: String,
        len: Int,
    ): SerdeResult<SerializeStruct<Token>> = SerdeResult.failure(SerdeError.custom("unsupported"))

    override fun serializeStructVariant(
        name: String,
        variantIndex: UInt,
        variant: String,
        len: Int,
    ): SerdeResult<SerializeStructVariant<Token>> = SerdeResult.failure(SerdeError.custom("unsupported"))
}

private class TokenDeserializer(
    private val token: Token,
    private val humanReadable: Boolean,
) : Deserializer {
    private fun <V> unsupported(): SerdeResult<V> =
        SerdeResult.failure(SerdeError.custom("unsupported deserializer call"))

    override fun isHumanReadable(): Boolean = humanReadable

    override fun <V> deserializeStr(visitor: Visitor<V>): SerdeResult<V> =
        when (token) {
            is Token.Str -> visitor.visitStr(token.value)
            is Token.Bits -> unsupported()
        }

    override fun <V> deserializeU64(visitor: Visitor<V>): SerdeResult<V> =
        when (token) {
            is Token.Bits -> visitor.visitU64(token.value)
            is Token.Str -> unsupported()
        }

    override fun <V> deserializeAny(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeBool(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeI8(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeI16(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeI32(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeI64(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeU8(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeU16(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeU32(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeF32(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeF64(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeChar(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeString(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeBytes(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeByteBuf(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeOption(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeUnit(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeUnitStruct(
        name: String,
        visitor: Visitor<V>,
    ): SerdeResult<V> = unsupported()

    override fun <V> deserializeNewtypeStruct(
        name: String,
        visitor: Visitor<V>,
    ): SerdeResult<V> = unsupported()

    override fun <V> deserializeSeq(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeTuple(
        len: Int,
        visitor: Visitor<V>,
    ): SerdeResult<V> = unsupported()

    override fun <V> deserializeTupleStruct(
        name: String,
        len: Int,
        visitor: Visitor<V>,
    ): SerdeResult<V> = unsupported()

    override fun <V> deserializeMap(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeStruct(
        name: String,
        fields: List<String>,
        visitor: Visitor<V>,
    ): SerdeResult<V> = unsupported()

    override fun <V> deserializeEnum(
        name: String,
        variants: List<String>,
        visitor: Visitor<V>,
    ): SerdeResult<V> = unsupported()

    override fun <V> deserializeIdentifier(visitor: Visitor<V>): SerdeResult<V> = unsupported()

    override fun <V> deserializeIgnoredAny(visitor: Visitor<V>): SerdeResult<V> = unsupported()
}

public class SerdeTest {
    @Test
    public fun testSerdeBitflagsDefault() {
        val empty = ExampleFlags.empty()
        val emptyReadable = serialize(empty, TokenSerializer(humanReadable = true)).getOrThrow()
        assertEquals(Token.Str(""), emptyReadable)
        assertEquals(
            empty,
            deserialize(TokenDeserializer(emptyReadable, humanReadable = true), ExampleFlags.empty()).getOrThrow(),
        )

        val emptyCompact = serialize(empty, TokenSerializer(humanReadable = false)).getOrThrow()
        assertEquals(Token.Bits(0uL), emptyCompact)
        assertEquals(
            empty,
            deserialize(TokenDeserializer(emptyCompact, humanReadable = false), ExampleFlags.empty()).getOrThrow(),
        )

        val ab = ExampleFlags.A or ExampleFlags.B
        val abReadable = serialize(ab, TokenSerializer(humanReadable = true)).getOrThrow()
        assertEquals(Token.Str("A | B"), abReadable)
        assertEquals(
            ab,
            deserialize(TokenDeserializer(abReadable, humanReadable = true), ExampleFlags.empty()).getOrThrow(),
        )

        val abCompact = serialize(ab, TokenSerializer(humanReadable = false)).getOrThrow()
        assertEquals(Token.Bits(3uL), abCompact)
        assertEquals(
            ab,
            deserialize(TokenDeserializer(abCompact, humanReadable = false), ExampleFlags.empty()).getOrThrow(),
        )

        val invalidResult =
            deserialize(TokenDeserializer(Token.Str("A | UNKNOWN"), humanReadable = true), ExampleFlags.empty())
        assertTrue(invalidResult.isFailure)
    }
}
