package priv.chunyu.moto.TestMessageService;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;

public class TmsMessage implements Runnable{
    private static InetAddress SU = null; // Destination address
    protected static InetAddress TMS_address; // Source address

    static String sourceIp = "192.168.10.2"; // Source address
    static int sourcePort = 4009;           // Source port
    @Override
    public void run() {
        byte[] data = {
                (byte) 0x00, (byte) 0x10, // Message Size
                (byte) 0xA0,             // 1st Header Byte
                (byte) 0x00,             // 2nd Header Byte
                (byte) 0x82,             // 3rd Header Byte
                (byte) 0x04,             // Address Size
                (byte) 0x0D, (byte) 0x00,
                (byte) 0x0A, (byte) 0x00,
                (byte) 0x54, (byte) 0x00,
                (byte) 0x45, (byte) 0x00,
                (byte) 0x53, (byte) 0x00,
                (byte) 0x54, (byte) 0x00
        };
        try {
            DatagramSocket TMS_socket = new DatagramSocket(4007);
            SU = InetAddress.getByName("12.0.0.5");
            InetAddress sourceAddress = InetAddress.getByName(sourceIp);
            DatagramSocket socket = new DatagramSocket(sourcePort, sourceAddress);
            DatagramPacket packet = new DatagramPacket(data, data.length, SU, 4007);
            socket.send(packet);
            TMS_socket.close();
            System.out.println("Message sent to " + SU.getHostAddress());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // Listen for a response
       // receiveResponse(TMS_socket);

    }
}
