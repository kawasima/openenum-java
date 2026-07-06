package net.unit8.openenum;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeSetTest {

    sealed interface Color extends CodeValue<String> permits KnownColor, UnknownColor {
    }

    enum KnownColor implements Color {
        RED("red"), GREEN("green"), BLUE("blue");

        private final String value;

        KnownColor(String value) {
            this.value = value;
        }

        @Override
        public String value() {
            return value;
        }
    }

    record UnknownColor(String value) implements Color, UnknownCode<String> {
    }

    static final CodeSet<Color, String> COLORS =
            CodeSet.of(KnownColor.values(), UnknownColor::new);

    @Test
    void resolvesKnownToTheSameConstant() {
        assertSame(KnownColor.RED, COLORS.resolve("red"));
        assertTrue(COLORS.resolve("red").isKnown());
        assertTrue(COLORS.isKnown("green"));
    }

    @Test
    void resolvesUnknownPreservingTheRawValue() {
        Color cyan = COLORS.resolve("cyan");

        assertEquals(new UnknownColor("cyan"), cyan);
        assertFalse(cyan.isKnown());
        assertTrue(cyan instanceof UnknownCode);
        assertFalse(COLORS.isKnown("cyan"));
    }

    @Test
    void nullIsNeverKnownAndRejectedByResolve() {
        assertFalse(COLORS.isKnown(null));
        assertThrows(NullPointerException.class, () -> COLORS.resolve(null));
    }

    record Dup(String value) implements CodeValue<String> {
    }

    @Test
    void rejectsDuplicateKnownValues() {
        assertThrows(DuplicateCodeValueException.class,
                () -> CodeSet.of(new Dup[]{new Dup("x"), new Dup("x")}, Dup::new));
    }
}
