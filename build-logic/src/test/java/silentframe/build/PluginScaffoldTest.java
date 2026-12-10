package silentframe.build;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Scaffolds from the real templates/plugin and commons/ into a copy of the repo's layout. */
public class PluginScaffoldTest
{
	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	private Path copyRepoParts() throws IOException
	{
		Path root = tmp.newFolder().toPath();
		Path repo = TestSupport.repoRoot();
		for (String part : List.of("templates/plugin", "commons/src/main/java"))
		{
			try (Stream<Path> walk = Files.walk(repo.resolve(part)))
			{
				for (Path src : walk.filter(Files::isRegularFile).collect(Collectors.toList()))
				{
					Path dest = root.resolve(repo.relativize(src).toString());
					Files.createDirectories(dest.getParent());
					Files.copy(src, dest);
				}
			}
		}
		Files.copy(repo.resolve("LICENSE"), root.resolve("LICENSE"));
		return root;
	}

	@Test
	public void newPluginPassesTheLayoutAndCommonsChecks() throws IOException
	{
		Path root = copyRepoParts();
		Path plugin = PluginScaffolder.create(root, "loot-notes", "io.github.silentframe", "silentframe", "silent-frame");

		assertEquals(Collections.emptyList(),
			PluginLayout.check(plugin, "loot-notes", "io.github.silentframe", root.resolve("LICENSE")));
		Map<String, String> commons = CommonsVendor.expected(root.resolve("commons/src/main/java"),
			"io.github.silentframe.commons", "io.github.silentframe.lootnotes.commons");
		assertEquals(Collections.emptyList(), CommonsVendor.differences(
			plugin.resolve("src/main/java/io/github/silentframe/lootnotes/commons"), commons));

		String config = read(plugin.resolve("src/main/java/io/github/silentframe/lootnotes/LootNotesConfig.java"));
		assertTrue(config, config.contains("String GROUP = \"silentframe-loot-notes\";"));
		assertNoTokensLeft(plugin);
	}

	@Test
	public void refusesAnExistingPlugin() throws IOException
	{
		Path root = copyRepoParts();
		PluginScaffolder.create(root, "loot-notes", "io.github.silentframe", "silentframe", "silent-frame");
		try
		{
			PluginScaffolder.create(root, "loot-notes", "io.github.silentframe", "silentframe", "silent-frame");
		}
		catch (IOException expected)
		{
			assertTrue(expected.getMessage().contains("already exists"));
			return;
		}
		throw new AssertionError("expected the second create to fail");
	}

	@Test
	public void refusesBadNamesAndLeavesNothingBehind() throws IOException
	{
		Path root = copyRepoParts();
		try
		{
			PluginScaffolder.create(root, "Loot Notes", "io.github.silentframe", "silentframe", "silent-frame");
		}
		catch (IllegalArgumentException expected)
		{
			assertFalse(Files.exists(root.resolve("plugins")));
			return;
		}
		throw new AssertionError("expected a bad name to fail");
	}

	@Test
	public void namesAreDerivedConsistently()
	{
		assertEquals("lootnotes", Names.packageSegment("loot-notes"));
		assertEquals("LootNotes", Names.classPrefix("loot-notes"));
		assertEquals("Loot Notes", Names.displayName("loot-notes"));
	}

	private static void assertNoTokensLeft(Path dir) throws IOException
	{
		List<String> leftovers = new ArrayList<>();
		try (Stream<Path> walk = Files.walk(dir))
		{
			for (Path p : walk.filter(Files::isRegularFile).collect(Collectors.toList()))
			{
				String text = read(p);
				if (p.toString().contains("__") || text.contains("{{"))
				{
					leftovers.add(p.toString());
				}
			}
		}
		assertEquals(Collections.emptyList(), leftovers);
	}

	private static String read(Path p) throws IOException
	{
		return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
	}
}
