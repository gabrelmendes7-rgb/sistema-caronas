package br.umc.caronas.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    private final CpfValidator validator = new CpfValidator();

    @Test
    void aceitaCpfValidoComOuSemPontuacao() {
        assertTrue(validator.isValid("529.982.247-25", null));
        assertTrue(validator.isValid("52998224725", null));
    }

    @Test
    void recusaCpfInvalido() {
        assertFalse(validator.isValid("529.982.247-24", null));
        assertFalse(validator.isValid("111.111.111-11", null));
        assertFalse(validator.isValid("123", null));
    }

    @Test
    void deixaCampoVazioParaONotBlank() {
        assertTrue(validator.isValid("", null));
        assertTrue(validator.isValid(null, null));
    }
}
