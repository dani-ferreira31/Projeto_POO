import java.io.IOException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SistemaAcademico implements ISistemaAcademico {

    private final Map<String, Aluno> alunos;
    private final Map<String, Atividade> atividades;
    private final Map<String, Entrega> entregas;
    private final GravadorDeDados gravadorDeDados;

    public SistemaAcademico() {
        this.alunos = new LinkedHashMap<>();
        this.atividades = new LinkedHashMap<>();
        this.entregas = new LinkedHashMap<>();
        this.gravadorDeDados = new GravadorDeDados();
    }

    @Override
    public void cadastrarAluno(Aluno aluno) {
        alunos.put(aluno.getMatricula(), aluno);
    }

    @Override
    public void removerAluno(String matricula) throws EntidadeNaoEncontradaException {
        if (!alunos.containsKey(matricula)) {
            throw new EntidadeNaoEncontradaException("Aluno com matricula " + matricula + " nao encontrado");
        }
        alunos.remove(matricula);
    }

    @Override
    public Aluno pesquisarAlunoPorMatricula(String matricula) throws EntidadeNaoEncontradaException {
        Aluno aluno = alunos.get(matricula);
        if (aluno == null) {
            throw new EntidadeNaoEncontradaException("Aluno com matricula " + matricula + " nao encontrado");
        }
        return aluno;
    }

    @Override
    public List<Aluno> pesquisarAlunoPorNome(String nome) {
        return alunos.values().stream()
                .filter(aluno -> aluno.getNome().toLowerCase().contains(nome.toLowerCase()))
                .sorted(Comparator.comparing(Aluno::getNome))
                .collect(Collectors.toList());
    }

    @Override
    public void cadastrarAtividade(Atividade atividade) {
        atividades.put(atividade.getCodigo(), atividade);
    }

    @Override
    public void removerAtividade(String codigo) throws EntidadeNaoEncontradaException {
        if (!atividades.containsKey(codigo)) {
            throw new EntidadeNaoEncontradaException("Atividade com codigo " + codigo + " nao encontrada");
        }
        atividades.remove(codigo);
    }

    @Override
    public List<Atividade> listarAtividadesPorDisciplina(String disciplina) {
        return atividades.values().stream()
                .filter(atividade -> atividade.getDisciplina().equalsIgnoreCase(disciplina))
                .sorted(Comparator.comparing(Atividade::getPrazoEntrega))
                .collect(Collectors.toList());
    }

    @Override
    public void registrarEntrega(Entrega entrega) throws EntidadeNaoEncontradaException {
        Atividade atividade = atividades.get(entrega.getCodigoAtividade());
        if (atividade == null) {
            throw new EntidadeNaoEncontradaException("Atividade com codigo " + entrega.getCodigoAtividade() + " nao encontrada");
        }
        if (!alunos.containsKey(entrega.getMatriculaAluno())) {
            throw new EntidadeNaoEncontradaException("Aluno com matricula " + entrega.getMatriculaAluno() + " nao encontrado");
        }
        if (entrega.getDataHoraEntrega().isAfter(atividade.getPrazoEntrega())) {
            entrega.setStatus(StatusEntrega.ATRASADA);
        } else {
            entrega.setStatus(StatusEntrega.ENTREGUE);
        }
        entregas.put(entrega.getId(), entrega);
    }

    @Override
    public void cancelarEntrega(String idEntrega) throws EntidadeNaoEncontradaException {
        if (!entregas.containsKey(idEntrega)) {
            throw new EntidadeNaoEncontradaException("Entrega com id " + idEntrega + " nao encontrada");
        }
        entregas.remove(idEntrega);
    }

    @Override
    public void avaliarEntrega(String idEntrega, double nota) throws EntidadeNaoEncontradaException {
        Entrega entrega = entregas.get(idEntrega);
        if (entrega == null) {
            throw new EntidadeNaoEncontradaException("Entrega com id " + idEntrega + " nao encontrada");
        }
        entrega.setNota(nota);
        entrega.setStatus(StatusEntrega.AVALIADA);
    }

    @Override
    public List<Entrega> listarEntregasPorAluno(String matricula) {
        return entregas.values().stream()
                .filter(entrega -> entrega.getMatriculaAluno().equals(matricula))
                .sorted(Comparator.comparing(Entrega::getDataHoraEntrega))
                .collect(Collectors.toList());
    }

    @Override
    public List<Entrega> listarEntregasAtrasadas() {
        return entregas.values().stream()
                .filter(entrega -> entrega.getStatus() == StatusEntrega.ATRASADA)
                .sorted(Comparator.comparing(Entrega::getDataHoraEntrega))
                .collect(Collectors.toList());
    }

    @Override
    public double calcularMediaAlunoDisciplina(String matricula, String disciplina) {
        return entregas.values().stream()
                .filter(entrega -> entrega.getMatriculaAluno().equals(matricula))
                .filter(entrega -> entrega.getNota() != null)
                .filter(entrega -> {
                    Atividade atividade = atividades.get(entrega.getCodigoAtividade());
                    return atividade != null && atividade.getDisciplina().equalsIgnoreCase(disciplina);
                })
                .mapToDouble(Entrega::getNota)
                .average()
                .orElse(0.0);
    }

    @Override
    public void salvarDados(String caminhoArquivo) throws IOException {
        DadosSistema dados = new DadosSistema(alunos, atividades, entregas);
        gravadorDeDados.gravar(caminhoArquivo, dados);
    }

    @Override
    public void recuperarDados(String caminhoArquivo) throws IOException {
        DadosSistema dados = gravadorDeDados.recuperar(caminhoArquivo);
        alunos.clear();
        alunos.putAll(dados.getAlunos());
        atividades.clear();
        atividades.putAll(dados.getAtividades());
        entregas.clear();
        entregas.putAll(dados.getEntregas());
    }
}
