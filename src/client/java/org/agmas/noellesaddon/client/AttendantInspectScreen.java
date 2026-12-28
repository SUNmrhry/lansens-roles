package org.agmas.noellesaddon.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class AttendantInspectScreen extends Screen {
    private static final Identifier TEXTURE = Identifier.of("lansens_roles", "textures/gui/ticket_inspect.png");
    private final ItemStack stack;

    public AttendantInspectScreen(ItemStack stack) {
        super(Text.empty());
        this.stack = stack;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = this.width / 2 - 12;
        int y = this.height / 2 - 12;
        context.drawTexture(TEXTURE, x, y, 0, 0, 24, 23, 24, 23);
        int itemX = this.width / 2 - 8;
        int itemY = this.height / 2 - 8;
        context.drawItem(this.stack, itemX, itemY);
        if (mouseX >= itemX && mouseX < itemX + 16 && mouseY >= itemY && mouseY < itemY + 16) {
            context.drawTooltip(this.textRenderer, getTooltipFromItem(this.client, this.stack), mouseX, mouseY);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
