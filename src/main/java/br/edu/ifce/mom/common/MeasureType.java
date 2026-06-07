package br.edu.ifce.mom.common;

/**
 * Tipo de parâmetro que um sensor pode monitorar.
 * Cada sensor monitora apenas UM tipo.
 */
public enum MeasureType {

    TEMPERATURA("temperatura", "°C"),
    UMIDADE("umidade", "%"),
    VELOCIDADE("velocidade", "km/h");

    private final String chave;   // usado na composição do nome do tópico
    private final String unidade; // exibição na UI

    MeasureType(String chave, String unidade) {
        this.chave = chave;
        this.unidade = unidade;
    }

    // Identificador em minúsculas usado no nome do tópico.
    public String chave() {
        return chave;
    }

    // Unidade de medida para exibição.
    public String unidade() {
        return unidade;
    }

    // Converte a chave de um tópico de volta para o enum.
    public static MeasureType fromChave(String chave) {
        for (MeasureType t : values()) {
            if (t.chave.equalsIgnoreCase(chave)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de medida desconhecido: " + chave);
    }
}
