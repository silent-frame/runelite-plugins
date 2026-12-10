package silentframe.build;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/**
 * Fails the build when compiled plugin code uses a forbidden API, or a sensitive API that the plugin's
 * sensitive-apis.txt doesn't list with a reason. See docs/security-model.md.
 */
public abstract class VerifyHubRulesTask extends DefaultTask
{
	@InputFiles
	@PathSensitive(PathSensitivity.RELATIVE)
	public abstract ConfigurableFileCollection getClassFiles();

	@InputFile
	@PathSensitive(PathSensitivity.RELATIVE)
	public abstract RegularFileProperty getDisallowedFile();

	@InputFile
	@PathSensitive(PathSensitivity.RELATIVE)
	public abstract RegularFileProperty getSensitiveFile();

	/** The plugin's sensitive-apis.txt. Internal because a missing file simply means "nothing allowed". */
	@Internal
	public abstract RegularFileProperty getAllowedFile();

	@TaskAction
	public void verify() throws IOException
	{
		List<Path> classes = new ArrayList<>();
		for (File f : getClassFiles().getFiles())
		{
			if (f.getName().endsWith(".class"))
			{
				classes.add(f.toPath());
			}
		}
		if (classes.isEmpty())
		{
			return;
		}
		Collections.sort(classes);

		Path disallowed = getDisallowedFile().get().getAsFile().toPath();
		Path sensitive = getSensitiveFile().get().getAsFile().toPath();
		List<ApiRule> banned = ApiRule.parse(read(disallowed), disallowed.getFileName().toString(), true, 10);
		List<ApiRule> sens = ApiRule.parse(read(sensitive), sensitive.getFileName().toString(), true, 10);
		List<ApiRule> allowed = Collections.emptyList();
		if (getAllowedFile().isPresent() && getAllowedFile().get().getAsFile().isFile())
		{
			Path allowFile = getAllowedFile().get().getAsFile().toPath();
			allowed = ApiRule.parse(read(allowFile), allowFile.getFileName().toString(), false, 20);
		}

		Map<String, Set<ApiReference>> refs =
			ConstantPoolParser.parse(Javap.disassemble(Javap.locate(), classes));
		List<String> problems = HubRulesChecker.check(refs, banned, sens, allowed);
		if (!problems.isEmpty())
		{
			throw new GradleException("API rule check failed (" + problems.size() + "):\n  - "
				+ String.join("\n  - ", problems));
		}
	}

	private static List<String> read(Path file) throws IOException
	{
		return Files.readAllLines(file, StandardCharsets.UTF_8);
	}
}
