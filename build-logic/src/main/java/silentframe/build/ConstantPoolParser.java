package silentframe.build;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the output of {@code javap -v -p} and lists every class and member each class refers to.
 *
 * <p>Why the constant pool: every class, method and field that compiled code uses is listed there, whatever
 * the source looked like (imports, fully qualified names, method references). That makes it harder to slip
 * past than a search of the source text.</p>
 */
public final class ConstantPoolParser
{
	private static final Pattern CLASSFILE = Pattern.compile("^Classfile (.+)$");
	private static final Pattern THIS_CLASS = Pattern.compile("^\\s*this_class: #\\d+\\s+// (\\S+)\\s*$");
	private static final Pattern ENTRY = Pattern.compile(
		"^\\s*#\\d+ = (Class|Methodref|InterfaceMethodref|Fieldref)\\s+\\S+\\s+// (.+?)\\s*$");

	private ConstantPoolParser()
	{
	}

	/** Returns class name (or class file path, if javap printed no name) to the APIs it refers to. */
	public static Map<String, Set<ApiReference>> parse(List<String> javapLines)
	{
		Map<String, Set<ApiReference>> result = new LinkedHashMap<>();
		String current = null;
		Set<ApiReference> refs = null;
		for (String line : javapLines)
		{
			Matcher m = CLASSFILE.matcher(line);
			if (m.matches())
			{
				current = m.group(1).trim();
				refs = new TreeSet<>();
				result.put(current, refs);
				continue;
			}
			if (refs == null)
			{
				continue;
			}
			m = THIS_CLASS.matcher(line);
			if (m.matches())
			{
				String name = m.group(1);
				result.remove(current);
				current = name;
				result.put(current, refs);
				continue;
			}
			m = ENTRY.matcher(line);
			if (!m.matches())
			{
				continue;
			}
			String text = m.group(2).replace("\"", "");
			if ("Class".equals(m.group(1)))
			{
				String owner = normalizeOwner(text);
				if (owner != null)
				{
					refs.add(ApiReference.ofClass(owner));
				}
				continue;
			}
			int colon = text.indexOf(':');
			String ownerAndName = colon < 0 ? text : text.substring(0, colon);
			String descriptor = colon < 0 ? "" : text.substring(colon + 1);
			int dot = ownerAndName.lastIndexOf('.');
			// javap leaves out the owner when a class refers to its own members.
			String owner = dot < 0 ? current : normalizeOwner(ownerAndName.substring(0, dot));
			String name = dot < 0 ? ownerAndName : ownerAndName.substring(dot + 1);
			if (owner != null)
			{
				refs.add(ApiReference.ofMember(owner, name, descriptor));
			}
		}
		return result;
	}

	/** Turns array forms like [Ljava/io/File; into java/io/File; returns null for primitive arrays. */
	static String normalizeOwner(String owner)
	{
		String s = owner.trim();
		if (!s.startsWith("["))
		{
			return s;
		}
		while (s.startsWith("["))
		{
			s = s.substring(1);
		}
		if (s.startsWith("L") && s.endsWith(";"))
		{
			return s.substring(1, s.length() - 1);
		}
		return null;
	}
}
