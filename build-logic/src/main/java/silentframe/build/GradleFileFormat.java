package silentframe.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies Plugin Hub's packager rules for Gradle files: indented with tabs, and no line wider than 120
 * columns, counting a tab as 8 columns and a non-ASCII character as 4.
 */
public final class GradleFileFormat
{
	static final int MAX_COLUMNS = 120;

	private GradleFileFormat()
	{
	}

	public static List<String> check(Path root, List<String> files) throws IOException
	{
		List<String> problems = new ArrayList<>();
		for (String rel : files)
		{
			if (!rel.endsWith(".gradle"))
			{
				continue;
			}
			Path file = root.resolve(rel);
			if (!Files.isRegularFile(file))
			{
				continue;
			}
			List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
			for (int i = 0; i < lines.size(); i++)
			{
				String line = lines.get(i);
				if (line.startsWith(" "))
				{
					problems.add(rel + ":" + (i + 1) + ": indented with spaces; Gradle files use tabs");
				}
				int width = width(line);
				if (width > MAX_COLUMNS)
				{
					problems.add(rel + ":" + (i + 1) + ": " + width + " columns wide; the limit is " + MAX_COLUMNS);
				}
			}
		}
		return problems;
	}

	static int width(String line)
	{
		int width = 0;
		for (int i = 0; i < line.length(); i++)
		{
			char c = line.charAt(i);
			width += c == '\t' ? 8 : c > 127 ? 4 : 1;
		}
		return width;
	}
}
