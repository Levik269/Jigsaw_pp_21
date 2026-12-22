package net.svisvi.jigsawpp.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.gui.LayeredDraw;
import net.svisvi.jigsawpp.JigsawPpMod;
import net.svisvi.jigsawpp.effect.init.ModEffects;

public class PoopOverlay {
    static final Minecraft mc = Minecraft.getInstance();
    private static final ResourceLocation POOP = ResourceLocation.fromNamespaceAndPath(JigsawPpMod.MODID, "textures/gui/poop_overlay.png");

    // 1.20.1 IGuiOverlay (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> LayeredDraw.Layer (guiGraphics, deltaTracker)
    public static final LayeredDraw.Layer HUD_POOP = ((guiGraphics, deltaTracker) -> {
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0f,1.0f,1.0f,1.0f);
        RenderSystem.setShaderTexture(0, POOP);

        //guiGraphics.blit(POOP, );
        if(renderingCondition(mc.player)) {
            renderTextureOverlay(guiGraphics, POOP, 1.0F, screenWidth, screenHeight);
        }

    });

    protected static void renderTextureOverlay(GuiGraphics pGuiGraphics, ResourceLocation pShaderLocation, float pAlpha, int screenWidth, int screenHeight) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        // 1.20.1 drew this with the blending the vanilla HUD had left on; 1.21 layers turn it on themselves
        // (Gui#renderTextureOverlay does the same), without it the texture's transparent parts come out opaque
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, pAlpha);
        pGuiGraphics.blit(pShaderLocation, 0, 0, -90, 0.0F, 0.0F, screenWidth, screenHeight, screenWidth, screenHeight);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
    public static boolean renderingCondition(Entity entity) {
        if (entity == null)
            return false;
        if (entity instanceof Player _livEnt0 && _livEnt0.hasEffect(ModEffects.POOP)) {
            return true;
        }
        return false;
    }

}
