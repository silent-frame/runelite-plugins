package io.github.silentframe.commons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class PluginLifecycleTest
{
	@Test
	public void undoesEverythingNewestFirst()
	{
		List<String> log = new ArrayList<>();
		PluginLifecycle lifecycle = new PluginLifecycle();
		lifecycle.register(() -> log.add("add overlay"), () -> log.add("remove overlay"));
		lifecycle.register(() -> log.add("add listener"), () -> log.add("remove listener"));

		lifecycle.shutDown();

		assertEquals(List.of("add overlay", "add listener", "remove listener", "remove overlay"), log);
		assertEquals(0, lifecycle.pending());
	}

	@Test
	public void runsEveryTeardownEvenWhenOneFails()
	{
		List<String> log = new ArrayList<>();
		PluginLifecycle lifecycle = new PluginLifecycle();
		IllegalStateException boom = new IllegalStateException("boom");
		lifecycle.onShutDown(() -> log.add("first registered"));
		lifecycle.onShutDown(() -> {
			throw boom;
		});
		lifecycle.onShutDown(() -> log.add("last registered"));

		try
		{
			lifecycle.shutDown();
			fail("expected the teardown failure to be rethrown");
		}
		catch (IllegalStateException e)
		{
			assertSame(boom, e);
		}
		assertEquals(List.of("last registered", "first registered"), log);
		assertEquals(0, lifecycle.pending());
	}

	@Test
	public void remembersNothingWhenSetupFails()
	{
		PluginLifecycle lifecycle = new PluginLifecycle();
		try
		{
			lifecycle.register(() -> {
				throw new IllegalStateException("setup failed");
			}, () -> fail("teardown must not run for a failed setup"));
		}
		catch (IllegalStateException expected)
		{
			assertTrue(expected.getMessage().contains("setup failed"));
		}
		assertEquals(0, lifecycle.pending());
		lifecycle.shutDown();
	}

	@Test
	public void secondShutDownDoesNothing()
	{
		List<String> log = new ArrayList<>();
		PluginLifecycle lifecycle = new PluginLifecycle();
		lifecycle.onShutDown(() -> log.add("teardown"));
		lifecycle.shutDown();
		lifecycle.shutDown();
		assertEquals(List.of("teardown"), log);
	}
}
