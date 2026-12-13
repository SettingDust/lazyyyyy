package settingdust.lazyyyyy.minecraft.v21_1.lazy_entity_renderers

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.resources.PlayerSkin
import net.minecraft.world.entity.player.Player

typealias EntityRendererValue = EntityRenderer<*>
typealias BlockRendererValue = BlockEntityRenderer<*>
typealias BlockProvider = BlockEntityRendererProvider<*>
typealias SkinKey = PlayerSkin.Model
typealias PlayerRendererValue = EntityRenderer<out Player>
