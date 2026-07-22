import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SistemaAcademicoTest {

    private ISistemaAcademico sistema;

    @BeforeEach
    void configurar() {
        sistema = new SistemaAcademico();
        sistema.cadastrarAluno(new Aluno("2023001", "Joana Silva", "Licenciatura em Computacao", "joana@escola.br"));
    }

    @Test
    void cadastroDeAlunoDeveArmazenarAlunoCorretamente() throws EntidadeNaoEncontradaException {
        sistema.cadastrarAluno(new Aluno("2023002", "Carlos Souza", "Licenciatura em Computacao", "carlos@escola.br"));

        Aluno encontrado = sistema.pesquisarAlunoPorMatricula("2023002");

        assertEquals("Carlos Souza", encontrado.getNome());
    }

    @Test
    void pesquisaDeAlunoPorNomeDeveRetornarAlunosCorrespondentes() {
        sistema.cadastrarAluno(new Aluno("2023003", "Joao Pereira", "Licenciatura em Computacao", "joao@escola.br"));

        List<Aluno> encontrados = sistema.pesquisarAlunoPorNome("jo");

        assertEquals(2, encontrados.size());
    }

    @Test
    void remocaoDeAlunoInexistenteDeveLancarExcecao() {
        assertThrows(EntidadeNaoEncontradaException.class, () -> sistema.removerAluno("999999"));
    }

    @Test
    void remocaoDeAlunoExistenteDeveImpedirPesquisaPosterior() throws EntidadeNaoEncontradaException {
        sistema.removerAluno("2023001");

        assertThrows(EntidadeNaoEncontradaException.class, () -> sistema.pesquisarAlunoPorMatricula("2023001"));
    }

    @Test
    void cadastroDeAtividadeERegistroDeEntregaDevemFuncionarJuntos() throws EntidadeNaoEncontradaException {
        LocalDateTime prazo = LocalDateTime.of(2026, 8, 1, 23, 59);
        sistema.cadastrarAtividade(new Atividade("ATV001", "Trabalho de POO", "Programacao Orientada a Objetos", "Prof. Ana", prazo));
        sistema.cadastrarAtividade(new Atividade("ATV002", "Prova de POO", "Programacao Orientada a Objetos", "Prof. Ana", prazo));

        LocalDateTime dataEntrega = LocalDateTime.of(2026, 7, 30, 10, 0);
        sistema.registrarEntrega(new Entrega("ENT001", "2023001", "ATV001", dataEntrega, "Conteudo do trabalho", null));

        List<Atividade> atividades = sistema.listarAtividadesPorDisciplina("Programacao Orientada a Objetos");
        List<Entrega> entregasDoAluno = sistema.listarEntregasPorAluno("2023001");

        assertEquals(2, atividades.size());
        assertEquals(1, entregasDoAluno.size());
        assertEquals(StatusEntrega.ENTREGUE, entregasDoAluno.get(0).getStatus());

        sistema.removerAtividade("ATV002");
        assertEquals(1, sistema.listarAtividadesPorDisciplina("Programacao Orientada a Objetos").size());
    }

    @Test
    void cancelamentoDeEntregaDeveRemoveLaDaListaDoAluno() throws EntidadeNaoEncontradaException {
        LocalDateTime prazo = LocalDateTime.of(2026, 8, 1, 23, 59);
        sistema.cadastrarAtividade(new Atividade("ATV010", "Lista de Exercicios", "Estruturas de Dados", "Prof. Bruno", prazo));
        sistema.registrarEntrega(new Entrega("ENT010", "2023001", "ATV010", LocalDateTime.of(2026, 7, 20, 9, 0), "Resolucao da lista", null));

        sistema.cancelarEntrega("ENT010");

        assertTrue(sistema.listarEntregasPorAluno("2023001").isEmpty());
    }

    @Test
    void avaliacaoDeEntregaDeveAtualizarNotaEMediaDoAluno() throws EntidadeNaoEncontradaException {
        LocalDateTime prazo = LocalDateTime.of(2026, 8, 1, 23, 59);
        sistema.cadastrarAtividade(new Atividade("ATV020", "Trabalho 1", "Banco de Dados", "Prof. Carla", prazo));
        sistema.cadastrarAtividade(new Atividade("ATV021", "Trabalho 2", "Banco de Dados", "Prof. Carla", prazo));
        sistema.registrarEntrega(new Entrega("ENT020", "2023001", "ATV020", LocalDateTime.of(2026, 7, 15, 9, 0), "Entrega 1", null));
        sistema.registrarEntrega(new Entrega("ENT021", "2023001", "ATV021", LocalDateTime.of(2026, 7, 16, 9, 0), "Entrega 2", null));

        sistema.avaliarEntrega("ENT020", 8.0);
        sistema.avaliarEntrega("ENT021", 6.0);

        double media = sistema.calcularMediaAlunoDisciplina("2023001", "Banco de Dados");

        assertEquals(7.0, media);
        assertThrows(EntidadeNaoEncontradaException.class, () -> sistema.avaliarEntrega("INEXISTENTE", 5.0));
    }

    @Test
    void entregaForaDoPrazoDeveApareceNaListaDeAtrasadas() throws EntidadeNaoEncontradaException {
        LocalDateTime prazo = LocalDateTime.of(2026, 7, 10, 23, 59);
        sistema.cadastrarAtividade(new Atividade("ATV030", "Projeto Final", "Engenharia de Software", "Prof. Diego", prazo));
        sistema.registrarEntrega(new Entrega("ENT030", "2023001", "ATV030", LocalDateTime.of(2026, 7, 15, 8, 0), "Entrega atrasada", null));

        List<Entrega> atrasadas = sistema.listarEntregasAtrasadas();

        assertEquals(1, atrasadas.size());
        assertEquals(StatusEntrega.ATRASADA, atrasadas.get(0).getStatus());
    }

    @Test
    void salvarERecuperarDadosDevemPreservarEstadoDoSistema(@TempDir Path diretorioTemporario) throws IOException, EntidadeNaoEncontradaException {
        String caminhoArquivo = diretorioTemporario.resolve("dados.bin").toString();
        sistema.salvarDados(caminhoArquivo);

        ISistemaAcademico novoSistema = new SistemaAcademico();
        novoSistema.recuperarDados(caminhoArquivo);

        Aluno alunoRecuperado = novoSistema.pesquisarAlunoPorMatricula("2023001");

        assertNotNull(alunoRecuperado);
        assertEquals("Joana Silva", alunoRecuperado.getNome());
    }
}
