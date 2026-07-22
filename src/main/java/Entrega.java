import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Entrega implements Serializable {

    private String id;
    private String matriculaAluno;
    private String codigoAtividade;
    private LocalDateTime dataHoraEntrega;
    private String conteudo;
    private Double nota;
    private StatusEntrega status;

    public Entrega(String id, String matriculaAluno, String codigoAtividade, LocalDateTime dataHoraEntrega, String conteudo, StatusEntrega status) {
        this.id = id;
        this.matriculaAluno = matriculaAluno;
        this.codigoAtividade = codigoAtividade;
        this.dataHoraEntrega = dataHoraEntrega;
        this.conteudo = conteudo;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMatriculaAluno() {
        return matriculaAluno;
    }

    public void setMatriculaAluno(String matriculaAluno) {
        this.matriculaAluno = matriculaAluno;
    }

    public String getCodigoAtividade() {
        return codigoAtividade;
    }

    public void setCodigoAtividade(String codigoAtividade) {
        this.codigoAtividade = codigoAtividade;
    }

    public LocalDateTime getDataHoraEntrega() {
        return dataHoraEntrega;
    }

    public void setDataHoraEntrega(LocalDateTime dataHoraEntrega) {
        this.dataHoraEntrega = dataHoraEntrega;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    public Double getNota() {
        return nota;
    }

    public void setNota(Double nota) {
        this.nota = nota;
    }

    public StatusEntrega getStatus() {
        return status;
    }

    public void setStatus(StatusEntrega status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entrega)) return false;
        Entrega entrega = (Entrega) o;
        return Objects.equals(id, entrega.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Entrega{" +
                "id='" + id + '\'' +
                ", matriculaAluno='" + matriculaAluno + '\'' +
                ", codigoAtividade='" + codigoAtividade + '\'' +
                ", dataHoraEntrega=" + dataHoraEntrega +
                ", conteudo='" + conteudo + '\'' +
                ", nota=" + nota +
                ", status=" + status +
                '}';
    }
}
