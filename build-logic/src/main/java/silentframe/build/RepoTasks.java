package silentframe.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.options.Option;

/** Repo-wide tasks, registered on the root project by {@link RepoChecksPlugin}. */
public final class RepoTasks
{
	private RepoTasks()
	{
	}

	static void fail(String what, List<String> problems)
	{
		if (!problems.isEmpty())
		{
			throw new GradleException(what + " (" + problems.size() + "):\n  - " + String.join("\n  - ", problems));
		}
	}

	/** Fails if anything git would commit is off the path allowlist or contains a secret or machine detail. */
	public abstract static class VerifyNoLeaks extends DefaultTask
	{
		@Internal
		public abstract DirectoryProperty getRepoRoot();

		@TaskAction
		public void verify() throws IOException
		{
			Path root = getRepoRoot().get().getAsFile().toPath();
			List<String> files = GitFiles.list(root);
			List<Pattern> allowed = LeakScanner.parseAllowedPaths(
				Files.readAllLines(root.resolve("config/leak-check/allowed-paths.txt"), StandardCharsets.UTF_8));
			Path local = root.resolve(".leakcheck-local.txt");
			List<String> words = Files.isRegularFile(local)
				? LeakScanner.parseLocalWords(Files.readAllLines(local, StandardCharsets.UTF_8))
				: new ArrayList<>();
			fail("Leak check failed; see docs/decisions/0007-leak-prevention.md",
				LeakScanner.scan(root, files, allowed, words));
		}
	}

	/** Fails if a Gradle file breaks Plugin Hub's packager format rules. */
	public abstract static class VerifyGradleFiles extends DefaultTask
	{
		@Internal
		public abstract DirectoryProperty getRepoRoot();

		@TaskAction
		public void verify() throws IOException
		{
			Path root = getRepoRoot().get().getAsFile().toPath();
			fail("Gradle file format check failed", GradleFileFormat.check(root, GitFiles.list(root)));
		}
	}

	/** Creates a new plugin from templates/plugin: gradlew newPlugin --name=my-plugin */
	public abstract static class NewPlugin extends DefaultTask
	{
		@Input
		@Option(option = "name", description = "The plugin's folder name, lowercase-kebab-case, e.g. loot-notes")
		public abstract Property<String> getPluginName();

		@Internal
		public abstract DirectoryProperty getRepoRoot();

		@Input
		public abstract Property<String> getPackagePrefix();

		@Input
		public abstract Property<String> getConfigGroupPrefix();

		@Input
		public abstract Property<String> getAuthor();

		@TaskAction
		public void create() throws IOException
		{
			if (!getPluginName().isPresent())
			{
				throw new GradleException("Give the plugin a name: newPlugin --name=my-plugin");
			}
			Path created = PluginScaffolder.create(getRepoRoot().get().getAsFile().toPath(), getPluginName().get(),
				getPackagePrefix().get(), getConfigGroupPrefix().get(), getAuthor().get());
			getLogger().lifecycle("Created " + created + ". Next: fill in its design doc"
				+ " (docs/designs/" + getPluginName().get() + ".md) before writing features.");
		}
	}
}
