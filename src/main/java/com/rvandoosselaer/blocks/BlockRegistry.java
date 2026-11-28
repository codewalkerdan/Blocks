package com.rvandoosselaer.blocks;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;
import com.rvandoosselaer.blocks.serialize.BlockDTO;
import com.rvandoosselaer.blocks.serialize.BlockDefinition;
import com.rvandoosselaer.blocks.serialize.BlockFactory;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * A thread safe register for blocks. The register is used so only one instance of a block is used throughout the Blocks
 * framework.
 *
 * @author rvandoosselaer
 */
@Slf4j
public class BlockRegistry {

    private final ConcurrentMap<String, Block> registry = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = YAMLMapper.builder()
            .enable(MapperFeature.USE_GETTERS_AS_SETTERS) // Jackson 2 default; needed to populate final collection fields
            .build();

    /**
     * Will register default blocks
     */
    public BlockRegistry() {
        this(true);
    }

    public BlockRegistry(boolean registerDefaultBlocks) {
        if (registerDefaultBlocks) {
            registerDefaultBlocks();
        }
    }

    public Block register(@NonNull Block block) {
        return register(block.getName(), block);
    }

    public Block register(@NonNull String name, Block block) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Invalid block name " + name + " specified.");
        }

        registry.put(name, block);
        if (log.isTraceEnabled()) {
            log.trace("Registered block {} -> {}", name, block);
        }
        return block;
    }

    public void register(@NonNull Block... blocks) {
        Arrays.stream(blocks).forEach(this::register);
    }

    public void register(@NonNull Collection<Block> collection) {
        collection.forEach(this::register);
    }

    public boolean remove(@NonNull Block block) {
        return remove(block.getName());
    }

    public boolean remove(@NonNull String name) {
        if (registry.containsKey(name)) {
            Block block = registry.remove(name);
            if (log.isTraceEnabled()) {
                log.trace("Removed block {} -> {}", name, block);
            }
            return true;
        }
        return false;
    }

    public Block get(@NonNull String name) {
        if (BlockIds.EMPTY.equals(name)) {
            return null;
        }

        Block b = registry.get(name);
        if (b == null) {
            log.warn("No block registered with name {}", name);
        }
        return b;
    }

    public void clear() {
        registry.clear();
    }

    public Collection<Block> getAll() {
        return Collections.unmodifiableCollection(registry.values());
    }

    /**
     * Registers a white block for each default type ({@link TypeIds}) and each available shape ({@link ShapeIds}).
     * Blocks of the {@link TypeIds#GHOSTLY} type are transparent.
     */
    public void registerDefaultBlocks() {
        for (String type : TypeIds.ALL) {
            boolean transparent = TypeIds.GHOSTLY.equals(type);
            BlockDefinition definition = new BlockDefinition(type, true, transparent, null)
                    .addShapes(ShapeIds.ALL_CUBES)
                    .addShapes(ShapeIds.ALL_PYRAMIDS)
                    .addShapes(ShapeIds.ALL_WEDGES)
                    .addShapes(ShapeIds.ALL_POLES)
                    .addShapes(ShapeIds.ALL_ROUNDED_CUBES)
                    .addShapes(ShapeIds.ALL_SLABS)
                    .addShapes(ShapeIds.ALL_DOUBLE_SLABS)
                    .addShapes(ShapeIds.ALL_PLATES)
                    .addShapes(ShapeIds.ALL_SQUARES)
                    .addShapes(ShapeIds.ALL_STAIRS)
                    .addShapes(ShapeIds.ALL_CYLINDERS)
                    .addShapes(ShapeIds.SQUARE_CUBOID_NINE_TENTHS);
            register(BlockFactory.create(definition));
        }
    }

    public void load(InputStream inputStream) {
        try {
            List<BlockDTO> blocks = objectMapper.readValue(inputStream, objectMapper.getTypeFactory().constructCollectionType(List.class, BlockDTO.class));
            if (log.isTraceEnabled()) {
                log.trace("Loaded {} blocks from inputstream.", blocks.size());
            }
            blocks.forEach(blockDTO -> register(Block.createFrom(blockDTO)));
        } catch (JacksonException e) {
            log.error("Unable to read inputstream. Error: {}", e.getMessage(), e);
        }
    }

}
