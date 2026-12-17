package paxby.combinatorics.tsp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class NodeTest {

	private static final double DELTA = 1e-9;

	@Test
	public void testGetters() {
		Node node = new Node(7, 1.5, -2.5);
		assertEquals(7, node.getIndex());
		assertEquals(1.5, node.getX(), DELTA);
		assertEquals(-2.5, node.getY(), DELTA);
	}

	@Test
	public void testDistTo() {
		Node a = new Node(0, 0, 0);
		Node b = new Node(1, 3, 4);
		assertEquals(5.0, a.distTo(b), DELTA);
		assertEquals(5.0, b.distTo(a), DELTA);
		assertEquals(0.0, a.distTo(a), DELTA);
	}

	@Test
	public void testDistToNint() {
		Node a = new Node(0, 0, 0);
		assertEquals(5, a.distToNint(new Node(1, 3, 4)));
		assertEquals(1, a.distToNint(new Node(1, 1, 1))); // 1.414 rounds down
		assertEquals(2, a.distToNint(new Node(1, 1.5, 0))); // 1.5 rounds up
		assertEquals(0, a.distToNint(a));
	}

	@Test
	public void testToString() {
		assertEquals("42", new Node(42, 1, 2).toString());
	}
}
