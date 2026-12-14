package pkgForTTNew;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchTermBuilderTest {
    @ParameterizedTest
    @ValueSource(strings = {"  Corazón  ", "Corazo\u0301n"})
    void normalizesComposedAndDecomposedAccentsInSearchTerms(String title) {
        assertEquals("corazon angel d'agostino", SearchTermBuilder.buildSearchTerm(title, "  Ángel D'Agostino  "));
    }
}
