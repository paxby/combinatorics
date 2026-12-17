package paxby.combinatorics.metaheuristics;

import static org.assertj.core.api.Assertions.assertThat;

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

		assertThat(meta.solve(3)).isSameAs(optimal);
		assertThat(meta.getBestTour()).isSameAs(optimal);
		assertThat(meta.getIteration()).isEqualTo(3);
		assertThat(meta.postUpdates).isEqualTo(3);
		assertThat(listener.iterations).containsExactly(1, 2, 3);
		assertThat(listener.tours).containsExactly(crossing, optimal);
	}

	@Test
	public void testSolveContinuesFromCurrentIteration() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		meta.solve(2);
		meta.solve(5);
		assertThat(meta.getIteration()).isEqualTo(5);
		meta.solve(3);
		assertThat(meta.getIteration()).isEqualTo(5);
	}

	@Test
	public void testSolveWithStopCriterionStopsWithoutImprovement() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		assertThat(meta.solveWithStopCriterion(2, 0.01)).isSameAs(crossing);
		assertThat(meta.getIteration()).isEqualTo(3);
	}

	@Test
	public void testSolveWithStopCriterionContinuesWhileImproving() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing, crossing, optimal);
		assertThat(meta.solveWithStopCriterion(2, 0.01)).isSameAs(optimal);
		// iterations 3 and 4 improve on the best of two iterations earlier (48), iteration 5 does not (40)
		assertThat(meta.getIteration()).isEqualTo(5);
	}

	@Test
	public void testSetSeed() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		meta.setSeed(7);
		int first = meta.nextRandom();
		meta.setSeed(7);
		assertThat(meta.nextRandom()).isEqualTo(first);
	}

	@Test
	public void testGetters() {
		ScriptedMetaHeuristic meta = new ScriptedMetaHeuristic(square, crossing);
		RecordingListener listener = new RecordingListener();
		meta.addListener(listener);

		assertThat(meta.getTSP()).isSameAs(square);
		assertThat(meta.getIteration()).isEqualTo(0);
		assertThat(meta.getBestTour()).isNull();
		assertThat(meta.getEventListeners()).containsExactly(listener);
	}
}
