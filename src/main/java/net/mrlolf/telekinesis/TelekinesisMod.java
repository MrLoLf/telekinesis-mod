package net.mrlolf.telekinesis;

import net.mrlolf.telekinesis.event.BlockItemDropEvent;
import net.mrlolf.telekinesis.event.EntityItemDropEvent;
import net.mrlolf.telekinesis.interfaces.PlayerTelekinesisTracker;
import net.fabricmc.api.ModInitializer;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import java.util.List;

import static net.minecraft.world.level.block.Block.popResource;

public class TelekinesisMod implements ModInitializer {
	private static Holder<Enchantment> cachedEnchantment;

	private static Holder<Enchantment> getEnchantment(Level world) {
		if (cachedEnchantment == null) {
			if (!(world instanceof ServerLevel serverLevel)) {
				throw new IllegalStateException("Telekinesis enchantment lookup requires a server level");
			}
			cachedEnchantment = serverLevel.getServer().registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT)
					.getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, TelekinesisEnchantment.ID));
		}
		return cachedEnchantment;
	}

	@Override
	public void onInitialize() {
		BlockItemDropEvent.EVENT.register((state, world, pos, blockEntity, entity, stack, drops) -> {
			// Tall block logic
			if (entity == null) {
				// Get all players that have enchantment in 5 block radius
				List<Player> players = world.getEntitiesOfClass(Player.class, new AABB(pos.getX() - 5, pos.getY() - 32, pos.getZ() - 5, pos.getX() + 5, pos.getY() + 32, pos.getZ() + 5),
						playerEntity -> EnchantmentHelper.getItemEnchantmentLevel(getEnchantment(world), playerEntity.getMainHandItem()) > 0);
				if (players.isEmpty()) {
					return true;
				} else {
					// Find player that broke the block
					Player player = null;
					for (Player playerEntity : players) {
						// Is the block break within one tick and one block of this player's last telekinesis block break?
						if (((PlayerTelekinesisTracker)playerEntity).checkTelekinesisTick(world.getGameTime())
							&& pos.closerThan(((PlayerTelekinesisTracker)playerEntity).getLastTelekinesisBlockPos(), 2)) {
							player = playerEntity;
							break;
						}
					}
					if (player == null) {
						return true;
					}
					// Insert drops into inventory
					Player finalPlayer = player;
					drops.forEach(itemStack -> {
						if (!finalPlayer.getInventory().add(itemStack)) {
							popResource(world, pos, itemStack);
						}
					});
					((PlayerTelekinesisTracker) player).setLastTelekinesisBreak(pos, world.getGameTime());
					return false;
				}
			}

			// Normal player block break
			if (EnchantmentHelper.getItemEnchantmentLevel(getEnchantment(world), stack) > 0) {
				// get player object
				Player player = world.getPlayerByUUID(entity.getUUID());
				if (player == null) {
					return true;
				}

				// insert drops into inventory
				drops.forEach(itemStack -> {
					if (!player.getInventory().add(itemStack)) {
						popResource(world, pos, itemStack);
					}
				});

				((PlayerTelekinesisTracker) player).setLastTelekinesisBreak(pos, world.getGameTime());
				return false;
			}
			return true;
		});

		EntityItemDropEvent.EVENT.register((source, causedByPlayer, lootTable, lootParams, world, entityDropStack) -> {
			if (causedByPlayer) {
				Entity attacker = source.getEntity();
				if (attacker == null) {
					return true;
				}

				Player player = world.getPlayerByUUID(attacker.getUUID());
				if (player == null) {
					return true;
				}

				// TODO: what if the weapon is in off hand?
				ItemStack playerWeapon = player.getMainHandItem();
				if (playerWeapon.isEnchanted() && EnchantmentHelper.getItemEnchantmentLevel(getEnchantment(world), playerWeapon) > 0) {
					lootTable.getRandomItems(lootParams, itemStack -> {
						if (!player.getInventory().add(itemStack)) {
							entityDropStack.dropStack(itemStack);
						}
					});
					return false;
				}
			}
			return true;
		});
	}
}
