package com.capgemini.conferir_cartao_fiscal.model;

public class Empresa {

    private String sigla;
    private String inscricaoEstadual;
    private String cnpj;
    private String nomeEmpresarial;
    private String cep;
    private String uf;
    private String municipio;
    private String bairro;
    private String logradouro;
    private String complemento;
    private String numero;
    private Integer codigoUf;
    private Integer codigoMunicipio;
    private String origemConsulta;

    public String getSigla() {
        return sigla;
    }
    public void setSigla(String sigla) {
        this.sigla = sigla;
    }
    public String getInscricaoEstadual() {
        return inscricaoEstadual;
    }
    public void setInscricaoEstadual(String inscricaoEstadual) {
        this.inscricaoEstadual = inscricaoEstadual;
    }
    public String getCnpj() {
        return cnpj;
    }
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    public String getNomeEmpresarial() {
        return nomeEmpresarial;
    }
    public void setNomeEmpresarial(String nomeEmpresarial) {
        this.nomeEmpresarial = nomeEmpresarial;
    }
    public String getCep() {
        return cep;
    }
    public void setCep(String cep) {
        this.cep = cep;
    }
    public String getUf() {
        return uf;
    }
    public void setUf(String uf) {
        this.uf = uf;
    }
    public String getMunicipio() {
        return municipio;
    }
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }
    public String getBairro() {
        return bairro;
    }
    public void setBairro(String bairro) {
        this.bairro = bairro;
    }
    public String getLogradouro() {
        return logradouro;
    }
    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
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
    public Integer getCodigoUf() {
        return codigoUf;
    }
    public void setCodigoUf(Integer codigoUf) {
        this.codigoUf = codigoUf;
    }
    public Integer getCodigoMunicipio() {
        return codigoMunicipio;
    }
    public void setCodigoMunicipio(Integer codigoMunicipio) {
        this.codigoMunicipio = codigoMunicipio;
    }
    public String getOrigemConsulta() {
        return origemConsulta;
    }
    public void setOrigemConsulta(String origemConsulta) {
        this.origemConsulta = origemConsulta;
    }

    @Override
    public String toString() {
        return "Empresa{" +
                "bairro='" + bairro + '\'' +
                ", sigla='" + sigla + '\'' +
                ", inscricaoEstadual='" + inscricaoEstadual + '\'' +
                ", cnpj='" + cnpj + '\'' +
                ", nomeEmpresarial='" + nomeEmpresarial + '\'' +
                ", cep='" + cep + '\'' +
                ", uf='" + uf + '\'' +
                ", municipio='" + municipio + '\'' +
                ", logradouro='" + logradouro + '\'' +
                ", complemento='" + complemento + '\'' +
                ", numero='" + numero + '\'' +
                ", codigoUf=" + codigoUf +
                ", codigoMunicipio=" + codigoMunicipio +
                ", origemConsulta='" + origemConsulta + '\'' +
                '}';
    }
}