package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.BrasilApiResponse;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import org.springframework.stereotype.Service;

@Service
public class EmpresaService {

    private final BrasilApiService brasilApiService;
    private final IbgeService ibgeService;

    public EmpresaService(
            BrasilApiService brasilApiService,
            IbgeService ibgeService) {

        this.brasilApiService = brasilApiService;
        this.ibgeService = ibgeService;
    }

    public Empresa buscarEmpresa(
            String cnpj) {

        BrasilApiResponse response =
                brasilApiService.consultar(cnpj);

        Empresa empresa =
                new Empresa();

        empresa.setCnpj(response.getCnpj());
        empresa.setNomeEmpresarial(
                response.getNome_empresarial());

        empresa.setCep(response.getCep());
        empresa.setUf(response.getUf());
        empresa.setMunicipio(
                response.getMunicipio());

        empresa.setBairro(
                response.getBairro());

        empresa.setLogradouro(
                response.getLogradouro());

        empresa.setNumero(
                response.getNumero());

        empresa.setComplemento(
                response.getComplemento());

        empresa.setCodigoUf(
                ibgeService.obterCodigoUf(
                        response.getUf()));

        empresa.setCodigoMunicipio(
                ibgeService.obterCodigoMunicipio(
                        response.getUf(),
                        response.getMunicipio()));

        return empresa;
    }

    public Empresa montarEmpresa(
            LojaExcel lojaExcel) {

        BrasilApiResponse response =
                brasilApiService.consultar(
                        lojaExcel.getCnpj());

        Empresa empresa =
                new Empresa();

        empresa.setSigla(
                lojaExcel.getSigla());

        empresa.setCnpj(
                lojaExcel.getCnpj());

        empresa.setInscricaoEstadual(
                lojaExcel.getInscricaoEstadual());

        empresa.setNomeEmpresarial(
                response.getNome_empresarial());

        empresa.setCep(
                response.getCep());

        empresa.setUf(
                response.getUf());

        empresa.setMunicipio(
                response.getMunicipio());

        empresa.setBairro(
                response.getBairro());

        empresa.setLogradouro(
                response.getLogradouro());

        empresa.setNumero(
                response.getNumero());

        empresa.setComplemento(
                response.getComplemento());

        empresa.setCodigoUf(
                ibgeService.obterCodigoUf(
                        response.getUf()));

        empresa.setCodigoMunicipio(
                ibgeService.obterCodigoMunicipio(
                        response.getUf(),
                        response.getMunicipio()));

        return empresa;
    }
}