package thaumcraft.client.lib;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.client.fx.ParticleEngine;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.events.EventHandlerRunic;

/**
 * Runic shield charge drawn over the hearts, ported from
 * {@code ClientTickEventsFML.renderRunicArmorBar} of the original.
 */
@SideOnly(Side.CLIENT)
public class REHRunicShieldHandler {

    private static final int SEGMENTS = 10;

    public void handleRunicShieldBar(Minecraft mc, ScaledResolution resolution) {
        EntityPlayer player = mc.player;
        EventHandlerRunic runic = Thaumcraft.instance == null ? null : Thaumcraft.instance.runicEventHandler;
        if (player == null || runic == null || player.capabilities.isCreativeMode || player.isSpectator()) {
            return;
        }
        Integer charge = runic.runicCharge.get(player.getEntityId());
        Integer[] info = runic.runicInfo.get(player.getEntityId());
        if (charge == null || charge <= 0 || info == null || info.length == 0 || info[0] <= 0) {
            return;
        }

        float fill = (float) charge / (float) info[0];
        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableAlpha();
        GlStateManager.translate(resolution.getScaledWidth() / 2 - 91, resolution.getScaledHeight() - 39, 0.0F);
        UtilsFX.bindTexture(ParticleEngine.particleTexture);
        for (int a = 0; a < SEGMENTS && a < fill * SEGMENTS; a++) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            UtilsFX.drawTexturedQuad(a * 8, 0, 160, 16, 9, 9, -90.0D);
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.color(1.0F, 0.75F, 0.24F,
                    MathHelper.sin(player.ticksExisted / 4.0F + a) * 0.4F + 0.6F);
            UtilsFX.drawTexturedQuad(a * 16, 0, a * 16, 96, 16, 16, -90.0D);
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableAlpha();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }
}
