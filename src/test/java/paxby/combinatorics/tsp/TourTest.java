package paxby.combinatorics.tsp;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class TourTest {

	TSP tsp;
	List<Node> nodes;
	
	@Before
	public void setUp() {

		nodes = new ArrayList<Node>();
		nodes.add(new Node(0, 0, 0));
		nodes.add(new Node(1, 0, 1));
		nodes.add(new Node(2, 0, 2));
		nodes.add(new Node(3, 0, 3));
		nodes.add(new Node(4, 0, 4));

		tsp = mock(TSP.class);
		when(tsp.getNodes()).thenReturn(nodes);
		when(tsp.getDistanceMatrix()).thenReturn(TSP.getDistanceMatrix(nodes));
	}
	
	@Test
	public void test() {

		Tour tour = new Tour(tsp, Arrays.asList(new Node[] { 
				nodes.get(0),
				nodes.get(2),
				nodes.get(3),
				nodes.get(1),
				nodes.get(4)
				}));
	
		assertEquals(nodes.get(2), tour.getNextNode(0));
		assertEquals(nodes.get(4), tour.getNextNode(1));
		assertEquals(nodes.get(3), tour.getNextNode(2));
		assertEquals(nodes.get(1), tour.getNextNode(3));
		assertEquals(nodes.get(0), tour.getNextNode(4));
		assertEquals(12, tour.getLength());
	
		tour = new Tour(tsp, Arrays.asList(new Node[] { 
				nodes.get(0),
				nodes.get(1),
				nodes.get(2),
				nodes.get(3),
				nodes.get(4)
				}));
		assertEquals(8, tour.getLength());
	
		tour = new Tour(tsp, Arrays.asList(new Node[] { 
				nodes.get(0),
				nodes.get(2),
				nodes.get(1),
				nodes.get(3),
				nodes.get(4)
				}));
		assertEquals(10, tour.getLength());
		
	}


	private Tour squareTour(TSP square, int... order) {
		List<Node> walk = new ArrayList<Node>();
		for (int i: order) {
			walk.add(square.getNodes().get(i));
		}
		return new Tour(square, walk);
	}

	private TSP square() {
		List<Node> corners = new ArrayList<Node>();
		corners.add(new Node(0, 0, 0));
		corners.add(new Node(1, 0, 10));
		corners.add(new Node(2, 10, 10));
		corners.add(new Node(3, 10, 0));
		return new TSP(corners);
	}

	@Test
	public void testGetNext() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 2, 1, 3);
		assertEquals(2, tour.getNext(0));
		assertEquals(1, tour.getNext(2));
		assertEquals(3, tour.getNext(1));
		assertEquals(0, tour.getNext(3));
	}

	@Test
	public void testGetNextNodeByNode() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 2, 1, 3);
		List<Node> corners = square.getNodes();
		assertSame(corners.get(2), tour.getNextNode(corners.get(0)));
		assertSame(corners.get(0), tour.getNextNode(corners.get(3)));
	}

	@Test
	public void testToString() {
		Tour tour = squareTour(square(), 0, 2, 1, 3);
		assertEquals("0 2 1 3 \n", tour.toString());
	}

	@Test
	public void testTwoOptRemovesCrossing() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 2, 1, 3);
		assertEquals(48, tour.getLength()); // 14 + 10 + 14 + 10

		tour.twoOpt(square.getNeighbours());

		assertEquals(40, tour.getLength());
		Set<Integer> visited = new HashSet<Integer>();
		int current = 0;
		for (int i = 0; i < 4; i++) {
			visited.add(current);
			assertEquals(10, square.getDistanceMatrix()[current][tour.getNext(current)]);
			current = tour.getNext(current);
		}
		assertEquals(0, current);
		assertEquals(4, visited.size());
	}

	@Test
	public void testTwoOptKeepsOptimalTour() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 1, 2, 3);
		tour.twoOpt(square.getNeighbours());
		assertEquals(40, tour.getLength());
		assertEquals("0 1 2 3 \n", tour.toString());
	}
}
