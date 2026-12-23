package net.mrlolf.telekinesis;

import net.minecraft.resources.ResourceLocation;

/**
 * Enchantment definition is data-driven in Minecraft 1.21.11 and later:
 * see data/telekinesis/enchantment/telekinesis.json.
 * This class only carries the enchantment's registry id.
 */
public final class TelekinesisEnchantment {
    public static final ResourceLocation ID = new ResourceLocation("telekinesis", "telekinesis");

    private TelekinesisEnchantment() {
    }
}
