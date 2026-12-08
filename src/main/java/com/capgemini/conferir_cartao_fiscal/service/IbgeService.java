package com.capgemini.conferir_cartao_fiscal.service;

import com.capgemini.conferir_cartao_fiscal.model.dto.MunicipioIbgeResponse;
import com.capgemini.conferir_cartao_fiscal.model.dto.UfIbgeResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

@Service
public class IbgeService {

    private final Map<String, Integer> cacheMunicipios =
            new HashMap<>();

    private final Map<String, Integer> cacheUfs =
            new HashMap<>();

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

        String chave =
                normalizar(uf)
                        + "|"
                        + normalizar(municipio);

        // CACHE
        if (cacheMunicipios.containsKey(chave)) {
            return cacheMunicipios.get(chave);
        }

        MunicipioIbgeResponse[] municipios =
                buscarMunicipiosPorUf(uf);

        if (municipios == null) {
            return null;
        }

        for (MunicipioIbgeResponse item : municipios) {

            if (normalizar(item.getNome())
                    .equals(normalizar(municipio))) {

                cacheMunicipios.put(
                        chave,
                        item.getId());

                return item.getId();
            }
        }

        return null;
    }

    public Integer obterCodigoUf(
            String siglaUf) {

        String chave =
                normalizar(siglaUf);

        // CACHE
        if (cacheUfs.containsKey(chave)) {
            return cacheUfs.get(chave);
        }

        String url =
                "https://servicodados.ibge.gov.br/api/v1/localidades/estados/"
                        + siglaUf;

        UfIbgeResponse uf =
                restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(UfIbgeResponse.class);

        if (uf == null) {
            return null;
        }

        cacheUfs.put(
                chave,
                uf.getId());

        return uf.getId();
    }

    private String normalizar(
            String texto) {

        if (texto == null) {
            return "";
        }

        return Normalizer
                .normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase()
                .trim();
    }
}