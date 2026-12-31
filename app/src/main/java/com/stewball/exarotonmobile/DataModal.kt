package com.stewball.exarotonmobile

data class Server(
    var success: Boolean,
    var error: Boolean,
    var data: ServerData
)

data class ServerData(
    var id: String,
    var name: String,
    var address: String,
    var motd: String,
    var status: Int,
    var host: String,
    var port: Int,
    var players: PlayerData,
    var software: SoftwareData,
    var shared: Boolean,
    var permissions: String,
    var region: String
)

data class SoftwareData(
    var id: String,
    var name: String,
    var version: String,
    var type: String,
    var addons: Array<String>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SoftwareData

        if (id != other.id) return false
        if (name != other.name) return false
        if (version != other.version) return false
        if (type != other.type) return false
        if (!addons.contentEquals(other.addons)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + version.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + addons.contentHashCode()
        return result
    }
}

data class PlayerData(
    var max: Int,
    var count: Int,
    var list: Array<String>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PlayerData

        if (max != other.max) return false
        if (count != other.count) return false
        if (!list.contentEquals(other.list)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = max
        result = 31 * result + count
        result = 31 * result + list.contentHashCode()
        return result
    }
}

