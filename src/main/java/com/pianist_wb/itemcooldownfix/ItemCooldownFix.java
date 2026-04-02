package com.pianist_wb.itemcooldownfix;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = ItemCooldownFix.MODID, dist = Dist.DEDICATED_SERVER)
public class ItemCooldownFix {
    public static final String MODID = "itemcooldownfix";

    public ItemCooldownFix(IEventBus modEventBus, ModContainer modContainer) {
    }
}
