package paxby.combinatorics.tsp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.Test;

public class NodeTest {

	private static final double DELTA = 1e-9;

	@Test
	public void testGetters() {
		Node node = new Node(7, 1.5, -2.5);
		assertThat(node.getIndex()).isEqualTo(7);
		assertThat(node.getX()).isCloseTo(1.5, within(DELTA));
		assertThat(node.getY()).isCloseTo(-2.5, within(DELTA));
	}

	@Test
	public void testDistTo() {
		Node a = new Node(0, 0, 0);
		Node b = new Node(1, 3, 4);
		assertThat(a.distTo(b)).isCloseTo(5.0, within(DELTA));
		assertThat(b.distTo(a)).isCloseTo(5.0, within(DELTA));
		assertThat(a.distTo(a)).isCloseTo(0.0, within(DELTA));
	}

	@Test
	public void testDistToNint() {
		Node a = new Node(0, 0, 0);
		assertThat(a.distToNint(new Node(1, 3, 4))).isEqualTo(5);
		assertThat(a.distToNint(new Node(1, 1, 1))).isEqualTo(1); // 1.414 rounds down
		assertThat(a.distToNint(new Node(1, 1.5, 0))).isEqualTo(2); // 1.5 rounds up
		assertThat(a.distToNint(a)).isEqualTo(0);
	}

	@Test
	public void testToString() {
		assertThat(new Node(42, 1, 2).toString()).isEqualTo("42");
	}
}
