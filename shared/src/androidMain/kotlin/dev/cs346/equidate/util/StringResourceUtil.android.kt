package dev.cs346.equidate.util

import dev.icerock.moko.resources.StringResource
import dev.cs346.equidate.appContext

actual fun StringResource.localized(): String {
    return this.getString(appContext)
}