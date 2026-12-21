package cool.bot.dewdropfarmland.block;

import cool.bot.botslib.util.RNG;
import cool.bot.botslib.util.Util;
import cool.bot.dewdropfarmland.DewDropFarmland;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


public class CustomFarmland {
    public static void randomTick(ServerLevel level, Block thisBlock, BlockPos pos, CallbackInfo ci) {
        if (!level.getBlockTicks().hasScheduledTick(pos, thisBlock)) {
            level.scheduleTick(pos, thisBlock, 10);
        }
        if (DewDropFarmland.CONFIG.noRandomTick.get()) {
            ci.cancel();
        }
    }

    public static void tick(ServerLevel level, Block thisBlock, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (DewDropFarmland.CONFIG.rainWatering.get() || DewDropFarmland.CONFIG.dailyReset.get()) {
            level.scheduleTick(pos, thisBlock, 10);

            if (level.isRainingAt(pos.above()) && DewDropFarmland.CONFIG.rainWatering.get()) {
                Util.setMoist(level, pos);
            }

            if (!DewDropFarmland.CONFIG.dailyReset.get() || !level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).get()) {
                ci.cancel();
                return;
            }
            long dayTime = level.getDayTime() % 24000;
            // check before rain
            if (dayTime >= DewDropFarmland.CONFIG.dailyTimeMin.get() && dayTime < DewDropFarmland.CONFIG.dailyTimeMin.get() + 10) {
                if (!Util.isMoistWaterable(level, pos)) {
                    if (RNG.mc_ihundo(random, DewDropFarmland.CONFIG.dailyDecayChance.get())) {
                        level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 3);
                    }
                } else {
                    if (RNG.mc_ihundo(random, DewDropFarmland.CONFIG.dailyDryChance.get())) {
                        Util.setDry(level, pos);
                    }

                }
            }
        }

        if (!DewDropFarmland.CONFIG.sturdyFarmland.get()) {
            ci.cancel();
        }
    }

}
