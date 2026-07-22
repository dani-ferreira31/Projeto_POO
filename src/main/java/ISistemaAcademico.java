import java.io.IOException;
import java.util.List;

public interface ISistemaAcademico {

    void cadastrarAluno(Aluno aluno);

    void removerAluno(String matricula) throws EntidadeNaoEncontradaException;

    Aluno pesquisarAlunoPorMatricula(String matricula) throws EntidadeNaoEncontradaException;

    List<Aluno> pesquisarAlunoPorNome(String nome);

    void cadastrarAtividade(Atividade atividade);

    void removerAtividade(String codigo) throws EntidadeNaoEncontradaException;

    List<Atividade> listarAtividadesPorDisciplina(String disciplina);

    void registrarEntrega(Entrega entrega) throws EntidadeNaoEncontradaException;

    void cancelarEntrega(String idEntrega) throws EntidadeNaoEncontradaException;

    void avaliarEntrega(String idEntrega, double nota) throws EntidadeNaoEncontradaException;

    List<Entrega> listarEntregasPorAluno(String matricula);

    List<Entrega> listarEntregasAtrasadas();

    double calcularMediaAlunoDisciplina(String matricula, String disciplina);

    void salvarDados(String caminhoArquivo) throws IOException;

    void recuperarDados(String caminhoArquivo) throws IOException;
}
