package io.github.silentframe.commons;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

/**
 * Remembers how to undo everything a plugin sets up in {@code startUp()}, and undoes it all, newest first,
 * in {@code shutDown()}.
 *
 * <p>Why: anything a plugin leaves registered after it's turned off (an overlay, a key listener, an event
 * subscriber) keeps running inside the client, alongside every other plugin. Pairing each setup with its
 * undo at the point of setup makes forgetting one much harder.</p>
 *
 * <pre>{@code
 * lifecycle.register(() -> overlayManager.add(overlay), () -> overlayManager.remove(overlay));
 * }</pre>
 *
 * <p>Not thread-safe: use it from {@code startUp()} and {@code shutDown()} only.</p>
 */
public final class PluginLifecycle
{
	private final Deque<Runnable> teardowns = new ArrayDeque<>();

	/** Runs {@code setup} now and remembers {@code teardown}. If setup throws, nothing is remembered. */
	public void register(Runnable setup, Runnable teardown)
	{
		Objects.requireNonNull(setup, "setup");
		Objects.requireNonNull(teardown, "teardown");
		setup.run();
		teardowns.push(teardown);
	}

	/** Remembers {@code teardown} for something already set up. */
	public void onShutDown(Runnable teardown)
	{
		teardowns.push(Objects.requireNonNull(teardown, "teardown"));
	}

	/**
	 * Runs every remembered teardown, newest first. Each one runs even if an earlier one throws, so one
	 * failure can't leave the rest registered. Afterwards the first failure is rethrown, with any others
	 * attached to it.
	 */
	public void shutDown()
	{
		RuntimeException first = null;
		while (!teardowns.isEmpty())
		{
			try
			{
				teardowns.pop().run();
			}
			catch (RuntimeException e)
			{
				if (first == null)
				{
					first = e;
				}
				else
				{
					first.addSuppressed(e);
				}
			}
		}
		if (first != null)
		{
			throw first;
		}
	}

	/** How many teardowns are waiting; 0 after {@link #shutDown()}. */
	public int pending()
	{
		return teardowns.size();
	}
}
