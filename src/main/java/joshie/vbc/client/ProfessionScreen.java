package joshie.vbc.client;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public final class ProfessionScreen {
    private ProfessionScreen() {
    }

    static YACLScreen build(Screen parent, ConfigDraft draft, String id) {
        ConfigDraft.Section section = draft.section(id);
        Supplier<Screen> screenBuilder = () -> build(parent, draft, id);
        Component name = ClientConfigScreen.professionName(id);
        ConfigCategory category = ConfigCategory.createBuilder()
                .name(name)
                .tooltip(Component.translatable("villager_brain_config.config.profession.tooltip", name))
                .option(LabelOption.create(Component.literal(id).withStyle(ChatFormatting.GRAY)))
                .optionIf(section.hasDefault(),
                        LabelOption.create(Component.translatable("villager_brain_config.config.profession.default_ignored")
                                .withStyle(ChatFormatting.RED)))
                .group(ClientConfigScreen.penaltyGroup("villager_brain_config.config.list.walk_on",
                        "villager_brain_config.config.list.walk_on.desc", section.walkOn(), screenBuilder))
                .group(ClientConfigScreen.penaltyGroup("villager_brain_config.config.list.walk_through",
                        "villager_brain_config.config.list.walk_through.desc", section.walkThrough(), screenBuilder))
                .group(ClientConfigScreen.penaltyGroup("villager_brain_config.config.list.actions",
                        "villager_brain_config.config.list.actions.desc", section.actions(), screenBuilder))
                .group(ClientConfigScreen.avoidGroup("villager_brain_config.config.list.avoids",
                        "villager_brain_config.config.list.avoids.desc", section.avoids(), screenBuilder))
                .build();
        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                .title(name)
                .save(() -> ClientConfigScreen.save(draft));
        builder.category(category);
        return (YACLScreen) builder.build().generateScreen(parent);
    }
}
