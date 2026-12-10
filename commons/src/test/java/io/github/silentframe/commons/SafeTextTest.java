package io.github.silentframe.commons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class SafeTextTest
{
	@Test
	public void escapedTextCannotStartATag()
	{
		String shown = SafeText.escapeTags("<col=ff0000>Fake system message<img=1>");
		assertFalse(shown.contains("<col="));
		assertFalse(shown.contains("<img="));
	}

	@Test
	public void stripRemovesTags()
	{
		assertEquals("Zezima", SafeText.stripTags("<img=2>Zezima"));
	}

	@Test
	public void nullBecomesEmpty()
	{
		assertEquals("", SafeText.escapeTags(null));
		assertEquals("", SafeText.stripTags(null));
		assertEquals("", SafeText.truncate(null, 5));
	}

	@Test
	public void truncatesLongText()
	{
		assertEquals("abc", SafeText.truncate("abcdef", 3));
		assertEquals("ab", SafeText.truncate("ab", 3));
	}

	@Test(expected = IllegalArgumentException.class)
	public void rejectsNegativeLength()
	{
		SafeText.truncate("x", -1);
	}
}
