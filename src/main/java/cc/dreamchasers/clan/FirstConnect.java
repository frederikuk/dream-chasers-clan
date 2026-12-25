/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Connect is the plugin's one setting. The first time a new member ticks it,
 * the clan features come on; the panel switches them off and on from there.
 *
 * <p>A profile used before 0.6.0 is left exactly as it is, on or off: an
 * update never starts sending something a member had off. {@code featureSetup}
 * remembers which of the two a profile is, so this acts once and running it
 * again changes nothing.
 */
final class FirstConnect
{
	/** Never connected: the first Connect turns the features on. */
	static final String NEW = "new";
	/** The features are the member's own choice from here on. */
	static final String DONE = "done";

	/** What Connect turns on. Not raid stats and not the officers' roster sync: those stay their own switch. */
	static final List<String> FEATURES = Collections.unmodifiableList(Arrays.asList(
		DreamChasersClanConfig.PBS_KEY,
		DreamChasersClanConfig.LOOT_KEY,
		DreamChasersClanConfig.LIVE_KC_KEY));

	/** Settings of 0.5.8 and earlier that are gone; a stored value only says the profile was used. */
	static final List<String> RETIRED = Collections.unmodifiableList(Arrays.asList("joinLive", "clanSplash", "tilePacks"));

	/** Anything but empty or false in one of these (or a feature) says the profile was used before 0.6.0. */
	private static final List<String> TRACES = Collections.unmodifiableList(Arrays.asList(
		DreamChasersClanConfig.CONNECT_KEY,
		DreamChasersClanConfig.TOKEN_KEY,
		DreamChasersClanConfig.RAID_KEY,
		DreamChasersClanConfig.ROSTER_KEY,
		DreamChasersClanConfig.SPLASH_OPTED_IN_KEY,
		DreamChasersClanConfig.PB_BACKFILL_KEY,
		DreamChasersClanConfig.COLLAPSED_KEY,
		DreamChasersClanConfig.ENABLE_ALL_SEEN_KEY));

	private FirstConnect()
	{
	}

	/**
	 * Run at start-up, after a profile switch or a reset, and when Connect
	 * comes on. {@code get} and {@code set} read and write the profile's stored
	 * settings.
	 */
	static void settle(UnaryOperator<String> get, BiConsumer<String, String> set)
	{
		String state = get.apply(DreamChasersClanConfig.SETUP_KEY);
		if (!NEW.equals(state) && !DONE.equals(state))
		{
			boolean used = Stream.of(TRACES, FEATURES, RETIRED).flatMap(List::stream).map(get)
				.anyMatch(v -> v != null && !v.isEmpty() && !"false".equals(v));
			state = used ? DONE : NEW;
			set.accept(DreamChasersClanConfig.SETUP_KEY, state);
		}
		if (NEW.equals(state) && "true".equals(get.apply(DreamChasersClanConfig.CONNECT_KEY)))
		{
			FEATURES.forEach(key -> set.accept(key, "true"));
			set.accept(DreamChasersClanConfig.SETUP_KEY, DONE);
		}
	}
}
