package org.agmas.noellesaddon.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class ConductorInspectScreen extends Screen {
    private final ItemStack stack;

    public ConductorInspectScreen(ItemStack stack) {
        super(Text.empty());
        this.stack = stack;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = this.width / 2 - 8;
        int y = this.height / 2 - 8;
        context.fill(x - 8, y - 8, x + 24, y + 24, 0x90000000);
        context.fill(x - 9, y - 9, x + 25, y - 8, 0xFFFFFFFF);
        context.fill(x - 9, y + 24, x + 25, y + 25, 0xFFFFFFFF);
        context.fill(x - 9, y - 9, x - 8, y + 25, 0xFFFFFFFF);
        context.fill(x + 24, y - 9, x + 25, y + 25, 0xFFFFFFFF);
        context.drawItem(this.stack, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
            context.drawTooltip(this.textRenderer, getTooltipFromItem(this.client, this.stack), mouseX, mouseY);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
