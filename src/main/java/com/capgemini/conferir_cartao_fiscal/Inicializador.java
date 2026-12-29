package com.capgemini.conferir_cartao_fiscal;

import com.capgemini.conferir_cartao_fiscal.exception.PlanilhaInvalidaException;
import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;
import com.capgemini.conferir_cartao_fiscal.service.ProcessamentoLoteService;
import com.capgemini.conferir_cartao_fiscal.util.CaminhoAplicacaoUtils;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;
import com.capgemini.conferir_cartao_fiscal.view.TelaPrincipal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.List;

@Component
public class Inicializador implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(Inicializador.class);

    private final ProcessamentoLoteService processamentoLoteService;

    @Value("${app.excel}")
    private String excelPadrao;

    @Value("${app.saida}")
    private String pastaSaidaPadrao;

    @Value("${app.base-dir:.}")
    private String diretorioBaseConfigurado;

    private int codigoSaida = 0;

    public Inicializador(
            ProcessamentoLoteService processamentoLoteService) {

        this.processamentoLoteService = processamentoLoteService;
    }

    public int getCodigoSaida() {
        return codigoSaida;
    }

    @Override
    public void run(String... args) {

        codigoSaida = 0;

        boolean modoAutomatico = false;

        String caminhoArquivo = excelPadrao;
        String pastaDestino = pastaSaidaPadrao;

        String dadosLoja = null;
        boolean arquivoInformado = false;

        for (int i = 0; i < args.length; i++) {

            String argumento = args[i];

            if ("--auto".equalsIgnoreCase(argumento)) {
                modoAutomatico = true;
                continue;
            }

            if ("--arquivo".equalsIgnoreCase(argumento)) {

                if (i + 1 >= args.length
                        || args[i + 1].isBlank()
                        || args[i + 1].startsWith("--")) {

                    log.error("Caminho do arquivo não informado.");
                    codigoSaida = 2;
                    return;
                }

                caminhoArquivo = args[++i];
                arquivoInformado = true;
                continue;
            }

            if ("--saida".equalsIgnoreCase(argumento)) {

                if (i + 1 >= args.length
                        || args[i + 1].isBlank()
                        || args[i + 1].startsWith("--")) {

                    log.error("Pasta de saída não informada.");
                    codigoSaida = 3;
                    return;
                }

                pastaDestino = args[++i];
                continue;
            }

            if ("--data".equalsIgnoreCase(argumento)) {

                if (i + 1 >= args.length
                        || args[i + 1].isBlank()
                        || args[i + 1].startsWith("--")) {

                    log.error("Dados da loja não informados.");
                    codigoSaida = 2;
                    return;
                }

                dadosLoja = args[++i];
                continue;
            }

            log.error("Argumento não reconhecido: {}", argumento);
            codigoSaida = 3;
            return;
        }

        if (dadosLoja != null && arquivoInformado) {

            log.error(
                    "Utilize --arquivo ou --data, nunca os dois.");

            codigoSaida = 2;
            return;
        }

        try {

            Path diretorioBase =
                    Path.of(diretorioBaseConfigurado)
                            .toAbsolutePath()
                            .normalize();

            caminhoArquivo =
                    CaminhoAplicacaoUtils.resolver(
                                    diretorioBase,
                                    caminhoArquivo)
                            .toString();

            pastaDestino =
                    CaminhoAplicacaoUtils.resolver(
                                    diretorioBase,
                                    pastaDestino)
                            .toString();

            log.info("Diretório-base da aplicação: {}", diretorioBase);

            if (!modoAutomatico) {

                log.info("Modo manual selecionado.");

                if (GraphicsEnvironment.isHeadless()) {

                    log.info(
                            "Ambiente sem suporte gráfico. Interface não será iniciada.");

                    return;
                }

                String pastaDestinoManual = pastaDestino;

                SwingUtilities.invokeLater(() -> {

                    TelaPrincipal tela =
                            new TelaPrincipal(
                                    processamentoLoteService,
                                    pastaDestinoManual);

                    tela.setVisible(true);
                });

                return;
            }

            log.info("Iniciando processamento automático.");

            if (dadosLoja != null) {

                log.info("Tipo de entrada: DADOS DIRETOS (--data)");

            } else {

                log.info("Tipo de entrada: ARQUIVO (--arquivo)");
                log.info("Arquivo de entrada: {}", caminhoArquivo);
            }

            log.info("Diretório de saída: {}", pastaDestino);

            ResultadoProcessamento resultado;

            if (dadosLoja != null) {

                String[] campos = dadosLoja.split(",", -1);

                if (campos.length != 3) {

                    log.error(
                            "Formato inválido. Utilize SIGLA,CNPJ,IE.");

                    codigoSaida = 2;
                    return;
                }

                String sigla = campos[0].trim();

                String cnpj = CnpjUtils.limpar(
                        campos[1].trim());

                String inscricaoEstadual = campos[2].trim();

                if (sigla.isBlank()
                        || cnpj == null
                        || cnpj.isBlank()
                        || inscricaoEstadual.isBlank()) {

                    log.error(
                            "SIGLA, CNPJ e IE são obrigatórios.");

                    codigoSaida = 2;
                    return;
                }

                LojaExcel loja =
                        new LojaExcel(
                                cnpj,
                                inscricaoEstadual,
                                sigla);

                resultado =
                        processamentoLoteService.executar(
                                List.of(loja),
                                pastaDestino,
                                true);

            } else {

                resultado =
                        processamentoLoteService.executar(
                                caminhoArquivo,
                                pastaDestino,
                                true);
            }

            if (resultado.getErros() > 0) {

                codigoSaida = 1;

                log.warn(
                        "Processamento concluído com falhas. "
                                + "Sucessos: {} Erros: {}",
                        resultado.getSucessos(),
                        resultado.getErros());

            } else {

                codigoSaida = 0;

                log.info(
                        "Processamento concluído com sucesso. Total: {}",
                        resultado.getSucessos());
            }

        } catch (PlanilhaInvalidaException e) {

            codigoSaida = 2;

            log.error(
                    "Falha na leitura ou validação do arquivo de entrada.",
                    e);

        } catch (Exception e) {

            codigoSaida = 3;

            log.error(
                    "Falha crítica durante o processamento.",
                    e);
        }
    }
}