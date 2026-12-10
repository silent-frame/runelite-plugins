package silentframe.build;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compares the APIs compiled classes use against the banned and sensitive rule lists.
 *
 * <ul>
 * <li>A banned API always fails.</li>
 * <li>A sensitive API fails unless the plugin's sensitive-apis.txt lists it with a reason, so every use is
 * visible and reviewed in the PR that adds it.</li>
 * <li>An entry in sensitive-apis.txt that nothing uses also fails, so the file never vouches for code that
 * has since changed.</li>
 * </ul>
 */
public final class HubRulesChecker
{
	private HubRulesChecker()
	{
	}

	public static List<String> check(Map<String, Set<ApiReference>> refsByClass, List<ApiRule> banned,
		List<ApiRule> sensitive, List<ApiRule> allowed)
	{
		Set<String> problems = new LinkedHashSet<>();
		Set<ApiRule> usedAllowances = new LinkedHashSet<>();
		for (Map.Entry<String, Set<ApiReference>> entry : refsByClass.entrySet())
		{
			for (ApiReference ref : entry.getValue())
			{
				ApiRule ban = firstMatch(banned, ref);
				if (ban != null)
				{
					problems.add(entry.getKey() + " uses " + ref.key() + ": forbidden. " + ban.getReason()
						+ " (rule " + ban.getPattern() + ", source: " + ban.getSource() + ")");
					continue;
				}
				ApiRule sens = firstMatch(sensitive, ref);
				if (sens == null)
				{
					continue;
				}
				ApiRule allowance = firstMatch(allowed, ref);
				if (allowance != null)
				{
					usedAllowances.add(allowance);
					continue;
				}
				problems.add(entry.getKey() + " uses " + ref.key() + ": sensitive. " + sens.getReason()
					+ ". If this use is intended, add '" + sens.getPattern()
					+ " | <why this plugin needs it>' to the plugin's sensitive-apis.txt.");
			}
		}
		for (ApiRule allowance : allowed)
		{
			if (!usedAllowances.contains(allowance))
			{
				problems.add("sensitive-apis.txt lists " + allowance.getPattern()
					+ ", but no sensitive API it covers is used. Remove the entry.");
			}
		}
		return new ArrayList<>(problems);
	}

	private static ApiRule firstMatch(List<ApiRule> rules, ApiReference ref)
	{
		for (ApiRule rule : rules)
		{
			if (rule.matches(ref))
			{
				return rule;
			}
		}
		return null;
	}
}
