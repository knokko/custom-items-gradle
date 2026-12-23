package nl.knokko.customitems.editor.ui;

import java.awt.*;
import java.awt.geom.*;

/**
 * Crisp vector icons drawn with Java2D on a 24x24 grid (no emojis, no bitmaps), so they stay sharp at any scale.
 */
public enum Icon {
	ITEM, SWORD, PICKAXE, SHIELD, BLOCK, RECIPE, TEXTURE, SETTINGS, SEARCH, PLUS, FOLDER, EXPORT, CHECK, HOME, MERGE, LINK, EXIT, SAVE, CONTAINER, PROJECTILE, DROP, SOUND, WORLD, PACK, EDIT, COPY, TRASH, BACK, HELP;

	public void paint(Graphics2D g, float x, float y, float size, Color color) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		float s = size / 24f;
		g2.translate(x, y);
		g2.scale(s, s);
		g2.setColor(color);
		g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		switch (this) {
			case ITEM -> { // a diamond gem
				Path2D p = new Path2D.Float();
				p.moveTo(12, 3); p.lineTo(20, 10); p.lineTo(12, 21); p.lineTo(4, 10); p.closePath();
				g2.draw(p);
				g2.draw(new Line2D.Float(4, 10, 20, 10));
			}
			case SWORD -> {
				g2.draw(new Line2D.Float(5, 19, 19, 5));
				g2.draw(new Line2D.Float(14, 4, 20, 4));
				g2.draw(new Line2D.Float(20, 4, 20, 10));
				g2.draw(new Line2D.Float(7, 13, 11, 17));
				g2.draw(new Line2D.Float(4, 20, 6, 18));
			}
			case PICKAXE -> {
				g2.draw(new Line2D.Float(5, 20, 14, 11));
				g2.draw(new Arc2D.Float(3, 3, 18, 18, 20, 130, Arc2D.OPEN));
			}
			case SHIELD -> {
				Path2D p = new Path2D.Float();
				p.moveTo(12, 3); p.lineTo(20, 6); p.lineTo(20, 12);
				p.curveTo(20, 17, 16, 20, 12, 21);
				p.curveTo(8, 20, 4, 17, 4, 12);
				p.lineTo(4, 6); p.closePath();
				g2.draw(p);
			}
			case BLOCK -> {
				Path2D p = new Path2D.Float();
				p.moveTo(12, 3); p.lineTo(20, 7.5f); p.lineTo(20, 16.5f); p.lineTo(12, 21); p.lineTo(4, 16.5f); p.lineTo(4, 7.5f); p.closePath();
				g2.draw(p);
				g2.draw(new Line2D.Float(4, 7.5f, 12, 12));
				g2.draw(new Line2D.Float(20, 7.5f, 12, 12));
				g2.draw(new Line2D.Float(12, 12, 12, 21));
			}
			case RECIPE -> {
				g2.draw(new RoundRectangle2D.Float(4, 4, 16, 16, 3, 3));
				g2.draw(new Line2D.Float(10, 4, 10, 20));
				g2.draw(new Line2D.Float(15, 4, 15, 20));
				g2.draw(new Line2D.Float(4, 10, 20, 10));
				g2.draw(new Line2D.Float(4, 15, 20, 15));
			}
			case TEXTURE -> {
				g2.draw(new RoundRectangle2D.Float(3, 5, 18, 14, 3, 3));
				Path2D p = new Path2D.Float();
				p.moveTo(3, 17); p.lineTo(9, 11); p.lineTo(14, 16); p.lineTo(17, 13); p.lineTo(21, 17);
				g2.draw(p);
				g2.fill(new Ellipse2D.Float(14.5f, 7.5f, 3, 3));
			}
			case SETTINGS -> {
				g2.draw(new Ellipse2D.Float(8, 8, 8, 8));
				for (int i = 0; i < 8; i++) {
					double a = Math.PI * i / 4;
					g2.draw(new Line2D.Double(12 + Math.cos(a) * 7, 12 + Math.sin(a) * 7, 12 + Math.cos(a) * 9.5, 12 + Math.sin(a) * 9.5));
				}
			}
			case SEARCH -> {
				g2.draw(new Ellipse2D.Float(4, 4, 12, 12));
				g2.draw(new Line2D.Float(14, 14, 20, 20));
			}
			case PLUS -> {
				g2.draw(new Line2D.Float(12, 5, 12, 19));
				g2.draw(new Line2D.Float(5, 12, 19, 12));
			}
			case FOLDER -> {
				Path2D p = new Path2D.Float();
				p.moveTo(3, 7); p.lineTo(3, 19); p.lineTo(21, 19); p.lineTo(21, 9); p.lineTo(12, 9); p.lineTo(10, 6); p.lineTo(4, 6); p.closePath();
				g2.draw(p);
			}
			case EXPORT -> {
				g2.draw(new Line2D.Float(12, 15, 12, 4));
				Path2D p = new Path2D.Float();
				p.moveTo(7, 9); p.lineTo(12, 4); p.lineTo(17, 9);
				g2.draw(p);
				Path2D q = new Path2D.Float();
				q.moveTo(4, 14); q.lineTo(4, 20); q.lineTo(20, 20); q.lineTo(20, 14);
				g2.draw(q);
			}
			case HOME -> {
				Path2D p = new Path2D.Float();
				p.moveTo(4, 11); p.lineTo(12, 4); p.lineTo(20, 11);
				g2.draw(p);
				Path2D q = new Path2D.Float();
				q.moveTo(6, 10); q.lineTo(6, 20); q.lineTo(18, 20); q.lineTo(18, 10);
				g2.draw(q);
			}
			case MERGE -> {
				Path2D p = new Path2D.Float();
				p.moveTo(5, 5); p.curveTo(5, 12, 12, 10, 12, 15); p.lineTo(12, 20);
				g2.draw(p);
				Path2D q = new Path2D.Float();
				q.moveTo(19, 5); q.curveTo(19, 12, 12, 10, 12, 15);
				g2.draw(q);
			}
			case LINK -> {
				g2.draw(new RoundRectangle2D.Float(3, 9, 10, 6, 6, 6));
				g2.draw(new RoundRectangle2D.Float(11, 9, 10, 6, 6, 6));
			}
			case EXIT -> {
				Path2D p = new Path2D.Float();
				p.moveTo(10, 4); p.lineTo(5, 4); p.lineTo(5, 20); p.lineTo(10, 20);
				g2.draw(p);
				g2.draw(new Line2D.Float(10, 12, 20, 12));
				Path2D q = new Path2D.Float();
				q.moveTo(16, 8); q.lineTo(20, 12); q.lineTo(16, 16);
				g2.draw(q);
			}
			case SAVE -> {
				Path2D p = new Path2D.Float();
				p.moveTo(5, 4); p.lineTo(16, 4); p.lineTo(20, 8); p.lineTo(20, 20); p.lineTo(5, 20); p.closePath();
				g2.draw(p);
				g2.draw(new Rectangle2D.Float(8, 4, 7, 5));
				g2.draw(new Rectangle2D.Float(8, 13, 8, 7));
			}
			case CONTAINER -> {
				g2.draw(new RoundRectangle2D.Float(3, 8, 18, 12, 2, 2));
				g2.draw(new Line2D.Float(3, 12, 21, 12));
				g2.draw(new Line2D.Float(10, 12, 14, 12));
				g2.draw(new Line2D.Float(5, 8, 7, 4));
				g2.draw(new Line2D.Float(7, 4, 17, 4));
				g2.draw(new Line2D.Float(17, 4, 19, 8));
			}
			case PROJECTILE -> {
				g2.draw(new Line2D.Float(4, 20, 18, 6));
				Path2D p = new Path2D.Float();
				p.moveTo(11, 5); p.lineTo(19, 5); p.lineTo(19, 13);
				g2.draw(p);
				g2.draw(new Line2D.Float(4, 20, 3, 15));
				g2.draw(new Line2D.Float(4, 20, 9, 21));
			}
			case DROP -> {
				g2.draw(new Line2D.Float(12, 4, 12, 15));
				Path2D p = new Path2D.Float();
				p.moveTo(7, 10); p.lineTo(12, 15); p.lineTo(17, 10);
				g2.draw(p);
				g2.draw(new Line2D.Float(5, 20, 19, 20));
			}
			case SOUND -> {
				Path2D p = new Path2D.Float();
				p.moveTo(4, 9); p.lineTo(8, 9); p.lineTo(13, 5); p.lineTo(13, 19); p.lineTo(8, 15); p.lineTo(4, 15); p.closePath();
				g2.draw(p);
				g2.draw(new Arc2D.Float(10, 8, 8, 8, -50, 100, Arc2D.OPEN));
				g2.draw(new Arc2D.Float(7, 4, 16, 16, -50, 100, Arc2D.OPEN));
			}
			case WORLD -> {
				g2.draw(new Ellipse2D.Float(3, 3, 18, 18));
				g2.draw(new Ellipse2D.Float(8, 3, 8, 18));
				g2.draw(new Line2D.Float(3, 12, 21, 12));
			}
			case PACK -> {
				Path2D p = new Path2D.Float();
				p.moveTo(12, 4); p.lineTo(21, 9); p.lineTo(12, 14); p.lineTo(3, 9); p.closePath();
				g2.draw(p);
				Path2D q = new Path2D.Float();
				q.moveTo(3, 13); q.lineTo(12, 18); q.lineTo(21, 13);
				g2.draw(q);
			}
			case EDIT -> {
				Path2D p = new Path2D.Float();
				p.moveTo(4, 20); p.lineTo(5, 15); p.lineTo(16, 4); p.lineTo(20, 8); p.lineTo(9, 19); p.closePath();
				g2.draw(p);
				g2.draw(new Line2D.Float(13, 7, 17, 11));
			}
			case COPY -> {
				g2.draw(new RoundRectangle2D.Float(9, 9, 11, 11, 2, 2));
				Path2D p = new Path2D.Float();
				p.moveTo(15, 9); p.lineTo(15, 5); p.lineTo(5, 5); p.lineTo(5, 15); p.lineTo(9, 15);
				g2.draw(p);
			}
			case TRASH -> {
				g2.draw(new Line2D.Float(4, 7, 20, 7));
				Path2D p = new Path2D.Float();
				p.moveTo(6, 7); p.lineTo(7, 20); p.lineTo(17, 20); p.lineTo(18, 7);
				g2.draw(p);
				Path2D q = new Path2D.Float();
				q.moveTo(9, 7); q.lineTo(9, 4); q.lineTo(15, 4); q.lineTo(15, 7);
				g2.draw(q);
			}
			case BACK -> {
				g2.draw(new Line2D.Float(19, 12, 5, 12));
				Path2D p = new Path2D.Float();
				p.moveTo(11, 6); p.lineTo(5, 12); p.lineTo(11, 18);
				g2.draw(p);
			}
			case HELP -> {
				g2.draw(new Ellipse2D.Float(3, 3, 18, 18));
				Path2D p = new Path2D.Float();
				p.moveTo(9, 9.5f); p.curveTo(9, 6.5f, 15, 6.5f, 15, 9.5f); p.curveTo(15, 12, 12, 12, 12, 14.5f);
				g2.draw(p);
				g2.fill(new Ellipse2D.Float(11, 16.5f, 2, 2));
			}
			case CHECK -> {
				Path2D p = new Path2D.Float();
				p.moveTo(5, 13); p.lineTo(10, 18); p.lineTo(19, 6);
				g2.draw(p);
			}
		}
		g2.dispose();
	}
}
