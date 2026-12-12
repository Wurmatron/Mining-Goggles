package io.wurmatron.mining_goggles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.wurmatron.mining_goggles.api.MiningGogglesApi;
import io.wurmatron.mining_goggles.client.gui.*;
import io.wurmatron.mining_goggles.client.render.RenderGoggleOverlay;
import io.wurmatron.mining_goggles.config.MiningGogglesConfig;
import io.wurmatron.mining_goggles.config.OreConfigLoader;
import io.wurmatron.mining_goggles.config.wrapper.OreWavelength;
import io.wurmatron.mining_goggles.event.TuningBlockEvents;
import io.wurmatron.mining_goggles.items.MiningItems;
import io.wurmatron.mining_goggles.network.PacketUtils;
import io.wurmatron.mining_goggles.registry.ContainerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Mod("mininggoggles")
public class MiningGoggles {

    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "mininggoggles";

    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final ExecutorService EXECUTORS = Executors.newFixedThreadPool(4);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final RegistryObject<CreativeModeTab> TAB_GOGGLES = CREATIVE_TABS.register("goggles",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID + ".tab.goggles"))
                    .icon(() -> new ItemStack(MiningItems.goggles.get()))
                    .displayItems((parameters, output) -> {
                        MiningItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                    }).build()
    );
    public static final SimpleChannel NETWORK = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(MODID, "main")).networkProtocolVersion(1).simpleChannel();
    public static MiningGogglesConfig config;

    public MiningGoggles(FMLJavaModLoadingContext ctx) {
        IEventBus modBus = ctx.getModEventBus();
        config = MiningGogglesConfig.load();

        // Registry
        modBus.addListener(this::doClientStuff);
        ContainerRegistry.register(modBus);
        ClientOnly clientOnly = new ClientOnly(modBus);
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> clientOnly::registerClientOnlyEvents);
        PacketUtils.register();
        // Events
        MinecraftForge.EVENT_BUS.register(new RenderGoggleOverlay());
        MinecraftForge.EVENT_BUS.register(new MiningItems());
        MinecraftForge.EVENT_BUS.register(new TuningBlockEvents());
        // Items
        MiningItems.ITEMS.register(modBus);
        // Config
        HashMap<String, OreWavelength> loadedOres = OreConfigLoader.load();
        MiningGogglesApi.oreWavelengths = new HashMap<>();
        MiningGogglesApi.oreTuning = new HashMap<>();
        for (String name : loadedOres.keySet()) {
            MiningGogglesApi.oreWavelengths.put(name, loadedOres.get(name).optimalWavelength);
            MiningGogglesApi.oreTuning.put(name, loadedOres.get(name).tuning);
        }
    }

    private void doClientStuff(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ContainerRegistry.containerTypeCrystalBag.get(), ScreenCrystalBag::new));
        event.enqueueWork(() -> MenuScreens.register(ContainerRegistry.containerTypeGoggles_1.get(), ScreenMiningGoggles_1::new));
        event.enqueueWork(() -> MenuScreens.register(ContainerRegistry.containerTypeGoggles_2.get(), ScreenMiningGoggles_2::new));
        event.enqueueWork(() -> MenuScreens.register(ContainerRegistry.containerTuningFork.get(), ScreenTuningFork::new));
        event.enqueueWork(() -> MenuScreens.register(ContainerRegistry.containerTypeGoggles_Digital.get(), ScreenFilterDigital::new));
    }
}
