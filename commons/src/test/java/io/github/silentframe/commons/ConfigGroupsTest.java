package io.github.silentframe.commons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ConfigGroupsTest
{
	@Test
	public void prefixesThePluginName()
	{
		assertEquals("silentframe-loot-notes", ConfigGroups.forPlugin("loot-notes"));
	}

	@Test
	public void recognisesOnlyItsOwnGroup()
	{
		assertTrue(ConfigGroups.isOwn("silentframe-loot-notes", "loot-notes"));
		assertFalse(ConfigGroups.isOwn("loot-notes", "loot-notes"));
		assertFalse(ConfigGroups.isOwn("silentframe-other", "loot-notes"));
		assertFalse(ConfigGroups.isOwn(null, "loot-notes"));
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsNamesThatCouldCollide()
	{
		ConfigGroups.forPlugin("Loot Notes");
	}
}
