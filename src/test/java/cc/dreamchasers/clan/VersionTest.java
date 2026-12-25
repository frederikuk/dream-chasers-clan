/*
 * Copyright (c) 2026, Frederik Bowling
 * All rights reserved.
 *
 * Licensed under the BSD 2-Clause License; see the LICENSE file in the
 * repository root.
 */
package cc.dreamchasers.clan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.Test;

/**
 * The version is written in three places. The Plugin Hub shows the one in
 * runelite-plugin.properties, and a commit code when that line is missing.
 */
public class VersionTest
{
	@Test
	public void hubVersionIsThePluginVersion() throws IOException
	{
		Properties props = new Properties();
		try (Reader in = Files.newBufferedReader(Paths.get("runelite-plugin.properties"), StandardCharsets.UTF_8))
		{
			props.load(in);
		}
		assertEquals(DreamChasersClanPlugin.VERSION, props.getProperty("version"));
	}

	@Test
	public void gradleVersionIsThePluginVersion() throws IOException
	{
		String gradle = new String(Files.readAllBytes(Paths.get("build.gradle")), StandardCharsets.UTF_8);
		Matcher m = Pattern.compile("(?m)^version = '([^']+)'").matcher(gradle);
		assertTrue("no version line in build.gradle", m.find());
		assertEquals(DreamChasersClanPlugin.VERSION, m.group(1));
	}
}
