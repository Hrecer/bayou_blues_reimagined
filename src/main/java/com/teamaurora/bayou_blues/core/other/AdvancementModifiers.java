package com.teamaurora.bayou_blues.core.other;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.EffectsChangedTrigger;
import net.minecraft.advancements.critereon.MobEffectsPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads {@code data/<namespace>/advancement_modifiers/*.json} and patches vanilla advancements
 * in place after they are built. Self-contained replacement for Blueprint's advancement
 * modifiers, so the patches work with no third-party library installed; the directory is
 * deliberately NOT {@code modifiers/advancements}, which Blueprint scans in every namespace
 * with its own format.
 *
 * <pre>
 * {
 *   "advancement": "minecraft:husbandry/balanced_diet" | ["ns:path", ...],
 *   "conditions": [ ...optional forge conditions, gate the whole file... ],
 *   "modifiers": [
 *     { "type": "criteria" | "effects_changed", "conditions": [ ...optional... ], "config": { ... } }
 *   ]
 * }
 * </pre>
 * {@code criteria}: adds entries to the criteria map and APPENDS rows to requirements.
 * {@code effects_changed}: adds (or with {@code removes:true} removes) effects on an existing
 * effects_changed criterion.
 */
public class AdvancementModifiers extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DIRECTORY = "advancement_modifiers";
    private static final Map<ResourceLocation, List<Modifier>> MODIFIERS = new ConcurrentHashMap<>();

    public AdvancementModifiers() {
        super(new Gson(), DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager, ProfilerFiller profiler) {
        MODIFIERS.clear();
        objects.forEach((file, json) -> {
            // The reload listener scans every namespace; only ours uses this format.
            if (!file.getNamespace().equals(BayouBlues.MOD_ID) || file.getPath().startsWith("_")) {
                return;
            }
            try {
                JsonObject root = json.getAsJsonObject();
                if (!CraftingHelper.processConditions(root, "conditions", ICondition.IContext.TAGS_INVALID)) {
                    return;
                }
                List<ResourceLocation> targets = readTargets(root);
                JsonArray modifiersJson = GsonHelper.getAsJsonArray(root, "modifiers");
                for (ResourceLocation target : targets) {
                    List<Modifier> list = MODIFIERS.computeIfAbsent(target, k -> new ArrayList<>());
                    for (JsonElement element : modifiersJson) {
                        JsonObject entry = element.getAsJsonObject();
                        JsonArray conditions = entry.has("conditions") ? GsonHelper.getAsJsonArray(entry, "conditions") : null;
                        list.add(new Modifier(
                                GsonHelper.getAsString(entry, "type"),
                                conditions,
                                GsonHelper.getAsJsonObject(entry, "config")));
                    }
                }
            } catch (Exception e) {
                LOGGER.error("Failed to parse advancement modifier {}", file, e);
            }
        });
        LOGGER.info("Loaded advancement modifiers for {} advancements", MODIFIERS.size());
    }

    private static List<ResourceLocation> readTargets(JsonObject root) {
        JsonElement element = root.get("advancement");
        if (element == null) {
            throw new JsonSyntaxException("Missing advancement");
        }
        List<ResourceLocation> targets = new ArrayList<>();
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(e -> targets.add(ResourceLocation.parse(e.getAsString())));
        } else {
            targets.add(ResourceLocation.parse(element.getAsString()));
        }
        return targets;
    }

    /** Applies all parsed modifiers to the already-loaded advancements. Runs after vanilla load. */
    public static void applyToLoaded(ReloadableServerResources resources) {
        ServerAdvancementManager manager = resources.getAdvancements();
        MODIFIERS.forEach((id, modifiers) -> {
            Advancement advancement = manager.getAdvancement(id);
            if (advancement == null) {
                return;
            }
            for (Modifier modifier : modifiers) {
                try {
                    if (modifier.conditions() != null
                            && !CraftingHelper.processConditions(modifier.conditions(), ICondition.IContext.TAGS_INVALID)) {
                        continue;
                    }
                    switch (modifier.type()) {
                        case "effects_changed" -> applyEffectsChanged(advancement, modifier.config());
                        case "criteria" -> applyCriteria(advancement, modifier.config(), resources);
                        default -> LOGGER.warn("Unknown advancement modifier type '{}' for {}", modifier.type(), id);
                    }
                    LOGGER.info("Applied '{}' modifier to {}", modifier.type(), id);
                } catch (Exception e) {
                    LOGGER.error("Failed to apply '{}' modifier to {}", modifier.type(), id, e);
                }
            }
        });
    }

    // Adds the configured effects to the predicate of an existing effects_changed criterion.
    private static void applyEffectsChanged(Advancement advancement, JsonObject config) {
        String criteriaKey = GsonHelper.getAsString(config, "criteria");
        boolean removes = GsonHelper.getAsBoolean(config, "removes", false);

        Criterion criterion = advancement.getCriteria().get(criteriaKey);
        if (criterion == null || !(criterion.getTrigger() instanceof EffectsChangedTrigger.TriggerInstance instance)) {
            LOGGER.warn("effects_changed modifier could not find a valid '{}' criterion", criteriaKey);
            return;
        }

        MobEffectsPredicate extra = MobEffectsPredicate.fromJson(config.get("effects"));
        var target = instance.effects.effects;
        var source = extra.effects;
        if (removes) {
            source.keySet().forEach(target::remove);
        } else {
            target.putAll(source);
        }
    }

    // Appends the configured criteria entries and their requirement rows to the advancement.
    private static void applyCriteria(Advancement advancement, JsonObject config, ReloadableServerResources resources) {
        JsonObject criteriaJson = GsonHelper.getAsJsonObject(config, "criteria");
        // Reuse vanilla's parse path so trigger/conditions match exactly.
        DeserializationContext context = new DeserializationContext(advancement.getId(), resources.getLootData());
        Map<String, Criterion> parsed = Criterion.criteriaFromJson(criteriaJson, context);

        Map<String, Criterion> criteria = new HashMap<>(advancement.getCriteria());
        criteria.putAll(parsed);

        String[][] requirements = advancement.getRequirements();
        if (config.has("requirements")) {
            JsonArray requirementsJson = GsonHelper.getAsJsonArray(config, "requirements");
            String[][] merged = new String[requirements.length + requirementsJson.size()][];
            System.arraycopy(requirements, 0, merged, 0, requirements.length);
            for (int i = 0; i < requirementsJson.size(); i++) {
                JsonArray row = GsonHelper.convertToJsonArray(requirementsJson.get(i), "requirements[" + i + "]");
                String[] values = new String[row.size()];
                for (int j = 0; j < row.size(); j++) {
                    values[j] = GsonHelper.convertToString(row.get(j), "requirements[" + i + "][" + j + "]");
                }
                merged[requirements.length + i] = values;
            }
            requirements = merged;
        }

        advancement.criteria = criteria;
        advancement.requirements = requirements;
    }

    public record Modifier(String type, JsonArray conditions, JsonObject config) {
    }
}
