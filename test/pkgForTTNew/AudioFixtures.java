package pkgForTTNew;

final class AudioFixtures {
    private AudioFixtures() {}

    static AudioData monoTone(int sampleRate, int frames, double peak) {
        float[] samples = new float[frames];
        for (int i = 0; i < frames; i++) {
            samples[i] = (float) (peak * Math.sin(2 * Math.PI * 1000 * i / sampleRate));
        }
        return new AudioData(new float[][] {samples}, sampleRate, 16);
    }
}
