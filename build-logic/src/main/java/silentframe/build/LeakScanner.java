package silentframe.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Finds files and text that must never reach this public repo. See docs/decisions/0007-leak-prevention.md.
 *
 * <ol>
 * <li>Path allowlist: every file git would commit must match a line in config/leak-check/allowed-paths.txt.
 * An allowlist catches new kinds of file that a blocklist would miss.</li>
 * <li>Content rules: secrets and machine details, defined below.</li>
 * <li>Personal words: each person's git-ignored .leakcheck-local.txt (username, PC name, real name), so the
 * list of things to hide is never committed itself.</li>
 * </ol>
 * Problems name the file, line and rule, never the matched text, so a found secret isn't copied into CI logs.
 */
public final class LeakScanner
{
	/** One content rule. {@code allow} exempts matches such as noreply emails. */
	static final class ContentRule
	{
		final String name;
		final Pattern regex;
		final Pattern allow;
		final Pattern pathFilter;

		ContentRule(String name, String regex, String allow, String pathFilter)
		{
			this.name = name;
			this.regex = Pattern.compile(regex);
			this.allow = allow == null ? null : Pattern.compile(allow);
			this.pathFilter = pathFilter == null ? null : Pattern.compile(pathFilter);
		}
	}

	// The regexes are written so their own text doesn't match them, so this file passes its own scan.
	static final List<ContentRule> CONTENT_RULES = Arrays.asList(
		new ContentRule("private key", "-----BEGIN [A-Z ]*PRIVATE KEY-----", null, null),
		new ContentRule("GitHub token", "\\b(ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{36}\\b|github_pat_[A-Za-z0-9_]{22,}",
			null, null),
		new ContentRule("AWS access key", "\\b(AKIA|ASIA)[0-9A-Z]{16}\\b", null, null),
		new ContentRule("Slack token", "\\bxox[abprs]-[A-Za-z0-9-]{10,}", null, null),
		new ContentRule("quoted secret",
			"(?i)\\b(password|passwd|secret|api[_-]?key|access[_-]?token|auth[_-]?token)\\b\\s*[:=]\\s*[\"'][^\"'\\s]{8,}[\"']",
			null, null),
		new ContentRule("secret setting",
			"(?i)^\\s*(password|passwd|secret|api[_-]?key|access[_-]?token|auth[_-]?token)\\s*[:=]\\s*\\S{8,}",
			null, "(?i).*\\.(properties|txt|ya?ml|env|cfg|ini|conf)$"),
		new ContentRule("Windows drive path", "(?<![A-Za-z0-9])[A-Za-z]:\\\\[A-Za-z0-9_$.~-]", null, null),
		new ContentRule("home folder path", "(?<![A-Za-z0-9_.])/(home|Users)/[A-Za-z0-9_.-]+", null, null),
		new ContentRule("email address", "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}",
			// git@github.com is the SSH remote form, not a person's address.
			"(?i)noreply|@example\\.(com|org|net)$|^git@github\\.com$", null),
		new ContentRule("Gradle build scan", "(^|\\s)-{2}scan\\b|com\\.gradle\\.(develocity|enterpri[s]e)|gradle-enterpri[s]e",
			null, null));

	private LeakScanner()
	{
	}

	/**
	 * @param root the repo's top folder
	 * @param files paths relative to root, with forward slashes, as git lists them
	 * @param allowedPaths regexes from allowed-paths.txt
	 * @param localWords words from .leakcheck-local.txt
	 */
	public static List<String> scan(Path root, List<String> files, List<Pattern> allowedPaths,
		List<String> localWords) throws IOException
	{
		List<String> problems = new ArrayList<>();
		for (String rel : files)
		{
			if (allowedPaths.stream().noneMatch(p -> p.matcher(rel).matches()))
			{
				problems.add(rel + ": path is not on the allowlist (config/leak-check/allowed-paths.txt)");
			}
			Path file = root.resolve(rel);
			if (!Files.isRegularFile(file))
			{
				continue;
			}
			byte[] bytes = Files.readAllBytes(file);
			if (isBinary(bytes))
			{
				continue;
			}
			String[] lines = new String(bytes, StandardCharsets.UTF_8).split("\r?\n", -1);
			for (int i = 0; i < lines.length; i++)
			{
				scanLine(rel, i + 1, lines[i], localWords, problems);
			}
		}
		return problems;
	}

	private static void scanLine(String rel, int lineNo, String line, List<String> localWords,
		List<String> problems)
	{
		for (ContentRule rule : CONTENT_RULES)
		{
			if (rule.pathFilter != null && !rule.pathFilter.matcher(rel).matches())
			{
				continue;
			}
			java.util.regex.Matcher m = rule.regex.matcher(line);
			while (m.find())
			{
				if (rule.allow == null || !rule.allow.matcher(m.group()).find())
				{
					problems.add(rel + ":" + lineNo + ": looks like a " + rule.name);
					break;
				}
			}
		}
		String lower = line.toLowerCase(Locale.ROOT);
		for (String word : localWords)
		{
			if (lower.contains(word.toLowerCase(Locale.ROOT)))
			{
				problems.add(rel + ":" + lineNo + ": contains a word from .leakcheck-local.txt");
			}
		}
	}

	/** Reads allowed-paths.txt: one regex per line; blank lines and # comments skipped. */
	public static List<Pattern> parseAllowedPaths(List<String> lines)
	{
		List<Pattern> patterns = new ArrayList<>();
		for (String raw : lines)
		{
			String line = raw.trim();
			if (!line.isEmpty() && !line.startsWith("#"))
			{
				patterns.add(Pattern.compile(line));
			}
		}
		return patterns;
	}

	/** Reads .leakcheck-local.txt: one word per line; words under 3 characters would match too much. */
	public static List<String> parseLocalWords(List<String> lines)
	{
		List<String> words = new ArrayList<>();
		for (String raw : lines)
		{
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#"))
			{
				continue;
			}
			if (line.length() < 3)
			{
				throw new IllegalArgumentException(".leakcheck-local.txt: '" + line
					+ "' is shorter than 3 characters and would match almost every file");
			}
			words.add(line);
		}
		return words;
	}

	private static boolean isBinary(byte[] bytes)
	{
		int n = Math.min(bytes.length, 8000);
		for (int i = 0; i < n; i++)
		{
			if (bytes[i] == 0)
			{
				return true;
			}
		}
		return false;
	}
}
