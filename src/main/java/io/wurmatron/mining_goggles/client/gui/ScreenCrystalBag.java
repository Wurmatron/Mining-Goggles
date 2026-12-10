package io.wurmatron.mining_goggles.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.wurmatron.mining_goggles.inventory.ContainerCrystalBag;
import io.wurmatron.mining_goggles.items.MiningItems;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.awt.*;

public class ScreenCrystalBag extends AbstractContainerScreen<ContainerCrystalBag> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("mininggoggles", "textures/gui/crystal_bag.png");

    public static final float BAG_LABEL_YPOS = -2;
    public static final float PLAYER_LABEL_XPOS = 8;
    public static final float PLAYER_LABEL_DISTANCE_FROM_BOTTOM = 106;

    public ScreenCrystalBag(ContainerCrystalBag container, Inventory playerInv,
                            Component title) {
        super(container, playerInv, title);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        // Use MiningItems.bag.getId() if MiningItems.bag is a RegistryObject<Item>
        TranslatableComponent bagLabel = new TranslatableComponent(
                "item." + MiningItems.bag.get().getRegistryName().getNamespace() + "."
                        + MiningItems.bag.get().getRegistryName().getPath());
        float bagLabelXPos = (this.imageWidth / 2.0F) - (this.font.width(bagLabel) / 2.0F);
        this.font.draw(poseStack, bagLabel, bagLabelXPos, BAG_LABEL_YPOS, Color.darkGray.getRGB());

        float playerLabelYPos = this.imageHeight - PLAYER_LABEL_DISTANCE_FROM_BOTTOM;
        this.font.draw(poseStack, this.playerInventoryTitle, PLAYER_LABEL_XPOS,
                playerLabelYPos, Color.darkGray.getRGB());
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        this.blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }
}