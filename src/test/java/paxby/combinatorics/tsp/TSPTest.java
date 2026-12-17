package paxby.combinatorics.tsp;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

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

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.rules.TemporaryFolder;

public class TSPTest {

	private static final String tspLib = "tsplibx/";
	private static final double DELTA = 1e-9;
	
	Node n0, n1, n2;
	List<Node> nodes;
	
	@Rule
	public ExpectedException thrown = ExpectedException.none();
	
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
		assertArrayEquals(arr, TSP.getDistanceMatrix(nodes));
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
				assertEquals("size of instance " + fileName, size, tsp.getSize());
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
		assertEquals(8, tsp.getNNTour().getLength());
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
		assertEquals("small", tsp.getName());
		assertEquals(3, tsp.getSize());
		assertEquals(2, tsp.getNodes().get(2).getIndex());
		assertEquals(4.0, tsp.getNodes().get(2).getX(), DELTA);
		assertEquals(9.0, tsp.getNodes().get(2).getY(), DELTA);
		assertArrayEquals(TSP.getDistanceMatrix(nodes), tsp.getDistanceMatrix());
	}

	@Test
	public void testConstructorAcceptsAtt() throws IOException, UnsupportedFileException, InvalidFileException {
		String fileName = writeFile("TYPE : TSP", "DIMENSION : 2", "EDGE_WEIGHT_TYPE : ATT",
				"NODE_COORD_SECTION", "1 0 0", "2 3 4", "EOF");
		assertEquals(2, new TSP(fileName).getSize());
	}

	@Test
	public void testConstructorFileNotFound() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(FileNotFoundException.class);
		new TSP(new File(folder.getRoot(), "missing.tsp").getPath());
	}

	@Test
	public void testConstructorUnsupportedType() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(UnsupportedFileException.class);
		thrown.expectMessage("Type ATSP is not supported");
		new TSP(writeFile("TYPE : ATSP"));
	}

	@Test
	public void testConstructorUnsupportedEdgeWeightType() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(UnsupportedFileException.class);
		thrown.expectMessage("Edge weight type GEO is not supported");
		new TSP(writeFile("TYPE : TSP", "EDGE_WEIGHT_TYPE : GEO"));
	}

	@Test
	public void testConstructorFixedEdgesUnsupported() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(UnsupportedFileException.class);
		thrown.expectMessage("FIXED_EDGES_SECTION is not supported");
		new TSP(writeFile("TYPE : TSP", "FIXED_EDGES_SECTION"));
	}

	@Test
	public void testConstructorUnknownKeyword() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(InvalidFileException.class);
		new TSP(writeFile("TYPE : TSP", "UNKNOWN : value"));
	}

	@Test
	public void testConstructorUnparsableCoordinates() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(InvalidFileException.class);
		new TSP(writeFile("DIMENSION : 2", "NODE_COORD_SECTION", "1 0 0", "2 x y", "EOF"));
	}

	@Test
	public void testConstructorNonSequentialIndices() throws IOException, UnsupportedFileException, InvalidFileException {
		thrown.expect(InvalidFileException.class);
		thrown.expectMessage("Node indices must be sequential starting from 1");
		new TSP(writeFile("DIMENSION : 2", "NODE_COORD_SECTION", "1 0 0", "3 1 1", "EOF"));
	}

	@Test
	public void testConstructorFromNodes() {
		TSP tsp = new TSP(nodes);
		assertNull(tsp.getName());
		assertEquals(3, tsp.getSize());
		assertSame(nodes, tsp.getNodes());
		assertArrayEquals(TSP.getDistanceMatrix(nodes), tsp.getDistanceMatrix());
		assertEquals(new NearestNeighbourStrategy().getMap(nodes), tsp.getNeighbours());
		assertEquals(1, tsp.getMinX(), DELTA);
		assertEquals(3, tsp.getMinY(), DELTA);
		assertEquals(4, tsp.getMaxX(), DELTA);
		assertEquals(9, tsp.getMaxY(), DELTA);
	}

	@Test
	public void testGetRange() {
		List<Node> list = Arrays.asList(new Node[] { new Node(0, 5, -1), new Node(1, -2, 7), new Node(2, 3, 2) });
		Range range = TSP.getRange(list);
		assertEquals(-2, range.getMinX(), DELTA);
		assertEquals(-1, range.getMinY(), DELTA);
		assertEquals(5, range.getMaxX(), DELTA);
		assertEquals(7, range.getMaxY(), DELTA);
	}

	@Test
	public void testSetNeighbours() {
		TSP tsp = new TSP(nodes);
		Map<Node, List<Node>> neighbours = new NearestNeighbourStrategy().getMap(nodes, 1);
		tsp.setNeighbours(neighbours);
		assertSame(neighbours, tsp.getNeighbours());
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
		assertEquals(0, current);
		assertEquals(nodes.size(), visited.size());
	}

	@Test
	public void testGetHopkins() throws FileNotFoundException, UnsupportedFileException, InvalidFileException {
		TSP clustered = new TSP(tspLib + "clusters100.tsp");
		TSP random = new TSP(tspLib + "random100.tsp");
		clustered.setSeed(1);
		random.setSeed(1);

		double hClustered = clustered.getHopkins(20, 0.1);
		double hRandom = random.getHopkins(20, 0.1);

		assertTrue(hClustered > 0 && hClustered < 1);
		assertTrue(hRandom > 0 && hRandom < 1);
		assertTrue("clustered instance should have higher Hopkins statistic", hClustered > hRandom);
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
		assertEquals(first, tsp.getHopkins(5, 0.5), 0.0);
	}
}
