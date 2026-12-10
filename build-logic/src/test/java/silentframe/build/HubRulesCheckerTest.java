package silentframe.build;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Compiles small classes and runs the real javap and rule files over them. */
public class HubRulesCheckerTest
{
	// Stand-ins for client and library classes, so the tests compile without downloading them.
	private static final String OKHTTP_STUB = "package okhttp3; public class OkHttpClient { }";
	private static final String CLIENT_STUB = "package net.runelite.api; public interface Client {"
		+ " void menuAction(int a, int b); }";

	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	private List<String> check(Map<String, String> sources, List<ApiRule> allowed) throws IOException
	{
		Path dir = tmp.newFolder().toPath();
		List<Path> classes = TestSupport.compile(dir, sources);
		Map<String, java.util.Set<ApiReference>> refs =
			ConstantPoolParser.parse(Javap.disassemble(Javap.locate(), classes));
		return HubRulesChecker.check(refs, TestSupport.rules("disallowed.txt"), TestSupport.rules("sensitive.txt"),
			allowed);
	}

	private static Map<String, String> sources(String... pathAndSource)
	{
		Map<String, String> map = new LinkedHashMap<>();
		for (int i = 0; i < pathAndSource.length; i += 2)
		{
			map.put(pathAndSource[i], pathAndSource[i + 1]);
		}
		return map;
	}

	@Test
	public void ordinaryCodeWithLambdasPasses() throws IOException
	{
		List<String> problems = check(sources("p/Ok.java",
			"package p; import java.util.*; import java.util.function.*;"
				+ " public class Ok { enum E { A, B }"
				+ " int f(List<String> l) { Function<String, Integer> g = String::length;"
				+ " Runnable r = () -> l.add(\"x\" + l.size()); r.run();"
				+ " return l.stream().map(g).reduce(0, Integer::sum) + E.values().length; } }"),
			Collections.emptyList());
		assertEquals(Collections.emptyList(), problems);
	}

	@Test
	public void classForNameFails() throws IOException
	{
		List<String> problems = check(sources("p/Bad.java",
			"package p; public class Bad { Object f() throws Exception { return Class.forName(\"x\"); } }"),
			Collections.emptyList());
		assertEquals(1, problems.size());
		assertTrue(problems.get(0), problems.get(0).contains("java/lang/Class.forName: forbidden"));
	}

	@Test
	public void methodReferenceToForbiddenApiFails() throws IOException
	{
		List<String> problems = check(sources("p/Bad.java",
			"package p; import java.util.function.*;"
				+ " public class Bad { Function<String, String> f = System::getenv; }"),
			Collections.emptyList());
		assertTrue(String.valueOf(problems), problems.stream().anyMatch(p -> p.contains("System.getenv")));
	}

	@Test
	public void newOkHttpClientFails() throws IOException
	{
		List<String> problems = check(sources("okhttp3/OkHttpClient.java", OKHTTP_STUB,
			"p/Bad.java", "package p; public class Bad { Object c = new okhttp3.OkHttpClient(); }"),
			Collections.emptyList());
		assertTrue(String.valueOf(problems),
			problems.stream().anyMatch(p -> p.contains("p/Bad uses okhttp3/OkHttpClient.<init>: forbidden")));
	}

	@Test
	public void sensitiveApiFailsUntilListedWithAReason() throws IOException
	{
		Map<String, String> src = sources("net/runelite/api/Client.java", CLIENT_STUB,
			"p/Uses.java", "package p; public class Uses { void f(net.runelite.api.Client c) { c.menuAction(1, 2); } }");

		List<String> unlisted = check(src, Collections.emptyList());
		assertTrue(String.valueOf(unlisted),
			unlisted.stream().anyMatch(p -> p.contains("p/Uses uses net/runelite/api/Client.menuAction: sensitive")));

		List<ApiRule> allowed = ApiRule.parse(
			List.of("net/runelite/api/Client.menuAction | opens the collection log search, nothing else"),
			"sensitive-apis.txt", false, 20);
		assertEquals(Collections.emptyList(), check(src, allowed));
	}

	@Test
	public void unusedAllowanceFails() throws IOException
	{
		List<ApiRule> allowed = ApiRule.parse(
			List.of("net/runelite/api/Client.menuAction | opens the collection log search, nothing else"),
			"sensitive-apis.txt", false, 20);
		List<String> problems = check(sources("p/Ok.java", "package p; public class Ok { }"), allowed);
		assertEquals(1, problems.size());
		assertTrue(problems.get(0), problems.get(0).contains("Remove the entry"));
	}

	@Test(expected = IllegalArgumentException.class)
	public void allowanceNeedsARealReason()
	{
		ApiRule.parse(List.of("okhttp3/* | ok"), "sensitive-apis.txt", false, 20);
	}

	@Test
	public void classRuleMatchesMembersOfThatClass()
	{
		ApiRule rule = new ApiRule("java/lang/Runtime", "reason here", "src");
		assertTrue(rule.matches(ApiReference.ofMember("java/lang/Runtime", "getRuntime", "()Ljava/lang/Runtime;")));
		assertTrue(rule.matches(ApiReference.ofClass("java/lang/Runtime")));
	}

	@Test
	public void descriptorRuleTargetsOneOverload()
	{
		ApiRule rule = new ApiRule("net/runelite/client/game/ItemManager.getItemStats:(IZ)*", "reason here", "src");
		assertTrue(rule.matches(ApiReference.ofMember("net/runelite/client/game/ItemManager", "getItemStats",
			"(IZ)Lnet/runelite/http/api/item/ItemStats;")));
		assertEquals(false, rule.matches(ApiReference.ofMember("net/runelite/client/game/ItemManager", "getItemStats",
			"(I)Lnet/runelite/http/api/item/ItemStats;")));
	}
}
