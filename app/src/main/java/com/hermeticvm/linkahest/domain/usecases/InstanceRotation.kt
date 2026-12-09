package com.hermeticvm.linkahest.domain.usecases

data class InstanceRotation(
    val instances: List<String>,
    val index: Int,
    private val pathAfterInstance: String
) {
    val current: String get() = instances[index]
    val url: String get() = "https://$current$pathAfterInstance"
    val canRotate: Boolean get() = instances.size > 1

    fun next(): InstanceRotation = copy(index = (index + 1) % instances.size)

    companion object {
        fun of(transformedUrl: String, usedInstance: String, alternatives: List<String>): InstanceRotation? {
            val prefix = "https://$usedInstance"
            if (!transformedUrl.startsWith(prefix)) return null
            return InstanceRotation(
                instances = (listOf(usedInstance) + alternatives).distinct(),
                index = 0,
                pathAfterInstance = transformedUrl.removePrefix(prefix)
            )
        }
    }
}
