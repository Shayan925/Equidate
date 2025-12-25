package dev.cs346.equidate.util

private const val FNV64_OFFSET: ULong = 1469598103934665603uL
private const val FNV64_PRIME:  ULong = 1099511628211uL

fun fnv1a64(s: String): ULong {
    var h = FNV64_OFFSET
    for (b in s.encodeToByteArray()) {
        h = h xor b.toULong()
        h *= FNV64_PRIME
    }
    return h
}
