package org.polyfrost.redaction.client.features

import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.events.ServerJoinEvent
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.redaction.client.RedactionConfig

object ServerManager {
    fun initialize() {
        eventHandler<ServerJoinEvent> { _ ->
            saveLastServerIp()
        }
    }

    @JvmStatic
    fun showsButton() = RedactionConfig.modEnabled && RedactionConfig.lastServerJoined && RedactionConfig.lastServerIP.isNotBlank()

    private fun saveLastServerIp() {
        if (!RedactionConfig.lastServerJoined) return
        //? if >1.8.9 {
        val integratedServer = mc.singleplayerServer
        if (integratedServer == null || integratedServer.isPublished) {
            val server = mc.currentServer?.takeUnless { it.isRealm || it.isLan } ?: return
            RedactionConfig.lastServerIP = server.ip
            RedactionConfig.save()
        }
        //?} else {
        /*if (!mc.hasSingleplayerServer()) {
            val server = mc.currentServer?.takeUnless { it.isLocal } ?: return
            RedactionConfig.lastServerIP = server.ip
            RedactionConfig.save()
        }
        *///?}
    }
}
