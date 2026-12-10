package silentframe.build;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.plugins.BasePlugin;
import org.gradle.api.tasks.TaskProvider;

/** Applied by the root build.gradle: repo-wide checks plus the newPlugin task. */
public class RepoChecksPlugin implements Plugin<Project>
{
	@Override
	public void apply(Project project)
	{
		project.getPluginManager().apply(BasePlugin.class);

		TaskProvider<RepoTasks.VerifyNoLeaks> leaks =
			project.getTasks().register("verifyNoLeaks", RepoTasks.VerifyNoLeaks.class, t -> {
				t.setGroup("verification");
				t.setDescription("Fails on files off the path allowlist, secrets, machine details and personal words.");
				t.getRepoRoot().set(project.getLayout().getProjectDirectory());
			});
		TaskProvider<RepoTasks.VerifyGradleFiles> gradleFiles =
			project.getTasks().register("verifyGradleFiles", RepoTasks.VerifyGradleFiles.class, t -> {
				t.setGroup("verification");
				t.setDescription("Fails on Gradle files Plugin Hub's packager would reject.");
				t.getRepoRoot().set(project.getLayout().getProjectDirectory());
			});
		project.getTasks().named("check", t -> t.dependsOn(leaks, gradleFiles));

		project.getTasks().register("newPlugin", RepoTasks.NewPlugin.class, t -> {
			t.setGroup("build setup");
			t.setDescription("Creates plugins/<name> from templates/plugin. Usage: newPlugin --name=my-plugin");
			t.getRepoRoot().set(project.getLayout().getProjectDirectory());
			t.getPackagePrefix().set(JavaConventionsPlugin.property(project, "pluginPackagePrefix"));
			t.getConfigGroupPrefix().set(JavaConventionsPlugin.property(project, "configGroupPrefix"));
			t.getAuthor().set(JavaConventionsPlugin.property(project, "pluginAuthor"));
		});
	}
}
