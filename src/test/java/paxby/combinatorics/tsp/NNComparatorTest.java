package paxby.combinatorics.tsp;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class NNComparatorTest {

	private final Node ref = new Node(0, 0, 0);
	private final Node near = new Node(1, 1, 0);
	private final Node far = new Node(2, 10, 0);
	private final Node alsoFar = new Node(3, 0, 10);

	@Test
	public void testCompare() {
		NNComparator comparator = new NNComparator(ref);
		assertEquals(-1, comparator.compare(near, far));
		assertEquals(1, comparator.compare(far, near));
		assertEquals(0, comparator.compare(far, alsoFar));
	}

	@Test
	public void testSortsByDistanceFromReference() {
		List<Node> list = new ArrayList<Node>(Arrays.asList(far, near));
		Collections.sort(list, new NNComparator(ref));
		assertEquals(Arrays.asList(near, far), list);
	}
}
