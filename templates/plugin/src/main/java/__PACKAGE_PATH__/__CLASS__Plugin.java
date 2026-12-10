package {{PLUGIN_PACKAGE}};

import com.google.inject.Provides;
import javax.inject.Inject;
import {{PLUGIN_PACKAGE}}.commons.PluginLifecycle;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "{{DISPLAY_NAME}}",
	description = "Replace with one sentence on what this plugin does",
	tags = {}
)
public class {{PLUGIN_CLASS}}Plugin extends Plugin
{
	/** The plugin's folder name; also names its config group (see ConfigGroups). */
	static final String NAME = "{{PLUGIN_NAME}}";

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private {{PLUGIN_CLASS}}Overlay overlay;

	private final PluginLifecycle lifecycle = new PluginLifecycle();

	@Override
	protected void startUp()
	{
		// Register everything through the lifecycle, so shutDown undoes all of it.
		lifecycle.register(() -> overlayManager.add(overlay), () -> overlayManager.remove(overlay));
	}

	@Override
	protected void shutDown()
	{
		lifecycle.shutDown();
	}

	@Provides
	{{PLUGIN_CLASS}}Config provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig({{PLUGIN_CLASS}}Config.class);
	}
}
