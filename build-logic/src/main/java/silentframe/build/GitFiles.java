package silentframe.build;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Lists the files git would commit: tracked files plus untracked ones that .gitignore doesn't exclude. */
public final class GitFiles
{
	private GitFiles()
	{
	}

	public static List<String> list(Path root) throws IOException
	{
		// Untracked files are included so a leak is caught before its first commit, not after.
		return lsFiles(root, "--cached", "--others", "--exclude-standard");
	}

	/**
	 * Lists the untracked paths .gitignore excludes, a whole ignored folder as one entry ending in "/".
	 * {@link #list} can't see these, so a too-broad .gitignore rule would silently leave files out of commits.
	 */
	public static List<String> ignored(Path root) throws IOException
	{
		return lsFiles(root, "--others", "--ignored", "--exclude-standard", "--directory");
	}

	/**
	 * Returns the file mode git has staged for a path, such as "100755" for an executable, or null if it isn't tracked.
	 * Staged rather than committed, because the check runs before the commit it guards.
	 */
	public static String stagedMode(Path root, String path) throws IOException
	{
		List<String> entries = lsFiles(root, "--stage", "--", path);
		return entries.isEmpty() ? null : entries.get(0).split(" ", 2)[0];
	}

	private static List<String> lsFiles(Path root, String... options) throws IOException
	{
		List<String> command = new ArrayList<>(List.of("git", "-C", root.toString(), "ls-files", "-z"));
		command.addAll(List.of(options));
		Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
		byte[] out;
		try (InputStream in = process.getInputStream())
		{
			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			in.transferTo(buffer);
			out = buffer.toByteArray();
		}
		int exit;
		try
		{
			exit = process.waitFor();
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new IOException("Interrupted while waiting for git", e);
		}
		String text = new String(out, StandardCharsets.UTF_8);
		if (exit != 0)
		{
			throw new IOException("git ls-files failed (is this a git repo?): " + text.trim());
		}
		List<String> files = new ArrayList<>();
		for (String f : text.split("\0"))
		{
			if (!f.isEmpty())
			{
				files.add(f);
			}
		}
		return files;
	}
}
