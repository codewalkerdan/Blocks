package com.rvandoosselaer.blocks.serialize;

import com.jme3.math.ColorRGBA;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;
import com.rvandoosselaer.blocks.Block;
import com.rvandoosselaer.blocks.BlockIds;
import com.rvandoosselaer.blocks.ColorUtils;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

/**
 * A factory class that produces blocks from a BlockDefinition.
 *
 * @author rvandoosselaer
 */
@Slf4j
public class BlockFactory {

    private static final ObjectMapper objectMapper = YAMLMapper.builder()
            .enable(MapperFeature.USE_GETTERS_AS_SETTERS) // Jackson 2 default; needed to populate final collection fields
            .build();

    public static Collection<Block> create(@NonNull BlockDefinition blockDefinition) {
        Collection<Block> blocks = new HashSet<>();
        ColorRGBA color = blockDefinition.getColor() != null ? ColorUtils.fromHex(blockDefinition.getColor()) : Block.DEFAULT_COLOR;
        for (String shape : blockDefinition.getShapes()) {
            Block block = Block.builder()
                    .name(BlockIds.getName(blockDefinition.getType(), shape))
                    .type(blockDefinition.getType())
                    .shape(shape)
                    .solid(blockDefinition.isSolid())
                    .transparent(blockDefinition.isTransparent())
                    .color(color)
                    .build();
            blocks.add(block);
        }

        return blocks;
    }

    public static Collection<Block> create(@NonNull Collection<BlockDefinition> blockDefinitions) {
        Collection<Block> blocks = null;
        for (BlockDefinition blockDefinition : blockDefinitions) {
            if (blocks == null) {
                blocks = create(blockDefinition);
            } else {
                blocks.addAll(create(blockDefinition));
            }
        }
        return blocks;
    }

    public static Collection<Block> create(InputStream inputStream) {
        try {
            Collection<BlockDefinition> blockDefinitions = objectMapper.readValue(inputStream, objectMapper.getTypeFactory().constructCollectionType(Collection.class, BlockDefinition.class));
            if (log.isTraceEnabled()) {
                log.trace("Loaded {} block definitions from inputstream.", blockDefinitions.size());
            }
            return create(blockDefinitions);
        } catch (JacksonException e) {
            log.error("Unable to read inputstream. Error: {}", e.getMessage(), e);
        }

        return Collections.emptySet();
    }

}
