package com.rvandoosselaer.blocks;

import com.jme3.math.ColorRGBA;
import com.rvandoosselaer.blocks.serialize.BlockDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * The basic building block of the Blocks framework: a colored 3D pixel. A block has a name and some properties
 * describing the look and feel of the block in the resulting chunk node.
 * The shape of the block defines the form (vertices, normals, ...) of the block, the type defines the PBR material
 * (see {@link TypeIds}) and the color is applied to all the vertices of the block.
 * <p>
 * The color is used as-is in the vertex color buffer, which the PBR shader treats as a linear color. Use
 * {@link ColorRGBA#setAsSrgb(float, float, float, float)} when you want to specify an sRGB color (eg. picked from a
 * color picker).
 * <p>
 * Two blocks are equal when they have the same name and the same color.
 *
 * @author rvandoosselaer
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Block {

    /**
     * The default color of a block.
     */
    public static final ColorRGBA DEFAULT_COLOR = ColorRGBA.White;

    private String name;
    private String shape;
    private String type;
    /**
     * The color of all the vertices of the block. When not set, {@link #DEFAULT_COLOR} (white) is used.
     */
    private ColorRGBA color;
    /**
     * Flag indicating if the block is transparent. Adjacent transparent blocks don't render the shared face between
     * them. When a non-transparent block is next to a transparent block, the face of the non-transparent
     * block next to the transparent block is rendered.
     * Given blocks A and B are placed next to each other: |  A  ||  B  |
     * If A is transparent and B is transparent, the faces between A and B (right face for A, left face for B) are not
     * rendered.
     * If A is non-transparent and B is transparent, the right face of A is rendered, the left face of B is not rendered.
     */
    private boolean transparent;
    /**
     * Flag indicating if the block will be part of the collision mesh of the chunk.
     */
    private boolean solid;

    /**
     * Creates a white, cube shape, non-transparent, solid block.
     *
     * @param name of the block
     * @param type of the block, see {@link TypeIds}
     * @return block
     */
    public static Block create(String name, String type) {
        return create(name, type, DEFAULT_COLOR);
    }

    /**
     * Creates a cube shape, non-transparent, solid block with the given color.
     *
     * @param name  of the block
     * @param type  of the block, see {@link TypeIds}
     * @param color of the block
     * @return block
     */
    public static Block create(String name, String type, ColorRGBA color) {
        return Block.builder()
                .name(name)
                .shape(ShapeIds.CUBE)
                .type(type)
                .color(color)
                .transparent(false)
                .solid(true)
                .build();
    }

    public static Block createFrom(BlockDTO blockDTO) {
        return Block.builder()
                .name(blockDTO.getName())
                .type(blockDTO.getType())
                .shape(blockDTO.getShape())
                .color(blockDTO.getColor() != null ? ColorUtils.fromHex(blockDTO.getColor()) : DEFAULT_COLOR)
                .transparent(blockDTO.isTransparent())
                .solid(blockDTO.isSolid())
                .build();
    }

    /**
     * @return the color of the block, never null.
     */
    public ColorRGBA getColor() {
        return color != null ? color : DEFAULT_COLOR;
    }

    /**
     * Returns a copy of this block with the given color. The name, shape, type and flags are kept.
     *
     * @param color of the new block
     * @return a new block with the given color
     */
    public Block withColor(ColorRGBA color) {
        return toBuilder().color(color != null ? color.clone() : null).build();
    }

    /**
     * @return true if the block uses the default (white) color.
     */
    public boolean hasDefaultColor() {
        return DEFAULT_COLOR.equals(getColor());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Block)) {
            return false;
        }
        Block other = (Block) o;
        return Objects.equals(name, other.name) && Objects.equals(getColor(), other.getColor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, getColor());
    }

    @Override
    public String toString() {
        return "Block(name=" + name + ", color=" + ColorUtils.toHex(getColor()) + ")";
    }

}
