package {{PLUGIN_PACKAGE}};

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.TitleComponent;

class {{PLUGIN_CLASS}}Overlay extends OverlayPanel
{
	private final {{PLUGIN_CLASS}}Config config;

	@Inject
	{{PLUGIN_CLASS}}Overlay({{PLUGIN_CLASS}}Config config)
	{
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay())
		{
			return null;
		}
		panelComponent.getChildren().add(TitleComponent.builder().text("{{DISPLAY_NAME}}").build());
		return super.render(graphics);
	}
}
