package io.wurmatron.mining_goggles.items;

import io.wurmatron.mining_goggles.MiningGoggles;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class MiningItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(
            ForgeRegistries.ITEMS, "mininggoggles");

    public static final RegistryObject<ItemMiningGoggles> goggles = register("goggles", () -> new ItemMiningGoggles(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES)));
    public static final RegistryObject<ItemCrystal> crystal = register("crystal", () -> new ItemCrystal(new Item.Properties().stacksTo(4).tab(MiningGoggles.TAB_GOGGLES).durability(5000).setNoRepair().fireResistant()));
    public static final RegistryObject<ItemCrystalBag> bag = register("bag", () -> new ItemCrystalBag(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES)));
    public static final RegistryObject<ItemMiningGogglesUpgraded> gogglesUpgraded = register("goggles_upgraded", () -> new ItemMiningGogglesUpgraded(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES)));
    public static final RegistryObject<ItemConstructedCrystal> constructedCrystal = register("constructed_crystal", () -> new ItemConstructedCrystal(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES).fireResistant().durability(2500)));
    public static final RegistryObject<ItemMiningGogglesDigital> gogglesDigital = register("goggles_digital", () -> new ItemMiningGogglesDigital(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES)));
    public static final RegistryObject<ItemAttunmentCrystal> attunmentCrystal = register("attunment_crystal", () -> new ItemAttunmentCrystal(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES).fireResistant().rarity(Rarity.RARE).durability(5000)));
    public static final RegistryObject<ItemTuningFork> tuningFork = register("tuning_fork", () -> new ItemTuningFork(new Item.Properties().stacksTo(1).tab(MiningGoggles.TAB_GOGGLES).durability(50)));

    public static <T extends Item> RegistryObject<T> register(final String name, final Supplier<T> sup) {
        return ITEMS.register(name, sup);
    }

    @SubscribeEvent
    public void registerModel(RegistryEvent.Register<Item> e) {
        e.getRegistry().register(goggles.get());
        e.getRegistry().register(crystal.get());
        e.getRegistry().register(bag.get());
        e.getRegistry().register(gogglesUpgraded.get());
        e.getRegistry().register(constructedCrystal.get());
        e.getRegistry().register(gogglesDigital.get());
        e.getRegistry().register(attunmentCrystal.get());
        e.getRegistry().register(tuningFork.get());
    }
}
