import java.io.Serializable;
import java.util.Map;

public class DadosSistema implements Serializable {

    private Map<String, Aluno> alunos;
    private Map<String, Atividade> atividades;
    private Map<String, Entrega> entregas;

    public DadosSistema(Map<String, Aluno> alunos, Map<String, Atividade> atividades, Map<String, Entrega> entregas) {
        this.alunos = alunos;
        this.atividades = atividades;
        this.entregas = entregas;
    }

    public Map<String, Aluno> getAlunos() {
        return alunos;
    }

    public Map<String, Atividade> getAtividades() {
        return atividades;
    }

    public Map<String, Entrega> getEntregas() {
        return entregas;
    }
}
