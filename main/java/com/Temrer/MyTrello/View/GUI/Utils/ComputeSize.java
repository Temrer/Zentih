package com.Temrer.MyTrello.View.GUI.Utils;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Region;

import java.util.Map;
import java.util.WeakHashMap;

public class ComputeSize {
    protected static Map<Node, SizeState> sizeMap = new WeakHashMap<>();


    public static void registerNode(Region node) {
        if (!sizeMap.containsKey(node)) {
            sizeMap.put(node, new SizeState(
                node.getMinWidth(),
                node.getPrefWidth(),
                node.getMaxWidth(),
                node.getMinHeight(),
                node.getPrefHeight(),
                node.getMaxHeight()
        ));
        }
    }
    /**
     * Computes the effective height of a node inside a parent Region,
     * the same way JavaFX layout clamps pref → [min, max].
     *
     * @param node The node whose size is being computed
     * @param parentHeight The height available from the parent
     * @return the height after applying min/pref/max constraints
     */
    public static double computeSize(Region node, double parentHeight, Orientation orientation) {
        registerNode(node);

        SizeState state = sizeMap.get(node);
        AxisState ax = state.Width;
        if (orientation == Orientation.VERTICAL) {
            ax = state.Height;
        }
        return clamp(ax.pref, ax.min, Math.min(parentHeight, ax.max));
    }

    public static void setPref(Region node, double size, Orientation orientation) {
        if(!sizeMap.containsKey(node)) return;
        SizeState state = sizeMap.get(node);
        if (orientation == Orientation.VERTICAL) {
            state.Height.pref = size;
        } else {
            state.Width.pref = size;
        }
    }

    public static void enforceSize(Region node, double size, Orientation orientation) {
        registerNode(node);
        if (orientation == Orientation.VERTICAL) {
            node.setMinHeight(size);
            node.setPrefHeight(size);
            node.setMaxHeight(size);
        } else {
            node.setMinWidth(size);
            node.setPrefWidth(size);
            node.setMaxWidth(size);
        }
        if (node.getParent() != null) {
            node.getParent().requestLayout(); // force re-layout
        }
    }

    /**
     * Restore original min/pref/max constraints.
     */
    public static void restoreSize(Region node) {
        SizeState state = sizeMap.get(node);
        if (state == null) return;

        node.setMinWidth(state.Width.min);
        node.setPrefWidth(state.Width.pref);
        node.setMaxWidth(state.Width.max);

        node.setMinHeight(state.Height.min);
        node.setPrefHeight(state.Height.pref);
        node.setMaxHeight(state.Height.max);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }
}
