import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class NoP2P {
    private String nomeNo;
    private int porta;
    private ServerSocket serverSocket;
    private List<Peer> peers;
    private boolean ativo;
    
    public NoP2P(String nomeNo, int porta) {
        this.nomeNo = nomeNo;
        this.porta = porta;
        this.peers = new ArrayList<>();
        this.ativo = true;
    }
    
    // Inicia o nó P2P
    public void iniciar() {
        try {
            serverSocket = new ServerSocket(porta);
            System.out.println("Nó " + nomeNo + " iniciado na porta " + porta);
            
            // Thread para aceitar conexões de outros nós
            new Thread(this::aceitarConexoes).start();
            
            // Interface de comando para o usuário
            new Thread(this::interfaceUsuario).start();
            
        } catch (IOException e) {
            System.err.println("Erro ao iniciar o nó: " + e.getMessage());
        }
    }
    
    // Aceita conexões de outros nós
    private void aceitarConexoes() {
        while (ativo) {
            try {
                Socket socket = serverSocket.accept();
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
                
                String mensagem = reader.readLine();
                System.out.println("Mensagem recebida: " + mensagem);
                
                socket.close();
            } catch (IOException e) {
                if (ativo) {
                    System.err.println("Erro ao aceitar conexão: " + e.getMessage());
                }
            }
        }
    }
    
    // Conecta a outro nó
    public void conectarPeer(String host, int porta) {
        try {
            Peer peer = new Peer(host, porta);
            peers.add(peer);
            System.out.println("Conectado ao peer " + host + ":" + porta);
        } catch (Exception e) {
            System.err.println("Erro ao conectar ao peer: " + e.getMessage());
        }
    }
    
    // Envia mensagem para todos os peers conectados
    public void enviarMensagem(String mensagem) {
        String mensagemCompleta = "[" + nomeNo + "]: " + mensagem;
        
        for (Peer peer : peers) {
            try {
                Socket socket = new Socket(peer.host, peer.porta);
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                writer.println(mensagemCompleta);
                socket.close();
                
                System.out.println("Mensagem enviada para " + peer.host + ":" + peer.porta);
            } catch (IOException e) {
                System.err.println("Erro ao enviar mensagem para " + peer.host + ":" + peer.porta);
            }
        }
    }
    
    // Interface de linha de comando
    private void interfaceUsuario() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n=== Comandos ===");
        System.out.println("connect <host> <porta> - Conectar a um peer");
        System.out.println("send <mensagem> - Enviar mensagem para todos os peers");
        System.out.println("list - Listar peers conectados");
        System.out.println("quit - Sair");
        System.out.println("================\n");
        
        while (ativo) {
            System.out.print(nomeNo + "> ");
            String comando = scanner.nextLine();
            String[] partes = comando.split(" ", 3);
            
            switch (partes[0].toLowerCase()) {
                case "connect":
                    if (partes.length >= 3) {
                        conectarPeer(partes[1], Integer.parseInt(partes[2]));
                    } else {
                        System.out.println("Uso: connect <host> <porta>");
                    }
                    break;
                    
                case "send":
                    if (partes.length >= 2) {
                        String mensagem = comando.substring(5); // Remove "send "
                        enviarMensagem(mensagem);
                    } else {
                        System.out.println("Uso: send <mensagem>");
                    }
                    break;
                    
                case "list":
                    listarPeers();
                    break;
                    
                case "quit":
                    parar();
                    break;
                    
                default:
                    System.out.println("Comando não reconhecido");
            }
        }
        scanner.close();
    }
    
    // Lista os peers conectados
    private void listarPeers() {
        if (peers.isEmpty()) {
            System.out.println("Nenhum peer conectado");
        } else {
            System.out.println("Peers conectados:");
            for (int i = 0; i < peers.size(); i++) {
                Peer peer = peers.get(i);
                System.out.println((i + 1) + ". " + peer.host + ":" + peer.porta);
            }
        }
    }
    
    // Para o nó
    public void parar() {
        ativo = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Erro ao fechar servidor: " + e.getMessage());
        }
        System.out.println("Nó " + nomeNo + " parado");
        System.exit(0);
    }
    
    // Classe interna para representar um peer
    private static class Peer {
        String host;
        int porta;
        
        Peer(String host, int porta) {
            this.host = host;
            this.porta = porta;
        }
    }
    
    // Método main para testar
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Uso: java NoP2P <nome> <porta>");
            System.out.println("Exemplo: java NoP2P No1 8001");
            return;
        }
        
        String nome = args[0];
        int porta = Integer.parseInt(args[1]);
        
        NoP2P no = new NoP2P(nome, porta);
        no.iniciar();
    }
}