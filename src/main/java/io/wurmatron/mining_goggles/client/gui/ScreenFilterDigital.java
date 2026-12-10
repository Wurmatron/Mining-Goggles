package io.wurmatron.mining_goggles.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.wurmatron.mining_goggles.MiningGoggles;
import io.wurmatron.mining_goggles.inventory.ContainerFilter;
import io.wurmatron.mining_goggles.items.ItemMiningGogglesDigital;
import io.wurmatron.mining_goggles.network.PacketUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.awt.*;

public class ScreenFilterDigital extends AbstractContainerScreen<ContainerFilter> {

    public static final ResourceLocation BACKGROUND_TEXTURE = ResourceLocation.fromNamespaceAndPath(MiningGoggles.MODID, "textures/gui/gogglesfilter.png");

    private final GuiColorFilter[] filters = new GuiColorFilter[16];
    private int startingIndex = 0;
    private final ItemStack stack;

    public ScreenFilterDigital(ContainerFilter containerFilter, Inventory inventory, Component title) {
        super(containerFilter, inventory, title);
        this.imageWidth = 217;
        this.imageHeight = 153;
        this.stack = inventory.getSelected();
    }

    @Override
    protected void init() {
        super.init();
        if (filters[0] == null) {
            for (int index = 0; index < 16; index++) {
                GuiColorFilter entry = new GuiColorFilter(this.font, new TranslatableComponent("Title"), index);
                entry.init(Minecraft.getInstance(), width, height);
                if (stack.hasTag()) {
                    CompoundTag colorNBT = stack.getTagElement("color_" + index);
                    if (colorNBT != null) {
                        String filter = colorNBT.getString("filter");
                        entry.enabled = colorNBT.getInt("active") == 1;
                        entry.text.setValue(filter);
                        entry.text.setEditable(true);
                        entry.text.setTextColor(Color.WHITE.getRGB());
                    }
                } else {
                    stack.setTag(new CompoundTag());
                }
                this.filters[index] = entry;
            }
        }
        // Re-register widgets whenever init() runs (including window resize)
        for (int index = 0; index < 16; index++) {
            this.addWidget(this.filters[index].text);
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTicks);

        // Boxes & EditBox widgets
        for (int index = startingIndex; index < startingIndex + 6; index++) {
            filters[index].text.x = this.leftPos + 29;
            filters[index].text.y = this.topPos + 8 + (24 * (index - startingIndex));
            filters[index].draw(poseStack, this.minecraft);
        }
        for (int index = startingIndex; index < startingIndex + 6; index++) {
            filters[index].text.render(poseStack, mouseX, mouseY, partialTicks);
        }
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BACKGROUND_TEXTURE);

        this.blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        // Scrollbar
        this.blit(poseStack,
                ((this.width - 218) / 2) + 199,
                (((this.height - 154) / 2) + 6) + (int) (((142f / 16) * startingIndex)),
                219, 6, 12, 53);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        // Leave empty so vanilla container/inventory title labels aren't drawn over the custom GUI
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        InputConstants.Key mouseKey = InputConstants.getKey(keyCode, scanCode);
        if (this.minecraft != null && this.minecraft.options.keyInventory.isActiveAndMatches(mouseKey)) {
            return false;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double direction) {
        if (direction > 0) {
            moveUp();
        } else if (direction < 0) {
            moveDown();
        }
        return super.mouseScrolled(mouseX, mouseY, direction);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (mouseX >= this.leftPos + 6 && mouseX <= this.leftPos + 28) {
            int row = (int) (mouseY - (this.topPos + 8)) / 24;
            if (row >= 0 && row < 6) {
                filters[row + startingIndex].enabled = !filters[row + startingIndex].enabled;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void moveDown() {
        startingIndex++;
        if (startingIndex + 6 > 16) {
            startingIndex = 10;
        }
    }

    private void moveUp() {
        startingIndex--;
        if (startingIndex < 0) {
            startingIndex = 0;
        }
    }

    @Override
    public void onClose() {
        super.onClose();
        CompoundTag stackNBT = stack.getOrCreateTag();
        for (int index = 0; index < 16; index++) {
            CompoundTag nbt = new CompoundTag();
            nbt.putString("filter", filters[index].text.getValue());
            nbt.putInt("active", filters[index].enabled ? 1 : 0);
            stackNBT.put("color_" + index, nbt);
        }
        stack.setTag(stackNBT);
        MiningGoggles.NETWORK.sendToServer(new PacketUtils.UpdateHelmet(stack));
        ItemMiningGogglesDigital.detectedBlocks.clear();
    }
}
