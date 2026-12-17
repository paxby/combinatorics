package paxby.combinatorics.tsp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ExceptionsTest {

	@Test
	public void testInvalidFileExceptionMessage() {
		assertEquals("bad file", new InvalidFileException("bad file").getMessage());
	}

	@Test
	public void testUnsupportedFileExceptionMessage() {
		assertEquals("unsupported", new UnsupportedFileException("unsupported").getMessage());
	}
}
