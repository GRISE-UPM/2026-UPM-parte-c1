package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongFileTypeException;
import es.upm.grise.file.exceptions.WrongEncodingException;

public class File {

    private ArrayList<Character> content;
    private FileType type;
    private Location location;

    /*
     * Constructor
     */

    public File(FileType type, Location location) {
        this.content = new ArrayList<>();
        this.type = type;
        this.location = location;
    }

    /*
     * Method to code/test
     */

    public void addProperty(char[] content)
            throws InvalidContentException, WrongFileTypeException {

        if (content == null) {
            throw new InvalidContentException();
        }

        if (this.type == FileType.IMAGE) {
            throw new WrongFileTypeException();
        }

        // Comprobar que contiene el separador clave=valor
        boolean hasSeparator = false;

        for (char c : content) {
            if (c == '=') {
                hasSeparator = true;
                break;
            }
        }

        if (!hasSeparator) {
            throw new InvalidContentException();
        }

        // Añadir el contenido existente al final
        for (char c : content) {
            this.content.add(c);
        }
    }

    /*
     * Method to code/test
     */

    public void addImageBytes(char[] content)
            throws InvalidContentException, WrongFileTypeException,
                   WrongEncodingException {

        if (content == null) {
            throw new InvalidContentException();
        }

        if (this.type == FileType.PROPERTY) {
            throw new WrongFileTypeException();
        }

        // Comprobar que todos los caracteres pueden representarse
        // mediante un byte (valores entre 0 y 255)
        for (char c : content) {
            if (c > 255) {
                throw new WrongEncodingException();
            }
        }

        // Añadir los bytes al contenido existente
        for (char c : content) {
            this.content.add(c);
        }
    }

    /*
     * Method to code/test
     */

    public long getCRC32() {

        if (this.content.isEmpty()) {
            return 0;
        }

        byte[] bytes;

        if (this.type == FileType.IMAGE) {

            // IMAGE: utilizar únicamente el byte menos significativo
            bytes = new byte[this.content.size()];

            for (int i = 0; i < this.content.size(); i++) {
                bytes[i] = (byte) (this.content.get(i) & 0xFF);
            }

        } else {

            // PROPERTY: utilizar los dos bytes de cada carácter
            bytes = new byte[this.content.size() * 2];

            for (int i = 0; i < this.content.size(); i++) {
                char c = this.content.get(i);

                bytes[i * 2] = (byte) (c >> 8);
                bytes[i * 2 + 1] = (byte) (c & 0xFF);
            }
        }

        return FileUtils.calculateCRC32(bytes);
    }

    /*
     * Others getters and setters
     */

    public ArrayList<Character> getContent() {
        return content;
    }

    public FileType getType() {
        return type;
    }

    public Location getLocation() {
        return location;
    }

}