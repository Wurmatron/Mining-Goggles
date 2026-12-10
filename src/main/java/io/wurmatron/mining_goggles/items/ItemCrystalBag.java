package io.wurmatron.mining_goggles.items;

import io.wurmatron.mining_goggles.api.MiningGogglesApi;
import io.wurmatron.mining_goggles.inventory.ContainerCrystalBag;
import io.wurmatron.mining_goggles.items.handler.ItemStackHandlerCrystalBag;
import io.wurmatron.mining_goggles.items.providers.CapabilityProviderCrystalBag;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemCrystalBag extends Item {

    private static final String BASE_NBT_TAG = "base";
    private static final String CAPABILITY_NBT_TAG = "cap";

    public ItemCrystalBag(Properties prop) {
        super(prop);
    }

    @Nonnull
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player,
                                                  @Nonnull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            MenuProvider containerProvider = new ContainerProvidedCrystalBag(stack);
            NetworkHooks.openGui((ServerPlayer) player, containerProvider, (packetBuffer) -> {
            });
        }
        return InteractionResultHolder.pass(stack);
    }

    @Nonnull
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }
        BlockPos pos = ctx.getClickedPos();
        Direction side = ctx.getClickedFace();
        ItemStack itemStack = ctx.getItemInHand();
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile == null) {
            return InteractionResult.PASS;
        }
        IItemHandler tileInventory;
        LazyOptional<IItemHandler> capability = tile.getCapability(
                CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side);
        if (capability.isPresent()) {
            tileInventory = capability.orElseThrow(AssertionError::new);
        } else if (tile instanceof Container) {
            tileInventory = new InvWrapper((Container) tile);
        } else {
            return InteractionResult.FAIL;
        }
        ItemStackHandlerCrystalBag itemStackInteractionHandler = getItemStackCrystalBag(itemStack);
        for (int i = 0; i < itemStackInteractionHandler.getSlots(); i++) {
            ItemStack crystal = itemStackInteractionHandler.getStackInSlot(i);
            ItemStack crystalsWhichDidNotFit = ItemHandlerHelper.insertItemStacked(tileInventory, crystal, false);
            itemStackInteractionHandler.setStackInSlot(i, crystalsWhichDidNotFit);
        }
        tile.setChanged();
        CompoundTag nbt = itemStack.getOrCreateTag();
        int dirtyCounter = nbt.getInt("dirtyCounter");
        nbt.putInt("dirtyCounter", dirtyCounter + 1);
        itemStack.setTag(nbt);
        return InteractionResult.SUCCESS;
    }

    private record ContainerProvidedCrystalBag(ItemStack stackBag) implements MenuProvider {

        @Override
            public Component getDisplayName() {
                return stackBag.getDisplayName();
            }

            @Override
            public ContainerCrystalBag createMenu(int windowID, Inventory inventory, Player player) {
                return ContainerCrystalBag.createContainerServerSide(windowID, inventory,
                        getItemStackCrystalBag(stackBag), stackBag);
            }
        }

    @Nonnull
    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag oldCapNbt) {
        return new CapabilityProviderCrystalBag();
    }

    private static ItemStackHandlerCrystalBag getItemStackCrystalBag(ItemStack itemStack) {
        IItemHandler crystalBag = itemStack.getCapability(
                CapabilityItemHandler.ITEM_HANDLER_CAPABILITY).orElse(null);
        if (!(crystalBag instanceof ItemStackHandlerCrystalBag)) {
            return new ItemStackHandlerCrystalBag();
        }
        return (ItemStackHandlerCrystalBag) crystalBag;
    }

    @Nullable
    @Override
    public CompoundTag getShareTag(ItemStack stack) {
        CompoundTag baseTag = stack.getTag();
        ItemStackHandlerCrystalBag itemStackInteractionHandler = getItemStackCrystalBag(stack);
        CompoundTag capabilityTag = itemStackInteractionHandler.serializeNBT();
        CompoundTag combinedTag = new CompoundTag();
        if (baseTag != null) {
            combinedTag.put(BASE_NBT_TAG, baseTag);
        }
        if (capabilityTag != null) {
            combinedTag.put(CAPABILITY_NBT_TAG, capabilityTag);
        }
        return combinedTag;
    }

    @Override
    public void readShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
        if (nbt == null) {
            stack.setTag(null);
            return;
        }
        if (nbt.contains(BASE_NBT_TAG)) {
            stack.setTag(nbt.getCompound(BASE_NBT_TAG));
        } else {
            stack.setTag(null);
        }
        ItemStackHandlerCrystalBag itemStackInteractionHandlerBag = getItemStackCrystalBag(stack);
        itemStackInteractionHandlerBag.deserializeNBT(nbt.getCompound(CAPABILITY_NBT_TAG));
    }

    public static float getFullnessPropertyOverride(ItemStack itemStack,
                                                    @Nullable ClientLevel level,
                                                    @Nullable LivingEntity livingEntity,
                                                    int seed) {
        ItemStackHandlerCrystalBag itemStackInteractionHandler = getItemStackCrystalBag(itemStack);
        float fractionEmpty =
                itemStackInteractionHandler.getNumberOfEmptySlots() / (float) itemStackInteractionHandler.getSlots();
        return 1.0F - fractionEmpty;
    }

    @Override
    public void fillItemCategory(CreativeModeTab group, NonNullList<ItemStack> items) {
        if (allowdedIn(group)) {
            items.add(new ItemStack(MiningItems.bag.get()));
            ItemStack filled = create(listCrystals());
            addLore(filled,new TextComponent(ChatFormatting.GOLD  + "All Crystals"));
            items.add(filled);
        }
    }

    private static ItemStack[] listCrystals() {
        ItemStack[] items = new ItemStack[MiningGogglesApi.oreTuning.size()];
        for (int x = 0; x < MiningGogglesApi.oreTuning.size(); x++) {
            items[x] = ItemAttunmentCrystal.create(
                    (String) MiningGogglesApi.oreTuning.keySet().toArray()[x]);
        }
        return items;
    }

    public static ItemStack create(ItemStack[] items) {
        ItemStack bag = new ItemStack(MiningItems.bag.get());
        ItemStackHandlerCrystalBag interactionHandler = getItemStackCrystalBag(bag);
        for (int x = 0; x < interactionHandler.getNumberOfEmptySlots(); x++) {
            if (items.length > x) {
                interactionHandler.insertItem(x, items[x], false);
            }
        }
        return bag;
    }

    public static void addLore(ItemStack stack, Component... lines) {
        CompoundTag display = stack.getOrCreateTagElement("display");
        ListTag loreList = new ListTag();
        for (Component line : lines) {
            loreList.add(StringTag.valueOf(Component.Serializer.toJson(line)));
        }
        display.put("Lore", loreList);
    }
}