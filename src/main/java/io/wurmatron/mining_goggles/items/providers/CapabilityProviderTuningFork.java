package io.wurmatron.mining_goggles.items.providers;

import io.wurmatron.mining_goggles.items.handler.ItemStackHandlerTuningFork;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CapabilityProviderTuningFork implements ICapabilitySerializable<CompoundTag> {

    private ItemStackHandlerTuningFork itemStackInteractionHandlerTuningFork;
    private final LazyOptional<IItemHandler> lazyInitialisionSupplier = LazyOptional.of(
            this::getCachedInventory);

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability,
                                             @Nullable Direction facing) {
        if (CapabilityItemHandler.ITEM_HANDLER_CAPABILITY == capability) {
            return lazyInitialisionSupplier.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return getCachedInventory().serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        getCachedInventory().deserializeNBT(nbt);
    }

    private ItemStackHandlerTuningFork getCachedInventory() {
        if (itemStackInteractionHandlerTuningFork == null) {
            itemStackInteractionHandlerTuningFork = new ItemStackHandlerTuningFork();
        }
        return itemStackInteractionHandlerTuningFork;
    }

    public void invalidate() {
        lazyInitialisionSupplier.invalidate();
    }
}