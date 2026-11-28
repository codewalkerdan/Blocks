package com.rvandoosselaer.blocks;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author: rvandoosselaer
 */
public class TypeRegistryTest {

    @BeforeAll
    public static void setUp() {
        BlocksConfig.initialize(new DesktopAssetManager(true));
    }

    @AfterEach
    public void reset() {
        TypeRegistry typeRegistry = BlocksConfig.getInstance().getTypeRegistry();
        typeRegistry.clear();
        typeRegistry.registerDefaultMaterials();
    }

    @Test
    public void testDefaultTypesArePbrMaterials() {
        TypeRegistry typeRegistry = BlocksConfig.getInstance().getTypeRegistry();

        assertEquals(TypeIds.ALL.length, typeRegistry.getAll().size());
        for (String typeId : TypeIds.ALL) {
            Type type = typeRegistry.get(typeId);
            assertNotNull(type);
            assertEquals(typeId, type.getName());

            Material material = type.getMaterial();
            assertEquals("Common/MatDefs/Light/PBRLighting.j3md", material.getMaterialDef().getAssetName());
            assertEquals(Boolean.TRUE, material.getParamValue("UseVertexColor"));
            // no textures are used
            assertTrue(material.getParams().stream().noneMatch(param -> param.getVarType().isTextureType()));
        }
    }

    @Test
    public void testMaterialProperties() {
        TypeRegistry typeRegistry = BlocksConfig.getInstance().getTypeRegistry();

        float defaultMetallic = typeRegistry.get(TypeIds.DEFAULT).getMaterial().getParamValue("Metallic");
        float metallic = typeRegistry.get(TypeIds.METALLIC).getMaterial().getParamValue("Metallic");
        float defaultRoughness = typeRegistry.get(TypeIds.DEFAULT).getMaterial().getParamValue("Roughness");
        float roughRoughness = typeRegistry.get(TypeIds.ROUGH).getMaterial().getParamValue("Roughness");

        assertTrue(metallic > defaultMetallic);
        assertTrue(roughRoughness > defaultRoughness);
        assertEquals(RenderState.BlendMode.Alpha, typeRegistry.get(TypeIds.GHOSTLY).getMaterial().getAdditionalRenderState().getBlendMode());
        assertEquals(RenderState.BlendMode.Off, typeRegistry.get(TypeIds.DEFAULT).getMaterial().getAdditionalRenderState().getBlendMode());
    }

    @Test
    public void testRegisterType() {
        TypeRegistry typeRegistry = BlocksConfig.getInstance().getTypeRegistry();

        Material newMaterial = new Material(BlocksConfig.getInstance().getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        typeRegistry.register(TypeIds.DEFAULT, new Type(TypeIds.DEFAULT, newMaterial));

        assertEquals(typeRegistry.get(TypeIds.DEFAULT).getMaterial(), newMaterial);
    }

    @Test
    public void testRegisterMaterial() {
        TypeRegistry typeRegistry = BlocksConfig.getInstance().getTypeRegistry();

        Material newMaterial = new Material(BlocksConfig.getInstance().getAssetManager(), "Common/MatDefs/Light/PBRLighting.j3md");
        Type type = typeRegistry.register("custom", newMaterial);

        assertEquals("custom", type.getName());
        assertEquals(newMaterial, typeRegistry.get("custom").getMaterial());
    }

    @Test
    public void testClear() {
        TypeRegistry typeRegistry = BlocksConfig.getInstance().getTypeRegistry();
        int size = typeRegistry.getAll().size();
        assertNotEquals(0, size);

        typeRegistry.clear();
        size = typeRegistry.getAll().size();
        assertEquals(0, size);
    }

}
