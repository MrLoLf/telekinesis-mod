package net.mrlolf.telekinesis.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.mrlolf.telekinesis.event.EntityItemDropEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public abstract class EntityItemDropMixin extends Entity {
    @Shadow
    public abstract Player getLastHurtByPlayer();

    @Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), cancellable = true)
    private void generateEntityItemDropEvent(ServerLevel level, DamageSource source, boolean causedByPlayer,
            ResourceKey<LootTable> identifier, Consumer<ItemStack> consumer, CallbackInfo ci) {
        
        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, (LivingEntity) (Object) this)
                .withParameter(LootContextParams.ORIGIN, position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
        Player lastDamagePlayer = getLastHurtByPlayer();
        if (causedByPlayer && lastDamagePlayer != null) {
            builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, lastDamagePlayer)
                    .withLuck(lastDamagePlayer.getLuck());
        }
        LootParams lootParams = builder.create(LootContextParamSets.ENTITY);
        boolean shouldDrop = EntityItemDropEvent.EVENT.invoker().onEntityItemDrop(source, causedByPlayer,
                level.getServer().reloadableRegistries().getLootTable(identifier), lootParams, level,
                itemStack -> super.spawnAtLocation(level, itemStack));
        if (!shouldDrop) {
            ci.cancel();
        }
    }

    public EntityItemDropMixin(EntityType<?> type, Level world) {
        super(type, world);
    }
}
