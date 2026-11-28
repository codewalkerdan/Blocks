package com.rvandoosselaer.blocks;

/**
 * Contains all the keys of the default cube shape blocks that are registered in the {@link BlockRegistry}. Use these
 * keys to retrieve the blocks from the {@link BlockRegistry#get(String)}. For non-default shapes, use
 * the {@link #getName(String type, String shape)} method to get the name (id) of the block.
 * The convention is that the name of the block is a concatenation of the type and shape with a dash or hyphen in
 * between. When the shape of the block is the default shape (ShapeIds.CUBE) the shape can be left out in the name.
 * <p>
 * The registered blocks are white, use {@link Block#withColor(com.jme3.math.ColorRGBA)} to create a colored version
 * of a block.
 * <p>
 * Some examples:
 * - block (type: default, shape: cube)
 *   name: default
 * - block (type: metallic, shape: cube_west)
 *   name: metallic-cube_west
 * - block (type: rough, shape: stairs_inverted_inner_corner_east)
 *   name: rough-stairs_inverted_inner_corner_east
 *
 * @author rvandoosselaer
 */
public interface BlockIds {

    String NONE = "";
    String EMPTY = "";

    String DEFAULT = TypeIds.DEFAULT;
    String METALLIC = TypeIds.METALLIC;
    String ROUGH = TypeIds.ROUGH;
    String GHOSTLY = TypeIds.GHOSTLY;

    static String getName(String type, String shape) {
        return ShapeIds.CUBE.equals(shape) ? type : type + "-" + shape;
    }

}
