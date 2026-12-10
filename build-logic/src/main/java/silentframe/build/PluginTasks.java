package silentframe.build;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.SetProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.TaskAction;

/** Per-plugin tasks, registered on each plugins/&lt;name&gt; project by {@link RunelitePluginPlugin}. */
public final class PluginTasks
{
	private PluginTasks()
	{
	}

	/** Shared inputs for the two commons tasks. */
	public abstract static class CommonsTask extends DefaultTask
	{
		@Internal
		public abstract DirectoryProperty getCommonsJavaRoot();

		@Internal
		public abstract DirectoryProperty getTargetDir();

		@Input
		public abstract Property<String> getCommonsPackage();

		@Input
		public abstract Property<String> getTargetPackage();

		Map<String, String> expected() throws IOException
		{
			return CommonsVendor.expected(getCommonsJavaRoot().get().getAsFile().toPath(), getCommonsPackage().get(),
				getTargetPackage().get());
		}

		Path target()
		{
			return getTargetDir().get().getAsFile().toPath();
		}
	}

	/** Copies commons into this plugin under its own package. */
	public abstract static class SyncCommons extends CommonsTask
	{
		@TaskAction
		public void sync() throws IOException
		{
			CommonsVendor.sync(target(), expected());
		}
	}

	/** Fails if this plugin's copy of commons differs from commons. */
	public abstract static class VerifyCommons extends CommonsTask
	{
		@TaskAction
		public void verify() throws IOException
		{
			RepoTasks.fail("This plugin's copy of commons is out of date or was edited. Change commons/ instead,"
				+ " then run: gradlew syncCommons", CommonsVendor.differences(target(), expected()));
		}
	}

	/** Fails if the plugin folder isn't one Plugin Hub's packager would accept. */
	public abstract static class VerifyPluginLayout extends DefaultTask
	{
		@Internal
		public abstract DirectoryProperty getPluginDir();

		@Internal
		public abstract RegularFileProperty getRootLicense();

		@Input
		public abstract Property<String> getPluginName();

		@Input
		public abstract Property<String> getPackagePrefix();

		@TaskAction
		public void verify() throws IOException
		{
			RepoTasks.fail("Plugin layout check failed", PluginLayout.check(getPluginDir().get().getAsFile().toPath(),
				getPluginName().get(), getPackagePrefix().get(), getRootLicense().get().getAsFile().toPath()));
		}
	}

	/**
	 * Fails if the plugin declares any dependency beyond what Plugin Hub's standard build provides. Every extra
	 * library is code nobody here reviewed, running inside every user's client.
	 */
	public abstract static class VerifyRuntimeDeps extends DefaultTask
	{
		/** Each declared dependency as "configuration group:name", or "configuration project :path". */
		@Input
		public abstract ListProperty<String> getDeclared();

		@Input
		public abstract SetProperty<String> getAllowed();

		@TaskAction
		public void verify()
		{
			Set<String> allowed = getAllowed().get();
			List<String> problems = new ArrayList<>();
			for (String dep : getDeclared().get())
			{
				if (!allowed.contains(dep))
				{
					problems.add(dep + " is not allowed. Plugins may only use what Plugin Hub's standard build"
						+ " provides: " + allowed);
				}
			}
			RepoTasks.fail("Dependency check failed", problems);
		}
	}
}
