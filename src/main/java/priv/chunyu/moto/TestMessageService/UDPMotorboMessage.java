package priv.chunyu.moto.TestMessageService;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPMotorboMessage {
    private static InetAddress SU = null; // Destination address
    protected static InetAddress TMS_address; // Source address

    static String sourceIp = "192.168.10.2"; // Source address
    static int sourcePort = 4009;           // Source port

    /*
    * 訊息傳到手機裡
    *
    * */
    public static void main(String[] args) throws IOException {
        // Create DatagramSocket on port 4007
        DatagramSocket TMS_socket = new DatagramSocket(4007);

        // Source address (you can adjust as needed)
        //TMS_address = InetAddress.getByName("192.168.10.1");

        // Byte array for the message to send

        byte[] data = {
                (byte) 0x00, (byte) 0x14,// Message Size(扣除 Header 總共 10位元)
                (byte) 0xA0,             // 1st Header Byte No need Ack
                (byte) 0x00,             // Simple Text Message. Address size 0.
                (byte) 0x82,             // 2nd header
                (byte) 0x04,             // 3rd header .UCS2-LE Encoding
                (byte) 0x0D, (byte) 0x00,
                (byte) 0x0A, (byte) 0x00,
                (byte) 0x54, (byte) 0x00, //T
                (byte) 0x45, (byte) 0x00,//E
                (byte) 0x53, (byte) 0x00, //S
                (byte) 0x54, (byte) 0x00, //T
                (byte) 0x54, (byte) 0x00, //T'
                (byte) 0x54, (byte) 0x00 //T
        };
        // Set destination IP to 12.0.0.1
        SU = InetAddress.getByName("12.0.0.1");

        // Create DatagramPacket with the data, destination address, and port
        InetAddress sourceAddress = InetAddress.getByName(sourceIp);

        DatagramSocket socket = new DatagramSocket(sourcePort, sourceAddress);
        DatagramPacket packet = new DatagramPacket(data, data.length, SU, 4007);
        socket.send(packet);
        // Send the packet
        System.out.println("Message sent to " + SU.getHostAddress());

        // Listen for a response
        receiveResponse(TMS_socket);

        // Close the socket after sending and receiving
        TMS_socket.close();
    }

    /**
     * Method to receive a response from the remote radio.
     * @param socket DatagramSocket to listen for incoming packets.
     */
    private static void receiveResponse(DatagramSocket socket) {
        try {
            byte[] receiveBuffer = new byte[1024]; // Buffer for incoming data
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);

            System.out.println("Waiting for a response...");

            // Receive the packet
            socket.receive(receivePacket);

            // Extract data from the packet
            byte[] data = receivePacket.getData();
            int length = receivePacket.getLength();
            InetAddress senderAddress = receivePacket.getAddress();
            int senderPort = receivePacket.getPort();

            System.out.println("Mototrbo TextMessage received from " + senderAddress + ":" + senderPort);

            // Print received bytes
            for (int index = 0; index < length; index++) {
                byte receiveByte = data[index];
                System.out.printf("Byte %d: 0x%02X%n", index, receiveByte);
            }

            // Decode the text payload (assuming UCS2-LE encoding)
            if (length > 9) { // Check if enough data for a text payload
                System.out.println("Decoding text payload...");
                StringBuilder decodedMessage = new StringBuilder();
                for (int i = 9; i < length; i += 2) { // Skip headers and address
                    if (i + 1 < length) {
                        char character = (char) ((data[i + 1] << 8) | (data[i] & 0xFF));
                        decodedMessage.append(character);
                    }
                }
                System.out.println("Decoded Message: " + decodedMessage.toString());
            }
        } catch (IOException e) {
            System.err.println("Error receiving the message: " + e.getMessage());
        }
    }
}
