import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Logger;

public class Participante implements Runnable{

    private static final Logger logger = Logger.getLogger(Participante.class.getName());

    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter saida;
    private String apelido;

    public Participante(Socket socket) throws IOException{
        this.socket = socket;
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        saida = new PrintWriter(socket.getOutputStream(), true);
    }

    public String getApelido(){
        return apelido;
    }

    public void enviarMensagem(String mensagem){
        saida.println(mensagem);
    }

    @Override
    public void run(){
        try{
            apelido = entrada.readLine();
            logger.info(apelido + " entrou no chat");

            String mensagem;
            while((mensagem = entrada.readLine()) != null){
                logger.fine(apelido + ": " + mensagem);

                if (mensagem.equals("##sair##")){
                    break;
                }

                ServicoMensagem servico = new ServicoMensagem(apelido, mensagem);
                Servidor.fofoqueiro.execute(servico);
            }
        }catch(IOException e){
            logger.severe("Erro participante: " + e.getMessage());
        }finally{
            Servidor.participantes.remove(this);
            try{
                socket.close();
            }catch (IOException e){
                logger.severe("Erro ao fechar conexão");
            }
            logger.info(apelido + " saiu do chat");
        }
    }
}