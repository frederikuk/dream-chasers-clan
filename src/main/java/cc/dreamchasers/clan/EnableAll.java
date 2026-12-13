/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import lombok.Value;

/**
 * The panel's "Enable everything" card: the list of features it switches on,
 * and when it is offered.
 *
 * <p>Every setting still defaults to off; pressing Enable is the member's
 * explicit opt-in, with the standard IP warning. It only flips the feature
 * settings: it never agrees to the stream consent (DRM Live keeps its own
 * Agree) and never sends a model (Feature me stays its own press).
 *
 * <p>The card shows only while a feature is off that the member has not been
 * shown yet. Enable and "Not now" both record every current feature as seen,
 * so it comes back only when an update adds a feature to {@link #FEATURES}.
 */
final class EnableAll
{
	@Value
	static class Feature
	{
		String key;
		/** As the settings panel names it. */
		String label;
		/** Very short, for the card's list of what is off. */
		String shortLabel;
	}

	/** Every server feature the card switches on. Add new upload features here: the card then shows once more. */
	static final List<Feature> FEATURES = Collections.unmodifiableList(Arrays.asList(
		new Feature(DreamChasersClanConfig.CONNECT_KEY, "Connect to dream-chasers.cc", "Connect"),
		new Feature(DreamChasersClanConfig.PBS_KEY, "Post personal bests", "PBs"),
		new Feature(DreamChasersClanConfig.LOOT_KEY, "Post collection log", "Collection log"),
		new Feature(DreamChasersClanConfig.LIVE_KC_KEY, "Live competition KC and XP", "Live KC and XP"),
		new Feature(DreamChasersClanConfig.SPLASH_KEY, "Clan splash", "Splash"),
		new Feature(DreamChasersClanConfig.TILES_KEY, "Clan tile packs", "Tile packs"),
		new Feature(DreamChasersClanConfig.LIVE_KEY, "Join DRM Live", "DRM Live"),
		new Feature(DreamChasersClanConfig.RAID_KEY, "Share raid stats on DRM Live", "Raid stats")));

	private EnableAll()
	{
	}

	/** True when every feature is on. */
	static boolean allOn(Predicate<String> isOn)
	{
		return FEATURES.stream().allMatch(f -> isOn.test(f.getKey()));
	}

	/** Turns every feature on, or every one off. Touches nothing else (no token, consent or model). */
	static void setAll(BiConsumer<String, Boolean> set, boolean on)
	{
		for (Feature f : FEATURES)
		{
			set.accept(f.getKey(), on);
		}
	}

	/** The keys of the features, in order. */
	static List<String> keys()
	{
		List<String> keys = new ArrayList<>();
		for (Feature f : FEATURES)
		{
			keys.add(f.getKey());
		}
		return keys;
	}

	/** The short labels of the features that are off, in order. */
	static List<String> offLabels(Predicate<String> isOn)
	{
		List<String> out = new ArrayList<>();
		for (Feature f : FEATURES)
		{
			if (!isOn.test(f.getKey()))
			{
				out.add(f.getShortLabel());
			}
		}
		return out;
	}

	/** The seen keys as stored: comma-separated. */
	static Set<String> parseSeen(String stored)
	{
		Set<String> seen = new LinkedHashSet<>();
		if (stored != null)
		{
			for (String k : stored.split(","))
			{
				if (!k.trim().isEmpty())
				{
					seen.add(k.trim());
				}
			}
		}
		return seen;
	}

	/** Every current feature key, comma-separated, to store as seen. */
	static String seenAll()
	{
		return String.join(",", keys());
	}

	/**
	 * Whether the card shows: some feature is both off and not yet seen. A new
	 * install has seen nothing, so every feature counts as new.
	 */
	static boolean offered(Predicate<String> isOn, Set<String> seen)
	{
		return FEATURES.stream().anyMatch(f -> !isOn.test(f.getKey()) && !seen.contains(f.getKey()));
	}

	static boolean isFeatureKey(String key)
	{
		return FEATURES.stream().anyMatch(f -> f.getKey().equals(key));
	}
}
