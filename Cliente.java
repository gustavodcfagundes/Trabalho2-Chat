import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Cliente {

    private static final Logger logger = Logger.getLogger(Cliente.class.getName());

    private static Socket socket;
    private static PrintWriter saidaServidor;
    private static BufferedReader entradaServidor;
    private static String apelido;

    private static JTextArea areaMensagens;
    private static JTextField campoTexto;

    public static void main(String[] args){
        logger.setLevel(Level.INFO);

        if (args.length < 2){
            logger.severe("Uso: java Cliente <IP_SERVIDOR> <APELIDO>");
            return;
        }

        String ipServidor = args[0];
        apelido = args[1];

        try{
            socket = new Socket(ipServidor, 50123);
            entradaServidor = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            saidaServidor = new PrintWriter(socket.getOutputStream(), true);

            logger.info("Conectado ao servidor");

            saidaServidor.println(apelido);

            criarJanela();
            iniciarThreadReceptora();

        }catch(IOException e){
            logger.severe("Erro ao conectar ao servidor " + e.getMessage());
        }
    }

    private static void criarJanela(){
        JFrame frame = new JFrame("Chat - " + apelido);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(420, 420);
        frame.setLocationRelativeTo(null);

        areaMensagens = new JTextArea();
        areaMensagens.setEditable(false);
        areaMensagens.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(areaMensagens);

        campoTexto = new JTextField();
        JButton botaoEnviar = new JButton("Send");

        JPanel painelInferior = new JPanel(new BorderLayout(5, 5));
        painelInferior.add(campoTexto, BorderLayout.CENTER);
        painelInferior.add(botaoEnviar, BorderLayout.EAST);

        frame.add(scroll, BorderLayout.CENTER);
        frame.add(painelInferior, BorderLayout.SOUTH);

        botaoEnviar.addActionListener(e -> enviarMensagem());
        campoTexto.addActionListener(e -> enviarMensagem());

        frame.addWindowListener(new WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent e){
                saidaServidor.println("##sair##");
                fecharConexao();
                frame.dispose();
                System.exit(0);
            }
        });

        frame.setVisible(true);
    }

    private static void enviarMensagem(){
        String texto = campoTexto.getText();
        if (texto != null && !texto.isBlank()){
            saidaServidor.println(texto);
            campoTexto.setText("");
        }
    }

    private static void iniciarThreadReceptora(){
        Thread receptor = new Thread(() ->{
            try{
                String mensagem;
                while((mensagem = entradaServidor.readLine()) != null){
                    String mensagemFinal = mensagem;
                    SwingUtilities.invokeLater(() ->
                            areaMensagens.append(mensagemFinal + "\n"));
                }
            }catch(IOException e){
                logger.severe("Erro ao receber mensagem " + e.getMessage());
            }
        });
        receptor.setDaemon(true);
        receptor.start();
    }

    private static void fecharConexao(){
        try{
            if (entradaServidor != null) entradaServidor.close();
            if (saidaServidor != null) saidaServidor.close();
            if (socket != null && !socket.isClosed()) socket.close();
        }catch(IOException e){
            logger.severe("Erro ao fechar conexão " + e.getMessage());
        }
    }
}