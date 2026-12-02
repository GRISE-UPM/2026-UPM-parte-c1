
package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

    private Location location;

    @BeforeEach
    void setUp() {
        // Utilizamos Mockito para crear un objeto simulado de Location
        location = mock(Location.class);
    }

    // ------------------------------------------
    // TEST DEL CONSTRUCTOR
    // ------------------------------------------

    @Test
    void constructorInitializesFields() {
        File file = new File(FileType.PROPERTY, location);

        assertNotNull(file.getContent());
        assertEquals(0, file.getContent().size());
        assertEquals(FileType.PROPERTY, file.getType());
        assertSame(location, file.getLocation());
    }

    // ------------------------------------------
    // TEST DEL METODO addProperty()
    // ------------------------------------------

    @Test
    void addPropertyAppendsContent() throws Exception {
        File file = new File(FileType.PROPERTY, location);

        file.addProperty("DATE=20250919".toCharArray());
        file.addProperty("NAME=example".toCharArray());

        assertEquals(
            Arrays.asList(
                'D', 'A', 'T', 'E', '=', '2', '0',
                '2', '5', '0', '9', '1', '9',
                'N', 'A', 'M', 'E', '=', 'e',
                'x', 'a', 'm', 'p', 'l', 'e'
            ),
            file.getContent()
        );
    }

    @Test
    void addPropertyRejectsNullContent() {
        File file = new File(FileType.PROPERTY, location);

        assertThrows(
            InvalidContentException.class,
            () -> file.addProperty(null)
        );

        assertEquals(0, file.getContent().size());
    }

    @Test
    void addPropertyRejectsImageFile() {
        File file = new File(FileType.IMAGE, location);

        assertThrows(
            WrongFileTypeException.class,
            () -> file.addProperty("DATE=20250919".toCharArray())
        );

        assertEquals(0, file.getContent().size());
    }

    @Test
    void addPropertyRejectsInvalidFormat() {
        File file = new File(FileType.PROPERTY, location);

        assertThrows(
            InvalidContentException.class,
            () -> file.addProperty("DATE20250919".toCharArray())
        );

        assertEquals(0, file.getContent().size());
    }

    @Test
    void addPropertyRejectsEmptyContent() {
        File file = new File(FileType.PROPERTY, location);

        assertThrows(
            InvalidContentException.class,
            () -> file.addProperty(new char[0])
        );

        assertEquals(0, file.getContent().size());
    }

    // ------------------------------------------
    // TEST DEL METODO addImageBytes()
    // ------------------------------------------

    @Test
    void addImageBytesAppendsContent() throws Exception {
        File file = new File(FileType.IMAGE, location);

        file.addImageBytes(new char[] { 0, 127 });
        file.addImageBytes(new char[] { 255 });

        assertEquals(
            Arrays.asList((char) 0, (char) 127, (char) 255),
            file.getContent()
        );
    }

    @Test
    void addImageBytesRejectsNullContent() {
        File file = new File(FileType.IMAGE, location);

        assertThrows(
            InvalidContentException.class,
            () -> file.addImageBytes(null)
        );

        assertEquals(0, file.getContent().size());
    }

    @Test
    void addImageBytesRejectsPropertyFile() {
        File file = new File(FileType.PROPERTY, location);

        assertThrows(
            WrongFileTypeException.class,
            () -> file.addImageBytes(new char[] { 0, 127, 255 })
        );

        assertEquals(0, file.getContent().size());
    }

    @Test
    void addImageBytesRejectsCharactersGreaterThan255() {
        File file = new File(FileType.IMAGE, location);

        assertThrows(
            WrongEncodingException.class,
            () -> file.addImageBytes(new char[] { 10, 256 })
        );

        assertEquals(0, file.getContent().size());
    }

    @Test
    void addImageBytesAcceptsMaximumValidByte() throws Exception {
        File file = new File(FileType.IMAGE, location);

        file.addImageBytes(new char[] { 255 });

        assertEquals(1, file.getContent().size());
        assertEquals((char) 255, file.getContent().get(0));
    }

    // ------------------------------------------
    // TEST DEL METODO getCRC32()
    // ------------------------------------------

    @Test
    void getCRC32ReturnsZeroForEmptyContent() {
        File propertyFile = new File(FileType.PROPERTY, location);
        File imageFile = new File(FileType.IMAGE, location);

        assertEquals(0L, propertyFile.getCRC32());
        assertEquals(0L, imageFile.getCRC32());
    }

    @Test
    void getCRC32UsesTwoBytesPerPropertyCharacter()
            throws Exception {

        File file = new File(FileType.PROPERTY, location);

        file.addProperty(new char[] { 'A', '=', '\u20AC' });

        byte[] expectedBytes = new byte[] {
            0x00, 0x41,
            0x00, 0x3D,
            0x20, (byte) 0xAC
        };

        assertEquals(
            FileUtils.calculateCRC32(expectedBytes),
            file.getCRC32()
        );
    }

    @Test
    void getCRC32UsesOneBytePerImageCharacter()
            throws Exception {

        File file = new File(FileType.IMAGE, location);

        file.addImageBytes(new char[] { 0, 127, 255 });

        byte[] expectedBytes = new byte[] {
            0x00, 0x7F, (byte) 0xFF
        };

        assertEquals(
            FileUtils.calculateCRC32(expectedBytes),
            file.getCRC32()
        );
    }
}
