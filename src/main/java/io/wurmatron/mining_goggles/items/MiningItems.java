package io.wurmatron.mining_goggles.items;

import io.wurmatron.mining_goggles.MiningGoggles;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class MiningItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "mininggoggles");

    public static final RegistryObject<ItemMiningGoggles> goggles = register("goggles", () -> new ItemMiningGoggles(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ItemCrystal> crystal = register("crystal", () -> new ItemCrystal(new Item.Properties().stacksTo(4).durability(5000).fireResistant()));
    public static final RegistryObject<ItemCrystalBag> bag = register("bag", () -> new ItemCrystalBag(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ItemMiningGogglesUpgraded> gogglesUpgraded = register("goggles_upgraded", () -> new ItemMiningGogglesUpgraded(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ItemConstructedCrystal> constructedCrystal = register("constructed_crystal", () -> new ItemConstructedCrystal(new Item.Properties().stacksTo(1).fireResistant().durability(2500)));
    public static final RegistryObject<ItemMiningGogglesDigital> gogglesDigital = register("goggles_digital", () -> new ItemMiningGogglesDigital(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ItemAttunmentCrystal> attunmentCrystal = register("attunment_crystal", () -> new ItemAttunmentCrystal(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE).durability(5000)));
    public static final RegistryObject<ItemTuningFork> tuningFork = register("tuning_fork", () -> new ItemTuningFork(new Item.Properties().stacksTo(1).durability(50)));

    public static <T extends Item> RegistryObject<T> register(final String name, final Supplier<T> sup) {
        return ITEMS.register(name, sup);
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(MiningItems::addToTab);
    }

    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(MiningGoggles.TAB_GOGGLES.getKey())) {
            event.accept(goggles.get());
            event.accept(crystal.get());
            event.accept(bag.get());
            event.accept(gogglesUpgraded.get());
            event.accept(constructedCrystal.get());
            event.accept(gogglesDigital.get());
            event.accept(attunmentCrystal.get());
            event.accept(tuningFork.get());
        }
    }
}
