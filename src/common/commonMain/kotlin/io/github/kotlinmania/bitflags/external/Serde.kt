// port-lint: source external/serde.rs
package io.github.kotlinmania.bitflags.external

import io.github.kotlinmania.bitflags.AsDisplay
import io.github.kotlinmania.bitflags.Flags
import io.github.kotlinmania.bitflags.FlagsContract
import io.github.kotlinmania.bitflags.ParseError
import io.github.kotlinmania.bitflags.parseFlagsBits
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.Visitor
import io.github.kotlinmania.serdecore.ser.Serializer

/**
 * Serialize a set of flags as a human-readable string or their underlying bits.
 *
 * Any unknown bits will be retained.
 */
public fun <B : FlagsContract, Ok> serialize(
    flags: B,
    serializer: Serializer<Ok>,
): SerdeResult<Ok> =
    if (serializer.isHumanReadable()) {
        serializer.collectStr(AsDisplay(flags))
    } else {
        serializer.serializeU64(flags.bits())
    }

/**
 * Deserialize a set of flags from a human-readable string or their underlying bits.
 *
 * Any unknown bits will be retained.
 */
public fun <B : FlagsContract, D : Deserializer> deserialize(
    deserializer: D,
    seed: Flags<B>,
): SerdeResult<B> =
    if (deserializer.isHumanReadable()) {
        deserializer.deserializeStr(FlagsTextVisitor(seed))
    } else {
        deserializer.deserializeU64(FlagsBitsVisitor(seed))
    }

private class FlagsTextVisitor<B : FlagsContract>(
    private val seed: Flags<B>,
) : Visitor<B> {
    override fun expecting(): String = "a string value of `|` separated flags"

    override fun visitStr(v: String): SerdeResult<B> =
        when (val parsed = parseFlagsBits(v, seed, allowHex = true)) {
            is Result.Ok<ULong, ParseError> -> SerdeResult.success(seed.fromBitsRetain(parsed.value))
            is Result.Err<ULong, ParseError> -> SerdeResult.failure(SerdeError.custom(parsed.error.toString()))
        }

    override fun visitBorrowedStr(v: String): SerdeResult<B> = visitStr(v)

    override fun visitString(v: String): SerdeResult<B> = visitStr(v)
}

private class FlagsBitsVisitor<B : FlagsContract>(
    private val seed: Flags<B>,
) : Visitor<B> {
    override fun expecting(): String = "an unsigned integer flags value"

    override fun visitU64(v: ULong): SerdeResult<B> = SerdeResult.success(seed.fromBitsRetain(v))

    override fun visitU32(v: UInt): SerdeResult<B> = SerdeResult.success(seed.fromBitsRetain(v.toULong()))

    override fun visitU16(v: UShort): SerdeResult<B> = SerdeResult.success(seed.fromBitsRetain(v.toULong()))

    override fun visitU8(v: UByte): SerdeResult<B> = SerdeResult.success(seed.fromBitsRetain(v.toULong()))

    override fun visitI64(v: Long): SerdeResult<B> = SerdeResult.success(seed.fromBitsRetain(v.toULong()))

    override fun visitI32(v: Int): SerdeResult<B> = SerdeResult.success(seed.fromBitsRetain(v.toULong()))
}
