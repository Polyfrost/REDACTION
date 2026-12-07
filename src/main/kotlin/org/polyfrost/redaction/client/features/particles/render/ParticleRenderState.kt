package org.polyfrost.redaction.client.features.particles.render

//? if >=1.21.8 {
import com.mojang.blaze3d.vertex.VertexConsumer
//? if >=26.4-alpha {
/*import net.minecraft.client.gui.GuiPipeline
*///?} else
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
//~ if <26.1 'renderer.state.gui' -> 'gui.render.state'
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import org.polyfrost.oneconfig.utils.v1.dsl.mc

class ParticleRenderState(
    //~ if >=26.4-alpha 'RenderPipeline' -> 'GuiPipeline'
    private val renderPipeline: RenderPipeline,
    private val build: (VertexConsumer) -> Unit
) : GuiElementRenderState {
    override fun buildVertices(vertexConsumer: VertexConsumer) = build(vertexConsumer)

    override fun pipeline() = renderPipeline
    override fun textureSetup() = TextureSetup.noTexture()
    override fun scissorArea() = null
    override fun bounds() = ScreenRectangle(0, 0, mc.window.guiScaledWidth, mc.window.guiScaledHeight)
}
//?}
