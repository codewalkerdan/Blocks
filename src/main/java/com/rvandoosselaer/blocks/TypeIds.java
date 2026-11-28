package com.rvandoosselaer.blocks;

/**
 * Contains all the keys of the types that are registered in the {@link TypeRegistry}. Each type is a PBR material.
 * The color of a block is defined by the vertex colors of the block, the type defines how the surface reacts to light.
 * Use these keys to retrieve the types from the {@link TypeRegistry#get(String)}.
 *
 * @author rvandoosselaer
 */
public interface TypeIds {

    /**
     * A general purpose, non-metallic, semi-rough surface.
     */
    String DEFAULT = "default";
    /**
     * A shiny metallic surface.
     */
    String METALLIC = "metallic";
    /**
     * A non-metallic, fully rough (matte) surface.
     */
    String ROUGH = "rough";
    /**
     * A translucent, ghost-like surface. Blocks of this type are transparent.
     */
    String GHOSTLY = "ghostly";

    String[] ALL = {DEFAULT, METALLIC, ROUGH, GHOSTLY};

}
