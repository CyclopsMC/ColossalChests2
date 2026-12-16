package org.cyclops.colossalchests2.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import org.cyclops.colossalchests2.Reference;
import org.cyclops.colossalchests2.api.ChestMaterial;
import org.cyclops.colossalchests2.block.WallType;
import org.cyclops.colossalchests2.capability.ItemHandlerChestStorage;
import org.cyclops.colossalchests2.capability.ItemHandlerLogic;
import org.cyclops.colossalchests2.modcompat.InventoryStateChestStorage;
import org.cyclops.colossalchests2.storage.ChestStorage;
import org.cyclops.commoncapabilities.api.capability.inventorystate.IInventoryState;

/**
 * Common Capabilities tests.
 * Not a @GameTestHolder, as those are always loaded, which crashes without Common Capabilities.
 * Registered by CommonCapabilitiesModCompatInitializer.
 * @author rubensworks
 */
@PrefixGameTestTemplate(false)
public class GameTestsCommonCapabilitiesNeoForge {

    public static final String TEMPLATE_EMPTY = "empty10";

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testInventoryStateChangesOnlyOnChange(GameTestHelper helper) {
        ChestStorage storage = GameTestsCapabilitiesNeoForge.createStorage();
        IItemHandler handler = new ItemHandlerChestStorage(new ItemHandlerLogic(storage));
        IInventoryState state = new InventoryStateChestStorage(storage);

        int initial = state.getState();
        handler.insertItem(0, new ItemStack(Items.STONE, 5), true);
        helper.assertValueEqual(state.getState(), initial, "state after simulation");
        handler.insertItem(0, new ItemStack(Items.STONE, 5), false);
        int afterInsert = state.getState();
        helper.assertTrue(afterInsert != initial, "Expected the state to change after an insert");
        handler.extractItem(0, 1, false);
        helper.assertTrue(state.getState() != afterInsert, "Expected the state to change after an extract");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_EMPTY, templateNamespace = Reference.MOD_ID)
    public void testCapabilitiesOnFormedChest(GameTestHelper helper) {
        BlockPos min = new BlockPos(1, 1, 1);
        BlockPos corePos = GameTestsCommon.buildChest(helper, min, 3, ChestMaterial.WOOD);
        BlockPos wallPos = GameTestsCommon.placeWall(helper, min.offset(1, 2, 1), WallType.INTERFACE);
        BlockPos plainWallPos = min.offset(2, 1, 1);
        BlockPos brokenWall = min.offset(0, 1, 1);
        helper.startSequence()
                .thenWaitUntil(() -> GameTestsCommon.assertFormed(helper, corePos, min, 3))
                .thenExecute(() -> {
                    IItemHandler coreHandler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(corePos), Direction.NORTH);
                    IItemHandler wallHandler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(wallPos), Direction.UP);
                    IInventoryState state = helper.getLevel().getCapability(org.cyclops.commoncapabilities.api.capability.Capabilities.InventoryState.BLOCK, helper.absolutePos(wallPos), Direction.UP);
                    helper.assertTrue(coreHandler != null && wallHandler != null && state != null, "Expected capabilities on a formed chest");
                    helper.assertTrue(helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(plainWallPos), Direction.EAST) == null,
                            "Expected no item handler on a plain wall");
                    int initialState = state.getState();
                    helper.assertTrue(wallHandler.insertItem(0, new ItemStack(Items.STONE, 10), false).isEmpty(), "Expected the wall to accept items");
                    helper.assertValueEqual(coreHandler.getStackInSlot(0).getCount(), 10, "count through the core");
                    helper.assertTrue(state.getState() != initialState, "Expected the inventory state to change");
                    helper.setBlock(brokenWall, Blocks.AIR);
                })
                .thenWaitUntil(() -> GameTestsCommon.assertDormant(helper, corePos))
                .thenExecute(() -> {
                    helper.assertTrue(helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(corePos), Direction.NORTH) == null, "Expected no item handler on a dormant core");
                    helper.assertTrue(helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(wallPos), Direction.UP) == null, "Expected no item handler on a dormant wall");
                    helper.assertTrue(helper.getLevel().getCapability(org.cyclops.commoncapabilities.api.capability.Capabilities.InventoryState.BLOCK, helper.absolutePos(corePos), Direction.NORTH) == null, "Expected no inventory state on a dormant core");
                })
                .thenSucceed();
    }

}
