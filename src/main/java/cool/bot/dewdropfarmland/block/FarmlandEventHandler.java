package cool.bot.dewdropfarmland.block;

import cool.bot.botslib.tag.DewDropBlockTags;
import cool.bot.botslib.util.Util;
import cool.bot.dewdropfarmland.DewDropFarmland;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;


@EventBusSubscriber
public class FarmlandEventHandler {

    @SubscribeEvent
    public static void onFarmlandTrampleEvent(BlockEvent.FarmlandTrampleEvent event) {
        if (DewDropFarmland.CONFIG.noTrample.get()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onSplashWaterBottleHitEvent(ProjectileImpactEvent event) {
        if (!DewDropFarmland.CONFIG.splashPotionWatering.get()) {
            return;
        }

        if (event.getProjectile() instanceof ThrownPotion potion) {
            PotionContents contents = potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (contents.is(Potions.WATER)) {
                if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
                    Level level = (event.getProjectile().getOwner().level());
                    if (level.isClientSide()) {
                        return;
                    }
                    BlockPos pos = BlockPos.containing(event.getRayTraceResult().getLocation());
                    if (DewDropFarmland.CONFIG.splashWaterArea.get() == 0) {
                        if (level.getBlockState(pos).is(DewDropBlockTags.WATERABLE)) {
                            Util.setMoist(((ServerLevel) level), pos);
                        }
                    } else {
                        BlockPos.withinManhattanStream(pos, DewDropFarmland.CONFIG.splashWaterArea.get(), 0, DewDropFarmland.CONFIG.splashWaterArea.get()).forEach(blockPos -> {
                            BlockState state = level.getBlockState(blockPos);
                            if (state.is(DewDropBlockTags.WATERABLE)) {
                                Util.setMoist(((ServerLevel) level), blockPos);
                            } else if (level.getBlockState(blockPos.below()).is(DewDropBlockTags.WATERABLE)) {
                                Util.setMoist(((ServerLevel) level), blockPos.below());
                            }
                        });
                    }
                }
            }
        }

    }

    @SubscribeEvent
    public static void interactBlockEvent(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide) {
            return;
        }

        if (!DewDropFarmland.CONFIG.bucketWatering.get() && !DewDropFarmland.CONFIG.bottleWatering.get()) {
            return;
        }

        ServerLevel level = (ServerLevel) event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(DewDropBlockTags.WATERABLE)) {
            if (state.is(BlockTags.CROPS) && level.getBlockState(pos.below()).is(DewDropBlockTags.WATERABLE)) {
                pos = pos.below();
                state = level.getBlockState(pos);
            } else {
                return;
            }
        }
        Player player = event.getEntity();
        ItemStack stack = player.getItemInHand(event.getHand());


        if (DewDropFarmland.CONFIG.bucketWatering.get() && stack.is(Items.WATER_BUCKET)) {
            if (!player.isCreative()) {
                player.setItemInHand(event.getHand(), new ItemStack(Items.BUCKET));
            }
        } else if (DewDropFarmland.CONFIG.bottleWatering.get() && stack.is(Items.POTION)) {
            PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (contents.is(Potions.WATER)) {
                if (!player.isCreative()) {
                    player.setItemInHand(event.getHand(), new ItemStack(Items.GLASS_BOTTLE));
                }
            } else return;
        } else {
            return;
        }
        Util.setMoist(level, pos);

    }

        @SubscribeEvent
        public static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
            if (!event.getState().is(Blocks.FARMLAND) || event.isSimulated()) return;

            ItemStack itemStack = event.getHeldItemStack();
            if (!itemStack.canPerformAction(event.getItemAbility())) {
                return;
            }

            if (ItemAbilities.SHOVEL_FLATTEN.equals(event.getItemAbility()) && DewDropFarmland.CONFIG.shovelReverting.getAsBoolean()) {
                event.setFinalState(Blocks.DIRT.defaultBlockState());
            }

        }

}
