package io.github.closurebit.backend.embedding;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;


class VectorMathTest {

    @Test
    void shouldNormalizeVectorCorrectly() {
        double[] v = {3.0, 4.0};
        double[] normalized = VectorMath.normalize(v);

        assertThat(normalized).hasSize(2);
        assertThat(normalized[0]).isCloseTo(0.6, within(0.00001));
        assertThat(normalized[1]).isCloseTo(0.8, within(0.00001));
    }

    @Test
    void shouldCalculateCosineSimilarity() {
        double[] a = {1, 0};
        double[] b = {0, 1};
        double[] c = {1, 1};

        assertThat(VectorMath.cosineSimilarity(a, a)).isEqualTo(1.0);
        assertThat(VectorMath.cosineSimilarity(a, b)).isEqualTo(0.0);
        assertThat(VectorMath.cosineSimilarity(a, c)).isCloseTo(0.7071, within(0.0001));
    }

    @Test
    void shouldHandleEdgeCases() {
        assertThat(VectorMath.normalize(null)).isEmpty();
        assertThat(VectorMath.normalize(new double[0])).isEmpty();
    }
}