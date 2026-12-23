package de.pdzierzon.reissbrett.item;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.site.BlueprintView;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The data that the items of the mod carry. */
public final class ModDataComponents {
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Reissbrett.MOD_ID);

    /** Absent on a blueprint item that does not belong to a drafting table. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SiteRef>> SITE_REF =
            COMPONENTS.registerComponentType("site_ref", builder ->
                    builder.persistent(SiteRef.CODEC).networkSynchronized(SiteRef.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlueprintView>> VIEW =
            COMPONENTS.registerComponentType("view", builder ->
                    builder.persistent(BlueprintView.CODEC).networkSynchronized(BlueprintView.STREAM_CODEC));

    private ModDataComponents() {
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
    }
}
