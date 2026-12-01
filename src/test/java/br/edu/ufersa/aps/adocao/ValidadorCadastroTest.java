package br.edu.ufersa.aps.adocao;

import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.domain.validation.ValidadorCadastro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorCadastroTest {

    @Test
    @DisplayName("Valida e formata CPF válido e rejeita CPFs inválidos")
    void deveValidarCpf() {
        assertEquals("529.982.247-25", ValidadorCadastro.validarEFormatarCpf("52998224725"));
        assertEquals("529.982.247-25", ValidadorCadastro.validarEFormatarCpf("529.982.247-25"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarCpf("111.111.111-11"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarCpf("529.982.247-00"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarCpf("12345"));
    }

    @Test
    @DisplayName("Valida e-mail válido e rejeita formatos inválidos")
    void deveValidarEmail() {
        assertEquals("maria@email.com", ValidadorCadastro.validarEFormatarEmail("  Maria@Email.com "));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarEmail("maria@semextensao"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarEmail("invalido.com"));
    }

    @Test
    @DisplayName("Valida senha de login (>=6) e senha de cadastro (>=6 com letra e número)")
    void deveValidarSenha() {
        assertDoesNotThrow(() -> ValidadorCadastro.validarSenhaLogin("123456"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarSenhaLogin("12345"));

        assertDoesNotThrow(() -> ValidadorCadastro.validarSenhaCadastro("abc123"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarSenhaCadastro("123456"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarSenhaCadastro("abcdef"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarSenhaCadastro("a1b2"));
    }

    @Test
    @DisplayName("Valida e formata telefone brasileiro (10 ou 11 dígitos)")
    void deveValidarTelefone() {
        assertEquals("(84) 99911-2233", ValidadorCadastro.validarEFormatarTelefone("84999112233"));
        assertEquals("(84) 3312-4455", ValidadorCadastro.validarEFormatarTelefone("8433124455"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarTelefone("84899112233"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarTelefone("00999112233"));
        assertThrows(RegraNegocioException.class, () -> ValidadorCadastro.validarEFormatarTelefone("99999999999"));
    }

    @Test
    @DisplayName("Valida data de nascimento (>= 18 anos, não futura e <= 120 anos)")
    void deveValidarDataNascimento() {
        LocalDate adulto = LocalDate.now().minusYears(25);
        assertEquals(adulto, ValidadorCadastro.validarDataNascimento(adulto));

        RegraNegocioException exMenor = assertThrows(RegraNegocioException.class,
                () -> ValidadorCadastro.validarDataNascimento(LocalDate.now().minusYears(17)));
        assertEquals("RN04", exMenor.getCodigoRegra());

        assertThrows(RegraNegocioException.class,
                () -> ValidadorCadastro.validarDataNascimento(LocalDate.now().plusDays(1)));
        assertThrows(RegraNegocioException.class,
                () -> ValidadorCadastro.validarDataNascimento(LocalDate.now().minusYears(130)));
    }
}
