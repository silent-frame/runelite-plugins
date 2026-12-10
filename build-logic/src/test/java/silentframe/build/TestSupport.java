package silentframe.build;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/** Helpers shared by the build-logic tests. */
final class TestSupport
{
	private TestSupport()
	{
	}

	/** The repo's top folder, so tests read the same rule files the build enforces. */
	static Path repoRoot()
	{
		return Paths.get(System.getProperty("repoRoot"));
	}

	static List<ApiRule> rules(String file) throws IOException
	{
		Path path = repoRoot().resolve("config/hub-rules/" + file);
		return ApiRule.parse(Files.readAllLines(path, StandardCharsets.UTF_8), file, true, 10);
	}

	/** Writes the sources (path relative to src, e.g. "a/B.java") and compiles them; returns the .class files. */
	static List<Path> compile(Path dir, Map<String, String> sources) throws IOException
	{
		Path src = dir.resolve("src");
		Path out = dir.resolve("classes");
		Files.createDirectories(out);
		List<String> args = new ArrayList<>(List.of("--release", "11", "-d", out.toString()));
		for (Map.Entry<String, String> e : sources.entrySet())
		{
			Path file = src.resolve(e.getKey());
			Files.createDirectories(file.getParent());
			Files.write(file, e.getValue().getBytes(StandardCharsets.UTF_8));
			args.add(file.toString());
		}
		JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
		assertEquals("test sources must compile", 0, javac.run(null, null, null, args.toArray(new String[0])));
		try (Stream<Path> walk = Files.walk(out))
		{
			return walk.filter(p -> p.toString().endsWith(".class")).sorted().collect(Collectors.toList());
		}
	}

	static void write(Path file, String text) throws IOException
	{
		Files.createDirectories(file.getParent());
		Files.write(file, text.getBytes(StandardCharsets.UTF_8));
	}
}
