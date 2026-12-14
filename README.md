# Tango Playlist Tool

A Java Swing desktop app for DJs and organizers of Argentine tango dances (milongas). Music is organized the way a milonga plays it: individual **tracks** are grouped into **tandas**, and tandas are arranged into **playlists** (the evening's program).

A tanda is the set of pieces played for one turn of dancing, all of the same style and usually from the same orchestra and era. Convention is four pieces for a tango tanda, three for a milonga tanda, and three or four for a vals tanda (so "3-5" covers the range; the app doesn't enforce a size). Tandas are separated by a **cortina**, a short non-tango piece that signals the end of the turn. In the app a cortina is an ordinary track with style Cortina that you place in a tanda; the playlist tree shows it in magenta and the duplicate-track check ignores it, so the same cortina can be reused.

The window has three panels: a track table (left), a tanda tree (middle, grouped by style: Tango, Valse, Milonga, Other), and a playlist tree (right). The app labels the waltz style "Valse"; in tango circles it is usually called *vals*. "Other" holds *otros ritmos* (e.g. swing, salsa, cumbia).

## Features

- Track table with fuzzy search (Levenshtein), sortable columns, and per-track metadata (orchestra, style, rating, album, LUFS, ...)
- Tanda and playlist trees with drag and drop (track table -> tanda, reorder within tandas and playlists)
- Playback with automatic advance through a playlist
- Import of WAV, MP3 and FLAC files, singly or a whole folder at a time
- LUFS measurement and normalization of tracks
- Export: playlist to XSPF (VLC), playlist to CD image folders, single track

## Requirements

- JDK 17 or newer (the project targets Java 17)
- Libraries (all on Maven Central), placed in `lib/`:

| Library | Version | Maven coordinates |
|---|---|---|
| Apache Commons Text | 1.12.0 | `org.apache.commons:commons-text` |
| Apache Commons Lang | 3.14.0 | `org.apache.commons:commons-lang3` (needed by Commons Text) |
| JFLAC | 1.5.2 | `org.jflac:jflac-codec` |
| MP3SPI | 1.9.5.4 | `com.googlecode.soundlibs:mp3spi` |
| JLayer | 1.0.1.4 | `com.googlecode.soundlibs:jlayer` |
| Tritonus Share | 0.3.7.4 | `com.googlecode.soundlibs:tritonus-share` |

Only Commons Text is needed to compile; the rest add audio format support at run time.

## Build

The project is an Eclipse project with no Gradle or Maven build. Its `.classpath` points at jar paths on the original author's Windows machine, so in Eclipse, re-point the library entries at your own copies. From the command line:

```sh
# Linux / macOS
mkdir -p bin
javac -encoding UTF-8 --release 17 -cp "lib/*" -d bin $(find src -name '*.java')
```

```bat
:: Windows (cmd)
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 --release 17 -cp "lib\*" -d bin @sources.txt
```

## Run

```sh
java -cp "bin:lib/*" pkgForTTNew.MainForTTNew      # Linux / macOS
java -cp "bin;lib/*" pkgForTTNew.MainForTTNew      # Windows
```

On first run the app creates a config file with defaults and an empty music folder at `~/Music/Tango`. To use an existing library, edit `MusicBasePath` in the config file (see below) before starting.

## Configuration

The config file is tab-separated `key<TAB>value` lines:

| OS | Location |
|---|---|
| Windows | `%APPDATA%\TangoToolNew\config.txt` |
| Linux / macOS | `$XDG_CONFIG_HOME/TangoToolNew/config.txt`, default `~/.config/TangoToolNew/config.txt` |

| Key | Meaning | Default |
|---|---|---|
| `MusicBasePath` | Root folder of your music library; also where the data files live | `~/Music/Tango` |
| `leftDivider`, `rightDivider` | Panel divider positions, saved on exit | `500`, `900` |

## Data

Everything lives under `MusicBasePath`:

- `tracks.xml` - the track list
- `database.xml` - tandas and playlists
- `tracks-<timestamp>.bak`, `database-<timestamp>.bak` - backups made before each save

Audio files are referenced by a path relative to `MusicBasePath` (`relativePath` + `fileName`), so a library can be moved or shared between machines as long as the folder layout is preserved. `relativePath` values written with Windows `\` separators are read correctly on Linux and macOS. Tracks must be inside `MusicBasePath` to be added.

Playlists are exported to `<MusicBasePath>/playlists/` (XSPF; create this folder first) and `<MusicBasePath>/playlists/CDImages/` (CD images).

## Project layout

```
src/pkgForTTNew/   all source (entry point: MainForTTNew)
CLAUDE.md          architecture notes: data models, persistence, UI classes
```

See `CLAUDE.md` for a tour of the code: `Track`, `Tanda` and `Playlist` models, the three table/tree models, XML persistence, and the drag-and-drop handler.

## Platform status

Developed on Windows. Linux support (config location, path handling, first-run defaults) was added recently. Opening a library and playing a WAV track have been tried on Linux; the exports, LUFS tools and saving have not yet been tested there. Bug reports welcome.
