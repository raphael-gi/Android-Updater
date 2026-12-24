package com.kenji.libs.updater.core

class Version private constructor(private val parts: List<Int>) : Comparable<Version> {
    companion object {
        private val REGEX = Regex("""\d+(\.\d+)*""")

        @Throws(IllegalArgumentException::class)
        fun parse(raw: String): Version {
            val result = REGEX.find(raw)
                ?: throw IllegalArgumentException("Invalid Tag Name: $raw")

            val parts = result.value.split(".").map(String::toInt)

            return Version(parts)
        }
    }

    override fun equals(other: Any?): Boolean {
        return other is Version && other.parts == parts
    }

    override fun hashCode(): Int {
        return parts.hashCode()
    }

    override fun compareTo(other: Version): Int {
        var i = 0

        while (i < parts.size && i < other.parts.size && parts[i] == other.parts[i]) {
            i++
        }

        return when {
            parts.size == i && other.parts.size == i -> 0
            i == parts.size -> -1
            i == other.parts.size -> 1
            else -> parts[i].compareTo(other.parts[i])
        }
    }

    override fun toString(): String {
        return parts.joinToString(".")
    }
}
