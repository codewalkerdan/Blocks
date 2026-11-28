package com.rvandoosselaer.blocks;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.simsilica.mathd.Vec3i;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author rvandoosselaer
 */
public class BlockColorTest {

    @BeforeAll
    public static void setUp() {
        BlocksConfig.initialize(new DesktopAssetManager(true));
    }

    @Test
    public void testDefaultColorIsWhite() {
        assertEquals(ColorRGBA.White, Block.create("block", TypeIds.DEFAULT).getColor());
        assertEquals(ColorRGBA.White, new Block().getColor());
        assertEquals(ColorRGBA.White, Block.builder().name("block").build().getColor());
        assertTrue(Block.create("block", TypeIds.DEFAULT).hasDefaultColor());
    }

    @Test
    public void testWithColor() {
        Block block = BlocksConfig.getInstance().getBlockRegistry().get(BlockIds.METALLIC);
        ColorRGBA color = new ColorRGBA(0.2f, 0.4f, 0.6f, 1f);
        Block colored = block.withColor(color);

        assertNotSame(block, colored);
        assertEquals(block.getName(), colored.getName());
        assertEquals(block.getShape(), colored.getShape());
        assertEquals(block.getType(), colored.getType());
        assertEquals(block.isSolid(), colored.isSolid());
        assertEquals(block.isTransparent(), colored.isTransparent());
        assertEquals(color, colored.getColor());
        // the color is copied
        assertNotSame(color, colored.getColor());
        // the original block is not changed
        assertEquals(ColorRGBA.White, block.getColor());
        assertFalse(colored.hasDefaultColor());
    }

    @Test
    public void testEquality() {
        Block a = Block.create("block", TypeIds.DEFAULT, new ColorRGBA(1, 0, 0, 1));
        Block b = Block.create("block", TypeIds.DEFAULT, new ColorRGBA(1, 0, 0, 1));
        Block c = Block.create("block", TypeIds.DEFAULT, new ColorRGBA(0, 1, 0, 1));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    public void testHexConversion() {
        assertEquals(new ColorRGBA(1f, 0f, 0f, 1f), ColorUtils.fromHex("#FF0000"));
        assertEquals(new ColorRGBA(0f, 1f, 0f, 1f), ColorUtils.fromHex("00ff00ff"));
        assertEquals("#0000FF80", ColorUtils.toHex(ColorUtils.fromHex("#0000FF80")));
        assertThrows(IllegalArgumentException.class, () -> ColorUtils.fromHex("#FFF"));
        assertThrows(IllegalArgumentException.class, () -> ColorUtils.fromHex("#GGGGGG"));
    }

    @Test
    public void testBlockEncoding() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        Block white = blockRegistry.get(BlockIds.ROUGH);
        Block red = white.withColor(ColorRGBA.Red);

        assertEquals(BlockIds.ROUGH, FileRepository.encodeBlock(white));
        assertEquals(BlockIds.ROUGH + "#FF0000FF", FileRepository.encodeBlock(red));
        assertEquals(BlockIds.EMPTY, FileRepository.encodeBlock(null));

        assertSame(white, FileRepository.decodeBlock(BlockIds.ROUGH, blockRegistry));
        assertEquals(red, FileRepository.decodeBlock(BlockIds.ROUGH + "#FF0000FF", blockRegistry));
        assertNull(FileRepository.decodeBlock(BlockIds.EMPTY, blockRegistry));
    }

    @Test
    public void testAllShapesHaveVertexColors() {
        BlockRegistry blockRegistry = BlocksConfig.getInstance().getBlockRegistry();
        ColorRGBA color = new ColorRGBA(0.1f, 0.2f, 0.3f, 1f);

        for (String shape : BlocksConfig.getInstance().getShapeRegistry().getAll()) {
            Block block = blockRegistry.get(BlockIds.getName(TypeIds.DEFAULT, shape));
            if (block == null) {
                continue;
            }
            Chunk chunk = Chunk.createAt(new Vec3i(0, 0, 0));
            chunk.addBlock(1, 1, 1, block.withColor(color));
            chunk.createNode(BlocksConfig.getInstance().getChunkMeshGenerator());

            Mesh mesh = ((Geometry) chunk.getNode().getChild(TypeIds.DEFAULT)).getMesh();
            VertexBuffer colors = mesh.getBuffer(VertexBuffer.Type.Color);
            VertexBuffer normals = mesh.getBuffer(VertexBuffer.Type.Normal);
            assertEquals(mesh.getVertexCount(), colors.getNumElements(), "Invalid color count for shape " + shape);
            assertEquals(mesh.getVertexCount(), normals.getNumElements(), "Invalid normal count for shape " + shape);
            TestHelper.getColors(colors).forEach(c -> assertEquals(color, c, "Invalid color for shape " + shape));
        }
    }

    @Test
    public void testGhostlyBlocksAreTranslucent() {
        Block ghostly = BlocksConfig.getInstance().getBlockRegistry().get(BlockIds.GHOSTLY);

        Chunk chunk = Chunk.createAt(new Vec3i(0, 0, 0));
        chunk.addBlock(0, 0, 0, ghostly);
        chunk.createNode(BlocksConfig.getInstance().getChunkMeshGenerator());

        Geometry geometry = (Geometry) chunk.getNode().getChild(TypeIds.GHOSTLY);
        assertEquals(RenderQueue.Bucket.Transparent, geometry.getQueueBucket());
        assertEquals(RenderState.BlendMode.Alpha, geometry.getMaterial().getAdditionalRenderState().getBlendMode());
    }

}
