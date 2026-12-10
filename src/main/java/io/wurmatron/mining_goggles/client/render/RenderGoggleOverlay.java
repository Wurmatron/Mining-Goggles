package io.wurmatron.mining_goggles.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import io.wurmatron.mining_goggles.MiningGoggles;
import io.wurmatron.mining_goggles.api.MiningGogglesCollector;
import io.wurmatron.mining_goggles.config.OreConfigLoader;
import io.wurmatron.mining_goggles.items.MiningItems;
import io.wurmatron.mining_goggles.utils.WavelengthCalculator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class RenderGoggleOverlay {

    public static ConcurrentHashMap<BlockPos, Float[]> activeRendering = new ConcurrentHashMap<>();
    public static final AABB BOX = new AABB(0, 0, 0, 1, 1, 1);

    // Configurable
    public static int MAX_GROWTH_PER_UPDATE = MiningGoggles.config.maxBlocksPerUpdate; // count
    public static int RENDER_UPDATE_TIMER = MiningGoggles.config.renderUpdateTimerTicks; // tick
    public static int RENDER_CLEANUP_TIMER = MiningGoggles.config.renderCleanup; // multiple's of RENDER_UPDATE_TIMER
    public static double FUZZY_RANGE_BEST = MiningGoggles.config.fuzzyRangeBest; // overall total (1 * x)
    public static double FUZZY_RANGE_LOW = MiningGoggles.config.fuzzyRangeLow; // overall total (1 * x)
    public static int RESCAN_INTERVAL = MiningGoggles.config.rescanInterval; // multiple's of RENDER_UPDATE_TIMER
    public static int DAMAGE_INTERVAL = MiningGoggles.config.damageInterval; // sec (in Level ticks at 20tps)

    // Timers
    public static int renderTimer;
    public static int cleanupTimer;
    public static int rescanTimer;
    public static int damageTimer;

    @SubscribeEvent
    public void onRenderLevel(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            if (!activeRendering.isEmpty()) {
                PoseStack poseStack = e.getPoseStack();
                poseStack.pushPose();
                for (BlockPos pos : activeRendering.keySet()) {
                    Float[] color = activeRendering.get(pos);
                    if (color != null) {
                        drawBoundingBoxAtBlockPos(poseStack, BOX, color[0], color[1], color[2], color[3], pos);
                    }
                }
                poseStack.popPose();
            }
        }
    }

    @SubscribeEvent
    public void onClientTick(PlayerTickEvent e) {
        if (e.side.isClient()) {
            // Check for goggles
            if (!(e.player.getInventory().armor.get(3)
                    .getItem() instanceof MiningGogglesCollector)) {
                activeRendering.clear();
                return;
            }
            // Update Rendering
            if (renderTimer == 0) {
                updateActiveRendering(e.player);
                renderTimer = RENDER_UPDATE_TIMER;
                if (cleanupTimer == 0) {
                    cleanupTimer = RENDER_CLEANUP_TIMER;
                    cleanupRenderEntries(e.player);
                } else {
                    cleanupTimer--;
                }
            } else {
                renderTimer--;
            }

        } else if (e.side.isServer()) {
            if (e.player.getInventory().armor.get(3).getItem() instanceof MiningGogglesCollector collector) {
                if (damageTimer == 0) {
                    collector.damageCrystals(e.player.level.random, e.player.getInventory().armor.get(3));
                    damageTimer = 20 * DAMAGE_INTERVAL; //TODO Unbreaking?
                } else {
                    damageTimer--;
                }
            }
        }
    }

    private static void updateActiveRendering(Player player) {
        ItemStack stack = player.getInventory().armor.get(3);
        MiningGoggles.EXECUTORS.submit(() -> {
            ConcurrentHashMap<BlockPos, Float[]> detectedBlocks = collectDetectedBlocks(player, stack, rescanTimer == 0);
            // Track for next rescan
            if (rescanTimer == 0 || rescanTimer >= 40 && activeRendering.isEmpty()) {
                rescanTimer = RESCAN_INTERVAL;
            } else {
                rescanTimer--;
            }
            if (activeRendering.size() < detectedBlocks.size()) {
                for (int count = 0; count < MAX_GROWTH_PER_UPDATE; count++) {
                    int index = activeRendering.size() + count;
                    if (detectedBlocks.size() > index) {
                        for (BlockPos pos : detectedBlocks.keySet()) {
                            if (!activeRendering.containsKey(pos) && isValidPos(player, pos)) {
                                activeRendering.put(pos, detectedBlocks.get(pos));
                                break;
                            }
                        }
                    } else {
                        break;
                    }
                }
            }
        });
    }

    private static void cleanupRenderEntries(Player player) {
        MiningGoggles.EXECUTORS.submit(() -> {
            for (BlockPos pos : activeRendering.keySet()) {
                if (!isValidPos(player, pos)) {
                    activeRendering.remove(pos);
                }
            }
        });
    }

    public static boolean isValidPos(Player player, BlockPos pos) {
        BlockState state = player.level.getBlockState(pos);
        if (state.is(Blocks.AIR))
            return false;
        List<String> names = getBlockNames(state);
        MiningGogglesCollector collector = ((MiningGogglesCollector) player.getInventory().armor.get(
                3).getItem());
        if (!player.getInventory().armor.get(3).getItem().equals(MiningItems.gogglesDigital)) {
            for (String name : names) {
                int wavelength = OreConfigLoader.get(name);
                if (wavelength != -1 &&
                        withinRange(player, player.getInventory().armor.get(3), pos, name, wavelength)
                        && collector.canSeeBlock(player, player.getInventory().armor.get(3), pos,
                        wavelength)) {
                    return true;
                }
            }
        } else {
            for (String name : names) {
                if (withinRange(player, player.getInventory().armor.get(3), pos, name, 0)
                        && collector.canSeeBlock(player, player.getInventory().armor.get(3), pos, 0))
                    return true;
            }
        }
        return false;
    }

    public static List<String> getBlockNames(BlockState block) {
        ItemStack itemBlock = new ItemStack(
                Item.BY_BLOCK.get(block.getBlock()), 1);
        if (!itemBlock.equals(ItemStack.EMPTY)) {
            List<String> ores = new ArrayList<>();
            ForgeRegistries.ITEMS.tags().getReverseTag(itemBlock.getItem()).ifPresent(reverseTag -> reverseTag.getTagKeys().forEach(tagKey -> {
                ResourceLocation loc = tagKey.location();
                ores.add(loc.getNamespace() + ":" + loc.getPath());
            }));
            return ores;
        }
        return new ArrayList<>();
    }

    private static boolean withinRange(Player player, ItemStack stack, BlockPos pos,
                                       String ore, int wavelength) {
        int waveLength = OreConfigLoader.get(ore);
        MiningGogglesCollector collector = ((MiningGogglesCollector) player.getInventory().armor.get(
                3).getItem());
        double range = collector.maxRange(stack);
        if (!stack.getItem().equals(MiningItems.gogglesDigital.get())) {
            range = getBlockRadius(range, waveLength,
                    WavelengthCalculator.computeWavelength(
                            collector.getWavelength(player.getInventory().armor.get(3), 0))) + .9; // Add .9 to avoid flicking when near edge of block
            if (range == -1 || range == 0) {
                range = collector.maxRange(player.getInventory().armor.get(3));
                range = getBlockRadius(range, waveLength,
                        WavelengthCalculator.computeWavelength(
                                ((MiningGogglesCollector) player.getInventory().armor.get(3)
                                        .getItem()).getWavelength(player.getInventory().armor.get(3), 1)));
            }
        }
        if (isClose(new BlockPos(player.getX(), player.getY(), player.getZ()), pos, range, .99)) {
            BlockState state = player.level.getBlockState(pos);
            return !state.getBlock().defaultBlockState().isAir();
        }
        return false;
    }

    private static boolean isClose(BlockPos playerPos, BlockPos blockPos, double range, double fuzzyDistance) {
        if (playerPos.getX() - range - fuzzyDistance < blockPos.getX() && playerPos.getY() - range - fuzzyDistance < blockPos.getY() && playerPos.getZ() - range - fuzzyDistance < blockPos.getZ()) { // Fuzzy Min check
            // Fuzzy Max check
            return playerPos.getX() + range + fuzzyDistance > blockPos.getX() && playerPos.getY() + range + fuzzyDistance > blockPos.getY() && playerPos.getZ() + range + fuzzyDistance > blockPos.getZ();
        }
        return false;
    }

    public static int getBlockRadius(double maxRange, int wavelength,
                                     int[] minMaxHelmetWavelength) {
        if (minMaxHelmetWavelength[0] == -1 || minMaxHelmetWavelength[1] == -1) {
            return -1;
        }
        double middle = ((double) minMaxHelmetWavelength[0] + minMaxHelmetWavelength[1]) / 2;
        double variation = ((double) minMaxHelmetWavelength[1] - minMaxHelmetWavelength[0])
                / minMaxHelmetWavelength[1];
        // No distance degradation
        if (wavelength == middle
                || wavelength < (middle * (1 + FUZZY_RANGE_BEST)) && wavelength > (middle * (1
                - FUZZY_RANGE_BEST))) {
            return (int) maxRange;
        }
        // Dynamic Range
        int diff = (int) Math.abs(middle - wavelength);
        double adjustedRange = ((1 - variation) * diff) / 10;
        adjustedRange = (maxRange + adjustedRange) / maxRange;
        if (adjustedRange < (maxRange * FUZZY_RANGE_LOW)) {
            return 0;
        }
        return (int) adjustedRange;
    }

    private static ConcurrentHashMap<BlockPos, Float[]> collectDetectedBlocks(
            Player player, ItemStack stack, boolean rescan) {
        if (stack.getItem() instanceof MiningGogglesCollector) {
            return ((MiningGogglesCollector) stack.getItem()).findBlocks(player, stack, rescan);
        }
        return new ConcurrentHashMap<>();
    }

    public void drawBoundingBoxAtBlockPos(PoseStack PoseStackIn, AABB aabbIn,
                                          float red, float green, float blue, float alpha, BlockPos pos) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double camX = cam.x(), camY = cam.y(), camZ = cam.z();
        drawShapeOutline(PoseStackIn, Shapes.create(aabbIn), pos.getX() - camX,
                pos.getY() - camY, pos.getZ() - camZ, red, green, blue, alpha);
    }

    private void drawShapeOutline(PoseStack poseStack, VoxelShape voxelShape, double originX, double originY, double originZ, float red, float green, float blue, float alpha) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        RenderType lineType = RenderThickLines.thickLines(8); // TODO Config like 1.16
        MultiBufferSource.BufferSource renderTypeBuffer = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer bufferIn = renderTypeBuffer.getBuffer(lineType);
        voxelShape.forAllEdges((xMin, yMin, zMin, xMax, yMax, zMax) -> {
            float dx = (float) (xMax - xMin);
            float dy = (float) (yMax - yMin);
            float dz = (float) (zMax - zMin);
            float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            if (length > 0.0F) {
                dx /= length;
                dy /= length;
                dz /= length;
            } else
                dy = 1.0F;
            bufferIn.vertex(matrix4f, (float) (xMin + originX), (float) (yMin + originY), (float) (zMin + originZ)).color(red, green, blue, alpha).normal(normalMatrix, dx, dy, dz).endVertex();
            bufferIn.vertex(matrix4f, (float) (xMax + originX), (float) (yMax + originY), (float) (zMax + originZ)).color(red, green, blue, alpha).normal(normalMatrix, dx, dy, dz).endVertex();
        });

        renderTypeBuffer.endBatch(lineType);
    }

    public static List<BlockPos> generateList(int minX, int minY, int minZ, int maxX,
                                              int maxY, int maxZ) {
        List<BlockPos> locations = new ArrayList<>();
        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    locations.add(new BlockPos(x, y, z));
                }
            }
        }
        return locations;
    }
}
