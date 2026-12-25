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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.runelite.client.plugins.PluginDescriptor;
import org.junit.Test;

/**
 * Members read "Clan portrait" and "Send my portrait". The old words live on
 * only in saved keys and component names, which must not change.
 */
public class PortraitWordsTest
{
	private static final Pattern LITERAL = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
	/** A key or component name: one word starting in lower case. */
	private static final Pattern KEY = Pattern.compile("[a-z][A-Za-z:]*");

	private static boolean old(String s)
	{
		String l = s.toLowerCase(Locale.ROOT);
		return l.contains("splash") || l.contains("feature me");
	}

	private static String read(Path p) throws IOException
	{
		return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
	}

	@Test
	public void noTextInTheCodeUsesTheOldWords() throws IOException
	{
		List<Path> files;
		try (Stream<Path> all = Files.walk(Paths.get("src/main/java")))
		{
			files = all.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
		}
		assertTrue(files.size() > 10);
		List<String> found = new ArrayList<>();
		for (Path p : files)
		{
			for (String line : read(p).split("\n"))
			{
				String t = line.trim();
				if (t.startsWith("*") || t.startsWith("/*") || t.startsWith("//") || t.startsWith("log."))
				{
					continue;
				}
				Matcher m = LITERAL.matcher(line);
				while (m.find())
				{
					if (old(m.group(1)) && !KEY.matcher(m.group(1)).matches())
					{
						found.add(p.getFileName() + ": " + m.group(1));
					}
				}
			}
		}
		assertEquals(new ArrayList<String>(), found);
	}

	@Test
	public void neitherDoTheReadmeAndTheHubEntry() throws IOException
	{
		for (String line : (read(Paths.get("README.md")) + "\n" + read(Paths.get("runelite-plugin.properties"))).split("\n"))
		{
			assertTrue(line, !old(line));
		}
	}

	@Test
	public void theHubDescriptionIsThePluginDescription() throws IOException
	{
		Properties props = new Properties();
		props.load(new java.io.StringReader(read(Paths.get("runelite-plugin.properties"))));
		assertEquals(DreamChasersClanPlugin.class.getAnnotation(PluginDescriptor.class).description(), props.getProperty("description"));
	}
}
