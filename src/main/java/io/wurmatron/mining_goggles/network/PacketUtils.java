package io.wurmatron.mining_goggles.network;

import io.wurmatron.mining_goggles.MiningGoggles;
import io.wurmatron.mining_goggles.items.MiningItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.NetworkDirection;

public class PacketUtils {

    private static int id = 0;

    public static void register() {
        MiningGoggles.NETWORK.messageBuilder(UpdateHelmet.class, id++, NetworkDirection.PLAY_TO_SERVER).codec(UpdateHelmet.STREAM_CODEC).consumerMainThread(UpdateHelmet::handle).add();
    }

    public record UpdateHelmet(ItemStack helmet) {

        public static final StreamCodec<RegistryFriendlyByteBuf, UpdateHelmet> STREAM_CODEC =
                StreamCodec.composite(
                        ItemStack.OPTIONAL_STREAM_CODEC,
                        UpdateHelmet::helmet,
                        UpdateHelmet::new
                );

        public static void handle(UpdateHelmet packet, CustomPayloadEvent.Context context) {
            ServerPlayer player = context.getSender();
            if (player == null)
                return;
            ItemStack selectedStack = player.getInventory().getItem(player.getInventory().selected);
            if (selectedStack.is(MiningItems.gogglesDigital.get()))
                player.getInventory().setItem(player.getInventory().selected, packet.helmet());
            else
                MiningGoggles.LOGGER.error("Failed to find helmet to update!");
        }
    }
}
