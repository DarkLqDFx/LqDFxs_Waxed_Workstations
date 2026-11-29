package net.lqdfxnet.waxedworkstations;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(LqDFxsWaxedWorkstations.MODID)
public class LqDFxsWaxedWorkstations {
    public static final String MODID = "lqdfxswaxedworkstations";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LqDFxsWaxedWorkstations(IEventBus modEventBus, ModContainer modContainer) {
    }
}
