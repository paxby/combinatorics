package paxby.combinatorics.metaheuristics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.Test;

import paxby.combinatorics.tsp.NearestNeighbourStrategy;
import paxby.combinatorics.tsp.NeighbourStrategy;
import paxby.combinatorics.tsp.QNearestNeighbourStrategy;

public class ASConfigTest {

	private static final double DELTA = 1e-9;

	@Test
	public void testDefaults() {
		ASConfig config = new ASConfig();
		assertThat(config.getAlpha()).isEqualTo(1);
		assertThat(config.getBeta()).isEqualTo(2);
		assertThat(config.getM()).isEqualTo(25);
		assertThat(config.getRho()).isCloseTo(0.2, within(DELTA));
		assertThat(config.getConstructStrategy()).isInstanceOf(NearestNeighbourStrategy.class);
		assertThat(config.getLocalStrategy()).isInstanceOf(NearestNeighbourStrategy.class);
		assertThat(config.getConstructNeighbours()).isEqualTo(20);
		assertThat(config.getLocalNeighbours()).isEqualTo(25);
	}

	@Test
	public void testSetters() {
		ASConfig config = new ASConfig();
		NeighbourStrategy qnn = new QNearestNeighbourStrategy();

		config.setAlpha(3);
		config.setBeta(4);
		config.setM(10);
		config.setRho(0.5);
		config.setConstructStrategy(qnn);
		config.setLocalStrategy(null);
		config.setConstructNeighbours(8);
		config.setLocalNeighbours(12);

		assertThat(config.getAlpha()).isEqualTo(3);
		assertThat(config.getBeta()).isEqualTo(4);
		assertThat(config.getM()).isEqualTo(10);
		assertThat(config.getRho()).isCloseTo(0.5, within(DELTA));
		assertThat(config.getConstructStrategy()).isSameAs(qnn);
		assertThat(config.getLocalStrategy()).isNull();
		assertThat(config.getConstructNeighbours()).isEqualTo(8);
		assertThat(config.getLocalNeighbours()).isEqualTo(12);
	}
}
