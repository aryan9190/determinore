package com.magsnake.determinore.gui;

import com.magsnake.determinore.config.DeterminOreConfig;
import com.magsnake.determinore.ore.OreLocator;
import com.magsnake.determinore.ore.OreType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class OreSearchScreen extends Screen {
    private final List<CheckboxWidget> checkboxes = new ArrayList<>();

    public OreSearchScreen() {
        super(Text.translatable("determinore.gui.title"));
    }

    @Override
    protected void init() {
        super.init();
        checkboxes.clear();

        int startY = 40;
        int spacing = 24;
        int i = 0;

        for (OreType type : OreType.values()) {
            int x = this.width / 2 - 100;
            int y = startY + (i * spacing);
            
            // Adjust to two columns if needed
            if (i >= 5) {
                x = this.width / 2 + 10;
                y = startY + ((i - 5) * spacing);
            }

            boolean isActive = DeterminOreConfig.activeOres.contains(type.getId());
            Text label = Text.translatable("determinore.ore." + type.getId());

            CheckboxWidget checkbox = CheckboxWidget.builder(label, client.textRenderer)
                    .pos(x, y)
                    .checked(isActive)
                    .callback((cb, checked) -> {
                        if (checked) {
                            DeterminOreConfig.activeOres.add(type.getId());
                        } else {
                            DeterminOreConfig.activeOres.remove(type.getId());
                        }
                        DeterminOreConfig.save();
                        if (client != null && client.player != null) {
                            OreLocator.reload(client.player.getChunkPos());
                        }
                    })
                    .build();

            this.addDrawableChild(checkbox);
            checkboxes.add(checkbox);
            i++;
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> this.close())
                .dimensions(this.width / 2 - 100, this.height - 40, 200, 20)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
