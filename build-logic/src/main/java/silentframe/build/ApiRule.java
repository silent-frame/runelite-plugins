package silentframe.build;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * One line of a rule file: a glob pattern over API references, with the reason and its source.
 *
 * <ul>
 * <li>A pattern without a dot is a class rule. It matches any use of a matching class, including calls to
 * its members: {@code java/lang/Runtime}, {@code java/lang/reflect/*}.</li>
 * <li>A pattern with a dot is a member rule: {@code java/lang/Class.forName}, {@code *.setCanSendPackets}.</li>
 * <li>A member pattern with a colon also matches the descriptor, to target one overload.</li>
 * </ul>
 * {@code *} matches any run of characters.
 */
public final class ApiRule
{
	private static final Pattern VALID = Pattern.compile("^[A-Za-z0-9_/$*.<>:;\\[()-]+$");

	private final String pattern;
	private final String reason;
	private final String source;
	private final Pattern regex;
	private final boolean memberRule;
	private final boolean withDescriptor;

	public ApiRule(String pattern, String reason, String source)
	{
		if (pattern == null || !VALID.matcher(pattern).matches())
		{
			throw new IllegalArgumentException("Invalid API pattern '" + pattern + "'");
		}
		this.pattern = pattern;
		this.reason = reason;
		this.source = source;
		this.regex = globToRegex(pattern);
		this.memberRule = pattern.contains(".");
		this.withDescriptor = pattern.contains(":");
	}

	public String getPattern()
	{
		return pattern;
	}

	public String getReason()
	{
		return reason;
	}

	public String getSource()
	{
		return source;
	}

	public boolean matches(ApiReference ref)
	{
		if (memberRule)
		{
			if (ref.getKind() != ApiReference.Kind.MEMBER)
			{
				return false;
			}
			return regex.matcher(withDescriptor ? ref.keyWithDescriptor() : ref.key()).matches();
		}
		return regex.matcher(ref.getOwner()).matches();
	}

	/**
	 * Parses a rule file. Each line is {@code pattern | reason | source}; blank lines and lines starting
	 * with # are skipped.
	 *
	 * @param requireSource true for the repo's rule lists, where every rule must cite where it comes from
	 * @param minReasonLength the shortest reason accepted, so an entry can't be waved through with "ok"
	 */
	public static List<ApiRule> parse(List<String> lines, String fileName, boolean requireSource,
		int minReasonLength)
	{
		List<ApiRule> rules = new ArrayList<>();
		int lineNo = 0;
		for (String raw : lines)
		{
			lineNo++;
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#"))
			{
				continue;
			}
			String[] parts = line.split("\\s*\\|\\s*", 3);
			String where = fileName + ":" + lineNo;
			if (parts.length < 2 || parts[1].trim().length() < minReasonLength)
			{
				throw new IllegalArgumentException(where + ": expected 'pattern | reason"
					+ (requireSource ? " | source" : "") + "' with a reason of at least " + minReasonLength
					+ " characters");
			}
			String source = parts.length > 2 ? parts[2].trim() : "";
			if (requireSource && source.isEmpty())
			{
				throw new IllegalArgumentException(where + ": every rule must cite its source");
			}
			try
			{
				rules.add(new ApiRule(parts[0].trim(), parts[1].trim(), source));
			}
			catch (IllegalArgumentException e)
			{
				throw new IllegalArgumentException(where + ": " + e.getMessage(), e);
			}
		}
		return rules;
	}

	static Pattern globToRegex(String glob)
	{
		StringBuilder out = new StringBuilder("^");
		for (String piece : glob.split("\\*", -1))
		{
			if (out.length() > 1)
			{
				out.append(".*");
			}
			out.append(Pattern.quote(piece));
		}
		return Pattern.compile(out.append('$').toString());
	}
}
