package pkgForTTNew;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackNormalizerIntegrationTest {
    @TempDir Path library;

    @Test
    void aTrackAlreadyWithinToleranceIsNotRewrittenOrBackedUp() throws Exception {
        Path wav = writeTrack();
        byte[] original = Files.readAllBytes(wav);
        double measured = TrackNormalizer.measureLufs(wav.toFile());

        TrackNormalizer.Result result = TrackNormalizer.normalize(wav.toFile(), measured + 0.05);

        assertTrue(result.skipped());
        assertArrayEquals(original, Files.readAllBytes(wav));
        assertFalse(Files.exists(library.resolve(TrackNormalizer.ORIGINAL_FILES_DIR)));
    }

    @Test
    void repeatedNormalizationRetainsTheOriginalAndWritesTheNewTargetLoudness() throws Exception {
        Path wav = writeTrack();
        byte[] original = Files.readAllBytes(wav);
        TrackNormalizer.normalize(wav.toFile(), -18.0);
        assertEquals(-18.0, TrackNormalizer.measureLufs(wav.toFile()), 0.1);

        TrackNormalizer.Result result = TrackNormalizer.normalize(wav.toFile(), -22.0);

        assertEquals(-22.0, TrackNormalizer.measureLufs(wav.toFile()), 0.1);
        assertEquals(-22.0, result.finalLufs(), 0.1);
        Path backup = library.resolve(TrackNormalizer.ORIGINAL_FILES_DIR).resolve(wav.getFileName());
        assertArrayEquals(original, Files.readAllBytes(backup));
    }

    private Path writeTrack() throws Exception {
        Path wav = library.resolve("Corazón.wav");
        AudioFileWriter.writeWav(AudioFixtures.monoTone(48_000, 48_000, 0.1), wav.toFile());
        return wav;
    }
}
