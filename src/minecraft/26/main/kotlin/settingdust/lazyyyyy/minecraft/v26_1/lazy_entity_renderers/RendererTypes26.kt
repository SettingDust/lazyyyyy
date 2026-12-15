package settingdust.lazyyyyy.minecraft.v26_1.lazy_entity_renderers

import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.player.AvatarRenderer
import net.minecraft.world.entity.player.PlayerModelType

typealias EntityRendererValue = EntityRenderer<*, *>
typealias BlockRendererValue = BlockEntityRenderer<*, *>
typealias BlockProvider = BlockEntityRendererProvider<*, *>
typealias SkinKey = PlayerModelType
typealias PlayerRendererValue = AvatarRenderer<AbstractClientPlayer>
