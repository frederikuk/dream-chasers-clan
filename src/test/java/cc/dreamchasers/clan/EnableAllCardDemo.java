/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import cc.dreamchasers.clan.ui.DreamChasersPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import net.runelite.client.util.ImageUtil;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Walks the real panel through the "Enable everything" card scenarios with no
 * game and no account: feature flags and the seen key live in a map, the
 * plugin's refreshEnableAll / enableAll / dismissEnableAll are mirrored by
 * calling the same EnableAll methods, and each state is painted to
 * build/enable-all-demo/*.png.
 */
public class EnableAllCardDemo
{
	private static final int WIDTH = 242;
	private static final String SEEN = DreamChasersClanConfig.ENABLE_ALL_SEEN_KEY;

	@BeforeClass
	public static void headless()
	{
		System.setProperty("java.awt.headless", "true");
	}

	/** Stand-in for the plugin: same logic as DreamChasersClanPlugin, backed by maps. */
	private static final class FakePlugin implements DreamChasersPanel.Listener
	{
		final Map<String, Boolean> flags = new LinkedHashMap<>();
		String seen;
		String signedIn = "Tester";
		DreamChasersPanel panel;

		FakePlugin(boolean allOff)
		{
			for (String k : EnableAll.keys())
			{
				flags.put(k, !allOff);
			}
			// signed in means Connect is on
			flags.put(DreamChasersClanConfig.CONNECT_KEY, true);
		}

		boolean featureOn(String key)
		{
			return Boolean.TRUE.equals(flags.get(key));
		}

		void markSeen()
		{
			seen = EnableAll.seenAll();
		}

		void refreshEnableAll()
		{
			if (EnableAll.allOn(this::featureOn))
			{
				markSeen();
			}
			panel.setEnableAllOffered(EnableAll.offered(this::featureOn, EnableAll.parseSeen(seen)),
				EnableAll.offLabels(this::featureOn));
		}

		@Override
		public void enableAll()
		{
			if (signedIn != null)
			{
				EnableAll.setAll(flags::put, true);
				markSeen();
				refreshEnableAll();
			}
		}

		@Override
		public void dismissEnableAll()
		{
			markSeen();
			refreshEnableAll();
		}

		@Override
		public void refresh(boolean force)
		{
		}

		@Override
		public void signOut()
		{
		}

		@Override
		public void liveAgree(String version)
		{
		}

		@Override
		public void liveJoin()
		{
		}

		@Override
		public void liveLeave()
		{
		}

		@Override
		public void liveWithdraw()
		{
		}

		@Override
		public void featureMe()
		{
		}

		@Override
		public void removeMe()
		{
		}
	}

	private static DreamChasersPanel newPanel(FakePlugin plugin) throws Exception
	{
		BufferedImage mark = ImageUtil.loadImageResource(DreamChasersPanel.class, "/cc/dreamchasers/clan/wordmark.png");
		DreamChasersPanel[] out = new DreamChasersPanel[1];
		SwingUtilities.invokeAndWait(() -> out[0] = new DreamChasersPanel(plugin, mark,
			Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneId.of("UTC")), ZoneId.of("Europe/London")));
		plugin.panel = out[0];
		return out[0];
	}

	private static void flush() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
		});
	}

	private static void layoutAll(Container c)
	{
		c.doLayout();
		for (Component child : c.getComponents())
		{
			if (child instanceof Container)
			{
				layoutAll((Container) child);
			}
		}
	}

	private static AbstractButton findButton(Container c, String label)
	{
		for (Component child : c.getComponents())
		{
			if (child instanceof AbstractButton && label.equals(((AbstractButton) child).getText()) && visibleUpTo(child))
			{
				return (AbstractButton) child;
			}
			if (child instanceof Container)
			{
				AbstractButton b = findButton((Container) child, label);
				if (b != null)
				{
					return b;
				}
			}
		}
		return null;
	}

	private static boolean visibleUpTo(Component c)
	{
		for (Component x = c; x != null; x = x.getParent())
		{
			if (!x.isVisible())
			{
				return false;
			}
		}
		return true;
	}

	private static boolean cardShowing(Container root) throws Exception
	{
		boolean[] out = new boolean[1];
		SwingUtilities.invokeAndWait(() -> out[0] = findButton(root, "Enable everything") != null);
		return out[0];
	}

	private static void press(Container root, String label) throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			AbstractButton b = findButton(root, label);
			assertNotNull("no visible button " + label, b);
			b.doClick();
		});
		flush();
	}

	private static final Map<String, BufferedImage> IMAGES = new LinkedHashMap<>();

	private static File snapshot(DreamChasersPanel panel, String name) throws Exception
	{
		File out = new File("build/enable-all-demo/" + name + ".png");
		out.getParentFile().mkdirs();
		SwingUtilities.invokeAndWait(() ->
		{
			try
			{
				panel.setSize(WIDTH, 10);
				panel.setSize(WIDTH, panel.getPreferredSize().height);
				layoutAll(panel);
				// wrapped HTML labels know their height only after a layout pass
				panel.setSize(WIDTH, panel.getPreferredSize().height);
				layoutAll(panel);
				BufferedImage img = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
				Graphics2D g = img.createGraphics();
				panel.paint(g);
				g.dispose();
				IMAGES.put(name, img);
				ImageIO.write(img, "png", out);
			}
			catch (java.io.IOException e)
			{
				throw new IllegalStateException(e);
			}
		});
		return out;
	}

	private static void report(String scenario, FakePlugin p, boolean card, File png)
	{
		System.out.println("[enable-all-demo] " + scenario + ": card=" + (card ? "SHOWN" : "hidden")
			+ " flags=" + p.flags + " seen=" + p.seen + " -> " + png.getAbsolutePath());
	}

	private static void signIn(FakePlugin p) throws Exception
	{
		p.panel.setConnected(true);
		p.panel.setSignedInAs(p.signedIn);
		flush();
		p.refreshEnableAll();
		flush();
	}

	@Test
	public void walkThroughTheCard() throws Exception
	{
		// a. fresh user: everything off, nothing seen
		FakePlugin p = new FakePlugin(true);
		assertTrue(p.featureOn(DreamChasersClanConfig.CONNECT_KEY));
		DreamChasersPanel panel = newPanel(p);
		signIn(p);
		boolean card = cardShowing(panel);
		assertTrue("a: card shows for a fresh user", card);
		report("a-fresh-user", p, card, snapshot(panel, "a-fresh-user"));

		// b. Not now
		press(panel, "Not now");
		card = cardShowing(panel);
		assertFalse("b: card gone after Not now", card);
		assertEquals("b: nothing was switched on", EnableAll.FEATURES.size() - 1, EnableAll.offLabels(p::featureOn).size());
		report("b-after-not-now", p, card, snapshot(panel, "b-after-not-now"));

		// c. realistic update: everything was on and seen, then an update adds Raid stats (off by default, not seen)
		String newKey = DreamChasersClanConfig.RAID_KEY;
		assertEquals("the newest feature is Raid stats", newKey, EnableAll.keys().get(EnableAll.keys().size() - 1));
		p = new FakePlugin(false);
		panel = newPanel(p);
		List<String> older = new ArrayList<>(EnableAll.keys());
		older.remove(newKey);
		p.seen = String.join(",", older);
		p.flags.put(newKey, false);
		signIn(p);
		card = cardShowing(panel);
		assertTrue("c: card shows after an update adds a feature", card);
		assertEquals(java.util.Collections.singletonList("Raid stats"), EnableAll.offLabels(p::featureOn));
		report("c-after-update", p, card, snapshot(panel, "c-after-update"));

		// d. Enable everything
		press(panel, "Enable everything");
		card = cardShowing(panel);
		assertFalse("d: card gone after Enable", card);
		assertTrue("d: every feature on", EnableAll.allOn(p::featureOn));
		report("d-after-enable", p, card, snapshot(panel, "d-after-enable"));

		// e. already had everything on
		FakePlugin all = new FakePlugin(false);
		DreamChasersPanel panel2 = newPanel(all);
		signIn(all);
		card = cardShowing(panel2);
		assertFalse("e: no card when everything is already on", card);
		report("e-already-all-on", all, card, snapshot(panel2, "e-already-all-on"));

		// f. signed out, features off and unseen
		FakePlugin out = new FakePlugin(true);
		out.signedIn = null;
		DreamChasersPanel panel3 = newPanel(out);
		panel3.setConnected(true);
		panel3.setSignedInAs(null);
		flush();
		out.refreshEnableAll();
		flush();
		card = cardShowing(panel3);
		assertFalse("f: no card when signed out", card);
		report("f-signed-out", out, card, snapshot(panel3, "f-signed-out"));

		combined();
	}

	/** a, b, c, d side by side, captioned, top of each panel only. */
	private static void combined() throws Exception
	{
		String[] names = {"a-fresh-user", "b-after-not-now", "c-after-update", "d-after-enable"};
		String[] captions = {"1 First time", "2 After Not now", "3 After an update adds Raid stats", "4 After Enable everything"};
		int crop = 260, cap = 22, gap = 10;
		BufferedImage img = new BufferedImage(names.length * (WIDTH + gap) + gap, cap + crop + gap, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new java.awt.Color(0x20, 0x20, 0x20));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 11));
		for (int i = 0; i < names.length; i++)
		{
			BufferedImage src = IMAGES.get(names[i]);
			int x = gap + i * (WIDTH + gap);
			g.setColor(java.awt.Color.WHITE);
			g.drawString(captions[i], x, 15);
			g.drawImage(src.getSubimage(0, 0, WIDTH, Math.min(crop, src.getHeight())), x, cap, null);
		}
		g.dispose();
		File out = new File("build/enable-all-demo/all.png");
		ImageIO.write(img, "png", out);
		System.out.println("[enable-all-demo] combined -> " + out.getAbsolutePath());
	}
}
