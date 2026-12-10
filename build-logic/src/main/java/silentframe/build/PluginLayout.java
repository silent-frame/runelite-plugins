package silentframe.build;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Checks that a plugin folder is something Plugin Hub's packager will accept once it becomes the top
 * folder of a hub/&lt;name&gt; branch (see docs/decisions/0002-monorepo-and-hub-branches.md).
 */
public final class PluginLayout
{
	static final List<String> REQUIRED_KEYS = Arrays.asList("displayName", "author", "description", "tags",
		"plugins", "build");
	static final long ICON_MAX_BYTES = 256 * 1024;
	static final int ICON_MAX_WIDTH = 48;
	static final int ICON_MAX_HEIGHT = 72;
	private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'};

	private PluginLayout()
	{
	}

	public static List<String> check(Path pluginDir, String pluginName, String packagePrefix, Path rootLicense)
		throws IOException
	{
		List<String> problems = new ArrayList<>();
		String expectedPackage = packagePrefix + "." + Names.packageSegment(pluginName);

		Properties props = new Properties();
		Path propsFile = pluginDir.resolve("runelite-plugin.properties");
		if (!Files.isRegularFile(propsFile))
		{
			problems.add("missing runelite-plugin.properties");
		}
		else
		{
			try (Reader r = Files.newBufferedReader(propsFile, StandardCharsets.UTF_8))
			{
				props.load(r);
			}
			for (String key : REQUIRED_KEYS)
			{
				if (!props.containsKey(key))
				{
					problems.add("runelite-plugin.properties: missing " + key);
				}
			}
			for (String key : Arrays.asList("displayName", "author", "description", "plugins"))
			{
				if (props.containsKey(key) && props.getProperty(key).trim().isEmpty())
				{
					problems.add("runelite-plugin.properties: " + key + " is empty");
				}
			}
			if (!"standard".equals(props.getProperty("build", "").trim()))
			{
				// Standard build mode means Plugin Hub reviewers see no custom build steps; see ADR 0003.
				problems.add("runelite-plugin.properties: build must be 'standard'");
			}
			checkPluginClasses(pluginDir, props.getProperty("plugins", ""), expectedPackage, problems);
		}

		for (String required : Arrays.asList("README.md", "CHANGELOG.md", "sensitive-apis.txt"))
		{
			if (!Files.isRegularFile(pluginDir.resolve(required)))
			{
				problems.add("missing " + required);
			}
		}
		Path license = pluginDir.resolve("LICENSE");
		if (!Files.isRegularFile(license))
		{
			problems.add("missing LICENSE (a copy of the repo's LICENSE)");
		}
		else if (!Arrays.equals(Files.readAllBytes(license), Files.readAllBytes(rootLicense)))
		{
			problems.add("LICENSE differs from the repo's LICENSE");
		}

		checkIcon(pluginDir.resolve("icon.png"), problems);
		checkSources(pluginDir, expectedPackage, problems);
		return problems;
	}

	private static void checkPluginClasses(Path pluginDir, String plugins, String expectedPackage,
		List<String> problems)
	{
		for (String cls : plugins.split("[,:;]"))
		{
			String name = cls.trim();
			if (name.isEmpty())
			{
				continue;
			}
			if (name.startsWith("net.runelite"))
			{
				problems.add("plugin class " + name + " is in net.runelite, which Plugin Hub rejects");
			}
			if (!name.startsWith(expectedPackage + "."))
			{
				problems.add("plugin class " + name + " must be in package " + expectedPackage);
			}
			Path source = pluginDir.resolve("src/main/java/" + name.replace('.', '/') + ".java");
			if (!Files.isRegularFile(source))
			{
				problems.add("plugin class " + name + " has no source file " + source);
			}
		}
	}

	static void checkIcon(Path icon, List<String> problems) throws IOException
	{
		if (!Files.isRegularFile(icon))
		{
			return;
		}
		if (Files.size(icon) > ICON_MAX_BYTES)
		{
			problems.add("icon.png is larger than 256 KiB");
		}
		byte[] head = new byte[24];
		int read;
		try (InputStream in = Files.newInputStream(icon))
		{
			read = in.readNBytes(head, 0, head.length);
		}
		if (read < 24 || !Arrays.equals(Arrays.copyOf(head, 8), PNG_SIGNATURE))
		{
			problems.add("icon.png is not a PNG file");
			return;
		}
		// Width and height are the first two fields of the IHDR chunk, at bytes 16-23.
		int width = ByteBuffer.wrap(head, 16, 4).getInt();
		int height = ByteBuffer.wrap(head, 20, 4).getInt();
		if (width > ICON_MAX_WIDTH || height > ICON_MAX_HEIGHT)
		{
			problems.add("icon.png is " + width + "x" + height + "; Plugin Hub expects at most "
				+ ICON_MAX_WIDTH + "x" + ICON_MAX_HEIGHT);
		}
	}

	private static void checkSources(Path pluginDir, String expectedPackage, List<String> problems)
		throws IOException
	{
		Path javaRoot = pluginDir.resolve("src/main/java");
		Path packageDir = javaRoot.resolve(expectedPackage.replace('.', '/'));
		for (Path file : walk(javaRoot))
		{
			if (!file.startsWith(packageDir))
			{
				problems.add(pluginDir.relativize(file) + " is outside package " + expectedPackage
					+ "; each plugin keeps all its classes in its own package");
			}
		}
		for (Path file : walk(pluginDir.resolve("src/main/resources")))
		{
			if (file.toString().endsWith(".class"))
			{
				problems.add(pluginDir.relativize(file) + ": class files in resources are rejected by Plugin Hub");
			}
		}
	}

	private static List<Path> walk(Path dir) throws IOException
	{
		if (!Files.isDirectory(dir))
		{
			return new ArrayList<>();
		}
		try (Stream<Path> s = Files.walk(dir))
		{
			return s.filter(Files::isRegularFile).sorted().collect(Collectors.toList());
		}
	}
}
