package pkgForTTNew;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TrackXmlIntegrationTest {
    @TempDir Path library;

    @Test
    void replacingTracksXmlPreservesUnicodeXmlCharactersAndMetadata() throws Exception {
        Path tracksXml = library.resolve("tracks.xml");
        Track track = new Track();
        track.uniqueId = 420;
        track.title = "Corazón & alma <en vivo>";
        track.orchestra = "Ángel D’Agostino";
        track.style = Track.Style.Valse;
        track.fileType = Track.Type.FLAC;
        track.fileName = "Corazón.flac";
        track.measuredLufs = -18.25;
        track.status = Track.Status.Valid;
        track.inTandas = new ArrayList<>(List.of(90L, 12L));
        Track removed = new Track();
        removed.uniqueId = 421;
        TrackXMLWriter.writeTracksToXml(new ArrayList<>(List.of(track, removed)), tracksXml.toString());

        TrackXMLWriter.writeTracksToXml(new ArrayList<>(List.of(track)), tracksXml.toString());
        TrackReader reader = new TrackReader(tracksXml.toString());
        Track restored = reader.nextTrack();

        assertNotNull(restored);
        assertEquals(420L, restored.uniqueId);
        assertEquals("Corazón & alma <en vivo>", restored.title);
        assertEquals("Ángel D’Agostino", restored.orchestra);
        assertEquals(Track.Style.Valse, restored.style);
        assertEquals(Track.Type.FLAC, restored.fileType);
        assertEquals("Corazón.flac", restored.fileName);
        assertEquals(-18.25, restored.measuredLufs);
        assertEquals(List.of(90L, 12L), restored.inTandas);
        assertFalse(reader.hasNext(), "Removed track must not survive the rewrite");
    }

    @Test
    void olderTracksWithoutALoudnessReadingRemainUnmeasured() throws Exception {
        Path tracksXml = library.resolve("tracks.xml");
        Files.writeString(tracksXml, """
                <Tracks>
                  <Track>
                    <uniqueId>17</uniqueId>
                    <title>Desde el alma</title>
                    <style>Valse</style>
                    <relativePath>Valses</relativePath>
                    <fileName>Desde el alma.wav</fileName>
                    <inTandas><long>55</long></inTandas>
                  </Track>
                </Tracks>
                """);

        Track restored = new TrackReader(tracksXml.toString()).nextTrack();

        assertNotNull(restored);
        assertEquals("Desde el alma", restored.title);
        assertEquals(List.of(55L), restored.inTandas);
        assertNull(restored.measuredLufs, "An unmeasured track must not be shown as 0 LUFS");
    }
}
