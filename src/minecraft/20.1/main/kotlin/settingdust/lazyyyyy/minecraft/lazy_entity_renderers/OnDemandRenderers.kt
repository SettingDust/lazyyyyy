package settingdust.lazyyyyy.minecraft.lazy_entity_renderers

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.Vec3

class OnDemandEntityRenderer<T : Entity>(
    context: EntityRendererProvider.Context,
    private val factory: () -> EntityRenderer<T>
) : EntityRenderer<T>(context), LazyResolvedRenderer {

    @Volatile
    private var resolved: EntityRenderer<T>? = null

    override fun resolveNow(): EntityRenderer<T> = resolved ?: synchronized(this) {
        resolved ?: factory().also { resolved = it }
    }

    private fun delegate(): EntityRenderer<T> = resolved ?: resolveNow()

    override fun shouldRender(entity: T, frustum: Frustum, camX: Double, camY: Double, camZ: Double): Boolean =
        delegate().shouldRender(entity, frustum, camX, camY, camZ)

    override fun getRenderOffset(entity: T, partialTicks: Float): Vec3 =
        delegate().getRenderOffset(entity, partialTicks)

    override fun render(
        entity: T,
        entityYaw: Float,
        partialTick: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) = delegate().render(entity, entityYaw, partialTick, poseStack, buffer, packedLight)

    override fun getTextureLocation(entity: T): ResourceLocation =
        delegate().getTextureLocation(entity)

    override fun getFont() = delegate().font
}

class OnDemandPlayerRenderer(
    context: EntityRendererProvider.Context,
    useSlimModel: Boolean,
    private val factory: () -> EntityRenderer<AbstractClientPlayer>
) : PlayerRenderer(context, useSlimModel), LazyResolvedRenderer {

    @Volatile
    private var resolved: EntityRenderer<AbstractClientPlayer>? = null

    override fun resolveNow(): EntityRenderer<AbstractClientPlayer> = resolved ?: synchronized(this) {
        resolved ?: factory().also { resolved = it }
    }

    private fun delegate(): EntityRenderer<AbstractClientPlayer> = resolved ?: resolveNow()

    override fun shouldRender(
        entity: AbstractClientPlayer,
        frustum: Frustum,
        camX: Double,
        camY: Double,
        camZ: Double
    ): Boolean = delegate().shouldRender(entity, frustum, camX, camY, camZ)

    override fun getRenderOffset(entity: AbstractClientPlayer, partialTicks: Float): Vec3 =
        delegate().getRenderOffset(entity, partialTicks)

    override fun render(
        entity: AbstractClientPlayer,
        entityYaw: Float,
        partialTick: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) = delegate().render(entity, entityYaw, partialTick, poseStack, buffer, packedLight)

    override fun getTextureLocation(entity: AbstractClientPlayer): ResourceLocation =
        delegate().getTextureLocation(entity)

    override fun getFont() = delegate().font
}

class OnDemandBlockEntityRenderer<T : BlockEntity>(
    private val factory: () -> BlockEntityRenderer<T>
) : BlockEntityRenderer<T>, LazyResolvedRenderer {

    @Volatile
    private var resolved: BlockEntityRenderer<T>? = null

    override fun resolveNow(): BlockEntityRenderer<T> = resolved ?: synchronized(this) {
        resolved ?: factory().also { resolved = it }
    }

    private fun delegate(): BlockEntityRenderer<T> = resolved ?: resolveNow()

    override fun render(
        blockEntity: T,
        partialTick: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int
    ) = delegate().render(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay)

    override fun shouldRenderOffScreen(blockEntity: T): Boolean =
        delegate().shouldRenderOffScreen(blockEntity)

    override fun getViewDistance(): Int = delegate().viewDistance

    override fun shouldRender(blockEntity: T, cameraPos: Vec3): Boolean =
        delegate().shouldRender(blockEntity, cameraPos)
}