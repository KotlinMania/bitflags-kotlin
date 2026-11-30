// port-lint: source parser.rs
package io.github.kotlinmania.bitflags

import io.github.kotlinmania.rustlang.core.result.Result

/**
 * Encode a value as a hex string without `0x` prefix.
 */
public interface WriteHex {
    /**
     * Write the value as hex into [writer].
     */
    public fun writeHex(writer: Appendable)
}

/**
 * Parse a value from a hex string without `0x` prefix.
 */
public interface ParseHex<T> {
    /**
     * Parse the value from hex string [input].
     */
    public fun parseHex(input: String): T
}

/**
 * The kind of parse error encountered while reading flags from text.
 */
public enum class ParseErrorKind {
    EMPTY_FLAG,
    INVALID_NAMED_FLAG,
    INVALID_HEX_FLAG,
}

/**
 * Details for a failed flag parse.
 */
public data class ParseError(
    public val kind: ParseErrorKind,
    public val value: String = "",
) {
    override fun toString(): String =
        when (kind) {
            ParseErrorKind.EMPTY_FLAG -> "encountered empty flag"
            ParseErrorKind.INVALID_NAMED_FLAG -> "unrecognized named flag `$value`"
            ParseErrorKind.INVALID_HEX_FLAG -> "invalid hex flag `$value`"
        }

    public companion object {
        /**
         * An invalid hex flag was encountered.
         */
        public fun invalidHexFlag(flag: Any): ParseError =
            ParseError(ParseErrorKind.INVALID_HEX_FLAG, flag.toString())

        /**
         * A named flag that doesn't correspond to any on the flags type was encountered.
         */
        public fun invalidNamedFlag(flag: Any): ParseError =
            ParseError(ParseErrorKind.INVALID_NAMED_FLAG, flag.toString())

        /**
         * A hex or named flag wasn't found between separators.
         */
        public fun emptyFlag(): ParseError =
            ParseError(ParseErrorKind.EMPTY_FLAG)
    }
}

/**
 * Display adapter for flags.
 */
public class AsDisplay<B : FlagsContract>(
    public val flags: B,
) {
    /**
     * Format the flags into [writer].
     */
    public fun fmt(writer: Appendable) {
        toWriter(flags, writer)
    }

    override fun toString(): String = toText(flags)
}

/**
 * Write a flags value as text to [writer].
 *
 * Any bits that aren't part of a contained flag will be formatted as a hex number.
 */
public fun <B : FlagsContract> toWriter(flags: B, writer: Appendable) {
    var first = true
    val iter = flags.iterNamesContract()

    while (iter.hasNext()) {
        if (!first) {
            writer.append(" | ")
        }
        first = false
        writer.append(iter.next().name)
    }

    val remaining = iter.remaining().bits()
    if (remaining != 0uL) {
        if (!first) {
            writer.append(" | ")
        }
        writer.append("0x")
        writer.append(remaining.toString(16))
    }
}

/**
 * Write a flags value as text.
 *
 * Bits not part of a contained named flag are formatted as a hexadecimal value.
 */
public fun <B : FlagsContract> toText(flags: B): String =
    buildString { toWriter(flags, this) }

internal fun parseFlagsBits(
    input: String,
    seed: FlagsContract,
    allowHex: Boolean,
): Result<ULong, ParseError> {
    if (input.trim().isEmpty()) {
        return Result.Ok(0uL)
    }

    var accumulatedBits = 0uL
    for (part in input.split('|')) {
        val flag = part.trim()
        if (flag.isEmpty()) {
            return Result.Err(ParseError.emptyFlag())
        }

        if (flag.startsWith("0x")) {
            if (!allowHex) {
                return Result.Err(ParseError.invalidHexFlag("unsupported hex flag value"))
            }
            val hex = flag.removePrefix("0x")
            val bits =
                hex.toULongOrNull(16)
                    ?: return Result.Err(ParseError.invalidHexFlag(hex))
            accumulatedBits = accumulatedBits or bits
        } else {
            val named =
                seed.fromNameContract(flag)
                    ?: return Result.Err(ParseError.invalidNamedFlag(flag))
            accumulatedBits = accumulatedBits or named.bits()
        }
    }

    return Result.Ok(accumulatedBits)
}

/**
 * Parse a flags value from text.
 *
 * This function will fail on any names that don't correspond to defined flags.
 * Unknown bits will be retained.
 */
public fun <B : FlagsContract> fromStr(input: String, seed: Flags<B>): B =
    when (val parsed = parseFlagsBits(input, seed, allowHex = true)) {
        is Result.Ok<ULong, ParseError> -> seed.fromBitsRetain(parsed.value)
        is Result.Err<ULong, ParseError> -> throw IllegalArgumentException(parsed.error.toString())
    }

/**
 * Parse a flags value from text.
 *
 * Alias for [fromStr].
 */
public fun <B : FlagsContract> fromText(input: String, seed: Flags<B>): B = fromStr(input, seed)

/**
 * Write a flags value as text to [writer], ignoring any unknown bits.
 */
public fun <B : FlagsContract> toWriterTruncate(flags: B, writer: Appendable) {
    toWriter(flags.truncateBitsContract(flags.bits()), writer)
}

/**
 * Write a flags value as text, ignoring unknown bits.
 */
public fun <B : FlagsContract> toTextTruncate(flags: B): String =
    buildString { toWriterTruncate(flags, this) }

/**
 * Parse a flags value from text.
 *
 * This function will fail on any names that don't correspond to defined flags.
 * Unknown bits will be ignored.
 */
public fun <B : FlagsContract> fromStrTruncate(input: String, seed: Flags<B>): B =
    seed.fromBitsTruncate(fromStr(input, seed).bits())

/**
 * Parse a flags value from text and discard unknown bits.
 */
public fun <B : FlagsContract> fromTextTruncate(input: String, seed: Flags<B>): B =
    fromStrTruncate(input, seed)

/**
 * Write only the contained, defined, named flags in a flags value as text into [writer].
 */
public fun <B : FlagsContract> toWriterStrict(flags: B, writer: Appendable) {
    var first = true
    val iter = flags.iterNamesContract()

    while (iter.hasNext()) {
        if (!first) {
            writer.append(" | ")
        }
        first = false
        writer.append(iter.next().name)
    }
}

/**
 * Write only contained, defined, named flags in a flags value as text.
 */
public fun <B : FlagsContract> toTextStrict(flags: B): String =
    buildString { toWriterStrict(flags, this) }

/**
 * Parse a flags value from text.
 *
 * This function will fail on any names that don't correspond to defined flags.
 * This function will fail to parse hex values.
 */
public fun <B : FlagsContract> fromStrStrict(input: String, seed: Flags<B>): B =
    when (val parsed = parseFlagsBits(input, seed, allowHex = false)) {
        is Result.Ok<ULong, ParseError> -> seed.fromBitsRetain(parsed.value)
        is Result.Err<ULong, ParseError> -> throw IllegalArgumentException(parsed.error.toString())
    }

/**
 * Parse a flags value from names only.
 */
public fun <B : FlagsContract> fromTextStrict(input: String, seed: Flags<B>): B =
    fromStrStrict(input, seed)
