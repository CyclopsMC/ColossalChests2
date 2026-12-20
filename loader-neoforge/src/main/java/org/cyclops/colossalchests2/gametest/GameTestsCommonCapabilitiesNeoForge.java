package org.cyclops.colossalchests2.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.cyclops.colossalchests2.Reference;
import org.cyclops.colossalchests2.api.ChestMaterial;
import org.cyclops.colossalchests2.block.WallType;
import org.cyclops.colossalchests2.capability.ResourceHandlerChestStorage;
import org.cyclops.colossalchests2.modcompat.InventoryStateChestStorage;
import org.cyclops.colossalchests2.storage.ChestStorage;
import org.cyclops.commoncapabilities.api.capability.inventorystate.IInventoryState;
import org.cyclops.cyclopscore.gametest.GameTest;

/**
 * Common Capabilities tests.
 * Not part of ColossalChests#getGameTestClasses, as those are always loaded, which crashes without Common Capabilities.
 * Registered by CommonCapabilitiesModCompatInitializer.
 * @author rubensworks
 */
public class GameTestsCommonCapabilitiesNeoForge {

    public static final String TEMPLATE_EMPTY = Reference.MOD_ID + ":empty10";

    @GameTest(template = TEMPLATE_EMPTY)
    public void testInventoryStateChangesOnlyOnChange(GameTestHelper helper) {
        ChestStorage storage = GameTestsCapabilitiesNeoForge.createStorage();
        ResourceHandler<ItemResource> handler = new ResourceHandlerChestStorage(storage);
        IInventoryState state = new InventoryStateChestStorage(storage);

        int initial = state.getState();
        try (Transaction tx = Transaction.openRoot()) {
            handler.insert(0, GameTestsCapabilitiesNeoForge.STONE, 5, tx);
        }
        helper.assertValueEqual(storage.getSlot(0).getCount(), 0L, "count after an aborted insert");
        GameTestsCapabilitiesNeoForge.insert(handler, 0, GameTestsCapabilitiesNeoForge.STONE, 5);
        int afterInsert = state.getState();
        helper.assertTrue(afterInsert != initial, "Expected the state to change after an insert");
        GameTestsCapabilitiesNeoForge.extract(handler, 0, GameTestsCapabilitiesNeoForge.STONE, 1);
        helper.assertTrue(state.getState() != afterInsert, "Expected the state to change after an extract");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY)
    public void testCapabilitiesOnFormedChest(GameTestHelper helper) {
        BlockPos min = new BlockPos(1, 1, 1);
        BlockPos corePos = GameTestsCommon.buildChest(helper, min, 3, ChestMaterial.WOOD);
        BlockPos wallPos = GameTestsCommon.placeWall(helper, min.offset(1, 2, 1), WallType.INTERFACE);
        BlockPos plainWallPos = min.offset(2, 1, 1);
        BlockPos brokenWall = min.offset(0, 1, 1);
        helper.startSequence()
                .thenWaitUntil(() -> GameTestsCommon.assertFormed(helper, corePos, min, 3))
                .thenExecute(() -> {
                    ResourceHandler<ItemResource> coreHandler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(corePos), Direction.NORTH);
                    ResourceHandler<ItemResource> wallHandler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(wallPos), Direction.UP);
                    IInventoryState state = helper.getLevel().getCapability(org.cyclops.commoncapabilities.api.capability.Capabilities.InventoryState.BLOCK, helper.absolutePos(wallPos), Direction.UP);
                    helper.assertTrue(coreHandler != null && wallHandler != null && state != null, "Expected capabilities on a formed chest");
                    helper.assertTrue(helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(plainWallPos), Direction.EAST) == null,
                            "Expected no item handler on a plain wall");
                    int initialState = state.getState();
                    helper.assertValueEqual(GameTestsCapabilitiesNeoForge.insert(wallHandler, 0, GameTestsCapabilitiesNeoForge.STONE, 10), 10, "inserted through the wall");
                    helper.assertValueEqual(coreHandler.getAmountAsLong(0), 10L, "count through the core");
                    helper.assertTrue(state.getState() != initialState, "Expected the inventory state to change");
                    helper.setBlock(brokenWall, Blocks.AIR);
                })
                .thenWaitUntil(() -> GameTestsCommon.assertDormant(helper, corePos))
                .thenExecute(() -> {
                    helper.assertTrue(helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(corePos), Direction.NORTH) == null, "Expected no item handler on a dormant core");
                    helper.assertTrue(helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(wallPos), Direction.UP) == null, "Expected no item handler on a dormant wall");
                    helper.assertTrue(helper.getLevel().getCapability(org.cyclops.commoncapabilities.api.capability.Capabilities.InventoryState.BLOCK, helper.absolutePos(corePos), Direction.NORTH) == null, "Expected no inventory state on a dormant core");
                })
                .thenSucceed();
    }

}
