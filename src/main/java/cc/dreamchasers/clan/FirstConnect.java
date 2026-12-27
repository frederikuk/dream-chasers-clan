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
 * Connect is the plugin's one setting, and it switches on no posting. Once a
 * new member is signed in, the panel asks one time whether to turn posting on;
 * the panel's switches do the rest from there.
 *
 * <p>A profile used before 0.6.0 is left exactly as it is, on or off: an
 * update never starts sending something a member had off. {@code featureSetup}
 * remembers which of the two a profile is, and that the question was answered.
 */
final class FirstConnect
{
	/** Not used before 0.6.0, and the panel's question not answered yet. */
	static final String NEW = "new";
	/** The features are the member's own choice from here on. */
	static final String DONE = "done";

	/** What "Turn on" on the panel's card turns on. Not raid stats and not the officers' roster sync: those stay their own switch. */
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
	 * Works out once whether the profile is new, and returns whether the panel
	 * still has to ask. A feature switched on by hand is an answer too. Run at
	 * start-up, after a profile switch or a reset, and when a feature comes on.
	 * {@code get} and {@code set} read and write the profile's stored settings.
	 */
	static boolean settle(UnaryOperator<String> get, BiConsumer<String, String> set)
	{
		String state = get.apply(DreamChasersClanConfig.SETUP_KEY);
		if (!DONE.equals(state))
		{
			// once found new, only a feature that is on counts
			Stream<String> signs = NEW.equals(state) ? FEATURES.stream() : Stream.of(TRACES, FEATURES, RETIRED).flatMap(List::stream);
			state = signs.map(get).anyMatch(v -> v != null && !v.isEmpty() && !"false".equals(v)) ? DONE : NEW;
			set.accept(DreamChasersClanConfig.SETUP_KEY, state);
		}
		return NEW.equals(state);
	}

	/** The member's answer on the panel's card: "Turn on" or "Not now". Either way it isn't asked again. */
	static void answer(boolean turnOn, BiConsumer<String, String> set)
	{
		set.accept(DreamChasersClanConfig.SETUP_KEY, DONE);
		if (turnOn)
		{
			FEATURES.forEach(key -> set.accept(key, "true"));
		}
	}
}
