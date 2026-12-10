package {{PLUGIN_PACKAGE}};

import static org.junit.Assert.assertEquals;

import {{PLUGIN_PACKAGE}}.commons.ConfigGroups;
import org.junit.Test;

public class {{PLUGIN_CLASS}}ConfigTest
{
	@Test
	public void usesItsOwnConfigGroup()
	{
		assertEquals(ConfigGroups.forPlugin({{PLUGIN_CLASS}}Plugin.NAME), {{PLUGIN_CLASS}}Config.GROUP);
	}
}
