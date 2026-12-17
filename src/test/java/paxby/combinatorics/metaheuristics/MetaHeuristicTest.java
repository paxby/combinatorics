package paxby.combinatorics.metaheuristics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import paxby.combinatorics.tsp.Node;
import paxby.combinatorics.tsp.TSP;
import paxby.combinatorics.tsp.Tour;

public class MetaHeuristicTest {

	/**
	 * Returns a scripted sequence of tours, repeating the last one when the script runs out
	 */
	private static class ScriptedMetaHeuristic extends MetaHeuristic {

		private final LinkedList<Tour> script;
		private Tour last;
		int postUpdates;

		ScriptedMetaHeuristic(TSP tsp, Tour... tours) {
			super(tsp);
			script = new LinkedList<Tour>(Arrays.asList(tours));
		}

		@Override
		protected Tour nextIteration() {
			if (!script.isEmpty()) {
				last = script.removeFirst();
			}
			return last;
		}

		@Override
		protected void nextIterationPostUpdate() {
			postUpdates++;
		}

		int nextRandom() {
			return ran.nextInt();
		}
	}

	private static class RecordingListener implements MetaHeuristicEventListener {

		final List<Integer> iterations = new ArrayList<Integer>();
		final List<Tour> tours = new ArrayList<Tour>();

		@Override
		public void newIteration(int i) {
			iterations.add(i);
		}

		@Override
		public void newTour(Tour tour) {
			tours.add(tour);
		}
	}

	TSP square;
	Tour crossing; // length 48
	Tour optimal; // length 40

	@Before
	public void setUp() {
		List<Node> corners = new ArrayList<Node>();
		corners.add(new Node(0, 0, 0));
		corners.add(new Node(1, 0, 10));
		corners.add(new Node(2, 10, 10));
		corners.add(new Node(3, 10, 0));
		square = new TSP(corners);
		crossing = new Tour(square, Arrays.asList(corners.get(0), corners.get(2), corners.get(1), corners.get(3)));
		optimal = new Tour(square, corners);
	}

	@Test
	public void testSolveKeepsBestTourAndNotifiesListeners() {
		Tour worse = new Tour(square, Arrays.asList(square.getNodes().get(0), square.getNodes().get(2),
				square.getNodes().get(1), square.getNodes().get(3)));
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing, optimal, worse);
		RecordingListener listener = new RecordingListener();
		meta.addListener(listener);

		assertSame(optimal, meta.solve(3));
		assertSame(optimal, meta.getBestTour());
		assertEquals(3, meta.getIteration());
		assertEquals(3, meta.postUpdates);
		assertEquals(Arrays.asList(1, 2, 3), listener.iterations);
		assertEquals(Arrays.asList(crossing, optimal), listener.tours);
	}

	@Test
	public void testSolveContinuesFromCurrentIteration() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		meta.solve(2);
		meta.solve(5);
		assertEquals(5, meta.getIteration());
		meta.solve(3);
		assertEquals(5, meta.getIteration());
	}

	@Test
	public void testSolveWithStopCriterionStopsWithoutImprovement() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		assertSame(crossing, meta.solveWithStopCriterion(2, 0.01));
		assertEquals(3, meta.getIteration());
	}

	@Test
	public void testSolveWithStopCriterionContinuesWhileImproving() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing, crossing, optimal);
		assertSame(optimal, meta.solveWithStopCriterion(2, 0.01));
		// iterations 3 and 4 improve on the best of two iterations earlier (48), iteration 5 does not (40)
		assertEquals(5, meta.getIteration());
	}

	@Test
	public void testSetSeed() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		meta.setSeed(7);
		int first = meta.nextRandom();
		meta.setSeed(7);
		assertEquals(first, meta.nextRandom());
	}

	@Test
	public void testGetters() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		RecordingListener listener = new RecordingListener();
		meta.addListener(listener);

		assertSame(square, meta.getTSP());
		assertEquals(0, meta.getIteration());
		assertEquals(null, meta.getBestTour());
		assertEquals(Arrays.asList(listener), meta.getEventListeners());
	}
}
