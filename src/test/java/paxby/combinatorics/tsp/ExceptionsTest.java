package paxby.combinatorics.tsp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class ExceptionsTest {

	@Test
	public void testInvalidFileExceptionMessage() {
		assertThat(new InvalidFileException("bad file").getMessage()).isEqualTo("bad file");
	}

	@Test
	public void testUnsupportedFileExceptionMessage() {
		assertThat(new UnsupportedFileException("unsupported").getMessage()).isEqualTo("unsupported");
	}
}
