package paxby.combinatorics.tsp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RangeTest {

	private static final double DELTA = 1e-9;

	@Test
	public void testConstructor() {
		Range range = new Range(1, 2, 3, 4);
		assertEquals(1, range.getMinX(), DELTA);
		assertEquals(2, range.getMinY(), DELTA);
		assertEquals(3, range.getMaxX(), DELTA);
		assertEquals(4, range.getMaxY(), DELTA);
	}

	@Test
	public void testSetters() {
		Range range = new Range(0, 0, 0, 0);
		range.setMinX(-1);
		range.setMinY(-2);
		range.setMaxX(5);
		range.setMaxY(6);
		assertEquals(-1, range.getMinX(), DELTA);
		assertEquals(-2, range.getMinY(), DELTA);
		assertEquals(5, range.getMaxX(), DELTA);
		assertEquals(6, range.getMaxY(), DELTA);
	}
}
