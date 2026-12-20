package me.pajic.affogatocore.mixson.events;

import me.pajic.affogatocore.AffogatoCoreClient;
import me.pajic.affogatocore.mixson.MixsonHelper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AssetEvents {

    public static void register() {
        MixsonHelper.registerMultiJson(
                "Disable BetterGrass layer feature",
                index -> index.id().getPath().startsWith("bettergrass/layer_types/"),
                context -> {
                    if (AffogatoCoreClient.CONFIG.disableLBGLayers.get()) context.markForDeletion(true);
                }
        );
        MixsonHelper.registerMultiText(
                "Cringe Modded Splash Text Obliterator",
                index -> !index.id().getNamespace().equals("minecraft") && index.id().getPath().contains("texts/splashes"),
                context -> {
                    if (AffogatoCoreClient.CONFIG.deleteModdedSplashTexts.get()) context.setFile("");
                }
        );
        MixsonHelper.registerMultiText(
                "Delight-map biome block light tint fix",
                MixsonHelper.FRAGMENT_SHADER,
                index -> index.id().toString().equals("minecraft:shaders/core/lightmap"),
                context -> {
                    if (!AffogatoCoreClient.CONFIG.delightMapBlockLightTintFix.get()) return;
                    String file = context.getFile();
                    if (!file.contains("eg_delight_map")) return;
                    Matcher matcher = DELIGHT_MAP_BLOCK_LIGHT_FUNCTION.matcher(file);
                    if (matcher.find()) context.setFile(matcher.replaceFirst(Matcher.quoteReplacement(DELIGHT_MAP_BLOCK_LIGHT_REPLACEMENT)));
                }
        );
        MixsonHelper.registerMultiText(
                "Delight-map block light falloff fix",
                MixsonHelper.FRAGMENT_SHADER,
                index -> index.id().toString().equals("minecraft:shaders/core/lightmap"),
                context -> {
                    if (!AffogatoCoreClient.CONFIG.delightMapLightFalloffFix.get()) return;
                    String file = context.getFile();
                    if (!file.contains("eg_delight_map")) return;
                    Matcher cutoff = DELIGHT_MAP_BLOCK_CUTOFF.matcher(file);
                    if (cutoff.find()) file = cutoff.replaceFirst(Matcher.quoteReplacement(DELIGHT_MAP_BLOCK_CUTOFF_REPLACEMENT));
                    else AffogatoCoreClient.LOGGER.warn("Couldn't find the Delight-map block light cutoff, skipping");
                    Matcher brightness = DELIGHT_MAP_BRIGHTNESS.matcher(file);
                    if (brightness.find()) file = brightness.replaceFirst(Matcher.quoteReplacement(DELIGHT_MAP_BRIGHTNESS_REPLACEMENT));
                    else AffogatoCoreClient.LOGGER.warn("Couldn't find the Delight-map brightness adjustment, skipping");
                    context.setFile(file);
                }
        );
        MixsonHelper.registerMultiText(
                "Delight-map color rounding fix",
                MixsonHelper.SHADER_INCLUDE,
                index -> index.id().toString().equals("eg_delight_map:shaders/include/util"),
                context -> {
                    if (!AffogatoCoreClient.CONFIG.delightMapBlockLightTintFix.get()) return;
                    context.setFile(context.getFile().replace("ivec3(col*255.)", "ivec3(round(col*255.))"));
                }
        );
        MixsonHelper.registerMultiText(
                "Freshly Modded guard hat fix",
                MixsonHelper.EMF_PART_MODEL,
                index -> index.id().toString().equals("semos:entity_animations/non_library_files/humanoids/model_specific/fmrp/guard_villagers_2"),
                context -> {
                    if (!AffogatoCoreClient.CONFIG.freshlyModdedGuardHatFix.get()) return;
                    Matcher matcher = FRESHLY_MODDED_GUARD_HAT_FOLLOWING.matcher(context.getFile());
                    if (matcher.find()) context.setFile(matcher.replaceFirst(Matcher.quoteReplacement(FRESHLY_MODDED_GUARD_HAT_FOLLOWING_REPLACEMENT)));
                }
        );
    }

    private static final Pattern FRESHLY_MODDED_GUARD_HAT_FOLLOWING = Pattern.compile(
            "\"hat\\.rx\"\\s*:\\s*\"head\\.rx\".*?\"hat\\.tz\"\\s*:\\s*\"head\\.tz\"",
            Pattern.DOTALL
    );

    private static final String FRESHLY_MODDED_GUARD_HAT_FOLLOWING_REPLACEMENT = """
            "varb.following_hat":"true",
            			"hat.rx":"hat.rx",
            			"hat.ry":"hat.ry",
            			"hat.rz":"hat.rz",
            			"hat.tx":"hat.tx",
            			"hat.ty":"if(is_riding,hat.ty-6,if(varb.in_water,hat.ty-10,hat.ty))",
            			"hat.tz":"hat.tz\"""";

    private static final Pattern DELIGHT_MAP_BLOCK_LIGHT_FUNCTION = Pattern.compile(
            "vec3 getAdjustedBlockLightColour\\(float level\\) \\{.*?\\n}",
            Pattern.DOTALL
    );

    private static final Pattern DELIGHT_MAP_BLOCK_CUTOFF = Pattern.compile(
            "float clamped = clamp\\(curvedLevel - 0\\.05, 0, 1\\);"
    );

    private static final String DELIGHT_MAP_BLOCK_CUTOFF_REPLACEMENT =
            "float clamped = clamp((curvedLevel - 0.0106383) / 0.9893617, 0, 1);";

    private static final Pattern DELIGHT_MAP_BRIGHTNESS = Pattern.compile(
            "\\} else \\{\\s*color \\+= \\(getBrightnessFactor\\(\\) - 0\\.2\\) / 4\\.0;\\s*}"
    );

    private static final String DELIGHT_MAP_BRIGHTNESS_REPLACEMENT = """
            } else {
                    color = clamp(color, 0.0, 1.0);
                    float maxComponent = max(max(color.x, color.y), color.z);
                    float maxInverted = 1.0 - maxComponent;
                    float maxScaled = 1.0 - maxInverted * maxInverted * maxInverted * maxInverted;
                    vec3 notGammaColour = maxComponent > 0.0 ? color * (maxScaled / maxComponent) : color;
                    color = mix(color, notGammaColour, clamp(getBrightnessFactor(), 0.0, 1.0));
                }""";

    private static final String DELIGHT_MAP_BLOCK_LIGHT_REPLACEMENT = """
            vec3 getAdjustedBlockLightColour(float level) {
                vec3 base = OVERWORLD_BLOCK_LIGHT_COLOUR;
                if(isInEnd()) {
                    base = END_BLOCK_LIGHT_COLOUR;
                } else if(isInNether()) {
                    base = NETHER_BLOCK_LIGHT_COLOUR;
                }
                return clamp(base * BLOCK_LIGHT_TINT / tovec(0xffd88c), 0.0, 1.0);
            }""";
}
