package silentframe.build;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Runs the JDK's own javap disassembler, so the API check needs no extra download. */
public final class Javap
{
	// Keeps each command line well under Windows' 32,767-character limit.
	private static final int BATCH = 50;

	private Javap()
	{
	}

	/** javap from the JDK that runs Gradle. Fails if Gradle runs on a JRE without javap. */
	public static Path locate()
	{
		String exe = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "javap.exe" : "javap";
		Path javap = Paths.get(System.getProperty("java.home"), "bin", exe);
		if (!Files.isExecutable(javap))
		{
			throw new IllegalStateException("javap not found at " + javap
				+ ". Run Gradle on a JDK (tools/Invoke-Gradle.ps1 does this).");
		}
		return javap;
	}

	public static List<String> disassemble(Path javap, List<Path> classFiles) throws IOException
	{
		List<String> lines = new ArrayList<>();
		for (int i = 0; i < classFiles.size(); i += BATCH)
		{
			List<String> command = new ArrayList<>();
			command.add(javap.toString());
			command.add("-v");
			command.add("-p");
			for (Path p : classFiles.subList(i, Math.min(classFiles.size(), i + BATCH)))
			{
				command.add(p.toString());
			}
			Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
			List<String> batch = new ArrayList<>();
			try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)))
			{
				String line;
				while ((line = reader.readLine()) != null)
				{
					batch.add(line);
				}
			}
			int exit;
			try
			{
				exit = process.waitFor();
			}
			catch (InterruptedException e)
			{
				Thread.currentThread().interrupt();
				throw new IOException("Interrupted while waiting for javap", e);
			}
			if (exit != 0)
			{
				int from = Math.max(0, batch.size() - 20);
				throw new IOException("javap failed with exit code " + exit + ":\n"
					+ String.join("\n", batch.subList(from, batch.size())));
			}
			lines.addAll(batch);
		}
		return lines;
	}
}
