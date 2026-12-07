package com.capgemini.conferir_cartao_fiscal.model;

public class Empresa {

    private String cnpj;
    private String inscricaoEstadual;
    private String nomeEmpresarial;
    private String nomeFantasia;
    private String cep;
    private String uf;
    private String municipio;
    private String bairro;
    private String logradouro;
    private String numero;

    public Empresa(){}

    public Empresa(String bairro, String cep, String cnpj, String inscricaoEstadual, String logradouro, String municipio, String nomeEmpresarial, String nomeFantasia, String numero, String uf) {
        this.bairro = bairro;
        this.cep = cep;
        this.cnpj = cnpj;
        this.inscricaoEstadual = inscricaoEstadual;
        this.logradouro = logradouro;
        this.municipio = municipio;
        this.nomeEmpresarial = nomeEmpresarial;
        this.nomeFantasia = nomeFantasia;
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
    public String getInscricaoEstadual() {
        return inscricaoEstadual;
    }
    public void setInscricaoEstadual(String inscricaoEstadual) {
        this.inscricaoEstadual = inscricaoEstadual;
    }
    public String getLogradouro() {
        return logradouro;
    }
    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }
    public String getMunicipio() {
        return municipio;
    }
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }
    public String getNomeEmpresarial() {
        return nomeEmpresarial;
    }
    public void setNomeEmpresarial(String nomeEmpresarial) {
        this.nomeEmpresarial = nomeEmpresarial;
    }
    public String getNomeFantasia() {
        return nomeFantasia;
    }
    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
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