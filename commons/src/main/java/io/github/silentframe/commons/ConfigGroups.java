package io.github.silentframe.commons;

import java.util.regex.Pattern;

/**
 * Names the config group a plugin stores its settings under, and tells our own group from others.
 *
 * <p>Why: RuneLite keeps every plugin's settings in one store, keyed by group name. A group name another
 * plugin also uses would mix both plugins' settings, and reacting to another group's changes would make our
 * plugin depend on someone else's settings. Plugin Hub rejects plugins that modify other plugins' configs.</p>
 */
public final class ConfigGroups
{
	/** Must match configGroupPrefix in gradle.properties. Changing it after a release loses users' settings. */
	public static final String PREFIX = "silentframe";

	private static final Pattern PLUGIN_NAME = Pattern.compile("^[a-z][a-z0-9]*(-[a-z0-9]+)*$");

	private ConfigGroups()
	{
	}

	/** The config group for a plugin, e.g. "silentframe-loot-notes" for "loot-notes". */
	public static String forPlugin(String pluginName)
	{
		if (pluginName == null || !PLUGIN_NAME.matcher(pluginName).matches())
		{
			throw new IllegalArgumentException("Plugin name must be lowercase-kebab-case: " + pluginName);
		}
		return PREFIX + "-" + pluginName;
	}

	/**
	 * True only for this plugin's own group. Use it first thing in a ConfigChanged handler, so the plugin
	 * ignores every other plugin's settings.
	 */
	public static boolean isOwn(String group, String pluginName)
	{
		return forPlugin(pluginName).equals(group);
	}
}
