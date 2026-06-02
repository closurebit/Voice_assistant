package io.github.closurebit.backend.audio;

import org.junit.jupiter.api.Test;
import javax.sound.sampled.AudioFormat;
import static org.assertj.core.api.Assertions.assertThat;


class AudioFormatFactoryTest {

    @Test
    void voskFormatShouldHaveCorrectParameters() {
        float sampleRate = 16000.0f;
        AudioFormat format = AudioFormatFactory.voskFormat(sampleRate);

        assertThat(format.getSampleRate()).isEqualTo(sampleRate);
        assertThat(format.getSampleSizeInBits()).isEqualTo(16);
        assertThat(format.getChannels()).isEqualTo(1);
        assertThat(format.isBigEndian()).isFalse();
        assertThat(format.getEncoding()).isEqualTo(AudioFormat.Encoding.PCM_SIGNED);
    }
}