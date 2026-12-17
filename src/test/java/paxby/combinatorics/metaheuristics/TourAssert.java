package paxby.combinatorics.metaheuristics;

import static org.junit.Assert.assertEquals;

import java.util.HashSet;
import java.util.Set;

import paxby.combinatorics.tsp.TSP;
import paxby.combinatorics.tsp.Tour;

final class TourAssert {

	private TourAssert() {
	}

	/**
	 * Asserts that the tour is a single cycle through every node and that its length matches its edges
	 */
	static void assertValidTour(TSP tsp, Tour tour) {
		Set<Integer> visited = new HashSet<Integer>();
		int length = 0;
		int current = 0;
		for (int i = 0; i < tsp.getSize(); i++) {
			visited.add(current);
			length += tsp.getDistanceMatrix()[current][tour.getNext(current)];
			current = tour.getNext(current);
		}
		assertEquals("tour returns to start", 0, current);
		assertEquals("tour visits every node", tsp.getSize(), visited.size());
		assertEquals("tour length", length, tour.getLength());
	}
}
