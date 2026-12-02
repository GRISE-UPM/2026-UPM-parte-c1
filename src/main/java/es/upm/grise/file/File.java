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
	 */

	public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}

		String property = new String(content);
		int separator = property.indexOf('=');
		if (separator <= 0 || separator != property.lastIndexOf('=')
				|| separator == property.length() - 1) {
			throw new InvalidContentException();
		}

		for (char character : content) {
			this.content.add(character);
		}
	}

	/*
	 * Method to code/test
	 */

	public void addImageBytes(char[] content) throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}
		for (char character : content) {
			if (character > 255) {
				throw new WrongEncodingException();
			}
		}
		for (char character : content) {
			this.content.add(character);
		}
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
			bytes = new byte[content.size()];
			for (int i = 0; i < content.size(); i++) {
				bytes[i] = (byte) content.get(i).charValue();
			}
		} else {
			bytes = new byte[content.size() * 2];
			for (int i = 0; i < content.size(); i++) {
				char character = content.get(i);
				bytes[i * 2] = (byte) (character >> 8);
				bytes[i * 2 + 1] = (byte) character;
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
