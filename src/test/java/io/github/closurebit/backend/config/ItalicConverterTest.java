package io.github.closurebit.backend.config;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.assertj.core.api.Assertions.assertThat;


class ItalicConverterTest {

    @Test
    void shouldWrapTextWithAnsiItalicCodes() {
        ItalicConverter converter = new ItalicConverter();
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        String transformed = converter.transform(event, "test");
        assertThat(transformed).isEqualTo("\u001B[3mtest\u001B[23m");
    }
}