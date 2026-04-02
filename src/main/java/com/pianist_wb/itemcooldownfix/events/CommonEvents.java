package com.pianist_wb.itemcooldownfix.events;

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
			itemCooldowns.cooldowns.forEach((identifier, instance) -> {
				player.connection
						.send(new ClientboundCooldownPacket(identifier, instance.endTime() - itemCooldowns.tickCount));
			});
		}
	}
}
