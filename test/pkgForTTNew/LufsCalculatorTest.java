package pkgForTTNew;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LufsCalculatorTest {
    private static final int SAMPLE_RATE = 48_000;
    private final LufsCalculator calculator = new LufsCalculator();

    @ParameterizedTest
    @ValueSource(ints = {44_100, 48_000})
    void measuresAReferenceToneAtCommonSampleRates(int sampleRate) {
        // At 1 kHz, K-weighting nearly cancels the -0.691 LUFS offset;
        // a mono sine with a -20 dBFS peak is about -23 LUFS.
        LufsResult result = calculator.calculate(AudioFixtures.monoTone(sampleRate, 4 * sampleRate, 0.1));

        assertEquals(-23.0, result.integratedLufs(), 0.15);
        assertEquals(-20.0, result.samplePeakDbfs(), 0.03);
    }

    @Test
    void absoluteGateRejectsQuietButNonSilentAudio() {
        LufsResult result = calculator.calculate(AudioFixtures.monoTone(SAMPLE_RATE, SAMPLE_RATE, 0.0001));

        assertEquals(Double.NEGATIVE_INFINITY, result.integratedLufs());
        assertEquals(-80.0, result.samplePeakDbfs(), 0.03);
    }

    @Test
    void aHalfSecondClipHasMomentaryButNotShortTermLoudness() {
        LufsResult result = calculator.calculate(AudioFixtures.monoTone(SAMPLE_RATE, SAMPLE_RATE / 2, 0.1));

        assertEquals(-23.0, result.momentaryMax(), 0.15);
        assertEquals(Double.NEGATIVE_INFINITY, result.shortTermMax());
    }
}
