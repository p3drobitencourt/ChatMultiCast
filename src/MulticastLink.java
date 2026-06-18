import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketAddress;
import java.util.Enumeration;

public class MulticastLink {
    private final MulticastSocket socket;
    private final InetAddress group;
    private final int port = 1026;
    private final String nickname;
    private final MessageContainer container;

    public MulticastLink(String nickname, MessageContainer container) throws IOException {
        this.nickname = nickname;
        this.container = container;
        
        // 1. Mudança para um IP Multicast de escopo local (seguro e não-reservado)
        this.group = InetAddress.getByName("224.0.0.1"); 
        
        this.socket = new MulticastSocket(port);
        
        // 2. Define o TTL (Time To Live) como 1. 
        // Isso garante que o pacote viaje pela sua rede local (LAN), 
        // mas não passe pelo roteador da universidade/laboratório para a internet.
        this.socket.setTimeToLive(1); 
        
        this.socket.joinGroup(this.group); 
        startListener();
    }

    public void send(String text) throws IOException {
        String payload = "[" + nickname + "] " + text;
        byte[] buf = payload.getBytes();
        socket.send(new DatagramPacket(buf, buf.length, group, port));
    }

    private void startListener() {
        Thread t = new Thread(() -> {
            byte[] buf = new byte[1024];
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    DatagramPacket pack = new DatagramPacket(buf, buf.length);
                    socket.receive(pack);
                    container.newMessage(new String(pack.getData(), 0, pack.getLength()));
                } catch (IOException e) {
                    break;
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }
}