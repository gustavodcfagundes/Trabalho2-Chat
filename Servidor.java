import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Servidor{

    private static final Logger logger = Logger.getLogger(Servidor.class.getName());
    public static final int porta = 50123;

    public static final List<Participante> participantes = new CopyOnWriteArrayList<>();

    public static final ExecutorService poolParticipantes = Executors.newCachedThreadPool();

    public static final ExecutorService fofoqueiro = Executors.newFixedThreadPool(1);

    public static void main(String[] args){
        logger.setLevel(Level.FINE);

        try(ServerSocket serverSocket = new ServerSocket(porta)){
            logger.info("Servidor iniciado. Porta " + porta);

            while(true){
                Socket socket = serverSocket.accept();
                logger.info("Novo cliente conectado: "
                        + socket.getInetAddress().getHostAddress());

                Participante participante = new Participante(socket);
                participantes.add(participante);
                poolParticipantes.execute(participante);
            }
        }catch(IOException e){
            logger.severe("Erro no servidor " + e.getMessage());
        } 
    }
}