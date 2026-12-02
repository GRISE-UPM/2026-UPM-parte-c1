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
		this.content = new ArrayList<>(); // vacío, nunca null
		this.type = type;
		this.location = location;
	}

	/*
	 * Method to code/test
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
		append(content);
	}

	/*
	 * Method to code/test
	 */

	public void addImageBytes(char[] content) throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (this.type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}
		for (char c : content) {
			if (c > 255) {
				throw new WrongEncodingException();
			}
		}
		append(content);
	}

	/*
	 * Method to code/test
	 */

	public long getCRC32() {
		if (content.isEmpty()) {
			return 0;
		}

		byte[] bytes;
		if (type == FileType.IMAGE) {
			// PNG de 8 bits: solo el byte menos significativo
			bytes = new byte[content.size()];
			for (int i = 0; i < content.size(); i++) {
				bytes[i] = (byte) (content.get(i) & 0xFF);
			}
		} else {
			// PROPERTY: los dos bytes de cada carácter (byte alto primero)
			bytes = new byte[content.size() * 2];
			for (int i = 0; i < content.size(); i++) {
				char c = content.get(i);
				bytes[2 * i] = (byte) ((c >> 8) & 0xFF);
				bytes[2 * i + 1] = (byte) (c & 0xFF);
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

	/*
	 * Auxiliary methods
	 */

	private void append(char[] chars) {
		for (char c : chars) {
			content.add(c);
		}
	}

	// clave=valor: un '=' con al menos un carácter antes y otro después
	private static boolean isKeyValue(char[] chars) {
		for (int i = 0; i < chars.length; i++) {
			if (chars[i] == '=') {
				return i > 0 && i < chars.length - 1;
			}
		}
		return false;
	}
}