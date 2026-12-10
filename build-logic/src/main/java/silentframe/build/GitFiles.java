package silentframe.build;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Asks git about the files it would commit: tracked files plus untracked ones that .gitignore doesn't exclude, and
 * the modes git has staged for them.
 */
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
		// ":(literal)" stops git reading *, ? or [ in the path as a pattern that could match other files.
		List<String> entries = lsFiles(root, "--stage", "--", ":(literal)" + path);
		for (String entry : entries)
		{
			// Each entry is "<mode> <hash> <stage>\t<path>". Stage 0 is the normal, resolved copy; during a merge
			// conflict git lists stages 1 to 3 instead, and none of them is the version that will be committed.
			String[] fields = entry.split("\t", 2)[0].split(" ");
			if (fields.length == 3 && fields[2].equals("0"))
			{
				return fields[0];
			}
		}
		if (!entries.isEmpty())
		{
			throw new IOException(path + " has an unresolved merge conflict, so it has no staged mode yet");
		}
		return null;
	}

	private static List<String> lsFiles(Path root, String... options) throws IOException
	{
		List<String> command = new ArrayList<>(List.of("git", "-C", root.toString(), "ls-files", "-z"));
		command.addAll(List.of(options));
		// Git's warnings go to a file, not into the output: mixed in, a warning would be glued onto the first entry.
		// A file rather than a second pipe, because reading two pipes one after the other can hang if git fills both.
		Path errors = Files.createTempFile("git-ls-files", ".err");
		try
		{
			Process process = new ProcessBuilder(command).redirectError(errors.toFile()).start();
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
			if (exit != 0)
			{
				String errorText = new String(Files.readAllBytes(errors), StandardCharsets.UTF_8);
				throw new IOException("git ls-files failed (is this a git repo?): " + errorText.trim());
			}
			List<String> files = new ArrayList<>();
			for (String f : new String(out, StandardCharsets.UTF_8).split("\0"))
			{
				if (!f.isEmpty())
				{
					files.add(f);
				}
			}
			return files;
		}
		finally
		{
			Files.deleteIfExists(errors);
		}
	}
}
