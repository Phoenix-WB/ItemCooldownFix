package com.pianist_wb.itemcooldownfix.mixin;

import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemCooldowns.CooldownInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer extends Player {
	private static final Logger LOGGER = LogUtils.getLogger();

	public MixinServerPlayer(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
		super(level, pos, yRot, gameProfile);
	}

	@Inject(at = @At("TAIL"), method = "Lnet/minecraft/server/level/ServerPlayer;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", cancellable = false)
	private void readAdditionalSaveData(CompoundTag compound, CallbackInfo callback) {
		ListTag cooldownTags = compound.getList("cooldownInstances", 10);
		ItemCooldowns cooldowns = this.getCooldowns();
		ResourceLocation airLocation = BuiltInRegistries.ITEM.getKey(Items.AIR);

		cooldownTags.forEach(cooldownTag -> {
			cooldowns.cooldowns.put(
					BuiltInRegistries.ITEM.get(ResourceLocation.CODEC
							.parse(NbtOps.INSTANCE, ((CompoundTag) cooldownTag).get("cooldownItem"))
							.resultOrPartial(LOGGER::error).orElse(airLocation)),
					new CooldownInstance(cooldowns.tickCount,
							cooldowns.tickCount + ((CompoundTag) cooldownTag).getInt("cooldownTime")));
		});
	}

	@Inject(at = @At("TAIL"), method = "Lnet/minecraft/server/level/ServerPlayer;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", cancellable = false)
	private void addAdditionalSaveData(CompoundTag compound, CallbackInfo callback) {
		ListTag cooldownTags = new ListTag();
		ItemCooldowns cooldowns = this.getCooldowns();

		cooldowns.cooldowns.forEach((item, instance) -> {
			CompoundTag cooldownTag = new CompoundTag();
			ResourceLocation.CODEC.encodeStart(NbtOps.INSTANCE, BuiltInRegistries.ITEM.getKey(item))
					.resultOrPartial(LOGGER::error)
					.ifPresent(itemLocation -> cooldownTag.put("cooldownItem", itemLocation));
			cooldownTag.putInt("cooldownTime", instance.endTime - cooldowns.tickCount);
			cooldownTags.add(cooldownTag);
		});
		compound.put("cooldownInstances", cooldownTags);
	}
}
