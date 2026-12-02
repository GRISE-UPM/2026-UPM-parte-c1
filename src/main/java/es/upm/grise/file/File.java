package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

public class File {

	private ArrayList<Character> content;
	private FileType type;
	private Location location;

	/*
	 * Constructor
	 */

	public File(FileType type, Location location) {
		this.content = new ArrayList<Character>();
		this.type = type;
		this.location = location;
	}

	/*
	 * Method to code/test
	 *
	 * Añade un par clave=valor al content del file.
	 */

	public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {

		if (content == null) {
			throw new InvalidContentException();
		}

		if (this.type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}

		if (!isKeyValue(content)) {
			throw new InvalidContentException();
		}

		for (char c : content) {
			this.content.add(c);
		}
	}

	/*
	 * Method to code/test
	 *
	 * Añade parte de una imagen PNG (8 bits) al content del file.
	 */

	public void addImageBytes(char[] content)
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {

		if (content == null) {
			throw new InvalidContentException();
		}

		if (this.type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}

		// Se valida todo el array antes de añadir nada, para no dejar el content a medias
		for (char c : content) {
			if (c > 255) {
				throw new WrongEncodingException();
			}
		}

		for (char c : content) {
			this.content.add(c);
		}
	}

	/*
	 * Method to code/test
	 *
	 * Calcula el CRC32 del content del file.
	 * - PROPERTY: se usan los dos bytes de cada carácter (más significativo primero).
	 * - IMAGE: solo se usa el byte menos significativo de cada carácter.
	 * - Content vacío: devuelve 0.
	 */

	public long getCRC32() {

		if (content.isEmpty()) {
			return 0L;
		}

		byte[] bytes;

		if (type == FileType.IMAGE) {
			bytes = new byte[content.size()];
			for (int i = 0; i < content.size(); i++) {
				bytes[i] = (byte) (content.get(i) & 0x00FF);
			}
		} else {
			bytes = new byte[content.size() * 2];
			for (int i = 0; i < content.size(); i++) {
				char c = content.get(i);
				bytes[2 * i] = (byte) ((c >> 8) & 0x00FF);
				bytes[2 * i + 1] = (byte) (c & 0x00FF);
			}
		}

		return FileUtils.calculateCRC32(bytes);
	}

	/*
	 * Comprueba que el content sigue el formato clave=valor:
	 * hay un '=' con al menos un carácter antes (clave) y al menos uno después (valor).
	 */

	private boolean isKeyValue(char[] content) {

		int equalsIndex = -1;

		for (int i = 0; i < content.length; i++) {
			if (content[i] == '=') {
				equalsIndex = i;
				break;
			}
		}

		return equalsIndex > 0 && equalsIndex < content.length - 1;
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