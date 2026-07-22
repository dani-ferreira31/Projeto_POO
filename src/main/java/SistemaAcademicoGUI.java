import javax.swing.BorderFactory;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ButtonGroup;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class SistemaAcademicoGUI extends JFrame {

    private static final String PERFIL_ALUNO = "ALUNO";
    private static final String PERFIL_PROFESSOR = "PROFESSOR";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ISistemaAcademico sistema;
    private String perfilAtual;

    private JMenuItem itemRegistrarEntrega;
    private JMenuItem itemCancelarEntrega;
    private JMenuItem itemAvaliarEntrega;
    private JMenuItem itemListarAtrasadas;

    private JLabel rotuloStatus;
    private JTable tabela;

    public SistemaAcademicoGUI(ISistemaAcademico sistema, String perfilInicial) {
        super("Sistema Academico de Gerenciamento de Entregas de Atividades");
        this.sistema = sistema;
        this.perfilAtual = perfilInicial;
        montarInterface();
        atualizarPermissoesMenu();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
    }

    private void montarInterface() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(criarMenuPerfil());
        menuBar.add(criarMenuAlunos());
        menuBar.add(criarMenuAtividades());
        menuBar.add(criarMenuEntregas());
        menuBar.add(criarMenuArquivo());
        setJMenuBar(menuBar);

        rotuloStatus = new JLabel("Perfil atual: " + perfilAtual);
        rotuloStatus.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        tabela = new JTable(criarModeloTabela(new String[]{"Informacao"}));
        tabela.setRowHeight(22);

        JPanel painelPrincipal = new JPanel(new BorderLayout());
        painelPrincipal.add(rotuloStatus, BorderLayout.NORTH);
        painelPrincipal.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(painelPrincipal);
    }

    private DefaultTableModel criarModeloTabela(String[] colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    private void exibirStatus(String texto) {
        rotuloStatus.setForeground(Color.DARK_GRAY);
        rotuloStatus.setText(texto);
    }

    private void exibirErro(String texto) {
        rotuloStatus.setForeground(new Color(178, 34, 34));
        rotuloStatus.setText(texto);
    }

    private void exibirAlunos(List<Aluno> alunos) {
        DefaultTableModel modelo = criarModeloTabela(new String[]{"Matricula", "Nome", "Curso", "Email"});
        for (Aluno aluno : alunos) {
            modelo.addRow(new Object[]{aluno.getMatricula(), aluno.getNome(), aluno.getCurso(), aluno.getEmail()});
        }
        tabela.setModel(modelo);
    }

    private void exibirAtividades(List<Atividade> atividades) {
        DefaultTableModel modelo = criarModeloTabela(new String[]{"Codigo", "Titulo", "Disciplina", "Professor", "Prazo"});
        for (Atividade atividade : atividades) {
            modelo.addRow(new Object[]{
                    atividade.getCodigo(),
                    atividade.getTitulo(),
                    atividade.getDisciplina(),
                    atividade.getProfessor(),
                    atividade.getPrazoEntrega().format(FORMATO_DATA)});
        }
        tabela.setModel(modelo);
    }

    private void exibirEntregas(List<Entrega> entregas) {
        DefaultTableModel modelo = criarModeloTabela(new String[]{"Id", "Matricula Aluno", "Codigo Atividade", "Data/Hora", "Conteudo", "Nota", "Status"});
        for (Entrega entrega : entregas) {
            modelo.addRow(new Object[]{
                    entrega.getId(),
                    entrega.getMatriculaAluno(),
                    entrega.getCodigoAtividade(),
                    entrega.getDataHoraEntrega().format(FORMATO_DATA),
                    entrega.getConteudo(),
                    entrega.getNota(),
                    entrega.getStatus()});
        }
        tabela.setModel(modelo);
    }

    private JMenu criarMenuPerfil() {
        JMenu menuPerfil = new JMenu("Perfil");
        JRadioButtonMenuItem itemAluno = new JRadioButtonMenuItem("Aluno", perfilAtual.equals(PERFIL_ALUNO));
        JRadioButtonMenuItem itemProfessor = new JRadioButtonMenuItem("Professor", perfilAtual.equals(PERFIL_PROFESSOR));
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(itemAluno);
        grupo.add(itemProfessor);
        itemAluno.addActionListener(e -> {
            perfilAtual = PERFIL_ALUNO;
            atualizarPermissoesMenu();
            exibirStatus("Perfil atual: " + perfilAtual);
        });
        itemProfessor.addActionListener(e -> {
            perfilAtual = PERFIL_PROFESSOR;
            atualizarPermissoesMenu();
            exibirStatus("Perfil atual: " + perfilAtual);
        });
        menuPerfil.add(itemAluno);
        menuPerfil.add(itemProfessor);
        return menuPerfil;
    }

    private JMenu criarMenuAlunos() {
        JMenu menuAlunos = new JMenu("Alunos");

        JMenuItem itemCadastrar = new JMenuItem("Cadastrar Aluno");
        itemCadastrar.addActionListener(e -> cadastrarAluno());

        JMenuItem itemRemover = new JMenuItem("Remover Aluno");
        itemRemover.addActionListener(e -> removerAluno());

        JMenuItem itemPesquisarMatricula = new JMenuItem("Pesquisar por Matricula");
        itemPesquisarMatricula.addActionListener(e -> pesquisarAlunoPorMatricula());

        JMenuItem itemPesquisarNome = new JMenuItem("Pesquisar por Nome");
        itemPesquisarNome.addActionListener(e -> pesquisarAlunoPorNome());

        menuAlunos.add(itemCadastrar);
        menuAlunos.add(itemRemover);
        menuAlunos.add(itemPesquisarMatricula);
        menuAlunos.add(itemPesquisarNome);
        return menuAlunos;
    }

    private JMenu criarMenuAtividades() {
        JMenu menuAtividades = new JMenu("Atividades");

        JMenuItem itemCadastrar = new JMenuItem("Cadastrar Atividade");
        itemCadastrar.addActionListener(e -> cadastrarAtividade());

        JMenuItem itemRemover = new JMenuItem("Remover Atividade");
        itemRemover.addActionListener(e -> removerAtividade());

        JMenuItem itemListarPorDisciplina = new JMenuItem("Listar por Disciplina");
        itemListarPorDisciplina.addActionListener(e -> listarAtividadesPorDisciplina());

        menuAtividades.add(itemCadastrar);
        menuAtividades.add(itemRemover);
        menuAtividades.add(itemListarPorDisciplina);
        return menuAtividades;
    }

    private JMenu criarMenuEntregas() {
        JMenu menuEntregas = new JMenu("Entregas");

        itemRegistrarEntrega = new JMenuItem("Registrar Entrega");
        itemRegistrarEntrega.addActionListener(e -> registrarEntrega());

        itemCancelarEntrega = new JMenuItem("Cancelar Entrega");
        itemCancelarEntrega.addActionListener(e -> cancelarEntrega());

        itemAvaliarEntrega = new JMenuItem("Avaliar Entrega");
        itemAvaliarEntrega.addActionListener(e -> avaliarEntrega());

        JMenuItem itemListarPorAluno = new JMenuItem("Listar Entregas por Aluno");
        itemListarPorAluno.addActionListener(e -> listarEntregasPorAluno());

        itemListarAtrasadas = new JMenuItem("Listar Entregas Atrasadas");
        itemListarAtrasadas.addActionListener(e -> listarEntregasAtrasadas());

        JMenuItem itemCalcularMedia = new JMenuItem("Calcular Media do Aluno");
        itemCalcularMedia.addActionListener(e -> calcularMedia());

        menuEntregas.add(itemRegistrarEntrega);
        menuEntregas.add(itemCancelarEntrega);
        menuEntregas.add(itemAvaliarEntrega);
        menuEntregas.add(itemListarPorAluno);
        menuEntregas.add(itemListarAtrasadas);
        menuEntregas.add(itemCalcularMedia);
        return menuEntregas;
    }

    private JMenu criarMenuArquivo() {
        JMenu menuArquivo = new JMenu("Arquivo");

        JMenuItem itemSalvar = new JMenuItem("Salvar Dados");
        itemSalvar.addActionListener(e -> salvarDados());

        JMenuItem itemRecuperar = new JMenuItem("Recuperar Dados");
        itemRecuperar.addActionListener(e -> recuperarDados());

        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.addActionListener(e -> System.exit(0));

        menuArquivo.add(itemSalvar);
        menuArquivo.add(itemRecuperar);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);
        return menuArquivo;
    }

    private void atualizarPermissoesMenu() {
        boolean isAluno = perfilAtual.equals(PERFIL_ALUNO);
        itemRegistrarEntrega.setEnabled(isAluno);
        itemCancelarEntrega.setEnabled(!isAluno);
        itemAvaliarEntrega.setEnabled(!isAluno);
        itemListarAtrasadas.setEnabled(!isAluno);
    }

    private void cadastrarAluno() {
        JTextField campoMatricula = new JTextField();
        JTextField campoNome = new JTextField();
        JTextField campoCurso = new JTextField();
        JTextField campoEmail = new JTextField();
        JPanel painel = criarPainelFormulario(
                new String[]{"Matricula", "Nome", "Curso", "Email"},
                new JTextField[]{campoMatricula, campoNome, campoCurso, campoEmail});

        int opcao = JOptionPane.showConfirmDialog(this, painel, "Cadastrar Aluno", JOptionPane.OK_CANCEL_OPTION);
        if (opcao == JOptionPane.OK_OPTION) {
            Aluno aluno = new Aluno(campoMatricula.getText(), campoNome.getText(), campoCurso.getText(), campoEmail.getText());
            sistema.cadastrarAluno(aluno);
            exibirAlunos(sistema.pesquisarAlunoPorNome(""));
            exibirStatus("Aluno cadastrado com sucesso: " + aluno.getNome());
        }
    }

    private void removerAluno() {
        String matricula = JOptionPane.showInputDialog(this, "Matricula do aluno a remover:");
        if (matricula == null) {
            return;
        }
        try {
            sistema.removerAluno(matricula);
            exibirAlunos(sistema.pesquisarAlunoPorNome(""));
            exibirStatus("Aluno removido: " + matricula);
        } catch (EntidadeNaoEncontradaException ex) {
            exibirErro("Erro: " + ex.getMessage());
        }
    }

    private void pesquisarAlunoPorMatricula() {
        String matricula = JOptionPane.showInputDialog(this, "Matricula do aluno:");
        if (matricula == null) {
            return;
        }
        try {
            Aluno aluno = sistema.pesquisarAlunoPorMatricula(matricula);
            exibirAlunos(Collections.singletonList(aluno));
            exibirStatus("Aluno encontrado: " + aluno.getNome());
        } catch (EntidadeNaoEncontradaException ex) {
            exibirErro("Erro: " + ex.getMessage());
        }
    }

    private void pesquisarAlunoPorNome() {
        String nome = JOptionPane.showInputDialog(this, "Nome (ou parte do nome):");
        if (nome == null) {
            return;
        }
        List<Aluno> alunos = sistema.pesquisarAlunoPorNome(nome);
        exibirAlunos(alunos);
        exibirStatus(alunos.size() + " aluno(s) encontrado(s) para \"" + nome + "\".");
    }

    private void cadastrarAtividade() {
        JTextField campoCodigo = new JTextField();
        JTextField campoTitulo = new JTextField();
        JTextField campoDisciplina = new JTextField();
        JTextField campoProfessor = new JTextField();
        JFormattedTextField campoPrazo = criarCampoDataHora();
        JPanel painel = criarPainelFormulario(
                new String[]{"Codigo", "Titulo", "Disciplina", "Professor", "Prazo (dd/mm/aaaa hh:mm)"},
                new JTextField[]{campoCodigo, campoTitulo, campoDisciplina, campoProfessor, campoPrazo});

        int opcao = JOptionPane.showConfirmDialog(this, painel, "Cadastrar Atividade", JOptionPane.OK_CANCEL_OPTION);
        if (opcao == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime prazo = LocalDateTime.parse(campoPrazo.getText(), FORMATO_DATA);
                Atividade atividade = new Atividade(campoCodigo.getText(), campoTitulo.getText(), campoDisciplina.getText(), campoProfessor.getText(), prazo);
                sistema.cadastrarAtividade(atividade);
                exibirAtividades(sistema.listarAtividadesPorDisciplina(atividade.getDisciplina()));
                exibirStatus("Atividade cadastrada com sucesso: " + atividade.getTitulo());
            } catch (Exception ex) {
                exibirErro("Erro ao cadastrar atividade: " + ex.getMessage());
            }
        }
    }

    private void removerAtividade() {
        String codigo = JOptionPane.showInputDialog(this, "Codigo da atividade a remover:");
        if (codigo == null) {
            return;
        }
        try {
            sistema.removerAtividade(codigo);
            exibirStatus("Atividade removida: " + codigo);
        } catch (EntidadeNaoEncontradaException ex) {
            exibirErro("Erro: " + ex.getMessage());
        }
    }

    private void listarAtividadesPorDisciplina() {
        String disciplina = JOptionPane.showInputDialog(this, "Disciplina:");
        if (disciplina == null) {
            return;
        }
        List<Atividade> atividades = sistema.listarAtividadesPorDisciplina(disciplina);
        exibirAtividades(atividades);
        exibirStatus(atividades.size() + " atividade(s) encontrada(s) para \"" + disciplina + "\".");
    }

    private void registrarEntrega() {
        JTextField campoId = new JTextField();
        JTextField campoMatricula = new JTextField();
        JTextField campoCodigoAtividade = new JTextField();
        JFormattedTextField campoDataHora = criarCampoDataHora();
        JTextField campoConteudo = new JTextField();
        JPanel painel = criarPainelFormulario(
                new String[]{"Id da Entrega", "Matricula do Aluno", "Codigo da Atividade", "Data/Hora (dd/mm/aaaa hh:mm)", "Conteudo"},
                new JTextField[]{campoId, campoMatricula, campoCodigoAtividade, campoDataHora, campoConteudo});

        int opcao = JOptionPane.showConfirmDialog(this, painel, "Registrar Entrega", JOptionPane.OK_CANCEL_OPTION);
        if (opcao == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime dataHora = LocalDateTime.parse(campoDataHora.getText(), FORMATO_DATA);
                Entrega entrega = new Entrega(campoId.getText(), campoMatricula.getText(), campoCodigoAtividade.getText(), dataHora, campoConteudo.getText(), null);
                sistema.registrarEntrega(entrega);
                exibirEntregas(sistema.listarEntregasPorAluno(entrega.getMatriculaAluno()));
                exibirStatus("Entrega registrada com sucesso. Status: " + entrega.getStatus());
            } catch (EntidadeNaoEncontradaException | java.time.format.DateTimeParseException ex) {
                exibirErro("Erro ao registrar entrega: " + ex.getMessage());
            }
        }
    }

    private void cancelarEntrega() {
        String id = JOptionPane.showInputDialog(this, "Id da entrega a cancelar:");
        if (id == null) {
            return;
        }
        try {
            sistema.cancelarEntrega(id);
            exibirStatus("Entrega cancelada: " + id);
        } catch (EntidadeNaoEncontradaException ex) {
            exibirErro("Erro: " + ex.getMessage());
        }
    }

    private void avaliarEntrega() {
        String id = JOptionPane.showInputDialog(this, "Id da entrega a avaliar:");
        if (id == null) {
            return;
        }
        String notaTexto = JOptionPane.showInputDialog(this, "Nota:");
        if (notaTexto == null) {
            return;
        }
        try {
            double nota = Double.parseDouble(notaTexto);
            sistema.avaliarEntrega(id, nota);
            exibirStatus("Entrega avaliada: " + id + " - nota " + nota);
        } catch (EntidadeNaoEncontradaException | NumberFormatException ex) {
            exibirErro("Erro: " + ex.getMessage());
        }
    }

    private void listarEntregasPorAluno() {
        String matricula = JOptionPane.showInputDialog(this, "Matricula do aluno:");
        if (matricula == null) {
            return;
        }
        List<Entrega> entregas = sistema.listarEntregasPorAluno(matricula);
        exibirEntregas(entregas);
        exibirStatus(entregas.size() + " entrega(s) encontrada(s) para o aluno " + matricula + ".");
    }

    private void listarEntregasAtrasadas() {
        List<Entrega> entregas = sistema.listarEntregasAtrasadas();
        exibirEntregas(entregas);
        exibirStatus(entregas.size() + " entrega(s) atrasada(s).");
    }

    private void calcularMedia() {
        String matricula = JOptionPane.showInputDialog(this, "Matricula do aluno:");
        if (matricula == null) {
            return;
        }
        String disciplina = JOptionPane.showInputDialog(this, "Disciplina:");
        if (disciplina == null) {
            return;
        }
        double media = sistema.calcularMediaAlunoDisciplina(matricula, disciplina);
        exibirStatus("Media do aluno " + matricula + " em " + disciplina + ": " + media);
    }

    private void salvarDados() {
        String caminho = JOptionPane.showInputDialog(this, "Caminho do arquivo para salvar:", "dados.bin");
        if (caminho == null) {
            return;
        }
        try {
            sistema.salvarDados(caminho);
            exibirStatus("Dados salvos em " + caminho);
        } catch (IOException ex) {
            exibirErro("Erro ao salvar dados: " + ex.getMessage());
        }
    }

    private void recuperarDados() {
        String caminho = JOptionPane.showInputDialog(this, "Caminho do arquivo para recuperar:", "dados.bin");
        if (caminho == null) {
            return;
        }
        try {
            sistema.recuperarDados(caminho);
            exibirAlunos(sistema.pesquisarAlunoPorNome(""));
            exibirStatus("Dados recuperados de " + caminho);
        } catch (IOException ex) {
            exibirErro("Erro ao recuperar dados: " + ex.getMessage());
        }
    }

    private JFormattedTextField criarCampoDataHora() {
        try {
            MaskFormatter mascara = new MaskFormatter("##/##/#### ##:##");
            mascara.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(mascara);
            campo.setColumns(16);
            return campo;
        } catch (ParseException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private JPanel criarPainelFormulario(String[] rotulos, JTextField[] campos) {
        JPanel painel = new JPanel(new GridLayout(rotulos.length, 2, 5, 5));
        for (int i = 0; i < rotulos.length; i++) {
            painel.add(new javax.swing.JLabel(rotulos[i]));
            painel.add(campos[i]);
        }
        return painel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Object[] opcoes = {"Aluno", "Professor"};
            int escolha = JOptionPane.showOptionDialog(
                    null,
                    "Escolha o perfil de acesso:",
                    "Sistema Academico - Perfil",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcoes,
                    opcoes[0]);
            String perfilInicial = (escolha == 1) ? PERFIL_PROFESSOR : PERFIL_ALUNO;
            ISistemaAcademico sistema = new SistemaAcademico();
            new SistemaAcademicoGUI(sistema, perfilInicial).setVisible(true);
        });
    }
}
