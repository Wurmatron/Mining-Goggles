package io.wurmatron.mining_goggles.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.wurmatron.mining_goggles.inventory.ContainerMiningGoggles_2;
import io.wurmatron.mining_goggles.items.ItemCrystal;
import io.wurmatron.mining_goggles.items.ItemMiningGogglesUpgraded;
import io.wurmatron.mining_goggles.utils.WavelengthCalculator;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class ScreenMiningGoggles_2 extends AbstractContainerScreen<ContainerMiningGoggles_2> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mininggoggles",
            "textures/gui/goggles_2.png");

    public static final float PLAYER_LABEL_XPOS = 8;
    public static final float PLAYER_LABEL_DISTANCE_FROM_BOTTOM = 92;
    public Inventory playerInv;

    public ScreenMiningGoggles_2(ContainerMiningGoggles_2 container,
                                 Inventory playerInv,
                                 Component title) {
        super(container, playerInv, title);
        this.imageWidth = 176;
        this.imageHeight = 185;
        this.playerInv = playerInv;
    }

    @Override
    public void render(PoseStack PoseStack, int mouseX, int mouseY,
                       float partialTicks) {
        this.renderBackground(PoseStack);
        super.render(PoseStack, mouseX, mouseY, partialTicks);
        super.renderTooltip(PoseStack, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        float PLAYER_LABEL_YPOS = getYSize() - PLAYER_LABEL_DISTANCE_FROM_BOTTOM;
        font.draw(poseStack, this.playerInventoryTitle.getString(), PLAYER_LABEL_XPOS,
                PLAYER_LABEL_YPOS, Color.darkGray.getRGB());

        // Render Wavelength
        NonNullList<ItemStack> items = this.getMenu().getItems();
        int[] leftWavelength = WavelengthCalculator.computeWavelength(
                new int[][]{ItemCrystal.getWavelength(items.get(36)),
                        ItemCrystal.getWavelength(items.get(37)), ItemCrystal.getWavelength(items.get(38))});
        int[] rightWavelength = WavelengthCalculator.computeWavelength(
                new int[][]{ItemCrystal.getWavelength(items.get(39)),
                        ItemCrystal.getWavelength(items.get(40)), ItemCrystal.getWavelength(items.get(41))});
        poseStack.pushPose();
        poseStack.scale(0.75f, 0.75f, 0.75f);
        // Left
        font.draw(poseStack, display(leftWavelength[0]), 10, 28, Color.RED.getRGB());
        font.draw(poseStack, display(leftWavelength[1]), 83, 28, Color.RED.getRGB());
        long avg = (leftWavelength[0] + leftWavelength[1]) / 2;
        font.draw(poseStack, display(avg), 48, 5, Color.RED.getRGB());
        // Right
        font.draw(poseStack, display(rightWavelength[0]), 130, 28, Color.BLUE.getRGB());
        font.draw(poseStack, display(rightWavelength[1]), 203, 28, Color.BLUE.getRGB());
        avg = (rightWavelength[0] + rightWavelength[1]) / 2;
        font.draw(poseStack, display(avg), 165, 5, Color.BLUE.getRGB());
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.scale(0.6f, 0.6f, 0.6f);
        font.draw(poseStack, new TranslatableComponent("stat.max_range.name").append(
                        " " + ItemMiningGogglesUpgraded.getMaxRange(playerInv.armor.get(3))), 107, 68,
                Color.BLACK.getRGB());
        font.draw(poseStack, new TranslatableComponent("stat.optimal_range.name").append(
                " " + (int) ((double) ItemMiningGogglesUpgraded.getMaxRange(playerInv.armor.get(3))
                        * 0.3)), 107, 78, Color.BLACK.getRGB());
        poseStack.popPose();
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int edgeSpacingX = (this.width - this.getXSize()) / 2;
        int edgeSpacingY = (this.height - this.getYSize()) / 2;
        blit(poseStack, edgeSpacingX, edgeSpacingY, 0, 0, getXSize(), getYSize());
    }

    private static String display(long num) {
        if (num > -1) {
            return "" + num;
        } else {
            return "n/a";
        }
    }
}
