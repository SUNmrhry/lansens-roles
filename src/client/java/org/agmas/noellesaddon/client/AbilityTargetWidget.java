package org.agmas.noellesaddon.client;

import dev.doctor4t.wathe.util.ShopEntry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.agmas.noellesaddon.AbilityTargetPayload;
import org.agmas.noellesaddon.NoellesRolesCompat;
import java.util.UUID;

public class AbilityTargetWidget extends ButtonWidget {
    private final UUID targetUuid;
    private final Text targetName;

    public AbilityTargetWidget(int x, int y, UUID targetUuid, Text targetName) {
        super(x, y, 16, 16, safeName(targetName), button -> ClientPlayNetworking.send(new AbilityTargetPayload(targetUuid)), DEFAULT_NARRATION_SUPPLIER);
        this.targetUuid = targetUuid;
        this.targetName = safeName(targetName);
        this.setTooltip(Tooltip.of(this.targetName));
    }

    private static Text safeName(Text name) {
        return name == null ? Text.literal("?") : name;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int cooldown = client.player == null ? 0 : NoellesRolesCompat.getAbilityCooldown(client.player);
        boolean onCooldown = cooldown > 0;
        if (onCooldown) {
            context.setShaderColor(0.25F, 0.25F, 0.25F, 0.5F);
        }
        context.drawGuiTexture(ShopEntry.Type.TOOL.getTexture(), this.getX() - 7, this.getY() - 7, 30, 30);
        if (onCooldown) {
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(this.targetUuid);
            if (entry != null) {
                PlayerSkinDrawer.draw(context, entry.getSkinTextures().texture(), this.getX(), this.getY(), 16);
            }
        }
        if (onCooldown) {
            Text seconds = Text.literal(String.valueOf((cooldown + 19) / 20));
            context.drawTextWithShadow(client.textRenderer, seconds,
                    this.getX() + (16 - client.textRenderer.getWidth(seconds)) / 2, this.getY() + 4, 0xFF5555);
        }
    }
}
