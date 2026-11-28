package com.rvandoosselaer.blocks;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.math.ColorRGBA;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author: rvandoosselaer
 */
public class BlockRegistryTest {

    @BeforeAll
    public static void setUp() {
        BlocksConfig.initialize(new DesktopAssetManager(true));
    }

    @AfterEach
    public void reset() {
        BlocksConfig.initialize(new DesktopAssetManager(true));
    }

    @Test
    public void testRegisterBlock() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        int size = blockRegistry.getAll().size();

        Block block = blockRegistry.register(Block.create("test", "custom-type"));
        assertEquals(size + 1, blockRegistry.getAll().size());
        assertEquals(block, blockRegistry.get("test"));
    }

    @Test
    public void testRegisterBlockWithCustomName() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        int size = blockRegistry.getAll().size();

        Block block = blockRegistry.register("custom-block", Block.create("test", "custom-type"));
        assertEquals(size + 1, blockRegistry.getAll().size());
        assertEquals(block, blockRegistry.get("custom-block"));
    }

    @Test
    public void testGetDefaultBlock() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();

        assertNotNull(blockRegistry.get(BlockIds.GHOSTLY));
    }

    @Test
    public void testRemoveBlockByName() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        int size = blockRegistry.getAll().size();

        blockRegistry.remove(BlockIds.ROUGH);
        assertEquals(size - 1, blockRegistry.getAll().size());
        assertNull(blockRegistry.get(BlockIds.ROUGH));
    }

    @Test
    public void testRemoveBlock() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        int size = blockRegistry.getAll().size();

        Block block = blockRegistry.get(BlockIds.METALLIC);
        blockRegistry.remove(block);
        assertEquals(size - 1, blockRegistry.getAll().size());
        assertNull(blockRegistry.get(BlockIds.METALLIC));
    }

    @Test
    public void testLoadBlockFromFile() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();

        blockRegistry.clear();

        blockRegistry.load(BlockRegistryTest.class.getResourceAsStream("/blocks.yml"));

        Block block = blockRegistry.get("my-block-from-yaml");
        assertNotNull(block);
        assertEquals(TypeIds.GHOSTLY, block.getType());
        assertEquals("wedge", block.getShape());
        assertFalse(block.isSolid());
        assertTrue(block.isTransparent());
        assertEquals(new ColorRGBA(1f, 0f, 0f, 0.5f).toString(), roundColor(block.getColor()).toString());

        block = blockRegistry.get(BlockIds.METALLIC);
        assertNotNull(block);
        assertEquals(ShapeIds.CUBE, block.getShape());
        assertTrue(block.isSolid());
        assertFalse(block.isTransparent());
        assertEquals(Block.DEFAULT_COLOR, block.getColor());

        blockRegistry.load(BlockRegistryTest.class.getResourceAsStream("/blocks.json"));

        block = blockRegistry.get("rough-stairs_north");
        assertNotNull(block);
        assertEquals("stairs_north", block.getShape());
    }

    @Test
    public void testRegisterMultipleBlocks() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();

        Block firstBlock = Block.create("a-very-custom-block", TypeIds.DEFAULT);
        Block secondBlock = Block.create("another-very-custom-block", TypeIds.DEFAULT);
        blockRegistry.register(firstBlock, secondBlock);

        assertNotNull(blockRegistry.get("a-very-custom-block"));
        assertNotNull(blockRegistry.get("another-very-custom-block"));

        blockRegistry.remove(firstBlock);
        blockRegistry.remove(secondBlock);

        Collection<Block> collection = new HashSet<>();
        collection.add(firstBlock);
        collection.add(secondBlock);

        blockRegistry.register(collection);

        assertNotNull(blockRegistry.get("a-very-custom-block"));
        assertNotNull(blockRegistry.get("another-very-custom-block"));

    }

    @Test
    public void testDefaultBlocksForEachType() {
        BlockRegistry blockRegistry = new BlockRegistry();

        for (String type : TypeIds.ALL) {
            Block block = blockRegistry.get(type);
            assertNotNull(block);
            assertEquals(type, block.getType());
            assertEquals(ShapeIds.CUBE, block.getShape());
            assertEquals(Block.DEFAULT_COLOR, block.getColor());
            assertNotNull(blockRegistry.get(BlockIds.getName(type, ShapeIds.WEDGE_NORTH)));
            assertNotNull(blockRegistry.get(BlockIds.getName(type, ShapeIds.CYLINDER_UP)));
        }

        assertTrue(blockRegistry.get(BlockIds.GHOSTLY).isTransparent());
        assertFalse(blockRegistry.get(BlockIds.DEFAULT).isTransparent());
    }

    private static ColorRGBA roundColor(ColorRGBA color) {
        return new ColorRGBA(Math.round(color.r * 100) / 100f, Math.round(color.g * 100) / 100f, Math.round(color.b * 100) / 100f, Math.round(color.a * 100) / 100f);
    }

    @AfterAll
    public static void testClear() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        int size = blockRegistry.getAll().size();

        assertNotEquals(0, size);
        blockRegistry.clear();
        size = blockRegistry.getAll().size();
        assertEquals(0, size);
    }

}
