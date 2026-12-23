package me.pajic.affogatocore.config;

import me.fzzyhmstrs.fzzy_config.annotations.Version;
import me.fzzyhmstrs.fzzy_config.api.ConfigApi;
import me.fzzyhmstrs.fzzy_config.api.FileType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext;
import me.fzzyhmstrs.fzzy_config.util.Translatable;
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedAny;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.config.widget.ValidatedWideList;
import me.pajic.affogatocore.util.BlockXpReplacement;
import me.pajic.affogatocore.util.ItemStatModification;
import me.pajic.affogatocore.util.LootEntryReplacement;
import net.minecraft.network.chat.Component;
import net.peanuuutz.tomlkt.Toml;
import net.peanuuutz.tomlkt.TomlElement;
import net.peanuuutz.tomlkt.TomlLiteral;
import net.peanuuutz.tomlkt.TomlTable;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Function;

@SuppressWarnings({"unchecked", "rawtypes"})
@Version(version = 2)
public class ModConfig extends Config {

    public ModConfig() {
        super(AffogatoCore.id("config"));
    }

    @Override
    public void onSyncClient() {
        Preset.detect(this);
    }

    @Override
    public void onUpdateClient() {
        Preset.detect(this);
    }

    @Override
    public void onUpdateServer(@NotNull ServerUpdateContext context) {
        if (Preset.detect(this)) save();
    }

    @Override
    public void update(int deserializedVersion) {
        if (deserializedVersion < 2) {
            TomlElement misc = readOldConfig().get("misc");
            if (misc instanceof TomlTable miscTable && miscTable.get("suppressWorldgenReadWarning") instanceof TomlLiteral literal) {
                performance.suppressWorldgenReadWarning.validateAndSet(Boolean.parseBoolean(literal.getContent()));
            }
        }
    }

    private TomlTable readOldConfig() {
        if (fileType() != FileType.TOML) return TomlTable.Companion.getEmpty();
        File file = new File(ConfigApi.makeDir(getFolder(), getSubfolder()).getFirst(), getName() + FileType.TOML.suffix());
        try {
            return Toml.Default.parseToTomlTable(Files.readString(file.toPath()));
        } catch (Exception e) {
            AffogatoCore.LOGGER.warn("Failed to read old config values from {}", file, e);
            return TomlTable.Companion.getEmpty();
        }
    }

    public ValidatedEnum<Preset> preset = new ValidatedEnum<>(Preset.DISABLE_ALL);
    public Packs packs = new Packs();
    public ExhaustionValues exhaustionValues = new ExhaustionValues();
    public Loot loot = new Loot();
    public Worldgen worldgen = new Worldgen();
    public Experience experience = new Experience();
    public Combat combat = new Combat();
    public Performance performance = new Performance();
    public ModIntegration modIntegration = new ModIntegration();
    public ValidatedWideList<ItemStatModification> itemStats = wideList(
            new ValidatedAny<>(new ItemStatModification()),
            entry -> String.join(", ", entry.items)
    );
    public Misc misc = new Misc();
    public Debug debug = new Debug();

    private static <T> ValidatedWideList<T> wideList(ValidatedAny<T> field, Function<T, String> title) {
        return new ValidatedWideList<>(List.of(), ValidatedField.Companion.attachProvider(field, Translatable.Provider.Companion.getWIDGET_TITLE(), (entry, fallback) -> {
            String text = title.apply(entry);
            return text.isEmpty() ? fallback : Component.literal(text);
        }));
    }

    public static class Packs extends ConfigSection {
        public ValidatedBoolean earlyGameExtension = new ValidatedBoolean(false);
        public ValidatedBoolean recipeAdditions = new ValidatedBoolean(false);
        public ValidatedBoolean antiFarmPack = new ValidatedBoolean(false);
        public ValidatedBoolean villagerTradeRebalance = new ValidatedBoolean(false);
        public ValidatedBoolean structureShulkerBoxReplacement = new ValidatedBoolean(false);
    }

    public static class ExhaustionValues extends ConfigSection {
        public ValidatedFloat attack = new ValidatedFloat(0.1F);
        public ValidatedFloat blockAttack = new ValidatedFloat(0);
        public ValidatedFloat breakBlock = new ValidatedFloat(0.005F);
        public ValidatedFloat climb = new ValidatedFloat(0);
        public ValidatedFloat crawl = new ValidatedFloat(0);
        public ValidatedFloat drawRangedWeapon = new ValidatedFloat(0);
        public ValidatedFloat hungerEffectTick = new ValidatedFloat(0.005F);
        public ValidatedFloat jump = new ValidatedFloat(0.05F);
        public ValidatedFloat jumpSprint = new ValidatedFloat(0.2F);
        public ValidatedFloat naturalHealing = new ValidatedFloat(6.0F);
        public ValidatedFloat sneak = new ValidatedFloat(0);
        public ValidatedFloat sprint = new ValidatedFloat(0.1F);
        public ValidatedFloat swimFast = new ValidatedFloat(0.01F);
        public ValidatedFloat swimSlow = new ValidatedFloat(0.01F);
        public ValidatedFloat takeDamage = new ValidatedFloat(0.1F);
        public ValidatedFloat throwWeapon = new ValidatedFloat(0);
    }

    public static class Loot extends ConfigSection {
        public ValidatedWideList<LootEntryReplacement> lootEntryReplacements = wideList(
                new ValidatedAny<>(new LootEntryReplacement()),
                entry -> entry.originalItem.get().isEmpty() ? "" : entry.originalItem.get() + " → " + entry.replacementCount.get() + "x " + entry.replacementItem.get()
        );
        public ValidatedMap<String, Double> totemMap = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedString())
                .valueHandler(new ValidatedDouble(0.0, 1.0, 0.0))
                .build();
        public ValidatedBoolean emeraldBlockResetsVaults = new ValidatedBoolean(false);
        public ValidatedList<String> randomLootExcludedEnchantments = new ValidatedString().toList();
        public ValidatedBoolean channelingAndRiptideFromElderGuardians = new ValidatedBoolean(false);
        public ValidatedBoolean frostWalkerInIceBox = new ValidatedBoolean(false);
        public ValidatedDouble frostWalkerIceBoxChance = new ValidatedDouble(1, 1, 0);
        public ValidatedBoolean cursesOnlyInDesertPyramids = new ValidatedBoolean(false);
        public ValidatedDouble curseEnchantedBookChance = new ValidatedDouble(0.5, 1, 0);
    }

    public static class Worldgen extends ConfigSection {
        public ValidatedBoolean allowAncientDebrisAirExposure = new ValidatedBoolean(false);
        public ValidatedInt ancientDebrisLargeSize = new ValidatedInt(3);
        public ValidatedInt ancientDebrisSmallSize = new ValidatedInt(2);
        public ValidatedInt ancientDebrisMinAmount = new ValidatedInt(0);
        public ValidatedBoolean removeAncientDebrisHeightLimit = new ValidatedBoolean(false);
    }

    public static class Experience extends ConfigSection {
        public ValidatedMap<String, Double> recipeXpSwapByResult = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedString())
                .valueHandler(new ValidatedDouble(0))
                .build();
        public ValidatedMap<String, Double> recipeXpSwapByInput = (new ValidatedMap.Builder())
                .keyHandler(new ValidatedString())
                .valueHandler(new ValidatedDouble(0))
                .build();
        public ValidatedBoolean noCookingRecipeXp = new ValidatedBoolean(false);
        public ValidatedWideList<BlockXpReplacement> blockXpReplacements = wideList(
                new ValidatedAny<>(new BlockXpReplacement()),
                entry -> entry.blocks.isEmpty() ? "" : String.join(", ", entry.blocks) + " (" + entry.minXp.get() + "-" + entry.maxXp.get() + " XP)"
        );
        public ValidatedBoolean noEnderDragonXpAfterFirst = new ValidatedBoolean(false);
        public ValidatedBoolean noFishingXp = new ValidatedBoolean(false);
        public ValidatedBoolean noMobXpDrops = new ValidatedBoolean(false);
        public ValidatedBoolean noXpFromTrading = new ValidatedBoolean(false);
    }

    public static class Combat extends ConfigSection {
        public ValidatedFloat eatTimeIncrease = new ValidatedFloat(0);
        public ValidatedBoolean eatCancel = new ValidatedBoolean(false);
        public ValidatedFloat ravagerRoarKnockbackMult = new ValidatedFloat(1.0F);
        public ValidatedInt drownedTridentThrowDelay = new ValidatedInt(40);
        public ValidatedFloat shieldProjectileDamageDivisor = new ValidatedFloat(1);
    }

    public static class Performance extends ConfigSection {
        public ValidatedBoolean fastEntityCollisions = new ValidatedBoolean(false);
        public ValidatedBoolean avoidChunkGenerationWaits = new ValidatedBoolean(false);
        public ValidatedBoolean suppressWorldgenReadWarning = new ValidatedBoolean(false);
    }

    public static class Misc extends ConfigSection {
        public ValidatedBoolean hardDifficultyDefault = new ValidatedBoolean(false);
        public ValidatedBoolean noRapidHealing = new ValidatedBoolean(false);
        public ValidatedBoolean noRiptideInRain = new ValidatedBoolean(false);
        public ValidatedBoolean nightVisionNuke = new ValidatedBoolean(false);
        public ValidatedInt torchLightLevel = new ValidatedInt(14);
        public ValidatedInt copperTorchLightLevel = new ValidatedInt(14);
        public ValidatedFloat iceFriction = new ValidatedFloat(0.98F);
        public ValidatedFloat blueIceFriction = new ValidatedFloat(0.989F);
        public ValidatedBoolean hoglinSpawnOnlyOnCrimsonNylium = new ValidatedBoolean(false);
        public ValidatedBoolean frostWalkerEarlyTrigger = new ValidatedBoolean(false);
        public ValidatedBoolean ironMinesObsidian = new ValidatedBoolean(false);
        public ValidatedBoolean moreStoneTypesInStoneCraftingRecipes = new ValidatedBoolean(false);
        public ValidatedBoolean noVillagerRerolling = new ValidatedBoolean(false);
        public ValidatedBoolean guidanceAdvancements = new ValidatedBoolean(false);
        public ValidatedBoolean smoothOldMinecarts = new ValidatedBoolean(false);
        public ValidatedBoolean rightClickHarvest = new ValidatedBoolean(false);
        public ValidatedBoolean noPistonDuping = new ValidatedBoolean(false);
        public ValidatedBoolean villagerWeddingRings = new ValidatedBoolean(false);
        public ValidatedInt weddingRingReputation = new ValidatedInt(20, 100, -100);
        public ValidatedInt weddingRingReputationReward = new ValidatedInt(5, 25, 0);
        public ValidatedDouble villagerTwinChance = new ValidatedDouble(0.0, 1, 0);
        public ValidatedDouble villagerTripletChance = new ValidatedDouble(0.0, 1, 0);
        public ValidatedDouble enchantedTradeCostMultiplier = new ValidatedDouble(1.0, 10, 0.1);
        public ValidatedDouble gearTradeCostMultiplier = new ValidatedDouble(1.0, 10, 0.1);
        public ValidatedDouble produceTradeCostMultiplier = new ValidatedDouble(1.0, 10, 0.1);
    }

    public static class ModIntegration extends ConfigSection {
        public ValidatedInt fdCakeSliceFoodLevel = new ValidatedInt(2);
        public ValidatedFloat fdCakeSliceSaturationLevel = new ValidatedFloat(0.1F);
        public ValidatedBoolean clifftreeShipwreckJigsawFix = new ValidatedBoolean(false);
        public ValidatedBoolean clifftreeSereneSeasonsBiomeTags = new ValidatedBoolean(false);
        public ValidatedBoolean enderscapeStunBurstInEndCities = new ValidatedBoolean(false);
        public ValidatedDouble enderscapeStunBurstChance = new ValidatedDouble(0.05, 1, 0);
        public ValidatedBoolean chalkVillageLootOnly = new ValidatedBoolean(false);
        public ValidatedBoolean dntPenchantEnchantmentTags = new ValidatedBoolean(false);
    }

    public static class Debug extends ConfigSection {
        public ValidatedBoolean exportJsonPatches = new ValidatedBoolean(false);
    }
}
