package com.schwarz097.kezoumod.registry;

import com.schwarz097.kezoumod.KezouMod;
import com.schwarz097.kezoumod.data.CompassState;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents TYPES =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, KezouMod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompassState>>
            COMPASS_STATE = TYPES.registerComponentType(
                    "compass_state",
                    builder -> builder.persistent(CompassState.CODEC)
            );
}
