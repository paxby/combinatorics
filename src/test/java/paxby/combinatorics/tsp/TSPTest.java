package paxby.combinatorics.tsp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class TSPTest {

	private static final String tspLib = "tsplibx/";
	private static final double DELTA = 1e-9;
	
	Node n0, n1, n2;
	List<Node> nodes;
	
	@Before
	public void setUp() {
		n0 = new Node(0, 1,3);
		n1 = new Node(1, 1,4);
		n2 = new Node(2, 4,9);
		nodes = Arrays.asList(new Node[] { n0, n1, n2 });
	}
		
	@Test
	public void test_getDistanceMatrix() {
		int[][] arr = new int[][] { { 0, 1, 7 }, { 1, 0, 6 }, { 7, 6, 0 }};
		assertThat(TSP.getDistanceMatrix(nodes)).isEqualTo(arr);
	}

	@Test
	public void testConstructor() throws FileNotFoundException, UnsupportedFileException, InvalidFileException {
		
		File f = new File(tspLib);
		ArrayList<File> files = new ArrayList<File>(Arrays.asList(f.listFiles()));
		
		for (File file: files) {
			String fileName = file.getName();
			int size = Integer.parseInt(fileName.replaceAll("\\D",  ""));
			
			if (size < 100) {
				TSP tsp = new TSP(tspLib + fileName);
				assertThat(tsp.getSize()).as("size of instance " + fileName).isEqualTo(size);
			}
		}
	}
	
	@Test
	public void testGetNNTour() {

		nodes = new ArrayList<Node>();
		nodes.add(new Node(0, 0, 0));
		nodes.add(new Node(1, 0, 2));
		nodes.add(new Node(2, 0, 1));
		nodes.add(new Node(3, 0, 3));
		nodes.add(new Node(4, 0, 4));
		
		TSP tsp = new TSP(nodes);
		assertThat(tsp.getNNTour().getLength()).isEqualTo(8);
	}

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private String writeFile(String... lines) throws IOException {
		File file = folder.newFile();
		PrintWriter out = new PrintWriter(file);
		for (String line: lines) {
			out.println(line);
		}
		out.close();
		return file.getPath();
	}

	private static ThrowingCallable newTSP(final String fileName) {
		return new ThrowingCallable() {
			@Override
			public void call() throws Throwable {
				new TSP(fileName);
			}
		};
	}

	@Test
	public void testConstructorFromFile() throws IOException, UnsupportedFileException, InvalidFileException {
		String fileName = writeFile(
				"NAME : small",
				"COMMENT : three nodes",
				"TYPE : TSP",
				"DIMENSION : 3",
				"EDGE_WEIGHT_TYPE : EUC_2D",
				"NODE_COORD_SECTION",
				"1 1 3",
				"2 1 4",
				"3 4 9",
				"EOF");

		TSP tsp = new TSP(fileName);
		assertThat(tsp.getName()).isEqualTo("small");
		assertThat(tsp.getSize()).isEqualTo(3);
		assertThat(tsp.getNodes().get(2).getIndex()).isEqualTo(2);
		assertThat(tsp.getNodes().get(2).getX()).isCloseTo(4.0, within(DELTA));
		assertThat(tsp.getNodes().get(2).getY()).isCloseTo(9.0, within(DELTA));
		assertThat(tsp.getDistanceMatrix()).isEqualTo(TSP.getDistanceMatrix(nodes));
	}

	@Test
	public void testConstructorAcceptsAtt() throws IOException, UnsupportedFileException, InvalidFileException {
		String fileName = writeFile("TYPE : TSP", "DIMENSION : 2", "EDGE_WEIGHT_TYPE : ATT",
				"NODE_COORD_SECTION", "1 0 0", "2 3 4", "EOF");
		assertThat(new TSP(fileName).getSize()).isEqualTo(2);
	}

	@Test
	public void testConstructorFileNotFound() {
		assertThatThrownBy(newTSP(new File(folder.getRoot(), "missing.tsp").getPath()))
				.isInstanceOf(FileNotFoundException.class);
	}

	@Test
	public void testConstructorUnsupportedType() throws IOException {
		assertThatThrownBy(newTSP(writeFile("TYPE : ATSP")))
				.isInstanceOf(UnsupportedFileException.class)
				.hasMessageContaining("Type ATSP is not supported");
	}

	@Test
	public void testConstructorUnsupportedEdgeWeightType() throws IOException {
		assertThatThrownBy(newTSP(writeFile("TYPE : TSP", "EDGE_WEIGHT_TYPE : GEO")))
				.isInstanceOf(UnsupportedFileException.class)
				.hasMessageContaining("Edge weight type GEO is not supported");
	}

	@Test
	public void testConstructorFixedEdgesUnsupported() throws IOException {
		assertThatThrownBy(newTSP(writeFile("TYPE : TSP", "FIXED_EDGES_SECTION")))
				.isInstanceOf(UnsupportedFileException.class)
				.hasMessageContaining("FIXED_EDGES_SECTION is not supported");
	}

	@Test
	public void testConstructorUnknownKeyword() throws IOException {
		assertThatThrownBy(newTSP(writeFile("TYPE : TSP", "UNKNOWN : value")))
				.isInstanceOf(InvalidFileException.class);
	}

	@Test
	public void testConstructorUnparsableCoordinates() throws IOException {
		assertThatThrownBy(newTSP(writeFile("DIMENSION : 2", "NODE_COORD_SECTION", "1 0 0", "2 x y", "EOF")))
				.isInstanceOf(InvalidFileException.class);
	}

	@Test
	public void testConstructorNonSequentialIndices() throws IOException {
		assertThatThrownBy(newTSP(writeFile("DIMENSION : 2", "NODE_COORD_SECTION", "1 0 0", "3 1 1", "EOF")))
				.isInstanceOf(InvalidFileException.class)
				.hasMessageContaining("Node indices must be sequential starting from 1");
	}

	@Test
	public void testConstructorFromNodes() {
		TSP tsp = new TSP(nodes);
		assertThat(tsp.getName()).isNull();
		assertThat(tsp.getSize()).isEqualTo(3);
		assertThat(tsp.getNodes()).isSameAs(nodes);
		assertThat(tsp.getDistanceMatrix()).isEqualTo(TSP.getDistanceMatrix(nodes));
		assertThat(tsp.getNeighbours()).isEqualTo(new NearestNeighbourStrategy().getMap(nodes));
		assertThat(tsp.getMinX()).isCloseTo(1, within(DELTA));
		assertThat(tsp.getMinY()).isCloseTo(3, within(DELTA));
		assertThat(tsp.getMaxX()).isCloseTo(4, within(DELTA));
		assertThat(tsp.getMaxY()).isCloseTo(9, within(DELTA));
	}

	@Test
	public void testGetRange() {
		List<Node> list = Arrays.asList(new Node[] { new Node(0, 5, -1), new Node(1, -2, 7), new Node(2, 3, 2) });
		Range range = TSP.getRange(list);
		assertThat(range.getMinX()).isCloseTo(-2, within(DELTA));
		assertThat(range.getMinY()).isCloseTo(-1, within(DELTA));
		assertThat(range.getMaxX()).isCloseTo(5, within(DELTA));
		assertThat(range.getMaxY()).isCloseTo(7, within(DELTA));
	}

	@Test
	public void testSetNeighbours() {
		TSP tsp = new TSP(nodes);
		Map<Node, List<Node>> neighbours = new NearestNeighbourStrategy().getMap(nodes, 1);
		tsp.setNeighbours(neighbours);
		assertThat(tsp.getNeighbours()).isSameAs(neighbours);
	}

	@Test
	public void testGetNNTourVisitsEveryNode() {
		TSP tsp = new TSP(nodes);
		Tour tour = tsp.getNNTour();

		Set<Integer> visited = new HashSet<Integer>();
		int current = 0;
		for (int i = 0; i < nodes.size(); i++) {
			visited.add(current);
			current = tour.getNext(current);
		}
		assertThat(current).isEqualTo(0);
		assertThat(visited).hasSize(nodes.size());
	}

	@Test
	public void testGetHopkins() throws FileNotFoundException, UnsupportedFileException, InvalidFileException {
		TSP clustered = new TSP(tspLib + "clusters100.tsp");
		TSP random = new TSP(tspLib + "random100.tsp");
		clustered.setSeed(1);
		random.setSeed(1);

		double hClustered = clustered.getHopkins(20, 0.1);
		double hRandom = random.getHopkins(20, 0.1);

		assertThat(hClustered).isStrictlyBetween(0.0, 1.0);
		assertThat(hRandom).isStrictlyBetween(0.0, 1.0);
		assertThat(hClustered).as("clustered instance should have higher Hopkins statistic").isGreaterThan(hRandom);
	}

	@Test
	public void testSetSeedMakesHopkinsRepeatable() {
		List<Node> grid = new ArrayList<Node>();
		for (int i = 0; i < 20; i++) {
			grid.add(new Node(i, i % 5, i / 5));
		}
		TSP tsp = new TSP(grid);
		tsp.setSeed(42);
		double first = tsp.getHopkins(5, 0.5);
		tsp.setSeed(42);
		assertThat(tsp.getHopkins(5, 0.5)).isEqualTo(first);
	}
}
