package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.DTO.SintegraResponse;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import org.springframework.stereotype.Service;

@Service
public class EmpresaService {

    private final SintegraService brasilApiService;
    private final IbgeService ibgeService;

    public EmpresaService(
            SintegraService brasilApiService,
            IbgeService ibgeService) {

        this.brasilApiService = brasilApiService;
        this.ibgeService = ibgeService;
    }

    public Empresa buscarEmpresa(
            String cnpj) {

        SintegraResponse response =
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
}