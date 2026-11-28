package com.rvandoosselaer.blocks;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.simsilica.mathd.Vec3i;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author: rvandoosselaer
 */
public class CubeTest {

    @BeforeAll
    public static void setUp() {
        BlocksConfig.initialize(new DesktopAssetManager(true));
    }

    @Test
    public void testDirection() {
        // a cube rotated to the north should still produce the 6 faces
        Block block = Block.builder()
                .name("my-block")
                .type(TypeIds.DEFAULT)
                .shape(ShapeIds.CUBE_NORTH)
                .build();

        Chunk chunk = Chunk.createAt(new Vec3i(0, 0, 0));
        chunk.addBlock(0, 0, 0, block);
        chunk.createNode(BlocksConfig.getInstance().getChunkMeshGenerator());

        Mesh mesh = ((Geometry) chunk.getNode().getChild(TypeIds.DEFAULT)).getMesh();

        // vertices of the north face
        List<Vector3f> positions = TestHelper.getPositions(mesh.getBuffer(VertexBuffer.Type.Position));
        assertEquals(24, positions.size());
        assertNotEquals(-1, positions.indexOf(new Vector3f(-0.5f, -0.5f, -0.5f)));
        assertNotEquals(-1, positions.indexOf(new Vector3f(-0.5f, 0.5f, -0.5f)));
        assertNotEquals(-1, positions.indexOf(new Vector3f(0.5f, -0.5f, -0.5f)));
        assertNotEquals(-1, positions.indexOf(new Vector3f(0.5f, 0.5f, -0.5f)));
    }

    @Test
    public void testDefaultVertexColor() {
        Block block = BlocksConfig.getInstance().getBlockRegistry().get(BlockIds.DEFAULT);

        Chunk chunk = Chunk.createAt(new Vec3i(0, 0, 0));
        chunk.addBlock(0, 0, 0, block);
        chunk.createNode(BlocksConfig.getInstance().getChunkMeshGenerator());

        Mesh mesh = ((Geometry) chunk.getNode().getChild(TypeIds.DEFAULT)).getMesh();

        List<ColorRGBA> colors = TestHelper.getColors(mesh.getBuffer(VertexBuffer.Type.Color));
        assertEquals(mesh.getVertexCount(), colors.size());
        colors.forEach(color -> assertEquals(ColorRGBA.White, color));
    }

    @Test
    public void testVertexColor() {
        ColorRGBA red = new ColorRGBA(1f, 0f, 0f, 1f);
        ColorRGBA blue = new ColorRGBA(0f, 0f, 1f, 1f);
        Block redBlock = BlocksConfig.getInstance().getBlockRegistry().get(BlockIds.DEFAULT).withColor(red);
        Block blueBlock = BlocksConfig.getInstance().getBlockRegistry().get(BlockIds.DEFAULT).withColor(blue);

        Chunk chunk = Chunk.createAt(new Vec3i(0, 0, 0));
        chunk.addBlock(0, 0, 0, redBlock);
        chunk.addBlock(5, 0, 0, blueBlock);
        chunk.createNode(BlocksConfig.getInstance().getChunkMeshGenerator());

        // blocks of the same type are combined in one geometry
        assertEquals(1, chunk.getNode().getQuantity());
        Mesh mesh = ((Geometry) chunk.getNode().getChild(TypeIds.DEFAULT)).getMesh();
        // no texture coordinates or tangents
        assertNull(mesh.getBuffer(VertexBuffer.Type.TexCoord));
        assertNull(mesh.getBuffer(VertexBuffer.Type.Tangent));

        List<Vector3f> positions = TestHelper.getPositions(mesh.getBuffer(VertexBuffer.Type.Position));
        List<ColorRGBA> colors = TestHelper.getColors(mesh.getBuffer(VertexBuffer.Type.Color));
        assertEquals(positions.size(), colors.size());
        for (int i = 0; i < positions.size(); i++) {
            ColorRGBA expected = positions.get(i).x < 2.5f ? red : blue;
            assertEquals(expected, colors.get(i));
        }
    }

}
