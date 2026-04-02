package com.pianist_wb.itemcooldownfix.util;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;

public record ItemCooldownSaveable(Identifier identifier, int cooldownTime) {
	public static final Codec<ItemCooldownSaveable> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(Identifier.CODEC.fieldOf("identifier").forGetter(ItemCooldownSaveable::identifier))
			.and(Codec.INT.fieldOf("cooldownTime").forGetter(ItemCooldownSaveable::cooldownTime))
			.apply(instance, ItemCooldownSaveable::new));

	public static List<ItemCooldownSaveable> mapItemCooldowns(ItemCooldowns cooldowns) {
		ArrayList<ItemCooldownSaveable> cooldownList = new ArrayList<>(cooldowns.cooldowns.size());
		cooldowns.cooldowns.forEach((id, instance) -> {
			cooldownList.add(new ItemCooldownSaveable(id, instance.endTime() - cooldowns.tickCount));
		});
		return cooldownList;
	}

	public static void setItemCooldowns(ItemCooldowns cooldowns, List<ItemCooldownSaveable> cooldownList) {
		cooldownList.forEach(cooldown -> {
			cooldowns.cooldowns.put(cooldown.identifier(), new ItemCooldowns.CooldownInstance(cooldowns.tickCount,
					cooldowns.tickCount + cooldown.cooldownTime()));
		});
	}
}
