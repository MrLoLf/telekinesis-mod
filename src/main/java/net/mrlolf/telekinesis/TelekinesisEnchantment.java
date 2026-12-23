package net.mrlolf.telekinesis;

import net.minecraft.resources.Identifier;

/**
 * Enchantment definition is data-driven in Minecraft 26.4.1:
 * see data/telekinesis/enchantment/telekinesis.json.
 * This class only carries the enchantment's registry id.
 */
public final class TelekinesisEnchantment {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("telekinesis", "telekinesis");

    private TelekinesisEnchantment() {
    }
}
