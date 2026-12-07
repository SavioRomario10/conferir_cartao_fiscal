package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.DTO.SintegraResponse;
import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import org.springframework.stereotype.Service;

@Service
public class EmpresaService {

    private final SintegraService sintegraService;

    public EmpresaService(SintegraService sintegraService) {
        this.sintegraService = sintegraService;
    }

    public Empresa buscarEmpresa(String cnpj) {

        SintegraResponse response =
                sintegraService.consultar(cnpj);

        Empresa empresa = new Empresa();

        empresa.setCnpj(response.getCnpj());
        empresa.setNomeEmpresarial(response.getNome_empresarial());
        empresa.setNomeFantasia(response.getNome_fantasia());
        empresa.setCep(response.getCep());
        empresa.setUf(response.getUf());
        empresa.setMunicipio(response.getMunicipio());
        empresa.setBairro(response.getBairro());
        empresa.setLogradouro(response.getLogradouro());
        empresa.setNumero(response.getNumero());

        return empresa;
    }
}