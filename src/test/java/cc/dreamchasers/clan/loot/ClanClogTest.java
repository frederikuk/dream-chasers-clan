/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan.loot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ClanClogTest
{
	@Test
	public void normalLine()
	{
		ClanClog.Broadcast b = ClanClog.parse("Lomaru received a new collection log item: Twisted bow (12/1488)");
		assertEquals(new ClanClog.Broadcast("Lomaru", "Twisted bow", 12, 1488), b);
	}

	@Test
	public void countsWithCommas()
	{
		ClanClog.Broadcast b = ClanClog.parse("Lomaru received a new collection log item: Abyssal whip (1,234/1,488)");
		assertEquals(1234, b.getN());
		assertEquals(1488, b.getOf());
	}

	@Test
	public void nameWithSpacesAndNonBreakingSpace()
	{
		ClanClog.Broadcast b = ClanClog.parse("Maho\u00a0z h received a new collection log item: Pet snakeling (3/1,488)");
		assertEquals("Maho z h", b.getRsn());
		assertEquals("Pet snakeling", b.getItem());
		assertEquals("Fred r k", ClanClog.parse("Fred r k received a new collection log item: Rune pouch (5/9)").getRsn());
	}

	@Test
	public void itemWithParenthesesTakesTheLastCounts()
	{
		ClanClog.Broadcast b = ClanClog.parse("Lomaru received a new collection log item: Belle's folly (tarnished) (542/1738)");
		assertEquals("Belle's folly (tarnished)", b.getItem());
		assertEquals(542, b.getN());
		assertEquals(1738, b.getOf());
	}

	@Test
	public void colourTagsAreStripped()
	{
		ClanClog.Broadcast b = ClanClog.parse("<col=0000ff>Lomaru</col> received a new collection log item: <col=ef1020>Twisted bow</col> (12/1488)");
		assertEquals("Lomaru", b.getRsn());
		assertEquals("Twisted bow", b.getItem());
	}

	@Test
	public void junkIsIgnored()
	{
		assertNull(ClanClog.parse(null));
		assertNull(ClanClog.parse(""));
		assertNull(ClanClog.parse("Lomaru received a new collection log item: Twisted bow"));
		assertNull(ClanClog.parse("Lomaru received a new collection log item:  (1/2)"));
		assertNull(ClanClog.parse(" received a new collection log item: Twisted bow (1/2)"));
		assertNull(ClanClog.parse("Lomaru has a funny feeling like they would have been followed."));
		assertNull(ClanClog.parse("New item added to your collection log: Twisted bow"));
		assertNull(ClanClog.parse("Lomaru received a new collection log item: Twisted bow (99999999999/2)"));
	}

	@Test
	public void sessionDedupe()
	{
		ClanClog c = new ClanClog();
		ClanClog.Broadcast b = new ClanClog.Broadcast("Lomaru", "Twisted bow", 12, 1488);
		assertTrue(c.firstTime(b));
		assertFalse(c.firstTime(new ClanClog.Broadcast("LOMARU", "twisted bow", 13, 1488)));
		assertTrue(c.firstTime(new ClanClog.Broadcast("Lomaru", "Abyssal whip", 13, 1488)));
		assertTrue(c.firstTime(new ClanClog.Broadcast("Maho", "Twisted bow", 1, 1488)));
		assertTrue(c.markSent(b));
		assertFalse(c.markSent(b));
		c.reset();
		assertTrue(c.firstTime(b));
	}

	@Test
	public void setIsBounded()
	{
		ClanClog c = new ClanClog();
		for (int i = 0; i < ClanClog.MAX_SEEN + 10; i++)
		{
			assertTrue(c.firstTime(new ClanClog.Broadcast("P" + i, "Item", 1, 2)));
		}
		assertTrue("the oldest was forgotten", c.firstTime(new ClanClog.Broadcast("P0", "Item", 1, 2)));
		assertFalse("a recent one is kept", c.firstTime(new ClanClog.Broadcast("P" + (ClanClog.MAX_SEEN + 9), "Item", 1, 2)));
	}
}
