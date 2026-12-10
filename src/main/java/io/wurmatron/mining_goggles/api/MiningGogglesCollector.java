package io.wurmatron.mining_goggles.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;


public interface MiningGogglesCollector {

    ConcurrentHashMap<BlockPos, Float[]> findBlocks(Player player, ItemStack stack, boolean rescan);

    int maxRange(ItemStack stack);

    boolean canSeeBlock(Player player, ItemStack stack, BlockPos pos, int wavelength);

    int[][] getWavelength(ItemStack stack, int side);

    void damageCrystals(Random rand, ItemStack stack);

}
