package silentframe.build;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.artifacts.ProjectDependency;
import org.gradle.api.artifacts.dsl.DependencyHandler;
import org.gradle.api.plugins.JavaPluginExtension;
import org.gradle.api.tasks.JavaExec;
import org.gradle.api.tasks.SourceSet;
import org.gradle.api.tasks.TaskProvider;
import org.gradle.api.tasks.compile.JavaCompile;

/**
 * Applied by each plugins/&lt;name&gt;/build.gradle. Adds the plugin checks to {@code check}, plus
 * {@code syncCommons} and {@code run} (starts the RuneLite dev client with this plugin loaded).
 */
public class RunelitePluginPlugin implements Plugin<Project>
{
	private static final List<String> CHECKED_CONFIGURATIONS = Arrays.asList("api", "implementation",
		"compileOnly", "compileOnlyApi", "runtimeOnly", "annotationProcessor");

	@Override
	public void apply(Project project)
	{
		project.getPluginManager().apply(JavaConventionsPlugin.class);

		String name = project.getName();
		String runelite = JavaConventionsPlugin.property(project, "runeliteVersion");
		String lombok = JavaConventionsPlugin.property(project, "lombokVersion");
		String annotations = JavaConventionsPlugin.property(project, "jetbrainsAnnotationsVersion");
		String prefix = JavaConventionsPlugin.property(project, "pluginPackagePrefix");
		String pluginPackage = prefix + "." + Names.packageSegment(name);
		Project root = project.getRootProject();

		// RuneLite's developer tools need jshell when the dev client starts; tests and run only, never shipped.
		project.getDependencies().add("testImplementation", "net.runelite:jshell:" + runelite);

		TaskProvider<PluginTasks.SyncCommons> sync =
			project.getTasks().register("syncCommons", PluginTasks.SyncCommons.class, t -> {
				t.setGroup("build");
				t.setDescription("Copies commons into this plugin under its own package.");
				configureCommons(t, root, prefix, pluginPackage, project);
			});
		project.getTasks().named("compileJava", t -> t.mustRunAfter(sync));

		TaskProvider<PluginTasks.VerifyCommons> verifyCommons =
			project.getTasks().register("verifyCommons", PluginTasks.VerifyCommons.class, t -> {
				t.setGroup("verification");
				t.setDescription("Fails if this plugin's copy of commons differs from commons.");
				configureCommons(t, root, prefix, pluginPackage, project);
			});

		TaskProvider<PluginTasks.VerifyPluginLayout> verifyLayout =
			project.getTasks().register("verifyPluginLayout", PluginTasks.VerifyPluginLayout.class, t -> {
				t.setGroup("verification");
				t.setDescription("Fails if this folder isn't one Plugin Hub's packager would accept.");
				t.getPluginDir().set(project.getLayout().getProjectDirectory());
				t.getRootLicense().set(root.file("LICENSE"));
				t.getPluginName().set(name);
				t.getPackagePrefix().set(prefix);
			});

		TaskProvider<PluginTasks.VerifyRuntimeDeps> verifyDeps =
			project.getTasks().register("verifyRuntimeDeps", PluginTasks.VerifyRuntimeDeps.class, t -> {
				t.setGroup("verification");
				t.setDescription("Fails if the plugin declares libraries Plugin Hub's standard build doesn't provide.");
				t.getDeclared().set(project.provider(() -> declaredDependencies(project)));
				t.getAllowed().set(new LinkedHashSet<>(Arrays.asList(
					"compileOnly net.runelite:client",
					"compileOnly org.projectlombok:lombok",
					"compileOnly org.jetbrains:annotations",
					"annotationProcessor org.projectlombok:lombok")));
			});

		// Compiles src/main/java alone with exactly the libraries Plugin Hub's standard build uses
		// (config/hub-standard-build/standard-build.gradle), as the packager will on a hub/<name> branch.
		DependencyHandler deps = project.getDependencies();
		Configuration hubClasspath = project.getConfigurations().detachedConfiguration(
			deps.create("net.runelite:client:" + runelite),
			deps.create("org.projectlombok:lombok:" + lombok),
			deps.create("org.jetbrains:annotations:" + annotations));
		Configuration hubProcessors = project.getConfigurations().detachedConfiguration(
			deps.create("org.projectlombok:lombok:" + lombok));
		TaskProvider<JavaCompile> standalone =
			project.getTasks().register("verifyStandaloneBuild", JavaCompile.class, t -> {
				t.setGroup("verification");
				t.setDescription("Compiles this plugin the way Plugin Hub's standard build will.");
				t.setSource(project.file("src/main/java"));
				t.setClasspath(hubClasspath);
				t.getOptions().setAnnotationProcessorPath(hubProcessors);
				t.getDestinationDirectory().set(project.getLayout().getBuildDirectory().dir("standalone-classes"));
			});

		project.getTasks().named("check", t -> t.dependsOn(verifyCommons, verifyLayout, verifyDeps, standalone));

		String pluginClass = firstPluginClass(project.file("runelite-plugin.properties").toPath());
		if (pluginClass != null)
		{
			SourceSet test = project.getExtensions().getByType(JavaPluginExtension.class).getSourceSets()
				.getByName(SourceSet.TEST_SOURCE_SET_NAME);
			project.getTasks().register("run", JavaExec.class, t -> {
				t.setGroup("application");
				t.setDescription("Starts the RuneLite dev client with this plugin loaded.");
				t.setClasspath(test.getRuntimeClasspath());
				t.getMainClass().set(pluginClass + "Launcher");
				t.jvmArgs("-ea");
				t.args("--developer-mode", "--debug");
			});
		}
	}

	private static void configureCommons(PluginTasks.CommonsTask t, Project root, String prefix, String pluginPackage,
		Project project)
	{
		t.getCommonsJavaRoot().set(root.file("commons/src/main/java"));
		t.getCommonsPackage().set(prefix + ".commons");
		t.getTargetPackage().set(pluginPackage + ".commons");
		t.getTargetDir().set(project.file("src/main/java/" + pluginPackage.replace('.', '/') + "/commons"));
	}

	private static List<String> declaredDependencies(Project project)
	{
		List<String> out = new ArrayList<>();
		for (String name : CHECKED_CONFIGURATIONS)
		{
			Configuration c = project.getConfigurations().findByName(name);
			if (c == null)
			{
				continue;
			}
			for (Dependency d : c.getDependencies())
			{
				if (d instanceof ProjectDependency)
				{
					out.add(name + " project " + d.getName());
				}
				else
				{
					out.add(name + " " + d.getGroup() + ":" + d.getName());
				}
			}
		}
		return out;
	}

	private static String firstPluginClass(Path props)
	{
		if (!Files.isRegularFile(props))
		{
			return null;
		}
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(props, StandardCharsets.UTF_8))
		{
			p.load(r);
		}
		catch (IOException e)
		{
			throw new UncheckedIOException(e);
		}
		Set<String> classes = new LinkedHashSet<>();
		for (String c : p.getProperty("plugins", "").split("[,:;]"))
		{
			if (!c.trim().isEmpty())
			{
				classes.add(c.trim());
			}
		}
		return classes.isEmpty() ? null : classes.iterator().next();
	}
}
