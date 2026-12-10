package {{PLUGIN_PACKAGE}};

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Starts the RuneLite dev client with this plugin loaded. Run it with: gradlew :plugins:{{PLUGIN_NAME}}:run */
public class {{PLUGIN_CLASS}}PluginLauncher
{
	// loadBuiltin takes generic varargs (Class<? extends Plugin>...), which javac always warns about; harmless here.
	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin({{PLUGIN_CLASS}}Plugin.class);
		RuneLite.main(args);
	}
}
