package net.lqdfxnet.waxedworkstations;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Objects;
import java.util.Set;

@EventBusSubscriber
public class WorkstationEvent {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();

        if (level.isClientSide()) return;
        if (!player.isCrouching()) return;

        ItemStack heldItem = player.getMainHandItem();
        // Get out early if heldItem is not what we are using here
        if (heldItem.isEmpty() || !(heldItem.getItem() instanceof HoneycombItem) && !heldItem.is(ItemTags.AXES))
            return;

        BlockPos blockPos = event.getPos();
        BlockState blockState = level.getBlockState(blockPos);
        ServerLevel serverLevel = (ServerLevel) level;

        if (PoiTypes.forState(blockState).isEmpty()) return;

        PoiManager poiManager = serverLevel.getPoiManager();
        Holder<PoiType> poiType = PoiTypes.forState(blockState).get();
        ResourceKey<PoiType> poiKey = poiType.key();
        boolean poiExists = poiManager.existsAtPosition(Objects.requireNonNull(poiType.key()), blockPos);

        final Set<ResourceKey<PoiType>> poiBlocked = Set.of(
                PoiTypes.BEEHIVE,           // Bees...
                PoiTypes.BEE_NEST,          // Bees...
                PoiTypes.NETHER_PORTAL,     // Do to Chunk loading and Portal linking issues
                PoiTypes.LODESTONE,         // Interferes with Compass mechanics
                PoiTypes.LIGHTNING_ROD,     // Lightning will not be attracted
                PoiTypes.HOME               // Can't be claimed or slept in by Villagers, May remove in future or Config option
        );

        if (poiBlocked.contains(Objects.requireNonNull(poiKey))) return;  // Clicked Poi is Blocked

        // Remove POI from PoiManager
        if (heldItem.getItem() instanceof HoneycombItem && poiExists) {
            poiManager.remove(blockPos);
            serverLevel.playSound(null, blockPos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.WAX_ON, blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5, 8, 0.2, 0.5, 0.2, 0.0);
            player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.poi_wax_on").withStyle(ChatFormatting.GOLD));
            if (!player.getAbilities().instabuild) heldItem.shrink(1);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        // Add POI to PoiManager
        if (heldItem.is(ItemTags.AXES)) {   // 26.3: AxeItem class was removed
            if (PoiTypes.forState(blockState).isPresent() && !poiExists) {
                poiManager.add(blockPos, poiType);
                serverLevel.playSound(null, blockPos, SoundEvents.AXE_WAX_OFF.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                serverLevel.sendParticles(ParticleTypes.WAX_OFF, blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5, 8, 0.2, 0.5, 0.2, 0.0);
                player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.poi_wax_off").withStyle(ChatFormatting.GREEN));
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }

    }
}
