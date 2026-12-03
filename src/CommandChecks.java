/** Validação na construção: um comando inválido nunca chega à execução. */
final class CommandChecks {
    private CommandChecks() { }

    static void required(Object receiver, Object operation) {
        if (receiver == null || operation == null) {
            throw new IllegalArgumentException("Receptor e operação são obrigatórios.");
        }
    }

    static void parameter(Integer value, boolean required, int min, int max) {
        if (required != (value != null)) {
            throw new IllegalArgumentException(required
                    ? "A operação exige um parâmetro inteiro."
                    : "A operação não aceita parâmetros.");
        }
        if (value != null && (value < min || value > max)) {
            throw new IllegalArgumentException("Parâmetro deve estar entre " + min + " e " + max + ".");
        }
    }
}
