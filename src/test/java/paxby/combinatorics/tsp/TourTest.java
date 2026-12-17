package paxby.combinatorics.tsp;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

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

		tsp = new TSP(nodes);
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
	
		assertThat(tour.getNextNode(0)).isEqualTo(nodes.get(2));
		assertThat(tour.getNextNode(1)).isEqualTo(nodes.get(4));
		assertThat(tour.getNextNode(2)).isEqualTo(nodes.get(3));
		assertThat(tour.getNextNode(3)).isEqualTo(nodes.get(1));
		assertThat(tour.getNextNode(4)).isEqualTo(nodes.get(0));
		assertThat(tour.getLength()).isEqualTo(12);
	
		tour = new Tour(tsp, Arrays.asList(new Node[] { 
				nodes.get(0),
				nodes.get(1),
				nodes.get(2),
				nodes.get(3),
				nodes.get(4)
				}));
		assertThat(tour.getLength()).isEqualTo(8);
	
		tour = new Tour(tsp, Arrays.asList(new Node[] { 
				nodes.get(0),
				nodes.get(2),
				nodes.get(1),
				nodes.get(3),
				nodes.get(4)
				}));
		assertThat(tour.getLength()).isEqualTo(10);
		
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
		assertThat(tour.getNext(0)).isEqualTo(2);
		assertThat(tour.getNext(2)).isEqualTo(1);
		assertThat(tour.getNext(1)).isEqualTo(3);
		assertThat(tour.getNext(3)).isEqualTo(0);
	}

	@Test
	public void testGetNextNodeByNode() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 2, 1, 3);
		List<Node> corners = square.getNodes();
		assertThat(tour.getNextNode(corners.get(0))).isSameAs(corners.get(2));
		assertThat(tour.getNextNode(corners.get(3))).isSameAs(corners.get(0));
	}

	@Test
	public void testToString() {
		Tour tour = squareTour(square(), 0, 2, 1, 3);
		assertThat(tour.toString()).isEqualTo("0 2 1 3 \n");
	}

	@Test
	public void testTwoOptRemovesCrossing() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 2, 1, 3);
		assertThat(tour.getLength()).isEqualTo(48); // 14 + 10 + 14 + 10

		tour.twoOpt(square.getNeighbours());

		assertThat(tour.getLength()).isEqualTo(40);
		Set<Integer> visited = new HashSet<Integer>();
		int current = 0;
		for (int i = 0; i < 4; i++) {
			visited.add(current);
			assertThat(square.getDistanceMatrix()[current][tour.getNext(current)]).isEqualTo(10);
			current = tour.getNext(current);
		}
		assertThat(current).isEqualTo(0);
		assertThat(visited).hasSize(4);
	}

	@Test
	public void testTwoOptKeepsOptimalTour() {
		TSP square = square();
		Tour tour = squareTour(square, 0, 1, 2, 3);
		tour.twoOpt(square.getNeighbours());
		assertThat(tour.getLength()).isEqualTo(40);
		assertThat(tour.toString()).isEqualTo("0 1 2 3 \n");
	}
}
