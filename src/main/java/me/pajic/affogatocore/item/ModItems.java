package me.pajic.affogatocore.item;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.tag.ModTags;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

public class ModItems {

    private static final ToolMaterial FLINT = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL,
            ToolMaterial.WOOD.durability(),
            ToolMaterial.WOOD.speed(),
            ToolMaterial.WOOD.attackDamageBonus(),
            ToolMaterial.WOOD.enchantmentValue(),
            ModTags.FLINT_TOOL_MATERIALS
    );

    public static final Item FLINT_PICKAXE = registerEarlyGameChangesItem(
            "flint_pickaxe", new Item.Properties().pickaxe(FLINT, 1.0F, -2.8F)
    );
    public static final Item FLINT_AXE = registerEarlyGameChangesItem(
            "flint_axe", new Item.Properties().axe(FLINT, 6.0F, -3.2F)
    );
    public static final Item FLINT_SWORD = registerEarlyGameChangesItem(
            "flint_sword", new Item.Properties().sword(FLINT, 3.0F, -2.4F)
    );
    public static final Item FLINT_SHOVEL = registerEarlyGameChangesItem(
            "flint_shovel", new Item.Properties().shovel(FLINT, 1.5F, -3.0F)
    );
    public static final Item FLINT_HOE = registerEarlyGameChangesItem(
            "flint_hoe", new Item.Properties().hoe(FLINT, 0.0F, -3.0F)
    );
    public static final Item FLINT_SPEAR = registerEarlyGameChangesItem(
            "flint_spear", new Item.Properties().spear(FLINT, 0.65F, 0.7F, 0.75F, 5.0F, 14.0F, 10.0F, 5.1F, 15.0F, 4.6F)
    );
    public static final Item FLINT_AXE_HEAD = registerEarlyGameChangesItem("flint_axe_head", new Item.Properties());
    public static final Item WEDDING_RING = registerModItem(
            "wedding_ring", new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON), AffogatoCore.CONFIG.misc.villagerWeddingRings.get()
    );

    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries ->
                entries.insertBefore(Items.COPPER_SHOVEL, FLINT_AXE_HEAD, FLINT_SHOVEL, FLINT_PICKAXE, FLINT_AXE, FLINT_HOE)
        );
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.insertBefore(Items.COPPER_AXE, FLINT_AXE);
            entries.insertBefore(Items.COPPER_SWORD, FLINT_SWORD);
            entries.insertBefore(Items.COPPER_SPEAR, FLINT_SPEAR);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries ->
                entries.insertAfter(Items.NAME_TAG, WEDDING_RING)
        );
    }

    private static Item registerEarlyGameChangesItem(String name, Item.Properties properties) {
        return registerModItem(name, properties, AffogatoCore.CONFIG.packs.earlyGameExtension.get());
    }

    private static Item registerModItem(String name, Item.Properties properties, boolean enabled) {
        return Registry.register(BuiltInRegistries.ITEM, AffogatoCore.id(name), new ModItem(properties, name, enabled));
    }
}
