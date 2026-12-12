package io.wurmatron.mining_goggles.items;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class ItemCrystal extends Item {

    public ItemCrystal(Properties properties) {
        super(properties);
    }

    public static ItemStack set(int minWavelength, int maxWavelength) {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("min-wavelength", minWavelength);
        nbt.putInt("max-wavelength", maxWavelength);
        ItemStack stack = new ItemStack(MiningItems.crystal.get(), 1); // Remove .get() if MiningItems.crystal is already an Item
        stack.setTag(nbt);
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> text, TooltipFlag flag) {
        super.appendHoverText(stack, level, text, flag);
        if (stack.getTag() != null && !stack.getTag().isEmpty()) {
            String min = stack.getTag().getInt("min-wavelength") > 0
                    ? String.valueOf(stack.getTag().getInt("min-wavelength")) : "?";
            String max = stack.getTag().getInt("max-wavelength") > 0
                    ? String.valueOf(stack.getTag().getInt("max-wavelength")) : "?";
            text.add(new TextComponent("Wavelength: " + min + " ->  " + max));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player,
                                                  InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        CompoundTag nbt = heldStack.getOrCreateTag();
        Random rand = level.random;
        if (nbt.getInt("min-wavelength") == 0) {
            int rarity = rand.nextInt(3);
            if (rarity == 0) {
                nbt.putInt("min-wavelength", rand.nextInt(500));
                nbt.putInt("max-wavelength", 500 + rand.nextInt(500));
            } else if (rarity == 1) {
                int type = rand.nextInt(4);
                int base = 500;
                int shift = 250;
                int starting = 0;
                if (type == 1) {
                    base = 250;
                    shift = 200;
                    starting = 250;
                } else if (type == 2) {
                    starting = 500;
                    shift = 200;
                    base = 250;
                } else if (type == 3) {
                    starting = 750;
                    shift = 200;
                    base = 100;
                }
                nbt.putInt("min-wavelength", starting + rand.nextInt(base));
                nbt.putInt("max-wavelength", starting + shift + rand.nextInt(base));
            } else {
                int shift = rand.nextInt(25) * 100;
                int base = 100;
                nbt.putInt("min-wavelength", base + shift);
                nbt.putInt("max-wavelength", (base + 50) + shift);
            }
            heldStack.setTag(nbt);
            return InteractionResultHolder.pass(heldStack);
        }
        return super.use(level, player, hand);
    }

    @Override
    public void fillItemCategory(CreativeModeTab group,
                                 NonNullList<ItemStack> items) {
        if (allowdedIn(group)) {
            items.add(set(250, 350));
            items.add(set(400, 550));
            items.add(set(600, 850));
            items.add(set(900, 1100));
        }
        super.fillItemCategory(group, items);
    }

    public static int[] getWavelength(ItemStack stack) {
        if (stack != null && stack.hasTag() && !stack.getTag().isEmpty()) {
            return new int[]{stack.getTag().getInt("min-wavelength"),
                    stack.getTag().getInt("max-wavelength")};
        }
        return new int[]{-1, -1};
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        if (stack.hasTag() && stack.getTag() != null
                && stack.getTag().getInt("min-wavelength") > 0) {
            int max = stack.getTag().getInt("max-wavelength");
            int min = stack.getTag().getInt("min-wavelength");
            int diff = max - min;
            if (diff <= 50) {
                return Rarity.EPIC;
            } else if (diff <= 100) {
                return Rarity.RARE;
            } else if (diff <= 250) {
                return Rarity.UNCOMMON;
            }
        }
        return super.getRarity(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getRarity(stack) == Rarity.EPIC;
    }

    // TODO Add No Repair
}
