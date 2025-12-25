package dev.cs346.equidate

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform