package com.pianist_wb.itemcooldownfix.mixin;

import java.util.List;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;
import com.pianist_wb.itemcooldownfix.util.ItemCooldownSaveable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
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
		Optional<List<ItemCooldownSaveable>> cooldowns = input.read("itemCooldowns", ItemCooldownSaveable.CODEC.listOf());
		cooldowns.ifPresent(cooldownList -> {
			ItemCooldownSaveable.setItemCooldowns(this.getCooldowns(), cooldownList);
		});
	}
	
	@Inject(at = @At("TAIL"), method = "Lnet/minecraft/server/level/ServerPlayer;addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V", cancellable = false)
	private void addAdditionalSaveData(ValueOutput output, CallbackInfo callback) {
		output.store("itemCooldowns", ItemCooldownSaveable.CODEC.listOf(), ItemCooldownSaveable.mapItemCooldowns(this.getCooldowns()));
	}
}
