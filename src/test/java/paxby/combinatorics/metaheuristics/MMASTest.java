package paxby.combinatorics.metaheuristics;

import java.io.FileNotFoundException;

import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

import paxby.combinatorics.tsp.InvalidFileException;
import paxby.combinatorics.tsp.QNearestNeighbourStrategy;
import paxby.combinatorics.tsp.TSP;
import paxby.combinatorics.tsp.Tour;
import paxby.combinatorics.tsp.UnsupportedFileException;

public class MMASTest {

	TSP randomTsp;
	ASConfig asConfigNN;
	ASConfig asConfigQNN;
	
	@Before
	public void Setup() throws FileNotFoundException, UnsupportedFileException, InvalidFileException {
		randomTsp = new TSP("tsplibx/random300.tsp");
		asConfigNN = new ASConfig();
		asConfigQNN = new ASConfig();
		asConfigQNN.setConstructStrategy(new QNearestNeighbourStrategy());
	}

	@Test
	public void test_TourLength_NN() {
		
		MetaHeuristic meta = new MMAS(randomTsp, asConfigNN);
		meta.setSeed(12345);
		assertThat(meta.solve(3).getLength()).isEqualTo(13607);
	}

	@Test
	public void test_TourLength_QNN() {
		
		MetaHeuristic meta = new MMAS(randomTsp, asConfigQNN);
		meta.setSeed(12345);
		assertThat(meta.solve(10).getLength()).isEqualTo(13399);
	}
	

	@Test
	public void test_SolveReturnsValidTour() {

		MetaHeuristic meta = new MMAS(randomTsp, asConfigNN);
		meta.setSeed(1);
		TourAssert.assertValidTour(randomTsp, meta.solve(2));
	}

	@Test
	public void test_WithoutLocalSearch() {

		asConfigNN.setLocalStrategy(null);
		MetaHeuristic meta = new MMAS(randomTsp, asConfigNN);
		meta.setSeed(12345);
		TourAssert.assertValidTour(randomTsp, meta.solve(5));
	}

	@Test
	public void test_SolveWithStopCriterion() {

		MetaHeuristic meta = new MMAS(randomTsp, asConfigNN);
		meta.setSeed(12345);
		Tour tour = meta.solveWithStopCriterion(5, 0.01);
		TourAssert.assertValidTour(randomTsp, tour);
		assertThat(meta.getIteration()).isGreaterThan(5);
	}

	@Test
	public void test_TrailsStayWithinLimits() {

		MMAS meta = new MMAS(randomTsp, asConfigNN);
		meta.setSeed(12345);
		Tour best = meta.solve(10);

		double tauMax = 1.0 / asConfigNN.getRho() / best.getLength();
		double tauMin = tauMax / 2 / randomTsp.getSize(); // with local search
		double eps = 1e-12;

		for (int i = 0; i < randomTsp.getSize(); i++) {
			for (int j = 0; j < randomTsp.getSize(); j++) {
				if (i != j) {
					assertThat(meta.tau[i][j]).as("tau[" + i + "][" + j + "]").isBetween(tauMin - eps, tauMax + eps);
				}
			}
		}
	}
}
