import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Atividade implements Serializable {

    private String codigo;
    private String titulo;
    private String disciplina;
    private String professor;
    private LocalDateTime prazoEntrega;

    public Atividade(String codigo, String titulo, String disciplina, String professor, LocalDateTime prazoEntrega) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.disciplina = disciplina;
        this.professor = professor;
        this.prazoEntrega = prazoEntrega;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public String getProfessor() {
        return professor;
    }

    public void setProfessor(String professor) {
        this.professor = professor;
    }

    public LocalDateTime getPrazoEntrega() {
        return prazoEntrega;
    }

    public void setPrazoEntrega(LocalDateTime prazoEntrega) {
        this.prazoEntrega = prazoEntrega;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Atividade)) return false;
        Atividade atividade = (Atividade) o;
        return Objects.equals(codigo, atividade.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "Atividade{" +
                "codigo='" + codigo + '\'' +
                ", titulo='" + titulo + '\'' +
                ", disciplina='" + disciplina + '\'' +
                ", professor='" + professor + '\'' +
                ", prazoEntrega=" + prazoEntrega +
                '}';
    }
}
