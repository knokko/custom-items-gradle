package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** Standard page frame: scrolling page with a title, a subtitle and a content area that follows the window width. */
public class FormPage extends JPanel {

	private final JPanel content = new JPanel();

	public FormPage(String title, String subtitle, JComponent headerActions) {
		setLayout(new BorderLayout());
		setBackground(Theme.BG);
		JLabel heading = new JLabel(title);
		heading.setFont(Theme.title(24f));
		heading.setForeground(Theme.TEXT);
		JLabel sub = new JLabel(subtitle);
		sub.setFont(Theme.body(13f));
		sub.setForeground(Theme.TEXT_MUTED);
		JPanel texts = new JPanel(new GridLayout(subtitle.isEmpty() ? 1 : 2, 1, 0, 4));
		texts.setOpaque(false);
		texts.add(heading);
		if (!subtitle.isEmpty()) texts.add(sub);
		JPanel top = new JPanel(new BorderLayout(Theme.SPACE, 0));
		top.setOpaque(false);
		top.setBorder(BorderFactory.createEmptyBorder(0, 0, subtitle.isEmpty() ? 16 : 24, 0));
		top.add(texts, BorderLayout.CENTER);
		if (headerActions != null) top.add(headerActions, BorderLayout.EAST);

		content.setOpaque(false);
		content.setLayout(new BorderLayout());

		JPanel page = new JPanel(new BorderLayout());
		page.setOpaque(false);
		page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
		page.add(top, BorderLayout.NORTH);
		page.add(content, BorderLayout.CENTER);
		JPanel holder = new JPanel(new BorderLayout());
		holder.setOpaque(false);
		holder.add(page, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(new WorkspaceView.FollowWidth(holder));
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.BG);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		add(scroll, BorderLayout.CENTER);
	}

	public JPanel content() {
		return content;
	}

	public static JPanel actions(JComponent... buttons) {
		JPanel p = new JPanel(new WrapLayout(FlowLayout.RIGHT, Theme.SPACE_SM, 0));
		p.setOpaque(false);
		for (JComponent b : buttons) p.add(b);
		return p;
	}
}
