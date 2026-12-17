package paxby.combinatorics.metaheuristics;

import java.io.FileNotFoundException;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import paxby.combinatorics.tsp.InvalidFileException;
import paxby.combinatorics.tsp.TSP;
import paxby.combinatorics.tsp.Tour;
import paxby.combinatorics.tsp.UnsupportedFileException;

public class ASTest {

	TSP randomTsp;
	ASConfig asConfig;
	
	@Before
	public void Setup() throws FileNotFoundException, UnsupportedFileException, InvalidFileException {
		randomTsp = new TSP("tsplibx/random300.tsp");
		asConfig = new ASConfig();
	}

	@Test
	public void test_TourLength() {
		
		MetaHeuristic meta = new AS(randomTsp, asConfig);
		meta.setSeed(12345);
		assertEquals(13241, meta.solve(3).getLength());
	}


	@Test
	public void test_SolveReturnsValidTour() {

		MetaHeuristic meta = new AS(randomTsp, asConfig);
		meta.setSeed(1);
		TourAssert.assertValidTour(randomTsp, meta.solve(2));
	}

	@Test
	public void test_SameSeedSameResult() {

		MetaHeuristic first = new AS(randomTsp, asConfig);
		first.setSeed(99);
		MetaHeuristic second = new AS(randomTsp, asConfig);
		second.setSeed(99);
		assertEquals(first.solve(2).getLength(), second.solve(2).getLength());
	}

	@Test
	public void test_WithoutLocalSearch() {

		asConfig.setLocalStrategy(null);
		AS meta = new AS(randomTsp, asConfig);
		meta.setSeed(12345);
		Tour tour = meta.solve(2);
		TourAssert.assertValidTour(randomTsp, tour);
		assertFalse(meta.localSearch);
	}

	@Test
	public void test_BranchingFactor() {

		AS meta = new AS(randomTsp, asConfig);
		assertEquals("all trails are equal before solving", 0.0, meta.getBranchingFactor(), 0.0);

		meta.setSeed(12345);
		meta.solve(3);
		double branchingFactor = meta.getBranchingFactor();
		assertTrue(branchingFactor > 0);
		assertTrue(branchingFactor <= asConfig.getConstructNeighbours() / 2.0);
	}
}
