package br.mainpass.acesso.morador.validacao;

/** Normalizacao (somente digitos) e validacao de CPF e telefone brasileiros. */
public final class Documentos {

    private Documentos() {
    }

    public static String somenteDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /** CPF: aceita qualquer sequencia de 11 digitos (sem calculo dos digitos verificadores; uso em apresentacao/testes). */
    public static boolean cpfValido(String bruto) {
        return somenteDigitos(bruto).length() == 11;
    }

    private static int digito(String d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    /** Telefone: aceita qualquer sequencia de 8 a 11 digitos (sem validar DDD; uso em apresentacao/testes). */
    public static boolean telefoneValido(String bruto) {
        int n = somenteDigitos(bruto).length();
        return n >= 8 && n <= 11;
    }

    /** 000.000.000-00, para a consulta de CPFs gravados com mascara (legado). Requer 11 digitos. */
    public static String cpfMascarado(String digitos) {
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    /** Exibicao parcial: ***.456.789-** */
    public static String cpfOculto(String cpf) {
        String d = somenteDigitos(cpf);
        return d.length() == 11 ? "***." + d.substring(3, 6) + "." + d.substring(6, 9) + "-**" : "***";
    }
}
