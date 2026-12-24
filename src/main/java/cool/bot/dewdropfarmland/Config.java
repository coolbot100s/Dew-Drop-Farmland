package cool.bot.dewdropfarmland;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config
{
    public final ModConfigSpec.BooleanValue noTrample;
    public final ModConfigSpec.BooleanValue splashPotionWatering;
    public final ModConfigSpec.IntValue splashWaterArea;
    public final ModConfigSpec.BooleanValue bucketWatering;
    public final ModConfigSpec.BooleanValue bottleWatering;
    public final ModConfigSpec.BooleanValue rainWatering;
    public final ModConfigSpec.BooleanValue dailyReset;
    public final ModConfigSpec.IntValue dailyTimeMin;
    public final ModConfigSpec.IntValue dailyDryChance;
    public final ModConfigSpec.IntValue dailyDecayChance;
    public final ModConfigSpec.BooleanValue sturdyFarmland;
    public final ModConfigSpec.BooleanValue noRandomTick;
    public final ModConfigSpec.BooleanValue shovelReverting;



    public Config(final ModConfigSpec.Builder builder) {
        noTrample = builder.comment("Whether to stop crop trampling")
                .define("noTrample", true);
        splashPotionWatering = builder.comment("If splash water potions can be used to moisten farmland")
                .define("splashPotionWatering", true);

        splashWaterArea = builder.comment("The range of splash water bottles for watering, 0 to water only the block hit")
                .defineInRange("splashWaterArea", 1, 0, 8);

        bucketWatering = builder.comment("If buckets can be used to moisten farmland")
                .define("bucketWatering", true);
        bottleWatering = builder.comment("If bottles can be used to moisten farmland")
                .define("bottleWatering", true);
        rainWatering = builder.comment("If rain will moisten farmland")
                .define("rainWatering", true);
        dailyReset = builder.comment("If the farmland will decay daily")
                .define("dailyReset", true);

        dailyTimeMin = builder.comment("The time of day daily reset logic will occur (within 10 ticks)")
                .defineInRange("dailyTimeMin", 0, 0, 24000);
        dailyDryChance = builder.comment("The chance that dry farmland will decay into dirt")
                .defineInRange("dailyDryChance", 100, 0, 100);
        dailyDecayChance = builder.comment("The chance that farmland will become dry")
                .defineInRange("dailyDecayChance",  50, 0, 100);

        sturdyFarmland = builder.comment("When enabled, farmland will not check for blocks above it, and can be built on top of without turning to dirt")
                .define("sturdyFarmland", true);
        noRandomTick = builder.comment("Whether to stop random ticks (Water from source blocks and moisture decay)")
                .define("noRandomTick", true);
        shovelReverting = builder.comment("If shovels can turn farmland to dirt when right clicking")
                .define("shovelReverting", true);


    }
}