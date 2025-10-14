package com.security.maven;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MavenApplicationTests {

	@BeforeEach
	void setUp() {
		CapturingRunner.reset();
	}

	@AfterEach
	void tearDown() {
		try {
			if (CapturingRunner.context != null && CapturingRunner.context.isActive()) {
				CapturingRunner.context.close();
			}
		} finally {
			CapturingRunner.reset();
			System.clearProperty("spring.main.web-application-type");
		}
	}

	@Test
	void contextLoads() {
	}

	@Test
	void hasSpringBootApplicationAnnotation() {
		assertTrue(MavenApplication.class.isAnnotationPresent(SpringBootApplication.class));
	}

	@Test
	void mainDelegatesToSpringApplicationRun() throws Exception {
		String[] args = new String[] { "--spring.main.web-application-type=none" };

		MavenApplication.main(args);

		assertTrue(CapturingRunner.awaitStarted(), "ApplicationRunner did not execute in time");
		assertNotNull(CapturingRunner.context, "Context should be captured");
		assertTrue(CapturingRunner.context.isActive(), "Context should be active");
		assertNotNull(CapturingRunner.context.getBean(MavenApplication.class), "MavenApplication configuration should be present as a bean");
	}

	@Test
	void mainForwardsArgsUnchanged() throws Exception {
		String[] args = new String[] {
				"--alpha=1",
				"--beta",
				"positional",
				"--spring.main.web-application-type=none"
		};

		MavenApplication.main(args);

		assertTrue(CapturingRunner.awaitStarted(), "ApplicationRunner did not execute in time");
		ApplicationArguments received = CapturingRunner.lastArgs;
		assertNotNull(received, "ApplicationArguments should be captured");
		assertTrue(received.containsOption("alpha"));
		assertEquals(List.of("1"), received.getOptionValues("alpha"));

		assertTrue(received.containsOption("beta"));
		List<String> betaValues = received.getOptionValues("beta");
		assertNotNull(betaValues, "beta option values should not be null");
		assertTrue(betaValues.isEmpty(), "beta option should have no values");

		assertTrue(received.getNonOptionArgs().contains("positional"));
	}

	@Test
	void startsWithEmptyArguments() throws Exception {
		System.setProperty("spring.main.web-application-type", "none");

		MavenApplication.main(new String[0]);

		assertTrue(CapturingRunner.awaitStarted(), "Application did not start with empty arguments");
		assertNotNull(CapturingRunner.context);
		assertTrue(CapturingRunner.context.isActive());
	}

	@Test
	void startsWithNullArguments() throws Exception {
		System.setProperty("spring.main.web-application-type", "none");

		assertDoesNotThrow(() -> MavenApplication.main(null), "Main should tolerate null arguments");

		assertTrue(CapturingRunner.awaitStarted(), "Application did not start with null arguments");
		assertNotNull(CapturingRunner.context);
		assertTrue(CapturingRunner.context.isActive());
	}

	@Test
	void ignoresUnknownCommandLineOptions() throws Exception {
		String[] args = new String[] {
				"--spring.main.web-application-type=none",
				"--no-such-option=xyz"
		};

		MavenApplication.main(args);

		assertTrue(CapturingRunner.awaitStarted(), "ApplicationRunner did not execute in time");
		ApplicationArguments received = CapturingRunner.lastArgs;
		assertNotNull(received);
		assertTrue(received.containsOption("no-such-option"));
		assertEquals(List.of("xyz"), received.getOptionValues("no-such-option"));
		assertTrue(CapturingRunner.context.isActive());
	}

	@Component
	public static class CapturingRunner implements ApplicationRunner {
		private static volatile CountDownLatch latch = new CountDownLatch(1);
		static volatile ApplicationArguments lastArgs;
		static volatile ConfigurableApplicationContext context;

		public CapturingRunner(ApplicationContext applicationContext) {
			context = (ConfigurableApplicationContext) applicationContext;
		}

		@Override
		public void run(ApplicationArguments args) {
			lastArgs = args;
			latch.countDown();
		}

		static void reset() {
			lastArgs = null;
			context = null;
			latch = new CountDownLatch(1);
		}

		static boolean awaitStarted() throws InterruptedException {
			return latch.await(5, TimeUnit.SECONDS);
		}
	}

}
