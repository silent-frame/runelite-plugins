package silentframe.build;

import java.util.Arrays;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.dsl.DependencyHandler;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.api.tasks.testing.Test;

/**
 * Shared Java setup for commons and every plugin: Java 11 output, the same libraries Plugin Hub's standard
 * build provides, compiler warnings as errors, JUnit, and the API rule check (verifyHubRules).
 */
public class JavaConventionsPlugin implements Plugin<Project>
{
	@Override
	public void apply(Project project)
	{
		project.getPluginManager().apply(JavaPlugin.class);

		String runelite = property(project, "runeliteVersion");
		String lombok = property(project, "lombokVersion");
		DependencyHandler deps = project.getDependencies();
		deps.add("compileOnly", "net.runelite:client:" + runelite);
		deps.add("compileOnly", "org.projectlombok:lombok:" + lombok);
		deps.add("annotationProcessor", "org.projectlombok:lombok:" + lombok);
		deps.add("compileOnly", "org.jetbrains:annotations:" + property(project, "jetbrainsAnnotationsVersion"));
		deps.add("testImplementation", "junit:junit:" + property(project, "junitVersion"));
		deps.add("testImplementation", "net.runelite:client:" + runelite);

		project.getTasks().withType(JavaCompile.class).configureEach(t -> {
			t.getOptions().setEncoding("UTF-8");
			// Plugin Hub's packager rejects class files newer than Java 11.
			t.getOptions().getRelease().set(11);
			// -processing: javac warns when annotation processors (Lombok) claim no annotations, which is normal.
			t.getOptions().getCompilerArgs().addAll(Arrays.asList("-Xlint:all,-processing", "-Werror"));
		});
		project.getTasks().named("test", Test.class, Test::useJUnit);

		SourceSet main = project.getExtensions().getByType(JavaPluginExtension.class).getSourceSets()
			.getByName(SourceSet.MAIN_SOURCE_SET_NAME);
		Project root = project.getRootProject();
		TaskProvider<VerifyHubRulesTask> verifyHubRules =
			project.getTasks().register("verifyHubRules", VerifyHubRulesTask.class, t -> {
				t.setGroup("verification");
				t.setDescription("Fails on forbidden APIs, and on sensitive APIs not listed in sensitive-apis.txt.");
				t.getClassFiles().from(main.getOutput().getClassesDirs().getAsFileTree().matching(
					p -> p.include("**/*.class")));
				t.dependsOn(main.getClassesTaskName());
				t.getDisallowedFile().set(root.file("config/hub-rules/disallowed.txt"));
				t.getSensitiveFile().set(root.file("config/hub-rules/sensitive.txt"));
				t.getAllowedFile().set(project.file("sensitive-apis.txt"));
			});
		project.getTasks().named("check", t -> t.dependsOn(verifyHubRules));
	}

	static String property(Project project, String name)
	{
		Object value = project.findProperty(name);
		if (value == null || value.toString().trim().isEmpty())
		{
			throw new GradleException("Missing '" + name + "' in gradle.properties");
		}
		return value.toString().trim();
	}
}
