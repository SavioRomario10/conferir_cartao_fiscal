package com.capgemini.conferir_cartao_fiscal.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BrasilApiResponse {

    private String cnpj;
    private String inscricao_estadual;
    @JsonProperty("razao_social")
    private String nome_empresarial;
    @JsonProperty("nome_fantasia")
    private String nome_fantasia;
    private String cep;
    private String uf;
    private String municipio;
    private String complemento;
    private String bairro;
    private String logradouro;
    private String descricao_tipo_de_logradouro;
    private String numero;

    public BrasilApiResponse() {}
    public BrasilApiResponse(
            String bairro, String cep, String cnpj, String complemento,
            String inscricao_estadual, String logradouro, String descricao_tipo_de_logradouro,
            String municipio, String nome_empresarial, String nome_fantasia,
            String numero, String uf) {
        this.bairro = bairro;
        this.cep = cep;
        this.cnpj = cnpj;
        this.complemento = complemento;
        this.inscricao_estadual = inscricao_estadual;
        this.logradouro = logradouro;
        this.municipio = municipio;
        this.nome_empresarial = nome_empresarial;
        this.nome_fantasia = nome_fantasia;
        this.descricao_tipo_de_logradouro = descricao_tipo_de_logradouro;
        this.numero = numero;
        this.uf = uf;
    }

    public String getBairro() {
        return bairro;
    }
    public void setBairro(String bairro) {
        this.bairro = bairro;
    }
    public String getCep() {
        return cep;
    }
    public void setCep(String cep) {
        this.cep = cep;
    }
    public String getCnpj() {
        return cnpj;
    }
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    public String getInscricao_estadual() {
        return inscricao_estadual;
    }
    public void setInscricao_estadual(String inscricao_estadual) {
        this.inscricao_estadual = inscricao_estadual;
    }
    public String getLogradouro() {
        return logradouro;
    }
    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }
    public String getDescricao_tipo_de_logradouro() {
        return descricao_tipo_de_logradouro;
    }
    public void setDescricao_tipo_de_logradouro(String descricao_tipo_de_logradouro) {
        this.descricao_tipo_de_logradouro = descricao_tipo_de_logradouro;
    }
    public String getMunicipio() {
        return municipio;
    }
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }
    public String getNome_empresarial() {
        return nome_empresarial;
    }
    public void setNome_empresarial(String nome_empresarial) {
        this.nome_empresarial = nome_empresarial;
    }
    public String getNome_fantasia() {
        return nome_fantasia;
    }
    public void setNome_fantasia(String nome_fantasia) {
        this.nome_fantasia = nome_fantasia;
    }
    public String getComplemento() {
        return complemento;
    }
    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }
    public String getNumero() {
        return numero;
    }
    public void setNumero(String numero) {
        this.numero = numero;
    }
    public String getUf() {
        return uf;
    }
    public void setUf(String uf) {
        this.uf = uf;
    }
}