# Abstract Data Types: Note

An immutable `Note` class that represents a musical note by pitch and duration.

## What I wrote
In `Note.java`, I implemented:
- `toMidi` and `toPitchName`: converting between pitch names (e.g. `"f#6"`) and MIDI values
- Both main constructors, with one delegating to the other, plus input validation for pitch and duration ranges
- `toString`
- `stretch` and `transpose`, which return new notes since the class is immutable
- `equals` and `hashCode` overrides

The class structure, fields, and method signatures were provided by the course.

## Provided by the course (CS 351, UW-Milwaukee)
- `MusicBox.java`: MIDI player that plays a song file using `Note`
- `provided-tests/TestNote.java`: JUnit tests (requires the course's test library to run)