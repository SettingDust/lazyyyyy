package settingdust.lazyyyyy.game.util

expect class Identifier {
    fun getNamespace(): String
    fun getPath(): String

    override fun toString(): String
}