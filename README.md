# ![Blocks](icon-64.png) Blocks
Blocks is a voxel engine created for [jMonkeyEngine](https://jmonkeyengine.org) that renders blocks as colored 3D pixels using PBR materials.

[![Build Status](https://app.travis-ci.com/rvandoosselaer/Blocks.svg?branch=master)](https://app.travis-ci.com/rvandoosselaer/Blocks) [![Codacy Badge](https://api.codacy.com/project/badge/Grade/9ee72fb21dc847dc98b80e1908dd0298)](https://www.codacy.com/manual/rvandoosselaer/Blocks?utm_source=github.com&amp;utm_medium=referral&amp;utm_content=rvandoosselaer/Blocks&amp;utm_campaign=Badge_Grade)

![](https://i.imgur.com/B3v3s3U.jpg)
![](https://i.imgur.com/SIVpZJa.jpg)
![](https://i.imgur.com/vjqOTR5.jpg)
![](https://i.imgur.com/F2EK6lz.jpg)
![](https://i.imgur.com/3d7dpvg.gif)

## Features

### Colored 3D pixels

Every block has a `color` that is applied to all its vertices (white by default). No textures are used: blocks of the
same type are combined in one mesh and the colors are stored in the vertex color buffer.

```java
BlocksConfig.initialize(assetManager);
Block red = BlocksConfig.getInstance().getBlockRegistry().get(BlockIds.METALLIC)
        .withColor(new ColorRGBA().setAsSrgb(0.8f, 0.1f, 0.1f, 1f));
chunk.addBlock(0, 0, 0, red);
```

Colors are used as linear values by the PBR shader, use `ColorRGBA#setAsSrgb` for sRGB colors.

### PBR material types

The type of a block selects the PBR material (`Common/MatDefs/Light/PBRLighting.j3md` with vertex colors enabled):

| Type (`TypeIds`) | Description                                         | Material                        |
|------------------|-----------------------------------------------------|---------------------------------|
| `default`        | non-metallic, semi-rough surface                    | `Blocks/Materials/default.j3m`  |
| `metallic`       | shiny metallic surface                              | `Blocks/Materials/metallic.j3m` |
| `rough`          | non-metallic, fully rough (matte) surface           | `Blocks/Materials/rough.j3m`    |
| `ghostly`        | translucent surface, blocks of this type are transparent | `Blocks/Materials/ghostly.j3m`  |

Register your own type with `TypeRegistry#register(String, Material)`. PBR materials need a light probe for
environment lighting, see the example on how to bake one from a (texture free) sky dome.

### Multiple shapes

Next to the default cube shape, Blocks also supports more complicated shapes like pyramids, rounded blocks, wedges, slabs, stairs, ...
A white block is registered for each type and shape combination, eg. `BlockIds.getName(TypeIds.ROUGH, ShapeIds.WEDGE_NORTH)`.

### Endless terrain

Blocks comes with a fully fledged pager implementation that will load the blocks around the player, blocks that are out of sight will be unloaded to save resources.

### Collision meshes

A collision mesh can be generated for each chunk, containing all the solid blocks. Use it with the physics library of your choice.

### Optimized for performance
 
Using multithreading, high demanding tasks like chunk generation and mesh creation can be run in parallel to maximize the CPU time.

### Designed for customization

Blocks is build with modularity and reuse in mind. If a part of the framework doesn't match your requirements you can easily swap it out and replace it with something else.

### Built using jMonkeyEngine best practices

The lifecycle of the Blocks framework is managed by AppState objects. This way the Blocks framework can easily and safely be plugged into the StateManager of jMonkeyEngine.

## Example

The `PixelObjects` example builds a tree, a table and a barrel out of colored blocks, using all four material types.
Run it with:

```
./gradlew :examples:run
```

## Documentation
General documentation can be found on the [wiki](https://github.com/rvandoosselaer/Blocks/wiki). The javadoc of the latest stable version can be found at the [gh-pages.](https://rvandoosselaer.github.io/Blocks/1.7.0/javadoc/)
Documentation can only take you so far, so make sure to take a look at the different [examples](https://github.com/rvandoosselaer/Blocks/tree/master/examples/src/main/java/com/rvandoosselaer/blocks/examples).

## Getting help
Make sure to check out the [FAQ](https://github.com/rvandoosselaer/Blocks/wiki/FAQ) page on the wiki. There is also a [Blocks topic](https://hub.jmonkeyengine.org/t/blocks/42465) on the jMonkeyEngine forum. Or just create your own topic.

## Contributing
If you have a bug or an idea, you can create a ticket for it [here.](https://github.com/rvandoosselaer/Blocks/issues)
See the [CONTRIBUTING](CONTRIBUTING.md) file for more details.

## License
This project is licensed under the BSD 3-Clause License - see the [LICENSE](LICENSE) file for details

## Acknowledgements
-   jMonkeyEngine [forum](https://hub.jmonkeyengine.org/) community. Special thanks to ALi_RS, jayfella, sgold and pspeed for their contributions.
