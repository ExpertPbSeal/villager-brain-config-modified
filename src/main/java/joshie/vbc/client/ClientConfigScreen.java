package joshie.vbc.client;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionFlag;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.api.utils.OptionUtils;
import dev.isxander.yacl3.gui.RequireRestartScreen;
import dev.isxander.yacl3.gui.YACLScreen;
import joshie.vbc.config.ConfigManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static joshie.vbc.VillagerBrainConfig.LOGGER;

public final class ClientConfigScreen {
    private static final String COLUMN_KEY = "villager_brain_config.config.table.key";
    private static final String COLUMN_VALUE = "villager_brain_config.config.table.value";
    private static final String COLUMN_BLOCK = "villager_brain_config.config.table.block";
    private static final String COLUMN_RADIUS = "villager_brain_config.config.table.radius";
    private static final String COLUMN_PENALTY = "villager_brain_config.config.table.penalty";

    private static boolean lastSaveWrote;
    private static final OptionFlag RESTART = client -> {
        if (lastSaveWrote) {
            lastSaveWrote = false;
            client.setScreen(new RequireRestartScreen(client.screen));
        }
    };

    private ClientConfigScreen() {
    }

    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> build(parent, ConfigDraft.load()));
    }

    static YACLScreen build(Screen parent, ConfigDraft draft) {
        Supplier<Screen> screenBuilder = () -> build(parent, draft);
        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("villager_brain_config.config.title"))
                .save(() -> save(draft));
        builder.category(generalCategory(draft, screenBuilder));
        builder.category(globalCategory(draft, screenBuilder));
        builder.category(professionsCategory(draft));
        return (YACLScreen) builder.build().generateScreen(parent);
    }

    static void save(ConfigDraft draft) {
        lastSaveWrote = false;
        ConfigDraft.Result result = draft.toConfig();
        if (!result.ok()) {
            for (String error : result.errors()) {
                LOGGER.error("Config not saved: {}", error);
            }
            MutableComponent notice = Component.translatable("villager_brain_config.config.save.invalid", result.errors().size())
                    .withStyle(ChatFormatting.RED);
            int shown = Math.min(3, result.errors().size());
            for (int i = 0; i < shown; i++) {
                notice.append("\n").append(Component.literal(result.errors().get(i)).withStyle(ChatFormatting.GRAY));
            }
            message(notice);
            return;
        }
        if (ConfigManager.saveConfig(result.config())) {
            lastSaveWrote = true;
            LOGGER.info("Saved villager config");
        } else {
            message(Component.translatable("villager_brain_config.config.save.failed").withStyle(ChatFormatting.RED));
        }
    }

    private static ConfigCategory generalCategory(ConfigDraft draft, Supplier<Screen> screenBuilder) {
        return ConfigCategory.createBuilder()
                .name(Component.translatable("villager_brain_config.config.category.general"))
                .tooltip(Component.translatable("villager_brain_config.config.category.general.tooltip"))
                .option(LabelOption.create(Component.translatable("villager_brain_config.config.restart_notice").withStyle(ChatFormatting.GOLD)))
                .option(LabelOption.create(Component.translatable("villager_brain_config.config.active_session_notice")))
                .option(LabelOption.create(Component.translatable("villager_brain_config.config.multiplayer_notice")))
                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("villager_brain_config.config.group.pathfinding"))
                        .option(integerOption("villager_brain_config.config.option.max_fall_distance",
                                "villager_brain_config.config.option.max_fall_distance.desc",
                                draft.initialMaxFallDistance(), draft::maxFallDistance, draft::setMaxFallDistance, 0))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("villager_brain_config.config.group.behaviour"))
                        .option(booleanOption("villager_brain_config.config.option.ban_work_stroll",
                                "villager_brain_config.config.option.ban_work_stroll.desc",
                                draft.initialBanWorkStroll(), draft::banWorkStroll, draft::setBanWorkStroll))
                        .option(integerOption("villager_brain_config.config.option.idle_walk_target_interval",
                                "villager_brain_config.config.option.idle_walk_target_interval.desc",
                                draft.initialIdleWalkTargetInterval(), draft::idleWalkTargetInterval, draft::setIdleWalkTargetInterval, 0))
                        .option(booleanOption("villager_brain_config.config.option.idle_interval_covers_look_target",
                                "villager_brain_config.config.option.idle_interval_covers_look_target.desc",
                                draft.initialIdleIntervalCoversLookTarget(), draft::idleIntervalCoversLookTarget, draft::setIdleIntervalCoversLookTarget))
                        .build())
                .group(penaltyGroup("villager_brain_config.config.list.actions",
                        "villager_brain_config.config.list.actions.desc",
                        draft.global().actions(), screenBuilder))
                .build();
    }

    private static ConfigCategory globalCategory(ConfigDraft draft, Supplier<Screen> screenBuilder) {
        ConfigDraft.Section section = draft.global();
        return ConfigCategory.createBuilder()
                .name(Component.translatable("villager_brain_config.config.category.global"))
                .tooltip(Component.translatable("villager_brain_config.config.category.global.tooltip"))
                .group(penaltyGroup("villager_brain_config.config.list.walk_on",
                        "villager_brain_config.config.list.walk_on.desc", section.walkOn(), screenBuilder))
                .group(penaltyGroup("villager_brain_config.config.list.walk_through",
                        "villager_brain_config.config.list.walk_through.desc", section.walkThrough(), screenBuilder))
                .group(avoidGroup("villager_brain_config.config.list.avoids",
                        "villager_brain_config.config.list.avoids.desc", section.avoids(), screenBuilder))
                .build();
    }

    private static ConfigCategory professionsCategory(ConfigDraft draft) {
        ConfigCategory.Builder builder = ConfigCategory.createBuilder()
                .name(Component.translatable("villager_brain_config.config.category.professions"))
                .tooltip(Component.translatable("villager_brain_config.config.category.professions.tooltip"))
                .option(LabelOption.create(Component.translatable("villager_brain_config.config.profession.pick")));
        for (String id : professionIds(draft)) {
            builder.option(professionButton(draft, id));
        }
        return builder.build();
    }

    private static ButtonOption professionButton(ConfigDraft draft, String id) {
        ConfigDraft.Section section = draft.section(id);
        ResourceLocation resource = ResourceLocation.tryParse(id);
        boolean registered = resource != null && BuiltInRegistries.VILLAGER_PROFESSION.containsKey(resource);
        String statusKey = !section.hasEntries()
                ? "villager_brain_config.config.profession.empty"
                : registered
                ? "villager_brain_config.config.profession.registered"
                : "villager_brain_config.config.profession.configured_only";
        MutableComponent description = Component.literal(id).append(" - ").append(Component.translatable(statusKey));
        if (section.hasDefault()) {
            description.append("\n").append(Component.translatable("villager_brain_config.config.profession.default_ignored")
                    .withStyle(ChatFormatting.RED));
        }
        return ButtonOption.createBuilder()
                .name(professionName(id))
                .text(Component.translatable("villager_brain_config.config.profession.open"))
                .description(OptionDescription.of(description))
                .action((screen, option) -> {
                    OptionUtils.forEachOptions(screen.config, Option::applyValue);
                    Minecraft.getInstance().setScreen(ProfessionScreen.build(screen, draft, id));
                })
                .build();
    }

    static Component professionName(String id) {
        if (id.equals("minecraft:none")) {
            return Component.translatable("villager_brain_config.config.profession.none");
        }
        ResourceLocation resource = ResourceLocation.tryParse(id);
        String path = resource == null ? id : resource.getPath();
        return Component.translatableWithFallback("entity.minecraft.villager." + path, id);
    }

    static OptionGroup penaltyGroup(String nameKey, String descriptionKey,
                                    List<PenaltyDraft> entries, Supplier<Screen> screenBuilder) {
        OptionGroup.Builder group = OptionGroup.createBuilder()
                .name(Component.translatable(nameKey))
                .description(OptionDescription.of(Component.translatable(descriptionKey)));
        group.option(headerRow(Row.wide(label(COLUMN_KEY)), Row.narrow(label(COLUMN_VALUE))));
        for (PenaltyDraft entry : entries) {
            group.option(penaltyRow(entry, entries, screenBuilder));
        }
        group.option(addButton(screenBuilder, () -> entries.add(new PenaltyDraft("", "1.0"))));
        return group.build();
    }

    static OptionGroup avoidGroup(String nameKey, String descriptionKey, List<AvoidDraft> entries,
                                  Supplier<Screen> screenBuilder) {
        OptionGroup.Builder group = OptionGroup.createBuilder()
                .name(Component.translatable(nameKey))
                .description(OptionDescription.of(Component.translatable(descriptionKey)));
        group.option(headerRow(Row.wide(label(COLUMN_BLOCK)), Row.narrow(label(COLUMN_RADIUS)),
                Row.narrow(label(COLUMN_PENALTY))));
        for (AvoidDraft entry : entries) {
            group.option(avoidRow(entry, entries, screenBuilder));
        }
        group.option(addButton(screenBuilder, () -> entries.add(new AvoidDraft("", "3", "1.0"))));
        return group.build();
    }

    private static Option<Row> headerRow(Row.Slot... columns) {
        List<Row.Slot> slots = new ArrayList<>(List.of(columns));
        slots.add(Row.fixed(LabelOption.create(Component.empty())));
        return RowOption.create(new Row(slots));
    }

    private static LabelOption label(String labelKey) {
        return LabelOption.create(Component.translatable(labelKey).withStyle(ChatFormatting.GRAY));
    }

    private static Option<Row> penaltyRow(PenaltyDraft entry, List<PenaltyDraft> entries, Supplier<Screen> screenBuilder) {
        Option<String> key = textOption(COLUMN_KEY, entry.key(), entry::key, entry::key);
        Option<String> value = textOption(COLUMN_VALUE, entry.value(), entry::value, entry::value);
        ButtonOption remove = removeButton(() -> entries.remove(entry), screenBuilder);
        return RowOption.create(Row.of(Row.wide(key), Row.narrow(value), Row.fixed(remove)), RESTART);
    }

    private static Option<Row> avoidRow(AvoidDraft entry, List<AvoidDraft> entries, Supplier<Screen> screenBuilder) {
        Option<String> block = textOption(COLUMN_BLOCK, entry.block(), entry::block, entry::block);
        Option<String> radius = textOption(COLUMN_RADIUS, entry.radius(), entry::radius, entry::radius);
        Option<String> penalty = textOption(COLUMN_PENALTY, entry.penalty(), entry::penalty, entry::penalty);
        ButtonOption remove = removeButton(() -> entries.remove(entry), screenBuilder);
        return RowOption.create(Row.of(Row.wide(block), Row.narrow(radius), Row.narrow(penalty), Row.fixed(remove)), RESTART);
    }

    private static ButtonOption removeButton(Runnable remove, Supplier<Screen> screenBuilder) {
        return ButtonOption.createBuilder()
                .name(Component.empty())
                .text(Component.literal("\u2715"))
                .description(OptionDescription.of(Component.translatable("villager_brain_config.config.table.remove")))
                .action((screen, option) -> {
                    remove.run();
                    reopen(screen, screenBuilder);
                })
                .build();
    }

    private static ButtonOption addButton(Supplier<Screen> screenBuilder, Runnable add) {
        return ButtonOption.createBuilder()
                .name(Component.translatable("villager_brain_config.config.table.add"))
                .text(Component.literal("+"))
                .action((screen, option) -> {
                    add.run();
                    reopen(screen, screenBuilder);
                })
                .build();
    }

    private static void reopen(YACLScreen screen, Supplier<Screen> screenBuilder) {
        OptionUtils.forEachOptions(screen.config, Option::applyValue);
        Minecraft.getInstance().setScreen(screenBuilder.get());
    }

    private static Option<String> textOption(String labelKey, String initial, Supplier<String> getter, Consumer<String> setter) {
        return Option.<String>createBuilder()
                .name(Component.empty())
                .description(OptionDescription.of(Component.translatable(labelKey)))
                .binding(initial, getter, setter)
                .controller(StringControllerBuilder::create)
                .build();
    }

    private static Option<Integer> integerOption(String nameKey, String descKey, int defaultValue,
                                                 Supplier<Integer> getter, Consumer<Integer> setter, int min) {
        return Option.<Integer>createBuilder()
                .name(Component.translatable(nameKey))
                .description(OptionDescription.of(Component.translatable(descKey)))
                .binding(defaultValue, getter, setter)
                .controller(option -> IntegerFieldControllerBuilder.create(option).min(min))
                .flag(RESTART)
                .build();
    }

    private static Option<Boolean> booleanOption(String nameKey, String descKey, boolean defaultValue,
                                                 Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(Component.translatable(nameKey))
                .description(OptionDescription.of(Component.translatable(descKey)))
                .binding(defaultValue, getter, setter)
                .controller(TickBoxControllerBuilder::create)
                .flag(RESTART)
                .build();
    }

    private static List<String> professionIds(ConfigDraft draft) {
        TreeSet<String> ids = new TreeSet<>();
        for (ResourceLocation id : BuiltInRegistries.VILLAGER_PROFESSION.keySet()) {
            ids.add(id.toString());
        }
        ids.addAll(draft.professionIds());
        return new ArrayList<>(ids);
    }

    private static void message(Component component) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(component, false);
        }
    }
}
