package silentframe.build;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Derives the spellings of a plugin's name from its folder name, e.g. "loot-notes":
 * package segment "lootnotes", class prefix "LootNotes", display name "Loot Notes".
 */
public final class Names
{
	// Plugin Hub requires internal names matching [a-z0-9-]+; a leading letter keeps the package segment valid Java.
	private static final Pattern KEBAB = Pattern.compile("^[a-z][a-z0-9]*(-[a-z0-9]+)*$");

	private Names()
	{
	}

	public static String requireKebab(String name)
	{
		if (name == null || !KEBAB.matcher(name).matches())
		{
			throw new IllegalArgumentException("Plugin name '" + name
				+ "' must be lowercase-kebab-case starting with a letter, e.g. loot-notes");
		}
		return name;
	}

	public static String packageSegment(String name)
	{
		return requireKebab(name).replace("-", "");
	}

	public static String classPrefix(String name)
	{
		StringBuilder out = new StringBuilder();
		for (String word : requireKebab(name).split("-"))
		{
			out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
		}
		return out.toString();
	}

	public static String displayName(String name)
	{
		StringBuilder out = new StringBuilder();
		for (String word : requireKebab(name).split("-"))
		{
			if (out.length() > 0)
			{
				out.append(' ');
			}
			out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
		}
		return out.toString();
	}
}
