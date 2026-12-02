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
		this.content = new ArrayList<>();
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

		// A property has one '=' separator and a non-empty key and value.
		String property = new String(content);
		int separator = property.indexOf('=');
		if (separator <= 0 || separator == property.length() - 1
				|| separator != property.lastIndexOf('=')) {
			throw new InvalidContentException();
		}

		for (char character : content) {
			this.content.add(character);
		}
	}

	/*
	 * Method to code/test
	 */

	public void addImageBytes(char[] content)
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}

		// Validate the whole fragment before changing the existing content.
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
		int bytesPerCharacter = type == FileType.IMAGE ? 1 : 2;
		byte[] bytes = new byte[content.size() * bytesPerCharacter];
		int index = 0;
		for (char character : content) {
			if (type != FileType.IMAGE) {
				// UTF-16, most significant byte first, without a byte order mark.
				bytes[index++] = (byte) (character >>> 8);
			}
			bytes[index++] = (byte) character;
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
