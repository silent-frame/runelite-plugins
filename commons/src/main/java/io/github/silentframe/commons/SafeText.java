package io.github.silentframe.commons;

import net.runelite.client.util.Text;

/**
 * Makes text from outside the plugin safe to show in the game's chat and interfaces.
 *
 * <p>Why: the game reads tags inside text, like {@code <col=ff0000>} for color and {@code <img=1>} for icons.
 * A player name, a chat message or anything from outside the plugin can contain such tags, so showing it
 * unescaped lets someone else recolor our messages or make them look like system messages.</p>
 */
public final class SafeText
{
	private SafeText()
	{
	}

	/** Escapes tags so they show as plain text. Use for any text the plugin didn't write itself. */
	public static String escapeTags(String untrusted)
	{
		return untrusted == null ? "" : Text.escapeJagex(untrusted);
	}

	/** Removes tags instead of escaping them, e.g. for names that arrive with rank icons attached. */
	public static String stripTags(String text)
	{
		return text == null ? "" : Text.removeTags(text);
	}

	/** Shortens text to at most {@code maxLength} characters, so outside text can't flood chat or overlays. */
	public static String truncate(String text, int maxLength)
	{
		if (maxLength < 0)
		{
			throw new IllegalArgumentException("maxLength must not be negative");
		}
		if (text == null)
		{
			return "";
		}
		return text.length() <= maxLength ? text : text.substring(0, maxLength);
	}
}
