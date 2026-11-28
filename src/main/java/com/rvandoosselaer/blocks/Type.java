package com.rvandoosselaer.blocks;

import com.jme3.material.Material;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * A block type: a name and the PBR material used to render all blocks of this type.
 *
 * @author rvandoosselaer
 */
@Data
@RequiredArgsConstructor
public class Type {

    private final String name;
    private final Material material;

}
