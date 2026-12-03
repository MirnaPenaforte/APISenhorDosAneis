package com.academic.LOTR.dto;

public class PersonagemPatchRequest {

    private String nome;
    private Integer idade;
    private Boolean vivo;
    private String fotoUrl;
    private String melhorFeito;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getIdade() { return idade; }
    public void setIdade(Integer idade) { this.idade = idade; }
    public Boolean getVivo() { return vivo; }
    public void setVivo(Boolean vivo) { this.vivo = vivo; }
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    public String getMelhorFeito() { return melhorFeito; }
    public void setMelhorFeito(String melhorFeito) { this.melhorFeito = melhorFeito; }
}
