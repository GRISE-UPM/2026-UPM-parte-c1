package es.upm.grise.file;

import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileTest {

	@Test
	public void smokeTest() {}

	@Test
	public void propertyContentIsStoredAndConvertsToUtf16() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("A=1".toCharArray());

		byte[] bytes = {0, 65, 0, 61, 0, 49};
		assertEquals(FileUtils.calculateCRC32(bytes), file.getCRC32());
	}

	@Test
	public void imageContentUsesLowByteOnly() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[]{65, 0xFF});

		byte[] bytes = {65, (byte) 0xFF};
		assertEquals(FileUtils.calculateCRC32(bytes), file.getCRC32());
	}

	@Test
	public void nullAndInvalidPropertyContentAreRejected() {
		File file = new File(FileType.PROPERTY, null);
		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
		assertThrows(InvalidContentException.class, () -> file.addProperty("invalid".toCharArray()));
	}

	@Test
	public void wrongTypesAndEncodingAreRejected() {
		assertThrows(WrongFileTypeException.class,
				() -> new File(FileType.IMAGE, null).addProperty("A=1".toCharArray()));
		assertThrows(WrongFileTypeException.class,
				() -> new File(FileType.PROPERTY, null).addImageBytes(new char[]{1}));
		assertThrows(WrongEncodingException.class,
				() -> new File(FileType.IMAGE, null).addImageBytes(new char[]{256}));
	}

}
