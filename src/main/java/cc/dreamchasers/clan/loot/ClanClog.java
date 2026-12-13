/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan.loot;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Value;
import net.runelite.client.util.Text;

/**
 * The clan broadcast every online member sees when a clanmate logs a new
 * collection log slot: {@code <RSN> received a new collection log item:
 * <Item> (<n>/<of>)}. A pet arrives the same way. Parsing is pure, and the
 * session set keeps the plugin to one post per player and item.
 */
public final class ClanClog
{
	static final int MAX_SEEN = 500;
	private static final Pattern LINE = Pattern.compile(
		"^(?<rsn>.+?) received a new collection log item: (?<item>.+) \\((?<n>\\d[\\d,]*)/(?<of>\\d[\\d,]*)\\)\\.?$");

	@Value
	public static class Broadcast
	{
		String rsn;
		String item;
		int n;
		int of;
	}

	private final Set<String> queued = new LinkedHashSet<>();
	private final Set<String> sent = new LinkedHashSet<>();

	/** The broadcast a clan chat line holds, or null for any other line. */
	public static Broadcast parse(String message)
	{
		if (message == null)
		{
			return null;
		}
		String text = Text.removeTags(message).replace('\u00a0', ' ').trim();
		Matcher m = LINE.matcher(text);
		if (!m.matches())
		{
			return null;
		}
		String rsn = m.group("rsn").trim();
		String item = m.group("item").trim();
		if (rsn.isEmpty() || item.isEmpty())
		{
			return null;
		}
		try
		{
			return new Broadcast(rsn, item, count(m.group("n")), count(m.group("of")));
		}
		catch (NumberFormatException e)
		{
			return null;
		}
	}

	private static int count(String s)
	{
		return Integer.parseInt(s.replace(",", ""));
	}

	/** True the first time this player and item is offered this session. */
	public synchronized boolean firstTime(Broadcast b)
	{
		return remember(queued, key(b));
	}

	/** True if nothing identical has been sent this session yet; call as it is sent. */
	public synchronized boolean markSent(Broadcast b)
	{
		return remember(sent, key(b));
	}

	public synchronized void reset()
	{
		queued.clear();
		sent.clear();
	}

	private static boolean remember(Set<String> set, String key)
	{
		if (!set.add(key))
		{
			return false;
		}
		if (set.size() > MAX_SEEN)
		{
			Iterator<String> it = set.iterator();
			it.next();
			it.remove();
		}
		return true;
	}

	private static String key(Broadcast b)
	{
		return b.getRsn().toLowerCase(Locale.ROOT) + "|" + b.getItem().toLowerCase(Locale.ROOT);
	}
}
