package com.pianist_wb.itemcooldownfix.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player {
	public MixinServerPlayer(Level level, GameProfile gameProfile) {
		super(level, gameProfile);
	}

	@Inject(at = @At("TAIL"), method = "Lnet/minecraft/server/level/ServerPlayer;readAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueInput;)V", cancellable = false)
	private void readAdditionalSaveData(ValueInput input, CallbackInfo callback) {
		Optional<CompoundTag> listCompound = input.read("cooldownInstances", CompoundTag.CODEC);
		if (listCompound.isPresent()) {
			ListTag cooldownTags = listCompound.get().getListOrEmpty("cooldownInstanceList");
			ItemCooldowns cooldowns = this.getCooldowns();

			cooldownTags.forEach(tag -> {
				CompoundTag cooldownTag = (CompoundTag) tag;
				cooldowns.cooldowns.put(Identifier.parse(cooldownTag.getStringOr("cooldownItem", "minecraft:air")),
						new ItemCooldowns.CooldownInstance(cooldowns.tickCount,
								cooldowns.tickCount + cooldownTag.getIntOr("cooldownTime", 0)));
			});
		}
	}

	@Inject(at = @At("TAIL"), method = "Lnet/minecraft/server/level/ServerPlayer;addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V", cancellable = false)
	private void addAdditionalSaveData(ValueOutput output, CallbackInfo callback) {
		ListTag cooldownTags = new ListTag();
		ItemCooldowns cooldowns = this.getCooldowns();

		cooldowns.cooldowns.forEach((identifier, instance) -> {
			CompoundTag cooldownTag = new CompoundTag();
			cooldownTag.putString("cooldownItem", identifier.toString());
			cooldownTag.putInt("cooldownTime", instance.endTime() - cooldowns.tickCount);
			cooldownTags.add(cooldownTag);
		});

		CompoundTag listCompound = new CompoundTag();
		listCompound.put("cooldownInstanceList", cooldownTags);
		output.store("cooldownInstances", CompoundTag.CODEC, listCompound);
	}
}
