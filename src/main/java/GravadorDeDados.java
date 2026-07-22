import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class GravadorDeDados {

    public void gravar(String caminhoArquivo, DadosSistema dados) throws IOException {
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            saida.writeObject(dados);
        }
    }

    public DadosSistema recuperar(String caminhoArquivo) throws IOException {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(caminhoArquivo))) {
            return (DadosSistema) entrada.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException(e);
        }
    }
}
