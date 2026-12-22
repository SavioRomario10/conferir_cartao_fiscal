package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.Empresa;
import com.capgemini.conferir_cartao_fiscal.model.dto.BrasilApiResponse;
import com.capgemini.conferir_cartao_fiscal.model.dto.CnpjaResponse;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.util.LogradouroUtils;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmpresaService {

    private final BrasilApiService brasilApiService;
    private final CnpjaService cnpjaService;
    private final IbgeService ibgeService;

    private static final Logger log =
            LoggerFactory.getLogger(
                    EmpresaService.class);

    public EmpresaService(
            BrasilApiService brasilApiService,
            CnpjaService cnpjaService,
            IbgeService ibgeService) {

        this.brasilApiService = brasilApiService;
        this.cnpjaService = cnpjaService;
        this.ibgeService = ibgeService;
    }

    public Empresa buscarEmpresa(
            String cnpj) {

        BrasilApiResponse response =
                brasilApiService.consultar(cnpj);

        Empresa empresa =
                new Empresa();

        empresa.setCnpj(
                response.getCnpj());

        preencherDadosBrasilApi(
                empresa,
                response);

        preencherDadosIbge(
                empresa);

        return empresa;
    }

    public Empresa montarEmpresa(
            LojaExcel lojaExcel) {

        try {

            log.info("Consultando BrasilAPI: {}", lojaExcel.getSigla());

            BrasilApiResponse response =
                    brasilApiService.consultar(
                            lojaExcel.getCnpj());

            Empresa empresa =
                    criarEmpresaBase(
                            lojaExcel);

            preencherDadosBrasilApi(
                    empresa,
                    response);

            validarLogradouro(empresa);

            preencherDadosIbge(
                    empresa);

            empresa.setOrigemConsulta(
                    "BRASIL_API");

            return empresa;

        } catch (Exception e) {

            log.warn("BrasilAPI não retornou dados para {}. Utilizando CNPJA.", lojaExcel.getSigla());

            CnpjaResponse response =
                    cnpjaService.consultar(
                            lojaExcel.getCnpj());

            Empresa empresa =
                    criarEmpresaBase(
                            lojaExcel);

            preencherDadosCnpja(
                    empresa,
                    response);

            validarLogradouro(empresa);

            preencherDadosIbge(
                    empresa);

            empresa.setOrigemConsulta(
                    "CNPJA");

            return empresa;
        }
    }

    private Empresa criarEmpresaBase(
            LojaExcel lojaExcel) {

        Empresa empresa =
                new Empresa();

        empresa.setSigla(
                lojaExcel.getSigla());

        empresa.setCnpj(
                lojaExcel.getCnpj());

        empresa.setInscricaoEstadual(
                lojaExcel.getInscricaoEstadual());

        return empresa;
    }

    private void preencherDadosBrasilApi(
            Empresa empresa,
            BrasilApiResponse response) {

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

        String logradouroCompleto =
                LogradouroUtils.montar(
                        response.getDescricao_tipo_de_logradouro(),
                        response.getLogradouro());

        empresa.setLogradouro(logradouroCompleto);

        empresa.setNumero(
                response.getNumero());

        empresa.setComplemento(
                response.getComplemento());
    }

    private void preencherDadosCnpja(
            Empresa empresa,
            CnpjaResponse response) {

        empresa.setCnpj(
                response.getTaxId());

        if (response == null || response.getCompany() == null) {

            throw new IllegalStateException(
                    "A CNPJA não retornou dados empresariais completos.");
        }

        empresa.setNomeEmpresarial(
                response.getCompany().getName());

        empresa.setCep(
                response.getAddress().getZip());

        empresa.setLogradouro(
                LogradouroUtils.normalizar(
                        response.getAddress().getStreet()));

        empresa.setNumero(
                response.getAddress().getNumber());

        empresa.setBairro(
                response.getAddress().getDistrict());

        empresa.setMunicipio(
                response.getAddress().getCity());

        empresa.setUf(
                response.getAddress().getState());

        empresa.setComplemento(
                response.getAddress().getDetails());
    }

    private void preencherDadosIbge(
            Empresa empresa) {

        empresa.setCodigoUf(
                ibgeService.obterCodigoUf(
                        empresa.getUf()));

        empresa.setCodigoMunicipio(
                ibgeService.obterCodigoMunicipio(
                        empresa.getUf(),
                        empresa.getMunicipio()));
    }

    private void validarLogradouro(Empresa empresa) {

        String logradouro = empresa.getLogradouro();

        if (logradouro == null || logradouro.isBlank()) {

            throw new IllegalStateException(
                    "Logradouro não informado para a loja "
                            + empresa.getSigla());
        }

        if (!LogradouroUtils.possuiTipo(logradouro)) {

            log.warn(
                    "Logradouro sem tipo identificado. "
                            + "Loja: {} | Logradouro: {}",
                    empresa.getSigla(),
                    logradouro);
        }
    }
}