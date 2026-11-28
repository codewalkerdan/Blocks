package com.rvandoosselaer.blocks;

import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.VertexBuffer;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: rvandoosselaer
 */
public class TestHelper {

    public static final float precision = 1000f;

    public static List<Vector3f> getPositions(VertexBuffer positionBuffer) {
        List<Vector3f> positions = new ArrayList<>();
        for (int i = 0; i < positionBuffer.getNumElements(); i++) {
            Vector3f v = new Vector3f();
            for (int j = 0; j < positionBuffer.getNumComponents(); j++) {
                float value = (Float) positionBuffer.getElementComponent(i, j);
                switch (j) {
                    case 0:
                        v.setX(Math.round(value * precision) / precision);
                        break;
                    case 1:
                        v.setY(Math.round(value * precision) / precision);
                        break;
                    case 2:
                        v.setZ(Math.round(value * precision) / precision);
                        break;
                }
            }
            positions.add(v);
        }
        return positions;
    }

    public static List<ColorRGBA> getColors(VertexBuffer colorBuffer) {
        List<ColorRGBA> colors = new ArrayList<>();
        for (int i = 0; i < colorBuffer.getNumElements(); i++) {
            float[] values = new float[4];
            for (int j = 0; j < colorBuffer.getNumComponents(); j++) {
                values[j] = (Float) colorBuffer.getElementComponent(i, j);
            }
            colors.add(new ColorRGBA(values[0], values[1], values[2], values[3]));
        }
        return colors;
    }

}
