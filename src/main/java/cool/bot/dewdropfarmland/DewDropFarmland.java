package cool.bot.dewdropfarmland;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;

@Mod(DewDropFarmland.MODID)
public class DewDropFarmland {
    public static final String MODID = "dew_drop_farmland";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ModConfigSpec.Builder CONFIG_BUILDER = new ModConfigSpec.Builder();
    public static final Config CONFIG = new Config(CONFIG_BUILDER);


    public DewDropFarmland(ModContainer container) {
        IEventBus bus = container.getEventBus();
        bus.addListener(this::commonSetup);
        container.registerConfig(ModConfig.Type.COMMON, CONFIG_BUILDER.build());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

}
