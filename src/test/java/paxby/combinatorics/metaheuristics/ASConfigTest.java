package paxby.combinatorics.metaheuristics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import paxby.combinatorics.tsp.NearestNeighbourStrategy;
import paxby.combinatorics.tsp.NeighbourStrategy;
import paxby.combinatorics.tsp.QNearestNeighbourStrategy;

public class ASConfigTest {

	private static final double DELTA = 1e-9;

	@Test
	public void testDefaults() {
		ASConfig config = new ASConfig();
		assertEquals(1, config.getAlpha());
		assertEquals(2, config.getBeta());
		assertEquals(25, config.getM());
		assertEquals(0.2, config.getRho(), DELTA);
		assertTrue(config.getConstructStrategy() instanceof NearestNeighbourStrategy);
		assertTrue(config.getLocalStrategy() instanceof NearestNeighbourStrategy);
		assertEquals(20, config.getConstructNeighbours());
		assertEquals(25, config.getLocalNeighbours());
	}

	@Test
	public void testSetters() {
		ASConfig config = new ASConfig();
		NeighbourStrategy qnn = new QNearestNeighbourStrategy();

		config.setAlpha(3);
		config.setBeta(4);
		config.setM(10);
		config.setRho(0.5);
		config.setConstructStrategy(qnn);
		config.setLocalStrategy(null);
		config.setConstructNeighbours(8);
		config.setLocalNeighbours(12);

		assertEquals(3, config.getAlpha());
		assertEquals(4, config.getBeta());
		assertEquals(10, config.getM());
		assertEquals(0.5, config.getRho(), DELTA);
		assertSame(qnn, config.getConstructStrategy());
		assertNull(config.getLocalStrategy());
		assertEquals(8, config.getConstructNeighbours());
		assertEquals(12, config.getLocalNeighbours());
	}
}
