package silentframe.build;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Fixture secrets are assembled at runtime from pieces, so this file never contains one and passes the scan
 * it tests.
 */
public class LeakScannerTest
{
	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	private Path root;
	private List<Pattern> allowed;

	@Before
	public void setUp() throws IOException
	{
		root = tmp.newFolder().toPath();
		allowed = LeakScanner.parseAllowedPaths(Files.readAllLines(
			TestSupport.repoRoot().resolve("config/leak-check/allowed-paths.txt"), StandardCharsets.UTF_8));
	}

	private List<String> scanOne(String rel, String content, List<String> words) throws IOException
	{
		TestSupport.write(root.resolve(rel), content);
		return LeakScanner.scan(root, List.of(rel), allowed, words);
	}

	@Test
	public void cleanDocPasses() throws IOException
	{
		assertEquals(Collections.emptyList(), scanOne("docs/readme-extra.md",
			"Run .\\tools\\Invoke-Gradle.ps1 check. Contact: 1+octocat@users.noreply.github.com\n",
			Collections.emptyList()));
	}

	@Test
	public void envFileIsOffTheAllowlist() throws IOException
	{
		List<String> problems = scanOne(".env", "NOTHING=1\n", Collections.emptyList());
		assertTrue(String.valueOf(problems), problems.get(0).contains("not on the allowlist"));
	}

	@Test
	public void claudeLocalFilesAreOffTheAllowlist() throws IOException
	{
		assertFalse(scanOne("CLAUDE.local.md", "x\n", Collections.emptyList()).isEmpty());
		assertFalse(scanOne(".claude/settings.local.json", "{}\n", Collections.emptyList()).isEmpty());
		assertFalse(scanOne("docs/plans/next.md", "x\n", Collections.emptyList()).isEmpty());
	}

	@Test
	public void privateKeyFails() throws IOException
	{
		String key = "-----" + "BEGIN " + "OPENSSH PRIVATE " + "KEY-----";
		List<String> problems = scanOne("docs/notes-key.md", "x\n" + key + "\n", Collections.emptyList());
		assertEquals(List.of("docs/notes-key.md:2: looks like a private key"), problems);
	}

	@Test
	public void problemMessagesNeverRepeatTheSecret() throws IOException
	{
		String token = "gh" + "p_" + "a1B2c3D4e5F6g7H8i9J0k1L2m3N4o5P6q7R8";
		List<String> problems = scanOne("docs/token.md", "token " + token + "\n", Collections.emptyList());
		assertEquals(1, problems.size());
		assertFalse(problems.get(0).contains(token));
	}

	@Test
	public void windowsUserPathFails() throws IOException
	{
		String path = "C" + ":\\" + "Users\\x\\file.txt";
		List<String> problems = scanOne("docs/paths.md", "see " + path + "\n", Collections.emptyList());
		assertEquals(List.of("docs/paths.md:1: looks like a Windows drive path"), problems);
	}

	@Test
	public void homeFolderPathFails() throws IOException
	{
		String path = "/" + "home" + "/someone/x";
		assertFalse(scanOne("docs/paths.md", path + "\n", Collections.emptyList()).isEmpty());
	}

	@Test
	public void personalEmailFailsButNoreplyAndExampleDomainsPass() throws IOException
	{
		String personal = "someone" + "@" + "gmail.com";
		assertFalse(scanOne("docs/a.md", personal + "\n", Collections.emptyList()).isEmpty());
		assertTrue(scanOne("docs/b.md", "octocat@example.com and noreply@github.com\n",
			Collections.emptyList()).isEmpty());
	}

	@Test
	public void quotedPasswordFails() throws IOException
	{
		String line = "String p" + "assword = \"hunter2hunter2\";";
		assertFalse(scanOne("commons/src/main/java/a/B.java", line + "\n", Collections.emptyList()).isEmpty());
	}

	@Test
	public void codeReadingAPasswordVariablePasses() throws IOException
	{
		assertTrue(scanOne("commons/src/main/java/a/B.java", "char[] password = readPassword();\n",
			Collections.emptyList()).isEmpty());
	}

	@Test
	public void buildScanFlagFails() throws IOException
	{
		String flag = "-" + "-scan";
		assertFalse(scanOne("docs/build.md", "run gradlew check " + flag + "\n", Collections.emptyList()).isEmpty());
	}

	@Test
	public void personalWordsFailCaseInsensitively() throws IOException
	{
		List<String> words = LeakScanner.parseLocalWords(List.of("# my words", "MyPcName"));
		List<String> problems = scanOne("docs/a.md", "built on mypcname\n", words);
		assertEquals(List.of("docs/a.md:1: contains a word from .leakcheck-local.txt"), problems);
	}

	@Test(expected = IllegalArgumentException.class)
	public void personalWordsMustBeLongEnough()
	{
		LeakScanner.parseLocalWords(List.of("ab"));
	}

	@Test
	public void binaryFilesSkipContentScan() throws IOException
	{
		Path icon = root.resolve("plugins/x/icon.png");
		Files.createDirectories(icon.getParent());
		Files.write(icon, new byte[] {(byte) 0x89, 'P', 'N', 'G', 0, 0, 'C', ':', '\\', 'U'});
		assertTrue(LeakScanner.scan(root, List.of("plugins/x/icon.png"), allowed, List.of()).isEmpty());
	}

	@Test
	public void thisRepoPassesItsOwnScan() throws IOException
	{
		Path repo = TestSupport.repoRoot();
		List<String> words = Collections.emptyList();
		assertEquals(Collections.emptyList(), LeakScanner.scan(repo, GitFiles.list(repo), allowed, words));
	}

	@Test
	public void noSourceFileIsGitIgnored() throws IOException
	{
		// A bare "build/" in .gitignore once hid build-logic's whole "build" package from git.
		List<String> hidden = new ArrayList<>();
		for (String path : GitFiles.ignored(TestSupport.repoRoot()))
		{
			if (path.matches("(.*/)?src/.*"))
			{
				hidden.add(path);
			}
		}
		assertEquals(Collections.emptyList(), hidden);
	}
}
