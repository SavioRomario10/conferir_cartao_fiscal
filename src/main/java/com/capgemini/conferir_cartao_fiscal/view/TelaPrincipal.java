package com.capgemini.conferir_cartao_fiscal.view;

import com.capgemini.conferir_cartao_fiscal.model.dto.LojaExcel;
import com.capgemini.conferir_cartao_fiscal.model.dto.ProgressoProcessamento;
import com.capgemini.conferir_cartao_fiscal.model.dto.ResultadoProcessamento;
import com.capgemini.conferir_cartao_fiscal.service.ProcessamentoLoteService;
import com.capgemini.conferir_cartao_fiscal.util.CnpjUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class TelaPrincipal extends JFrame {

    private final ProcessamentoLoteService processamentoLoteService;
    private final String pastaSaidaPadrao;

    private final JProgressBar barraProgresso =
            new JProgressBar();

    private final JLabel labelStatus =
            new JLabel("Aguardando processamento.");

    private final JButton botaoAbrirPasta =
            new JButton("Abrir PDFs");

    private final JButton botaoNovaConsulta =
            new JButton("Nova Consulta");

    private final JButton botaoProcessar =
            new JButton("Gerar PDFs");

    private final JRadioButton radioExcel =
            new JRadioButton("Importar Excel/CSV");

    private final JRadioButton radioManual =
            new JRadioButton("Preenchimento manual", true);

    private final JTextField campoExcel =
            new JTextField(25);

    private final JTextField campoSigla =
            new JTextField(25);

    private final JTextField campoCnpj =
            new JTextField(25);

    private final JTextField campoInscricao =
            new JTextField(25);

    private final JTextField campoDestino =
            new JTextField(25);

    private final JTextArea areaMensagens =
            new JTextArea(7, 40);

    private final CardLayout cardLayout =
            new CardLayout();

    private final JPanel painelEntrada =
            new JPanel(cardLayout);

    private boolean processamentoEmAndamento = false;

    public TelaPrincipal(
            ProcessamentoLoteService processamentoLoteService,
            String pastaSaidaPadrao) {

        this.processamentoLoteService = processamentoLoteService;
        this.pastaSaidaPadrao = pastaSaidaPadrao;

        botaoAbrirPasta.setEnabled(false);

        setTitle("Conferir Cartão Fiscal");

        java.net.URL urlIcone =
                getClass().getResource("/icons/capgemini.png");

        if (urlIcone != null) {
            ImageIcon icone = new ImageIcon(urlIcone);
            setIconImage(icone.getImage());
        }

        setSize(610, 490);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel painelPrincipal =
                new JPanel(new BorderLayout(10, 10));

        painelPrincipal.setBorder(
                new EmptyBorder(10, 10, 10, 10));

        // Opções de entrada
        JPanel painelOpcoes =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(radioExcel);
        grupo.add(radioManual);

        painelOpcoes.add(radioManual);
        painelOpcoes.add(radioExcel);

        painelEntrada.add(criarPainelExcel(), "EXCEL");
        painelEntrada.add(criarPainelManual(), "MANUAL");

        cardLayout.show(painelEntrada, "MANUAL");

        radioExcel.addActionListener(
                e -> cardLayout.show(painelEntrada, "EXCEL"));

        radioManual.addActionListener(
                e -> cardLayout.show(painelEntrada, "MANUAL"));

        JPanel painelSuperior =
                new JPanel(new BorderLayout());

        painelSuperior.add(
                painelOpcoes,
                BorderLayout.NORTH);

        painelSuperior.add(
                painelEntrada,
                BorderLayout.CENTER);

        // Pasta de destino
        JPanel painelDestino =
                new JPanel(new BorderLayout(5, 5));

        painelDestino.setBorder(
                BorderFactory.createTitledBorder(
                        "Pasta de destino"));

        JButton botaoDestino =
                new JButton("Selecionar pasta");

        botaoDestino.addActionListener(
                e -> selecionarDestino());

        painelDestino.add(
                campoDestino,
                BorderLayout.CENTER);

        painelDestino.add(
                botaoDestino,
                BorderLayout.EAST);

        JPanel painelCentro =
                new JPanel(new BorderLayout(10, 10));

        painelCentro.add(
                painelSuperior,
                BorderLayout.NORTH);

        painelCentro.add(
                painelDestino,
                BorderLayout.SOUTH);

        painelPrincipal.add(
                painelCentro,
                BorderLayout.NORTH);

        // Mensagens
        areaMensagens.setEditable(false);

        JScrollPane scroll =
                new JScrollPane(areaMensagens);

        scroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Mensagens do processamento"));

        painelPrincipal.add(
                scroll,
                BorderLayout.CENTER);

        // Botões inferiores
        JPanel painelInferior =
                new JPanel(new BorderLayout());

        JPanel painelBotoesEsquerda =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        painelBotoesEsquerda.add(botaoNovaConsulta);

        JPanel painelBotoesDireita =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        painelBotoesDireita.add(botaoAbrirPasta);
        painelBotoesDireita.add(botaoProcessar);

        painelInferior.add(
                painelBotoesEsquerda,
                BorderLayout.WEST);

        painelInferior.add(
                painelBotoesDireita,
                BorderLayout.EAST);

        // Barra de progresso
        barraProgresso.setStringPainted(true);
        barraProgresso.setString("Aguardando");
        barraProgresso.setMinimum(0);
        barraProgresso.setMaximum(100);
        barraProgresso.setValue(0);

        // Painel de progresso
        JPanel painelProgresso =
                new JPanel(new BorderLayout(5, 5));

        painelProgresso.add(
                labelStatus,
                BorderLayout.NORTH);

        painelProgresso.add(
                barraProgresso,
                BorderLayout.CENTER);

        // Rodapé
        JPanel painelRodape =
                new JPanel(new BorderLayout(5, 10));

        painelRodape.add(
                painelProgresso,
                BorderLayout.NORTH);

        painelRodape.add(
                painelInferior,
                BorderLayout.SOUTH);

        painelPrincipal.add(
                painelRodape,
                BorderLayout.SOUTH);

        add(painelPrincipal);

        // Eventos
        botaoAbrirPasta.addActionListener(
                e -> abrirPastaDestino());

        botaoNovaConsulta.addActionListener(
                e -> novaConsulta());

        botaoProcessar.addActionListener(
                e -> iniciarProcessamento());
    }

    private JPanel criarPainelExcel() {

        JPanel painel =
                new JPanel(new BorderLayout(5, 5));

        painel.setBorder(
                BorderFactory.createTitledBorder(
                        "Selecionar planilha Excel ou CSV"));

        JButton botaoSelecionar =
                new JButton("Procurar");

        botaoSelecionar.addActionListener(
                e -> selecionarExcel());

        painel.add(
                campoExcel,
                BorderLayout.CENTER);

        painel.add(
                botaoSelecionar,
                BorderLayout.EAST);

        return painel;
    }

    private JPanel criarPainelManual() {

        JPanel painel =
                new JPanel(new GridBagLayout());

        painel.setBorder(
                BorderFactory.createTitledBorder(
                        "Dados da loja"));

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridy = 0;
        gbc.insets = new Insets(3, 2, 3, 2);
        gbc.anchor = GridBagConstraints.WEST;

        // SIGLA
        gbc.gridx = 0;
        painel.add(new JLabel("Sigla:"), gbc);

        gbc.gridx = 1;
        campoSigla.setColumns(4);
        painel.add(campoSigla, gbc);

        // CNPJ
        gbc.gridx = 2;
        painel.add(new JLabel("CNPJ:"), gbc);

        gbc.gridx = 3;
        campoCnpj.setColumns(12);
        painel.add(campoCnpj, gbc);

        // INSCRIÇÃO ESTADUAL
        gbc.gridx = 4;
        painel.add(new JLabel("IE:"), gbc);

        gbc.gridx = 5;
        campoInscricao.setColumns(12);
        painel.add(campoInscricao, gbc);

        return painel;
    }

    private void selecionarExcel() {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "Planilhas Excel e CSV (*.xlsx, *.csv)",
                        "xlsx",
                        "csv"));

        chooser.setDialogTitle(
                "Importar Excel/CSV");

        int resultado =
                chooser.showOpenDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {

            File arquivo =
                    chooser.getSelectedFile();

            campoExcel.setText(
                    arquivo.getAbsolutePath());
        }
    }

    private void selecionarDestino() {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setFileSelectionMode(
                JFileChooser.DIRECTORIES_ONLY);

        chooser.setDialogTitle(
                "Selecionar pasta de destino");

        int resultado =
                chooser.showOpenDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {

            File pasta =
                    chooser.getSelectedFile();

            campoDestino.setText(
                    pasta.getAbsolutePath());

            campoDestino.setBackground(Color.WHITE);
        }
    }

    /**
     * Limpa somente o estado da interface.
     * Não exclui PDFs, TXT ou logs existentes.
     */
    private void novaConsulta() {

        if (processamentoEmAndamento) {
            return;
        }

        campoExcel.setText("");
        campoSigla.setText("");
        campoCnpj.setText("");
        campoInscricao.setText("");
        campoDestino.setText("");

        campoDestino.setBackground(Color.WHITE);

        radioManual.setSelected(true);
        cardLayout.show(painelEntrada, "MANUAL");

        areaMensagens.setText("");

        barraProgresso.setIndeterminate(false);
        barraProgresso.setMinimum(0);
        barraProgresso.setMaximum(100);
        barraProgresso.setValue(0);
        barraProgresso.setString("Aguardando");

        labelStatus.setText(
                "Aguardando processamento.");

        botaoProcessar.setEnabled(true);
        botaoNovaConsulta.setEnabled(true);
        botaoAbrirPasta.setEnabled(false);

        campoSigla.requestFocusInWindow();
    }

    private void iniciarProcessamento() {

        if (processamentoEmAndamento) {
            return;
        }

        String destinoInformado =
                campoDestino.getText().trim();

        final String pastaDestino =
                destinoInformado.isBlank()
                        ? pastaSaidaPadrao
                        : destinoInformado;

        if (destinoInformado.isBlank()) {

            String caminhoCompleto =
                    new File(pastaDestino)
                            .getAbsolutePath();

            campoDestino.setText(caminhoCompleto);

            campoDestino.setBackground(
                    new Color(235, 242, 250));
        }

        final boolean modoExcel =
                radioExcel.isSelected();

        final String caminhoExcel =
                campoExcel.getText().trim();

        LojaExcel lojaManual = null;

        if (modoExcel) {

            if (caminhoExcel.isBlank()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Selecione uma planilha Excel ou CSV.");

                return;
            }

        } else {

            String sigla =
                    campoSigla.getText().trim();

            String cnpj =
                    CnpjUtils.limpar(
                            campoCnpj.getText().trim());

            String inscricao =
                    campoInscricao.getText().trim();

            if (sigla.isBlank()
                    || cnpj == null
                    || cnpj.isBlank()
                    || inscricao.isBlank()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Preencha todos os dados da loja.",
                        "Validação",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            if (!CnpjUtils.valido(cnpj)) {

                JOptionPane.showMessageDialog(
                        this,
                        "CNPJ inválido. Verifique os dados informados.",
                        "Validação",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            lojaManual =
                    new LojaExcel(
                            cnpj,
                            inscricao,
                            sigla);
        }

        final LojaExcel lojaSelecionada =
                lojaManual;

        processamentoEmAndamento = true;

        botaoProcessar.setEnabled(false);
        botaoNovaConsulta.setEnabled(false);
        botaoAbrirPasta.setEnabled(false);

        areaMensagens.append(
                "Iniciando processamento...\n");

        barraProgresso.setIndeterminate(false);
        barraProgresso.setMinimum(0);
        barraProgresso.setMaximum(100);
        barraProgresso.setValue(0);
        barraProgresso.setString("0%");

        labelStatus.setText(
                "Consultando dados e gerando PDFs...");

        SwingWorker<ResultadoProcessamento, ProgressoProcessamento> worker =
                new SwingWorker<>() {

                    @Override
                    protected ResultadoProcessamento doInBackground()
                            throws Exception {

                        if (modoExcel) {

                            return processamentoLoteService.executar(
                                    caminhoExcel,
                                    pastaDestino,
                                    progresso -> publish(progresso));
                        }

                        return processamentoLoteService.executar(
                                List.of(lojaSelecionada),
                                pastaDestino,
                                progresso -> publish(progresso));
                    }

                    @Override
                    protected void process(
                            List<ProgressoProcessamento> atualizacoes) {

                        for (ProgressoProcessamento progresso : atualizacoes) {

                            barraProgresso.setIndeterminate(false);

                            barraProgresso.setValue(
                                    progresso.getPercentual());

                            barraProgresso.setString(
                                    progresso.getPercentual() + "%");

                            labelStatus.setText(
                                    "Loja: " + progresso.getSiglaLoja()
                                            + " | Processadas: "
                                            + progresso.getProcessadas()
                                            + "/" + progresso.getTotal()
                                            + " | Sucessos: "
                                            + progresso.getSucessos()
                                            + " | Erros: "
                                            + progresso.getErros());

                            String status =
                                    progresso.isSucessoLoja()
                                            ? "[OK] "
                                            : "[ERRO] ";

                            areaMensagens.append(
                                    status
                                            + progresso.getSiglaLoja()
                                            + " - "
                                            + progresso.getMensagem()
                                            + "\n");

                            areaMensagens.setCaretPosition(
                                    areaMensagens.getDocument().getLength());
                        }
                    }

                    @Override
                    protected void done() {

                        try {

                            ResultadoProcessamento resultado =
                                    get();

                            barraProgresso.setIndeterminate(false);

                            if (resultado.getErros() == 0) {

                                barraProgresso.setValue(100);
                                barraProgresso.setString("100%");

                                labelStatus.setText(
                                        "Processamento finalizado com sucesso.");

                            } else if (resultado.getSucessos() > 0) {

                                barraProgresso.setValue(100);
                                barraProgresso.setString("Concluído com erros");

                                labelStatus.setText(
                                        "Processamento concluído com falhas.");

                            } else {

                                barraProgresso.setValue(0);
                                barraProgresso.setString("Falha");

                                labelStatus.setText(
                                        "Nenhum PDF foi gerado.");
                            }

                            botaoAbrirPasta.setEnabled(
                                    resultado.getSucessos() > 0);

                            areaMensagens.append(
                                    "Processamento finalizado.\n"
                                            + "Sucessos: "
                                            + resultado.getSucessos()
                                            + "\nErros: "
                                            + resultado.getErros()
                                            + "\n");

                        } catch (Exception e) {

                            Throwable causa = e;

                            if (e instanceof ExecutionException
                                    && e.getCause() != null) {

                                causa = e.getCause();
                            }

                            String mensagem =
                                    causa.getMessage();

                            if (mensagem == null
                                    || mensagem.isBlank()) {

                                mensagem =
                                        "Erro inesperado durante o processamento.";
                            }

                            areaMensagens.append(
                                    "[ERRO] " + mensagem + "\n");

                            barraProgresso.setIndeterminate(false);
                            barraProgresso.setValue(0);
                            barraProgresso.setString("Erro");

                            labelStatus.setText(
                                    "Falha durante o processamento.");

                        } finally {

                            processamentoEmAndamento = false;

                            botaoProcessar.setEnabled(true);
                            botaoNovaConsulta.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void abrirPastaDestino() {

        String caminho =
                campoDestino.getText().trim();

        if (caminho.isBlank()) {
            caminho = pastaSaidaPadrao;
        }

        File pasta =
                new File(caminho, "pdfs");

        if (!pasta.exists()
                || !pasta.isDirectory()) {

            JOptionPane.showMessageDialog(
                    this,
                    "A pasta selecionada não existe.");

            return;
        }

        try {

            Desktop.getDesktop().open(pasta);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível abrir a pasta: "
                            + e.getMessage());
        }
    }
}