/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/** The panel's building blocks, in the brand. */
final class Widgets
{
	/** Pixels a section leaves for text: the panel, less 8 px each side and the section's own bar and padding (2 + 8 + 6). */
	static final int TEXT_ROOM = PluginPanel.PANEL_WIDTH - 16 - 16;

	/** Swing's HTML draws one CSS px as 1.3 screen px. Rounded down: a column wider than its room is cut off at the right. */
	static final int TEXT_WIDTH = cssPx(TEXT_ROOM);

	private static final double CSS_PX = 1.3;

	private Widgets()
	{
	}

	static JPanel section()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(Brand.NIGHT);
		p.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(0, 2, 0, 0, Brand.GOLD_DEEP),
			new EmptyBorder(6, 8, 8, 6)));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		return p;
	}

	static JLabel title(String s)
	{
		JLabel l = new JLabel(s.toUpperCase());
		l.setForeground(Brand.GOLD);
		l.setFont(FontManager.getRunescapeBoldFont());
		l.setBorder(new EmptyBorder(0, 0, 4, 0));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	static JLabel text(String htmlBody, Color colour)
	{
		JLabel l = new JLabel(html(htmlBody));
		l.setForeground(colour);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setBorder(new EmptyBorder(1, 0, 3, 0));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	static JPanel row()
	{
		// hgap also indents the first button; the section border allows for it
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
		p.setOpaque(false);
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		return p;
	}

	static JButton button(String label, Runnable action)
	{
		JButton b = new JButton(label);
		b.setFont(FontManager.getRunescapeSmallFont().deriveFont(Font.PLAIN));
		b.setForeground(Brand.TEXT);
		b.setBackground(Brand.ROYAL);
		b.setFocusPainted(false);
		b.setBorder(new EmptyBorder(4, 8, 4, 8));
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		b.addActionListener(e -> action.run());
		return b;
	}

	/** The one gold button in a section: the thing to press next. */
	static JButton primary(String label, Runnable action)
	{
		JButton b = button(label, action);
		b.setForeground(Brand.VOID);
		b.setBackground(Brand.GOLD);
		return b;
	}

	static void done(JPanel p)
	{
		p.revalidate();
		p.repaint();
	}

	static boolean notBlank(String s)
	{
		return s != null && !s.trim().isEmpty();
	}

	static String html(String body)
	{
		return html(body, TEXT_ROOM);
	}

	/** For text with only {@code room} screen pixels, such as beside buttons. */
	static String html(String body, int room)
	{
		String fits = breakLongWords(body, (int) (cssPx(room) * CSS_PX));
		// a link that fits on a line of its own stays in one piece; Swing would break it after a dot
		return "<html><body style='width:" + cssPx(room) + "px'>" + LINK.matcher(fits).replaceAll("<span style='white-space:nowrap'>$0</span>")
			+ "</body></html>";
	}

	private static int cssPx(int screenPx)
	{
		return (int) (screenPx / CSS_PX);
	}

	/**
	 * Swing's HTML can't be relied on to break inside a word, and one that stays wider than the column widens the whole
	 * text past the panel's edge. So a word too long for {@code px} gets line breaks, after a slash or dash where it has one.
	 */
	static String breakLongWords(String body, int px)
	{
		FontMetrics plain = METRICS.getFontMetrics(FontManager.getRunescapeSmallFont());
		FontMetrics bold = METRICS.getFontMetrics(FontManager.getRunescapeSmallFont().deriveFont(Font.BOLD));
		StringBuilder out = new StringBuilder(body.length() + 16);
		int width = 0;          // of the word so far
		int breakAt = -1;       // the last good place in it, as a position in out
		int sinceBreak = 0;     // the width after that place
		int i = 0;
		while (i < body.length())
		{
			char ch = body.charAt(i);
			int end;
			if (ch == '<' && (end = body.indexOf('>', i)) >= 0)
			{
				String tag = body.substring(i, ++end);
				out.append(tag);
				i = end;
				if (!INLINE_TAG.matcher(tag).matches())
				{
					width = sinceBreak = 0;
					breakAt = -1;
				}
				continue;
			}
			String shown;
			Matcher entity = ENTITY.matcher(body).region(i, body.length());
			if (entity.lookingAt())
			{
				end = entity.end();
				shown = "&amp;".equals(entity.group()) ? "&" : "W";     // the widest letter for the rest
			}
			else
			{
				end = body.offsetByCodePoints(i, 1);
				shown = body.substring(i, end);
			}
			if (Character.isWhitespace(ch))
			{
				out.append(ch);
				i = end;
				width = sinceBreak = 0;
				breakAt = -1;
				continue;
			}
			int w = Math.max(plain.stringWidth(shown), bold.stringWidth(shown));
			if (width > 0 && width + w > px)
			{
				boolean good = breakAt >= 0;
				out.insert(good ? breakAt : out.length(), "<br>");
				width = good ? sinceBreak : 0;
				breakAt = -1;
				sinceBreak = 0;
			}
			out.append(body, i, end);
			width += w;
			sinceBreak += w;
			if (ch == '/' || ch == '-')
			{
				breakAt = out.length();
				sinceBreak = 0;
			}
			i = end;
		}
		return out.toString();
	}

	private static final JLabel METRICS = new JLabel();
	private static final Pattern LINK = Pattern.compile("https?://[^\\s<]+");
	private static final Pattern INLINE_TAG = Pattern.compile("</?(b|i|u|font)( [^>]*)?>");
	private static final Pattern ENTITY = Pattern.compile("&#?\\w+;");

	static String muted(String htmlBody)
	{
		return "<font color='" + Brand.hex(Brand.MUTED) + "'>" + htmlBody + "</font>";
	}

	/** Escapes text from the site (event text, RSNs) before it goes into Swing HTML. */
	static String esc(String s)
	{
		if (s == null)
		{
			return "";
		}
		StringBuilder sb = new StringBuilder(s.length());
		for (char ch : s.toCharArray())
		{
			switch (ch)
			{
				case '<':
					sb.append("&lt;");
					break;
				case '>':
					sb.append("&gt;");
					break;
				case '&':
					sb.append("&amp;");
					break;
				case '"':
					sb.append("&quot;");
					break;
				case '\'':
					sb.append("&#39;");
					break;
				default:
					sb.append(ch);
			}
		}
		return sb.toString();
	}

	static void onEdt(Runnable r)
	{
		if (SwingUtilities.isEventDispatchThread())
		{
			r.run();
		}
		else
		{
			SwingUtilities.invokeLater(r);
		}
	}
}
