package net.mrlolf.telekinesis.interfaces;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public interface EntityDropStack {
    ItemEntity dropStack(ItemStack stack);
}
