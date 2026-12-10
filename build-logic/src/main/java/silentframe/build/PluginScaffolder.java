package silentframe.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Creates plugins/&lt;name&gt; from templates/plugin, then copies commons in.
 *
 * <p>Template tokens: {{PLUGIN_NAME}}, {{PLUGIN_PACKAGE}}, {{PLUGIN_CLASS}}, {{DISPLAY_NAME}}, {{CONFIG_GROUP}},
 * {{AUTHOR}}. In file and folder names, __PACKAGE_PATH__ and __CLASS__.</p>
 */
public final class PluginScaffolder
{
	private PluginScaffolder()
	{
	}

	public static Path create(Path root, String name, String packagePrefix, String configGroupPrefix,
		String author) throws IOException
	{
		Names.requireKebab(name);
		Path target = root.resolve("plugins").resolve(name);
		if (Files.exists(target))
		{
			throw new IOException("plugins/" + name + " already exists");
		}
		Path template = root.resolve("templates/plugin");
		String pluginPackage = packagePrefix + "." + Names.packageSegment(name);

		Map<String, String> tokens = new LinkedHashMap<>();
		tokens.put("{{PLUGIN_NAME}}", name);
		tokens.put("{{PLUGIN_PACKAGE}}", pluginPackage);
		tokens.put("{{PLUGIN_CLASS}}", Names.classPrefix(name));
		tokens.put("{{DISPLAY_NAME}}", Names.displayName(name));
		tokens.put("{{CONFIG_GROUP}}", configGroupPrefix + "-" + name);
		tokens.put("{{AUTHOR}}", author);
		tokens.put("__PACKAGE_PATH__", pluginPackage.replace('.', '/'));
		tokens.put("__CLASS__", Names.classPrefix(name));

		List<Path> files;
		try (Stream<Path> walk = Files.walk(template))
		{
			files = walk.filter(Files::isRegularFile).sorted().collect(Collectors.toList());
		}
		try
		{
			for (Path src : files)
			{
				String rel = replace(template.relativize(src).toString().replace('\\', '/'), tokens);
				Path dest = target.resolve(rel);
				Files.createDirectories(dest.getParent());
				String text = new String(Files.readAllBytes(src), StandardCharsets.UTF_8);
				Files.write(dest, replace(text, tokens).getBytes(StandardCharsets.UTF_8));
			}
			Files.copy(root.resolve("LICENSE"), target.resolve("LICENSE"));

			String commonsPackage = packagePrefix + ".commons";
			Map<String, String> commons = CommonsVendor.expected(root.resolve("commons/src/main/java"),
				commonsPackage, pluginPackage + ".commons");
			CommonsVendor.sync(target.resolve("src/main/java/" + pluginPackage.replace('.', '/') + "/commons"),
				commons);
		}
		catch (IOException | RuntimeException e)
		{
			// Don't leave a half-made plugin behind: the next run would refuse because the folder exists.
			deleteTree(target);
			throw e;
		}
		return target;
	}

	static String replace(String text, Map<String, String> tokens)
	{
		String out = text;
		for (Map.Entry<String, String> t : tokens.entrySet())
		{
			out = out.replace(t.getKey(), t.getValue());
		}
		return out;
	}

	private static void deleteTree(Path dir) throws IOException
	{
		if (!Files.exists(dir))
		{
			return;
		}
		List<Path> paths;
		try (Stream<Path> walk = Files.walk(dir))
		{
			paths = walk.sorted((a, b) -> b.getNameCount() - a.getNameCount()).collect(Collectors.toList());
		}
		for (Path p : paths)
		{
			Files.delete(p);
		}
	}
}
