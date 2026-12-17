package paxby.combinatorics.tsp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.Test;

public class RangeTest {

	private static final double DELTA = 1e-9;

	@Test
	public void testConstructor() {
		Range range = new Range(1, 2, 3, 4);
		assertThat(range.getMinX()).isCloseTo(1, within(DELTA));
		assertThat(range.getMinY()).isCloseTo(2, within(DELTA));
		assertThat(range.getMaxX()).isCloseTo(3, within(DELTA));
		assertThat(range.getMaxY()).isCloseTo(4, within(DELTA));
	}

	@Test
	public void testSetters() {
		Range range = new Range(0, 0, 0, 0);
		range.setMinX(-1);
		range.setMinY(-2);
		range.setMaxX(5);
		range.setMaxY(6);
		assertThat(range.getMinX()).isCloseTo(-1, within(DELTA));
		assertThat(range.getMinY()).isCloseTo(-2, within(DELTA));
		assertThat(range.getMaxX()).isCloseTo(5, within(DELTA));
		assertThat(range.getMaxY()).isCloseTo(6, within(DELTA));
	}
}
