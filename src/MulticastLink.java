import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;

public class MulticastLink {
    private final MulticastSocket socket;
    private final InetAddress group;
    private final int port = 4321;
    private final String nickname;
    private final MessageContainer container;

    public MulticastLink(String nickname, MessageContainer container) throws IOException {
        this.nickname = nickname;
        this.container = container;
        this.group = InetAddress.getByName("230.0.0.0"); // Endereço Classe D reservado
        this.socket = new MulticastSocket(port);
        this.socket.joinGroup(this.group); // Instrui interface de rede a processar pacotes 230.0.0.0
        startListener();
    }

    public void send(String text) throws IOException {
        String payload = "[" + nickname + "] " + text; // Padronização de payload exigida
        byte[] buf = payload.getBytes(); // Serialização UTF-8 implícita
        socket.send(new DatagramPacket(buf, buf.length, group, port));
    }

    private void startListener() {
        Thread t = new Thread(() -> { // Alocação de Thread secundária
            byte[] buf = new byte[1024]; // MTU Lógico da aplicação
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    DatagramPacket pack = new DatagramPacket(buf, buf.length);
                    socket.receive(pack); // Syscall bloqueante
                    container.newMessage(new String(pack.getData(), 0, pack.getLength()));
                } catch (IOException e) {
                    break;
                }
            }
        });
        t.setDaemon(true); // Garante encerramento da JVM ao fechar a interface
        t.start();
    }
}