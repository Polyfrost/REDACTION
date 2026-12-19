package org.polyfrost.redaction.client.features.particles

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import org.polyfrost.oneconfig.api.config.v1.Node
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.internal.ui.shell.ShellController
import org.polyfrost.redaction.client.RedactionConfig


class PreviewMetadata private constructor(original: Map<String, Any>) : HashMap<String, Any>(original) {
    override fun get(key: String): Any? = when (key) {
        "preview" -> super.get(key).takeIf { optionRevision >= 0 && RedactionConfig.modEnabled && RedactionConfig.addSnow && snowTabOpen() }
        "previewGlow" -> ParticleManager.previewGlow.takeIf { optionRevision >= 0 }
        else -> super.get(key)
    }

    private fun snowTabOpen() = try {
        ShellController.shared.navigation.selectedCategory(RedactionConfig.id).equals("Snow", ignoreCase = true)
    } catch (_: LinkageError) {
        true
    }

    companion object {
        private var optionRevision by mutableIntStateOf(0)

        fun optionChanged() {
            optionRevision++
        }

        fun install(tree: Tree) {
            val field = Node::class.java.getDeclaredField("metadata")
            field.isAccessible = true
            field.set(tree, PreviewMetadata(tree.metadata.orEmpty()))
        }
    }
}
