package com.rvandoosselaer.blocks.examples;

import com.jme3.app.SimpleApplication;
import com.jme3.environment.EnvironmentProbeControl;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Sphere;
import com.jme3.shadow.DirectionalLightShadowRenderer;
import com.jme3.system.AppSettings;
import com.jme3.util.BufferUtils;
import com.rvandoosselaer.blocks.Block;
import com.rvandoosselaer.blocks.BlockIds;
import com.rvandoosselaer.blocks.BlockRegistry;
import com.rvandoosselaer.blocks.BlocksConfig;
import com.rvandoosselaer.blocks.Chunk;
import com.simsilica.mathd.Vec3i;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Showcases 3D objects made of colored blocks (3D pixels): a tree, a table and a barrel.
 * All four block types are used:
 * <ul>
 *     <li>default: leaves, the table and the apples</li>
 *     <li>rough: the ground, the tree trunk and the barrel staves</li>
 *     <li>metallic: the golden goblet and the iron barrel hoops</li>
 *     <li>ghostly: the glass bottle and the fireflies around the tree</li>
 * </ul>
 * No textures are used: the color of each block is stored in the vertex colors of the chunk mesh and the
 * environment lighting is baked from a vertex colored sky dome.
 * <p>
 * Controls: fly camera (WASD + mouse), SPACE toggles the rotation of the scene.
 *
 * @author rvandoosselaer
 */
public class PixelObjects extends SimpleApplication {

    private static final float BLOCK_SCALE = 0.1f;
    private static final Vec3i SCENE_SIZE = new Vec3i(96, 40, 40);

    private final Random random = new Random(42);
    private final Map<String, Block> blockCache = new HashMap<>();
    private BlockRegistry blockRegistry;
    private Chunk chunk;
    private Node pivot;
    private boolean rotating = true;

    public static void main(String[] args) {
        AppSettings settings = new AppSettings(true);
        settings.setTitle("Blocks - Pixel Objects");
        settings.setResolution(1280, 720);
        settings.setSamples(4);
        settings.setGammaCorrection(true);

        PixelObjects app = new PixelObjects();
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    @Override
    public void simpleInitApp() {
        BlocksConfig.initialize(assetManager);
        BlocksConfig.getInstance().setBlockScale(BLOCK_SCALE);
        BlocksConfig.getInstance().setChunkSize(SCENE_SIZE);
        blockRegistry = BlocksConfig.getInstance().getBlockRegistry();

        chunk = Chunk.createAt(new Vec3i(0, 0, 0));
        buildGround();
        buildTree(16, 20);
        buildTable(48, 20);
        buildBarrel(78, 20);
        chunk.update();

        Node chunkNode = chunk.createNode(BlocksConfig.getInstance().getChunkMeshGenerator());
        // center the scene around the origin
        chunkNode.setLocalTranslation(-SCENE_SIZE.x * BLOCK_SCALE * 0.5f, 0, -SCENE_SIZE.z * BLOCK_SCALE * 0.5f);
        pivot = new Node("pivot");
        pivot.attachChild(chunkNode);
        rootNode.attachChild(pivot);

        setupLighting();
        setupCamera();
        setupInput();
    }

    @Override
    public void simpleUpdate(float tpf) {
        if (rotating) {
            pivot.rotate(0, tpf * 0.15f, 0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Objects
    // ------------------------------------------------------------------------------------------------------------

    private void buildGround() {
        int[] grass = {0x4F7A28, 0x5B8A2E, 0x456B22, 0x679A35};
        int[] path = {0x9C8256, 0x8D7449, 0xA88E60};
        for (int x = 0; x < SCENE_SIZE.x; x++) {
            for (int z = 0; z < SCENE_SIZE.z; z++) {
                // a winding dirt path in front of the objects
                boolean isPath = Math.abs(z - (31 + 2 * FastMath.sin(x * 0.15f))) < 2;
                int color = isPath ? pick(path) : pick(grass);
                set(x, 0, z, BlockIds.ROUGH, color);
            }
        }
    }

    private void buildTree(int cx, int cz) {
        int[] bark = {0x5C3A1E, 0x4E3118, 0x6A4424};
        int[] leaves = {0x2E7D32, 0x388E3C, 0x43A047, 0x1B5E20, 0x4CAF50};

        // trunk, 3x3, slightly tapering at the top
        for (int y = 1; y <= 17; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    boolean corner = Math.abs(x) == 1 && Math.abs(z) == 1;
                    if (corner && y > 12) {
                        continue;
                    }
                    set(cx + x, y, cz + z, BlockIds.ROUGH, pick(bark));
                }
            }
        }
        // roots
        int[][] roots = {{2, 0}, {3, 0}, {-2, 0}, {0, 2}, {0, -2}, {0, -3}, {2, 1}, {-2, -1}};
        for (int[] root : roots) {
            set(cx + root[0], 1, cz + root[1], BlockIds.ROUGH, pick(bark));
        }
        // branches
        for (int i = 1; i <= 5; i++) {
            set(cx + 1 + i, 12 + i, cz, BlockIds.ROUGH, pick(bark));
            set(cx - 1 - i, 13 + i, cz + i / 2, BlockIds.ROUGH, pick(bark));
            set(cx, 14 + i, cz - 1 - i, BlockIds.ROUGH, pick(bark));
        }

        // canopy: a union of spheres, with a ragged surface
        float[][] blobs = {{0, 23, 0, 8}, {-6, 20, 1, 5.5f}, {6, 19, 0, 5.5f}, {0, 21, -6, 5}, {1, 28, 1, 5}};
        for (int x = -15; x <= 15; x++) {
            for (int y = 12; y <= 34; y++) {
                for (int z = -12; z <= 12; z++) {
                    float depth = canopyDepth(blobs, x, y, z);
                    if (depth < 0 || (depth < 1.2f && random.nextFloat() < 0.35f)) {
                        continue;
                    }
                    // lighter leaves at the top
                    int color = y > 26 && random.nextFloat() < 0.4f ? 0x66BB6A : pick(leaves);
                    set(cx + x, y, cz + z, BlockIds.DEFAULT, color);
                }
            }
        }

        // apples on the surface of the canopy
        int apples = 0;
        while (apples < 14) {
            int x = random.nextInt(31) - 15;
            int y = 14 + random.nextInt(16);
            int z = random.nextInt(25) - 12;
            float depth = canopyDepth(blobs, x, y, z);
            if (depth >= 0 && depth < 1f) {
                set(cx + x, y, cz + z, BlockIds.DEFAULT, random.nextBoolean() ? 0xD32F2F : 0xC62828);
                apples++;
            }
        }

        // fireflies: ghostly glowing blocks floating around the tree
        int fireflies = 0;
        while (fireflies < 18) {
            int x = random.nextInt(29) - 14;
            int y = 3 + random.nextInt(30);
            int z = random.nextInt(25) - 12;
            if (canopyDepth(blobs, x, y, z) < -1.5f && (Math.abs(x) > 2 || Math.abs(z) > 2)) {
                set(cx + x, y, cz + z, BlockIds.GHOSTLY, random.nextBoolean() ? 0xFFF59D : 0xE6EE9C);
                fireflies++;
            }
        }
    }

    /**
     * @return how deep the given location is inside the canopy, a negative value when it's outside.
     */
    private static float canopyDepth(float[][] blobs, int x, int y, int z) {
        float depth = Float.NEGATIVE_INFINITY;
        for (float[] blob : blobs) {
            float dx = x - blob[0];
            float dy = (y - blob[1]) * 1.2f;
            float dz = z - blob[2];
            depth = Math.max(depth, blob[3] - FastMath.sqrt(dx * dx + dy * dy + dz * dz));
        }
        return depth;
    }

    private void buildTable(int cx, int cz) {
        int[] planks = {0xA0522D, 0x8B4513, 0x9A5B32};
        int legColor = 0x6D3B1C;
        int halfWidth = 9;
        int halfDepth = 7;
        int topY = 11;

        // table top: planks running along the x-axis, with a darker edge
        for (int x = -halfWidth; x <= halfWidth; x++) {
            for (int z = -halfDepth; z <= halfDepth; z++) {
                boolean edge = Math.abs(x) == halfWidth || Math.abs(z) == halfDepth;
                int plank = planks[Math.floorMod(z + halfDepth, 3 * planks.length) / 3];
                set(cx + x, topY, cz + z, BlockIds.DEFAULT, edge ? 0x7A3E18 : jitter(plank));
                set(cx + x, topY - 1, cz + z, BlockIds.DEFAULT, 0x7A3E18);
            }
        }
        // legs and stretchers
        int legX = halfWidth - 2;
        int legZ = halfDepth - 2;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                for (int y = 1; y < topY - 1; y++) {
                    for (int dx = 0; dx <= 1; dx++) {
                        for (int dz = 0; dz <= 1; dz++) {
                            set(cx + sx * legX + (sx < 0 ? dx : -dx), y, cz + sz * legZ + (sz < 0 ? dz : -dz), BlockIds.DEFAULT, legColor);
                        }
                    }
                }
            }
        }
        for (int x = -legX; x <= legX; x++) {
            set(cx + x, 3, cz - legZ, BlockIds.DEFAULT, legColor);
            set(cx + x, 3, cz + legZ, BlockIds.DEFAULT, legColor);
        }
        for (int z = -legZ; z <= legZ; z++) {
            set(cx - legX, 3, cz + z, BlockIds.DEFAULT, legColor);
            set(cx + legX, 3, cz + z, BlockIds.DEFAULT, legColor);
        }

        // golden goblet
        int gx = cx - 4;
        int gz = cz;
        int gold = 0xFFC83D;
        disc(gx, topY + 1, gz, 1.8f, false, BlockIds.METALLIC, gold);
        set(gx, topY + 2, gz, BlockIds.METALLIC, gold);
        set(gx, topY + 3, gz, BlockIds.METALLIC, gold);
        disc(gx, topY + 4, gz, 1.8f, false, BlockIds.METALLIC, gold);
        disc(gx, topY + 5, gz, 2.3f, true, BlockIds.METALLIC, gold);
        disc(gx, topY + 6, gz, 2.3f, true, BlockIds.METALLIC, gold);
        // wine
        set(gx, topY + 5, gz, BlockIds.DEFAULT, 0x7B1F3A);

        // ghostly glass bottle with a cork
        int bx = cx + 4;
        int bz = cz - 1;
        int glass = 0x80DEEA;
        for (int y = topY + 1; y <= topY + 6; y++) {
            disc(bx, y, bz, 1.6f, false, BlockIds.GHOSTLY, glass);
        }
        set(bx, topY + 7, bz, BlockIds.GHOSTLY, glass);
        set(bx, topY + 8, bz, BlockIds.GHOSTLY, glass);
        set(bx, topY + 9, bz, BlockIds.ROUGH, 0xC8A165);

        // a few apples that fell from the tree
        set(cx + 1, topY + 1, cz + 3, BlockIds.DEFAULT, 0xD32F2F);
        set(cx + 2, topY + 1, cz + 3, BlockIds.DEFAULT, 0xC62828);
        set(cx + 1, topY + 2, cz + 3, BlockIds.DEFAULT, 0x2E7D32);
    }

    private void buildBarrel(int cx, int cz) {
        int[] staves = {0x8D5A2B, 0x7B4A22};
        int iron = 0x5A5F66;
        int height = 17;

        for (int y = 1; y <= height; y++) {
            // the barrel bulges in the middle
            float t = (y - 1) / (float) (height - 1);
            float radius = 5.2f + 1.3f * FastMath.sin(FastMath.PI * t);
            boolean hoop = y == 3 || y == 4 || y == height - 3 || y == height - 2;
            for (int x = -7; x <= 7; x++) {
                for (int z = -7; z <= 7; z++) {
                    float distance = FastMath.sqrt(x * x + z * z);
                    if (distance > radius) {
                        continue;
                    }
                    boolean shell = distance > radius - 1.2f;
                    if (hoop && shell) {
                        set(cx + x, y, cz + z, BlockIds.METALLIC, iron);
                    } else if (y == height) {
                        // lid, planks along the z-axis with an iron rim
                        int color = shell ? iron : (Math.floorMod(x, 4) == 0 ? 0x6A3F1C : 0x9C6A3A);
                        set(cx + x, y, cz + z, shell ? BlockIds.METALLIC : BlockIds.ROUGH, color);
                    } else {
                        // staves, alternating colors around the barrel
                        int stave = (int) ((FastMath.atan2(z, x) + FastMath.PI) / FastMath.TWO_PI * 16) % 2;
                        set(cx + x, y, cz + z, BlockIds.ROUGH, jitter(staves[stave]));
                    }
                }
            }
        }
        // a tap
        set(cx, 5, cz + 7, BlockIds.METALLIC, 0xB87333);
        set(cx, 5, cz + 8, BlockIds.METALLIC, 0xB87333);
        set(cx, 4, cz + 8, BlockIds.METALLIC, 0xB87333);
    }

    /**
     * Adds a horizontal disc of blocks.
     */
    private void disc(int cx, int y, int cz, float radius, boolean ringOnly, String blockId, int color) {
        int r = (int) Math.ceil(radius);
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                float distance = FastMath.sqrt(x * x + z * z);
                if (distance <= radius && (!ringOnly || distance > radius - 1.2f)) {
                    set(cx + x, y, cz + z, blockId, color);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------------------------------------------

    /**
     * Places a block with the given sRGB color (0xRRGGBB) in the chunk.
     */
    private void set(int x, int y, int z, String blockId, int rgb) {
        if (x < 0 || y < 0 || z < 0 || x >= SCENE_SIZE.x || y >= SCENE_SIZE.y || z >= SCENE_SIZE.z) {
            return;
        }
        Block block = blockCache.computeIfAbsent(blockId + rgb, key -> blockRegistry.get(blockId).withColor(srgb(rgb)));
        chunk.addBlock(x, y, z, block);
    }

    /**
     * Converts an sRGB color to the linear color space used by the vertex colors.
     */
    private static ColorRGBA srgb(int rgb) {
        return new ColorRGBA().setAsSrgb(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f, 1f);
    }

    private int pick(int[] colors) {
        return colors[random.nextInt(colors.length)];
    }

    /**
     * Slightly varies the brightness of a color, to give surfaces a hand-made pixel look.
     */
    private int jitter(int rgb) {
        float factor = 0.92f + random.nextFloat() * 0.16f;
        int r = Math.min(255, Math.round(((rgb >> 16) & 0xFF) * factor));
        int g = Math.min(255, Math.round(((rgb >> 8) & 0xFF) * factor));
        int b = Math.min(255, Math.round((rgb & 0xFF) * factor));
        return (r << 16) | (g << 8) | b;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Scene setup
    // ------------------------------------------------------------------------------------------------------------

    private void setupLighting() {
        DirectionalLight sun = new DirectionalLight(new Vector3f(-0.45f, -0.8f, -0.4f).normalizeLocal(), ColorRGBA.White.mult(2.5f));
        rootNode.addLight(sun);

        DirectionalLightShadowRenderer shadowRenderer = new DirectionalLightShadowRenderer(assetManager, 2048, 3);
        shadowRenderer.setLight(sun);
        shadowRenderer.setShadowIntensity(0.55f);
        viewPort.addProcessor(shadowRenderer);

        // image based lighting, baked from a vertex colored sky dome
        Spatial sky = createSkyDome();
        rootNode.attachChild(sky);
        EnvironmentProbeControl environmentProbe = new EnvironmentProbeControl(assetManager, 256);
        rootNode.addControl(environmentProbe);
        EnvironmentProbeControl.tagGlobal(sky);

        viewPort.setBackgroundColor(srgb(0x9CC9F0));
    }

    /**
     * Creates a sky dome with a vertical gradient using vertex colors, no textures needed.
     */
    private Spatial createSkyDome() {
        Sphere sphere = new Sphere(32, 32, 500f, false, true);
        ColorRGBA zenith = srgb(0x3A78C2);
        ColorRGBA horizon = srgb(0xCFE6F7);
        ColorRGBA ground = srgb(0x5E6B4A);

        FloatBuffer positions = sphere.getFloatBuffer(VertexBuffer.Type.Position);
        FloatBuffer colors = BufferUtils.createFloatBuffer(sphere.getVertexCount() * 4);
        ColorRGBA color = new ColorRGBA();
        for (int i = 0; i < sphere.getVertexCount(); i++) {
            float y = positions.get(i * 3 + 1) / 500f;
            if (y >= 0) {
                color.interpolateLocal(horizon, zenith, FastMath.pow(y, 0.6f));
            } else {
                color.interpolateLocal(horizon, ground, Math.min(1f, -y * 4f));
            }
            colors.put(color.r).put(color.g).put(color.b).put(1f);
        }
        colors.flip();
        sphere.setBuffer(VertexBuffer.Type.Color, 4, colors);

        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setBoolean("VertexColor", true);
        material.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);

        Geometry sky = new Geometry("sky", sphere);
        sky.setMaterial(material);
        sky.setQueueBucket(RenderQueue.Bucket.Sky);
        sky.setCullHint(Spatial.CullHint.Never);
        sky.setShadowMode(RenderQueue.ShadowMode.Off);
        return sky;
    }

    private void setupCamera() {
        cam.setLocation(new Vector3f(0, 3.6f, 9.5f));
        cam.lookAt(new Vector3f(0, 1.4f, 0), Vector3f.UNIT_Y);
        flyCam.setMoveSpeed(4f);
        flyCam.setDragToRotate(true);
        setDisplayStatView(false);
    }

    private void setupInput() {
        inputManager.addMapping("toggle-rotation", new KeyTrigger(KeyInput.KEY_SPACE));
        inputManager.addListener((ActionListener) (name, isPressed, tpf) -> {
            if (isPressed) {
                rotating = !rotating;
            }
        }, "toggle-rotation");
    }

}
