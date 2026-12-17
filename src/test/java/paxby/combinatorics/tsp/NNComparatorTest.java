package paxby.combinatorics.tsp;

import static org.assertj.core.api.Assertions.assertThat;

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
		assertThat(comparator.compare(near, far)).isEqualTo(-1);
		assertThat(comparator.compare(far, near)).isEqualTo(1);
		assertThat(comparator.compare(far, alsoFar)).isEqualTo(0);
	}

	@Test
	public void testSortsByDistanceFromReference() {
		List<Node> list = new ArrayList<Node>(Arrays.asList(far, near));
		Collections.sort(list, new NNComparator(ref));
		assertThat(list).containsExactly(near, far);
	}
}
