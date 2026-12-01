package br.edu.ufersa.aps.adocao.domain.validation;

import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public final class ValidadorCadastro {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidadorCadastro() {
    }

    public static String validarEFormatarEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new RegraNegocioException("VALIDACAO", "O e-mail é obrigatório.");
        }
        String limpo = email.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(limpo).matches()) {
            throw new RegraNegocioException("VALIDACAO", "E-mail inválido. Informe um endereço no formato nome@dominio.com.");
        }
        return limpo;
    }

    public static void validarSenhaLogin(String senha) {
        if (senha == null || senha.trim().length() < 6) {
            throw new RegraNegocioException("VALIDACAO", "A senha deve conter no mínimo 6 caracteres.");
        }
    }

    public static void validarSenhaCadastro(String senha) {
        if (senha == null || senha.length() < 6) {
            throw new RegraNegocioException("VALIDACAO", "A senha deve conter no mínimo 6 caracteres.");
        }
        boolean temLetra = senha.chars().anyMatch(Character::isLetter);
        boolean temNumero = senha.chars().anyMatch(Character::isDigit);
        if (!temLetra || !temNumero) {
            throw new RegraNegocioException("VALIDACAO", "A senha deve conter pelo menos 1 letra e 1 número (mínimo 6 caracteres).");
        }
    }

    public static String validarEFormatarCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new RegraNegocioException("VALIDACAO", "O CPF é obrigatório.");
        }
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.length() != 11 || digitos.matches("(\\d)\\1{10}")) {
            throw new RegraNegocioException("VALIDACAO", "CPF inválido. Informe os 11 dígitos de um CPF válido.");
        }

        // Cálculo do 1º dígito verificador
        int soma1 = 0;
        for (int i = 0; i < 9; i++) {
            soma1 += (digitos.charAt(i) - '0') * (10 - i);
        }
        int dv1 = 11 - (soma1 % 11);
        if (dv1 >= 10) dv1 = 0;

        // Cálculo do 2º dígito verificador
        int soma2 = 0;
        for (int i = 0; i < 10; i++) {
            soma2 += (digitos.charAt(i) - '0') * (11 - i);
        }
        int dv2 = 11 - (soma2 % 11);
        if (dv2 >= 10) dv2 = 0;

        if ((digitos.charAt(9) - '0') != dv1 || (digitos.charAt(10) - '0') != dv2) {
            throw new RegraNegocioException("VALIDACAO", "CPF inválido (dígitos verificadores não conferem).");
        }

        return String.format("%s.%s.%s-%s",
                digitos.substring(0, 3),
                digitos.substring(3, 6),
                digitos.substring(6, 9),
                digitos.substring(9, 11));
    }

    public static String validarEFormatarTelefone(String telefone) {
        if (telefone == null || telefone.trim().isEmpty()) {
            throw new RegraNegocioException("VALIDACAO", "O telefone é obrigatório.");
        }
        String digitos = telefone.replaceAll("\\D", "");
        if ((digitos.length() != 10 && digitos.length() != 11) || digitos.matches("(\\d)\\1{9,10}")) {
            throw new RegraNegocioException("VALIDACAO", "Telefone inválido. Informe DDD + número (10 ou 11 dígitos).");
        }
        int ddd = Integer.parseInt(digitos.substring(0, 2));
        if (ddd < 11 || ddd > 99) {
            throw new RegraNegocioException("VALIDACAO", "DDD do telefone inválido.");
        }
        if (digitos.length() == 11 && digitos.charAt(2) != '9') {
            throw new RegraNegocioException("VALIDACAO", "Número de celular com 11 dígitos deve iniciar com o dígito 9 após o DDD.");
        }
        if (digitos.length() == 11) {
            return String.format("(%s) %s-%s",
                    digitos.substring(0, 2),
                    digitos.substring(2, 7),
                    digitos.substring(7, 11));
        }
        return String.format("(%s) %s-%s",
                digitos.substring(0, 2),
                digitos.substring(2, 6),
                digitos.substring(6, 10));
    }

    public static LocalDate validarDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            throw new RegraNegocioException("RN04", "A data de nascimento é obrigatória.");
        }
        LocalDate hoje = LocalDate.now();
        if (dataNascimento.isAfter(hoje)) {
            throw new RegraNegocioException("VALIDACAO", "A data de nascimento não pode ser uma data futura.");
        }
        int idade = Period.between(dataNascimento, hoje).getYears();
        if (idade > 120) {
            throw new RegraNegocioException("VALIDACAO", "Data de nascimento inválida (idade superior a 120 anos).");
        }
        if (idade < 18) {
            throw new RegraNegocioException("RN04", "Apenas maiores de 18 anos podem se cadastrar para adoção (idade informada: " + idade + " anos - RN04).");
        }
        return dataNascimento;
    }
}
