import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class ServicoMensagem implements Runnable{

    private static final Logger logger = Logger.getLogger(ServicoMensagem.class.getName());

    private final String apelido;
    private final String texto;

    public ServicoMensagem(String apelido, String texto){
        this.apelido = apelido;
        this.texto = texto;
    }

    @Override
    public void run(){
        String dataHora = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        String mensagemParaClientes = dataHora + " (" + apelido + ") - " + texto;

        for (Participante participante : Servidor.participantes){
            participante.enviarMensagem(mensagemParaClientes);
        }

        logger.fine(dataHora + " FINE (" + apelido + ") - " + texto);
    }
}