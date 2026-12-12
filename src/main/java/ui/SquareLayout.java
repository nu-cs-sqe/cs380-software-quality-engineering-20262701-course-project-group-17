package ui;

import java.awt.*;

final class SquareLayout implements LayoutManager {
    @Override
    public void addLayoutComponent(String name, Component component) {
        // The single child is read from the parent when laying out.
    }

    @Override
    public void removeLayoutComponent(Component component) {
        // The single child is read from the parent when laying out.
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return withInsets(parent, onlyChild(parent).getPreferredSize());
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return withInsets(parent, onlyChild(parent).getMinimumSize());
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets insets = parent.getInsets();
        int width = parent.getWidth() - insets.left - insets.right;
        int height = parent.getHeight() - insets.top - insets.bottom;
        int side = Math.min(width, height);
        onlyChild(parent).setBounds(
                insets.left + (width - side) / 2, insets.top + (height - side) / 2, side, side);
    }

    private static Component onlyChild(Container parent) {
        return parent.getComponent(0);
    }

    private static Dimension withInsets(Container parent, Dimension size) {
        Insets insets = parent.getInsets();
        return new Dimension(
                size.width + insets.left + insets.right, size.height + insets.top + insets.bottom);
    }
}
