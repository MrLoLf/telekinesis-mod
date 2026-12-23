package net.mrlolf.telekinesis.event;

import net.mrlolf.telekinesis.interfaces.EntityDropStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

public interface EntityItemDropEvent {
    Event<EntityItemDropEvent> EVENT = EventFactory.createArrayBacked(
            EntityItemDropEvent.class,
            (listeners) -> (source, causedByPlayer, lootTable, lootParams, world, dropStack) -> {
                for (EntityItemDropEvent callback : listeners) {
                    boolean result = callback.onEntityItemDrop(source, causedByPlayer, lootTable, lootParams, world, dropStack);

                    if (!result) {
                        return false;
                    }
                }
                return true;
            }
    );

    /**
     * @param lootContext constructed loot table
     * @return false if normal item drop should not happen
     * */
    boolean onEntityItemDrop(DamageSource source, boolean causedByPlayer, LootTable lootTable, LootParams lootParams, Level world, EntityDropStack dropStack);
}
