package io.wurmatron.mining_goggles.registry;

import io.wurmatron.mining_goggles.MiningGoggles;
import io.wurmatron.mining_goggles.inventory.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ContainerRegistry {

    public static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(ForgeRegistries.CONTAINERS, MiningGoggles.MODID);

    public static final RegistryObject<MenuType<ContainerCrystalBag>> containerTypeCrystalBag = CONTAINERS.register("container_crystalbag", () -> IForgeMenuType.create(ContainerCrystalBag::createContainerClientSide));
    public static final RegistryObject<MenuType<ContainerMiningGoggles_1>> containerTypeGoggles_1 = CONTAINERS.register("container_goggles1", () -> IForgeMenuType.create(ContainerMiningGoggles_1::createContainerClientSide));
    public static final RegistryObject<MenuType<ContainerMiningGoggles_2>> containerTypeGoggles_2 = CONTAINERS.register("container_goggles2", () -> IForgeMenuType.create(ContainerMiningGoggles_2::createContainerClientSide));
    public static final RegistryObject<MenuType<ContainerTuningFork>> containerTuningFork = CONTAINERS.register("container_tuningfork", () -> IForgeMenuType.create(ContainerTuningFork::createContainerClientSide));
    public static final RegistryObject<MenuType<ContainerFilter>> containerTypeGoggles_Digital = CONTAINERS.register("container_filterdigital", () -> IForgeMenuType.create(ContainerFilter::createContainerClientSide));

    public static void register(IEventBus modEventBus) {
        CONTAINERS.register(modEventBus);
    }
}
