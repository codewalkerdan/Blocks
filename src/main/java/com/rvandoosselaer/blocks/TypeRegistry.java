package com.rvandoosselaer.blocks;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * A thread safe register for block types. The register is used so only one instance of a type is used throughout the
 * Blocks framework.
 * A type is a PBR material. The color of the blocks is defined by vertex colors, so the materials should have the
 * {@code UseVertexColor} parameter enabled. No textures are used.
 * <p>
 * The default types ({@link TypeIds}) are loaded from the {@value #MATERIALS_PATH} folder. A material for a type
 * can be overridden by registering a new type with the same name.
 *
 * @author rvandoosselaer
 */
@Slf4j
public class TypeRegistry {

    public static final String MATERIALS_PATH = "Blocks/Materials/";

    private final ConcurrentMap<String, Type> registry = new ConcurrentHashMap<>();
    private final AssetManager assetManager;

    /**
     * Will register default materials
     */
    public TypeRegistry(@NonNull AssetManager assetManager) {
        this(assetManager, true);
    }

    public TypeRegistry(@NonNull AssetManager assetManager, boolean registerDefaultMaterials) {
        this.assetManager = assetManager;

        if (registerDefaultMaterials) {
            registerDefaultMaterials();
        }
    }

    /**
     * Registers a type by loading the material {@code Blocks/Materials/<name>.j3m}.
     *
     * @param name of the type
     * @return the registered type
     */
    public Type register(@NonNull String name) {
        return register(name, loadMaterial(getMaterialPath(name)));
    }

    public Type register(@NonNull String name, @NonNull Material material) {
        return register(name, new Type(name, material));
    }

    public Type register(@NonNull String name, @NonNull Type type) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException(String.format("Invalid type name %s specified.", name));
        }

        registry.put(name, type);
        if (log.isTraceEnabled()) {
            log.trace("Registered type {} -> {}", name, type);
        }
        return type;
    }

    public Type get(String name) {
        Type type = registry.get(name);
        if (type == null) {
            log.warn("No type found for name {}", name);
        }
        return type;
    }

    public boolean remove(@NonNull String name) {
        if (registry.containsKey(name)) {
            Type type = registry.remove(name);
            if (log.isTraceEnabled()) {
                log.trace("Removed type {} -> {}", name, type);
            }
            return true;
        }
        return false;
    }

    public void clear() {
        registry.clear();
    }

    public Collection<String> getAll() {
        return Collections.unmodifiableCollection(registry.keySet());
    }

    public void registerDefaultMaterials() {
        for (String type : TypeIds.ALL) {
            register(type);
        }
    }

    public static String getMaterialPath(@NonNull String type) {
        return MATERIALS_PATH + type + ".j3m";
    }

    private Material loadMaterial(String materialPath) {
        if (log.isTraceEnabled()) {
            log.trace("Loading material {}", materialPath);
        }
        return assetManager.loadMaterial(materialPath);
    }

}
