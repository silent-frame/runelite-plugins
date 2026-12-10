package {{PLUGIN_PACKAGE}};

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup({{PLUGIN_CLASS}}Config.GROUP)
public interface {{PLUGIN_CLASS}}Config extends Config
{
	/** Our own config group; never read or write another plugin's. A test checks it matches ConfigGroups. */
	String GROUP = "{{CONFIG_GROUP}}";

	@ConfigItem(
		keyName = "showOverlay",
		name = "Show overlay",
		description = "Shows the plugin's overlay"
	)
	default boolean showOverlay()
	{
		return true;
	}
}
