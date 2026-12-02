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
	 * Adds a key=value pair to the content of a PROPERTY file
	 */

	public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}
		String text = new String(content);
		int separator = text.indexOf('=');
		if (separator <= 0) {
			throw new InvalidContentException();
		}
		for (char c : content) {
			this.content.add(c);
		}
	}

	/*
	 * Adds a part of a PNG image (8 bits per character) to the content of an IMAGE file
	 */

	public void addImageBytes(char[] content) throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}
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
	 * CRC32 of the content. PROPERTY uses both bytes of each character;
	 * IMAGE uses only the least significant byte.
	 */

	public long getCRC32() {
		if (content.isEmpty()) {
			return 0;
		}
		byte[] bytes;
		if (type == FileType.IMAGE) {
			bytes = new byte[content.size()];
			for (int i = 0; i < content.size(); i++) {
				bytes[i] = (byte) (content.get(i) & 0xFF);
			}
		} else {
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

}
