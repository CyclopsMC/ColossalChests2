package org.cyclops.colossalchests2.modcompat;

import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.cyclops.colossalchests2.ColossalChests;
import org.cyclops.colossalchests2.RegistryEntries;
import org.cyclops.colossalchests2.gametest.GameTestsCommonCapabilitiesNeoForge;
import org.cyclops.commoncapabilities.api.capability.Capabilities;
import org.cyclops.commoncapabilities.api.capability.inventorystate.IInventoryState;
import org.cyclops.cyclopscore.modcompat.ICompatInitializer;

/**
 * Registers the inventory state capability of chests.
 * Kept apart from {@link CommonCapabilitiesModCompat}, as loading this class requires Common Capabilities.
 * @author rubensworks
 */
public class CommonCapabilitiesModCompatInitializer implements ICompatInitializer {

    @Override
    public void initialize() {
        ColossalChests._instance.getModEventBus().addListener(this::registerCapabilities);
        ColossalChests._instance.getModEventBus().addListener(this::registerGameTests);
    }

    protected void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.InventoryState.BLOCK, RegistryEntries.BLOCK_ENTITY_CHEST_CORE.value(),
                (core, side) -> core.isFormed() ? new InventoryStateChestStorage(core.getStorage()) : null);
        event.registerBlockEntity(Capabilities.InventoryState.BLOCK, RegistryEntries.BLOCK_ENTITY_CHEST_WALL.value(),
                (wall, side) -> wall.getExposedCore().map(core -> (IInventoryState) new InventoryStateChestStorage(core.getStorage())).orElse(null));
    }

    protected void registerGameTests(RegisterGameTestsEvent event) {
        event.register(GameTestsCommonCapabilitiesNeoForge.class);
    }
}
