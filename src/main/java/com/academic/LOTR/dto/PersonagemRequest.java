package com.academic.LOTR.dto;

public class PersonagemRequest {

    private String nome;
    private Integer idade;
    private boolean vivo;
    private String fotoUrl;
    private String melhorFeito;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMelhorFeito() {
        return melhorFeito;
    }

    public void setMelhorFeito(String melhorFeito) {
        this.melhorFeito = melhorFeito;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public boolean isVivo() {
        return vivo;
    }

    public void setVivo(boolean vivo) {
        this.vivo = vivo;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }
}
