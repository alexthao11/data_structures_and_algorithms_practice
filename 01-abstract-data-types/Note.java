package edu.uwm.cs351;

/**
 * The Immutable Class Note.
 */
public class Note {

	/** Static Constants */
	public static final int DEFAULT_INTENSITY = 50;
	public static final int REST_PITCH = 128; // First illegal pitch, used for rests.
	private static final int PITCHES_PER_OCTAVE = 12;
	private static final String[] NOTE_LETTERS = {"c","c#","d","d#","e","f","f#","g","g#","a","a#","b"};
	private static final double MIN_DURATION = 1.0/64, // One sixty-fourth
								MAX_DURATION = 8.0; // Eight whole notes

	/** Fields (Immutable) */
	private final String pitchName;
	private final int midiValue;
	private final double duration;

	/**
	 * Instantiates a new note based on a string denoting note letter and octave.
	 *
	 * @param pitchName the pitch name (e.g. "f#6")
	 * @param duration the duration
	 * @throws NullPointerException if pitch is null
	 * @throws IllegalArgumentException if:
	 * 				1. The pitch name parameter is malformed or out of range.
	 * 				2. The duration parameter is out of range.
	 */
	public Note(String pitchName, double duration) {
		this(toMidi(pitchName), duration);
	}

	/**
	 * Instantiates a new note based on MIDI value.
	 * @param midiValue the MIDI value (e.g. 68)
	 * @param duration the duration
	 * @throws IllegalArgumentException if:
	 * 				1. The MIDI pitch parameter is out of range.
	 * 				2. The duration parameter is out of range.
	 */
	public Note(int midiValue, double duration) {		
		if(midiValue<0 || midiValue>128) throw new IllegalArgumentException ("Cannot be less than 0 or more than 127 " + midiValue);
		if(duration>8.0 || duration<1.0/64) throw new IllegalArgumentException ("Duration has to be greater than 1/64 or less than 8 " + duration);
		this.midiValue = midiValue;
		this.duration = duration;
		this.pitchName = toPitchName(midiValue);
	}

	/**
	 * Instantiates a new note from a String matching the format of Note's toString() method.
	 *
	 * @param note the string representation, must not be null
	 * 
	 * @throws NumberFormatException if duration representation cannot be parsed as double
	 * @throws IllegalArgumentException if string has the wrong format or if the values ij the parts are not allowed.
	 */
	public Note(String note) {
		String[] parts = note.split(" x ");
		if (parts.length != 2) throw new IllegalArgumentException("Bad format: need one instance of ' x ': " + note);
		Note n = new Note(parts[0], Double.parseDouble(parts[1]));
		this.duration = n.duration;
		this.midiValue = n.midiValue;
		this.pitchName = n.pitchName;
	}

	/**
	 * Converts a pitch string to a MIDI value.
	 * The pitch "rest" should return {@link #REST_PITCH}.
	 *
	 * @param pitch the pitch to convert
	 * @throws NullPointerException if pitch is null
	 * @throws IllegalArgumentException is the String is not a legal pitch
	 * @return the MIDI value
	 */
	public static int toMidi(String pitch) {
		if (pitch == null) throw new NullPointerException("Pitch is null!" + pitch);
		if(pitch.length()<2) throw new IllegalArgumentException("Not a valid pitch, shorter than 2: " + pitch);
		if(pitch.equals("rest")) {
			return REST_PITCH;
		}
		String note;
		String octave;
		if(pitch.charAt(1)==' ') {
			throw new IllegalArgumentException("Cannot have a space! " + pitch);
		}
		if(pitch.charAt(1)=='#') {
			note = pitch.substring(0,2);
			octave = pitch.substring(2);
		}
		else {
			note = pitch.substring(0,1);
			octave = pitch.substring(1);
		}
		int hidiValue;
		for (int i = 0; i<NOTE_LETTERS.length;++i) {
			if (NOTE_LETTERS[i].equals(note)) {
				int octaveNum = Integer.parseInt(octave);
				hidiValue = (octaveNum*12)+i;
				if(hidiValue>127||hidiValue<0) {
					throw new IllegalArgumentException("Pitch cannot be bigger than 127 or smaller than 0! "+pitch);
				}
				return hidiValue;
			}
		}
		throw new IllegalArgumentException("Not a valid pitch:" + pitch); 
	}

	/**
	 * Converts a MIDI value to a pitch name.
	 * The MIDI value 128 should return "rest".
	 * 
	 * @param midiValue the MIDI value to convert
	 * @throws IllegalArgumentException if the MIDI value is outside of legal range
	 * @return the pitch name
	 */
	public static String toPitchName(int midiValue) {
		if(midiValue>128 || midiValue<0) throw new IllegalArgumentException("Must be LESS than 128 or MORE than 0! " + midiValue);
		if (midiValue == 128) {
			return "rest";
		}
		int index = midiValue%12;
		String note = NOTE_LETTERS[index];
		String octave = Integer.toString(midiValue/12);
		String pitch = note +octave;
		return pitch;
	}

	/**
	 * Gets the pitch name of this note.
	 *
	 * @return the pitch name
	 */
	public String getPitchName() { return pitchName; }

	/**
	 * Gets the MIDI value of this note.
	 *
	 * @return the MIDI value
	 */
	public int getMidiPitch() { return midiValue; }

	/**
	 * Gets the duration of this note.
	 *
	 * @return the duration
	 */
	public double getDuration() { return duration; }
	

	/**
	 * Returns a string representation of this Note.
	 * It should follow the format found in songs/InMyLife.song, namely:
	 * 	For a Note with pitch "g#4" and duration 1.0625 -> "g#4 x 1.0625"
	 * NB1: Identical spacing and format are important!
	 * NB2: For a "rest" note, the same format must be used (including duration).
	 * 
	 * @return the string representation
	 */
	@Override // implementation
	public String toString() {
		return pitchName + " x " + duration; 
	}

	/**
	 * Returns a new note with the same pitch, but with its duration multiplied by the parameter.
	 * 
	 * @param factor the amount to scale by
	 * @throws IllegalArgumentException if resultant duration is outside of valid range
	 * @return the stretched note
	 */
	public Note stretch(double factor) {
		double newDuration = (duration*factor);
		if(newDuration < MIN_DURATION || newDuration > MAX_DURATION ) throw new IllegalArgumentException ("New Duration is either bigger than 8 or smaller than 1/64! "+ newDuration);
		return new Note(pitchName, newDuration);
	}	

	/**
	 * Return a new note transposed higher or lower, if the argument is negative, by the given interval (number of MIDI values).
	 * If the new MIDI value is out of range an IllegalArgumentException will be thrown. As a special case, rests are unaffected by transposition
	 * @param interval
	 * @throws IllegalArgumentException if new MIDI value is out of range
	 * @return a new transposed Note
	 */
	public Note transpose(int interval) {
		if(midiValue == REST_PITCH) {
			return new Note ("rest", duration);
		}
		int newMidi = (midiValue+interval);
		if(newMidi<0 || newMidi>127) throw new IllegalArgumentException ("New MIDI value is either less than 0 or greater than 127! " + newMidi);
		return new Note (newMidi,duration);
	}
	
	/**
	 *Returns true or false when comparing this object to object passed in parameter
	 */
	@Override // implementation
	public boolean equals(Object obj) {
		if(this == obj) {
			return true;
		}
		if(!(obj instanceof Note)) {
			return false;
		}
		Note temp = (Note) obj;
		if(temp.duration == this.duration && temp.midiValue == this.midiValue) {
			return true;
		}
		return false;
	}
	
	/**
	 *Returns hash code for object
	 */
	@Override // implementation
	public int hashCode() {
		int hashNum = 17;
		hashNum = 31*midiValue + hashNum;
		hashNum = 31*Double.hashCode(duration) + hashNum;
		return hashNum; 
	}
}
