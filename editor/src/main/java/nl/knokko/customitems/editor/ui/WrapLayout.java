package nl.knokko.customitems.editor.ui;

import java.awt.*;

/** A flow layout whose preferred height accounts for wrapping, so that rows of buttons adapt to the width. */
public class WrapLayout extends FlowLayout {

	public WrapLayout(int align, int hgap, int vgap) {
		super(align, hgap, vgap);
	}

	@Override
	public Dimension preferredLayoutSize(Container target) {
		return size(target, true);
	}

	@Override
	public Dimension minimumLayoutSize(Container target) {
		Dimension d = size(target, false);
		d.width -= getHgap() + 1;
		return d;
	}

	private Dimension size(Container target, boolean preferred) {
		synchronized (target.getTreeLock()) {
			int maxWidth = target.getWidth();
			if (maxWidth == 0) maxWidth = Integer.MAX_VALUE;
			Insets in = target.getInsets();
			int horizontal = in.left + in.right + getHgap() * 2;
			int limit = maxWidth - horizontal;
			Dimension dim = new Dimension(0, 0);
			int rowW = 0, rowH = 0;
			for (Component c : target.getComponents()) {
				if (!c.isVisible()) continue;
				Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
				if (rowW + d.width > limit && rowW > 0) {
					dim.width = Math.max(dim.width, rowW);
					dim.height += rowH + getVgap();
					rowW = 0;
					rowH = 0;
				}
				if (rowW != 0) rowW += getHgap();
				rowW += d.width;
				rowH = Math.max(rowH, d.height);
			}
			dim.width = Math.max(dim.width, rowW);
			dim.height += rowH;
			dim.width += horizontal;
			dim.height += in.top + in.bottom + getVgap() * 2;
			return dim;
		}
	}
}
