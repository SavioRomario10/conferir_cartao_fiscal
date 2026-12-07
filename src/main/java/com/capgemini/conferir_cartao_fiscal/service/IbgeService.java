package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.DTO.MunicipioIbgeResponse;
import com.capgemini.conferir_cartao_fiscal.model.DTO.UfIbgeResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class IbgeService {

    private final RestClient restClient =
            RestClient.create();

    public MunicipioIbgeResponse[] buscarMunicipiosPorUf(
            String uf) {

        String url =
                "https://servicodados.ibge.gov.br/api/v1/localidades/estados/"
                        + uf
                        + "/municipios";

        return restClient.get()
                .uri(url)
                .retrieve()
                .body(MunicipioIbgeResponse[].class);
    }

    public Integer obterCodigoMunicipio(
            String uf,
            String municipio) {

        MunicipioIbgeResponse[] municipios =
                buscarMunicipiosPorUf(uf);

        if (municipios == null) {
            return null;
        }

        for (MunicipioIbgeResponse item : municipios) {
            if (item.getNome()
                    .equalsIgnoreCase(municipio)) {
                return item.getId();
            }
        }

        return null;
    }

    public Integer obterCodigoUf(
            String siglaUf) {

        String url =
                "https://servicodados.ibge.gov.br/api/v1/localidades/estados/"
                        + siglaUf;

        UfIbgeResponse uf =
                restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(UfIbgeResponse.class);

        return uf.getId();
    }
}