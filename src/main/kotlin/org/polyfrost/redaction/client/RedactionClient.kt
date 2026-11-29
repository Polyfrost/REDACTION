package org.polyfrost.redaction.client

import net.fabricmc.api.ClientModInitializer
import org.polyfrost.oneconfig.utils.v1.dsl.addDefaultCommand
import org.polyfrost.redaction.client.features.particles.ParticleManager
import org.polyfrost.redaction.client.features.ServerManager

object RedactionClient : ClientModInitializer {
    override fun onInitializeClient() {
        RedactionConfig.preload()
        RedactionConfig.addDefaultCommand()

        ServerManager.initialize()
        ParticleManager.initialize()
    }
}
