package com.pianist_wb.itemcooldownfix.event;

import com.pianist_wb.itemcooldownfix.ItemCooldownFix;

import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemCooldowns;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = ItemCooldownFix.MODID)
public class CommonEvents {
	@SubscribeEvent
	public static void onEntityJoin(EntityJoinLevelEvent event) {
		// Sync Player Cooldowns
		if (event.getEntity() instanceof ServerPlayer player) {
			ItemCooldowns itemCooldowns = player.getCooldowns();
			itemCooldowns.cooldowns.forEach((item, instance) -> {
				player.connection.send(new ClientboundCooldownPacket(item, instance.endTime - itemCooldowns.tickCount));
			});
		}
	}
}
