package silentframe.build;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FormatAndLayoutTest
{
	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	@Test
	public void gradleFilesIndentedWithSpacesFail() throws IOException
	{
		Path root = tmp.newFolder().toPath();
		TestSupport.write(root.resolve("build.gradle"), "plugins {\n    id 'java'\n}\n");
		List<String> problems = GradleFileFormat.check(root, List.of("build.gradle"));
		assertEquals(List.of("build.gradle:2: indented with spaces; Gradle files use tabs"), problems);
	}

	@Test
	public void tabsCountAsEightColumns()
	{
		assertEquals(8 + 3, GradleFileFormat.width("\tabc"));
		assertEquals(4, GradleFileFormat.width("é"));
	}

	@Test
	public void thisRepoGradleFilesPass() throws IOException
	{
		Path repo = TestSupport.repoRoot();
		assertEquals(Collections.emptyList(), GradleFileFormat.check(repo, GitFiles.list(repo)));
	}

	@Test
	public void oversizedIconFails() throws IOException
	{
		Path icon = tmp.newFolder().toPath().resolve("icon.png");
		Files.write(icon, pngHeader(96, 96));
		List<String> problems = new ArrayList<>();
		PluginLayout.checkIcon(icon, problems);
		assertEquals(1, problems.size());
		assertTrue(problems.get(0), problems.get(0).contains("96x96"));
	}

	@Test
	public void rightSizedIconPasses() throws IOException
	{
		Path icon = tmp.newFolder().toPath().resolve("icon.png");
		Files.write(icon, pngHeader(48, 72));
		List<String> problems = new ArrayList<>();
		PluginLayout.checkIcon(icon, problems);
		assertEquals(Collections.emptyList(), problems);
	}

	/** Our versions must match Plugin Hub's standard build, or verifyStandaloneBuild proves nothing. */
	@Test
	public void versionsMatchPluginHubStandardBuild() throws IOException
	{
		Path repo = TestSupport.repoRoot();
		String standard = new String(Files.readAllBytes(
			repo.resolve("config/hub-standard-build/standard-build.gradle")), StandardCharsets.UTF_8);
		Properties props = new Properties();
		try (InputStream in = Files.newInputStream(repo.resolve("gradle.properties")))
		{
			props.load(in);
		}
		assertTrue("lombok", standard.contains("org.projectlombok:lombok:" + props.getProperty("lombokVersion")));
		assertTrue("annotations",
			standard.contains("org.jetbrains:annotations:" + props.getProperty("jetbrainsAnnotationsVersion")));
		assertTrue("release 11", standard.contains("options.release.set(11)"));
	}

	private static byte[] pngHeader(int width, int height)
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.writeBytes(new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 0, 0, 0, 13, 'I', 'H', 'D', 'R'});
		out.writeBytes(ByteBuffer.allocate(8).putInt(width).putInt(height).array());
		return out.toByteArray();
	}

	@Test
	public void gradlewIsExecutableInGit() throws IOException, InterruptedException
	{
		// Windows has no executable flag, so only git records it. Without it, CI on Linux can't run ./gradlew
		// (exit code 126), and nothing on our Windows PCs would notice.
		Process process = new ProcessBuilder("git", "-C", TestSupport.repoRoot().toString(), "ls-files", "-s",
			"gradlew").redirectErrorStream(true).start();
		String out;
		try (InputStream in = process.getInputStream())
		{
			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			in.transferTo(buffer);
			out = buffer.toString(StandardCharsets.UTF_8.name());
		}
		assertEquals(0, process.waitFor());
		assertTrue("gradlew must be committed as executable (git update-index --chmod=+x gradlew), git shows: " + out,
			out.startsWith("100755 "));
	}
}
