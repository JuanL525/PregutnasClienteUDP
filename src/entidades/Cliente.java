package entidades;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Cliente {

    @FXML private Label lblPregunta;
    @FXML private Label lblResultado;
    @FXML private Button btnOpcionA;
    @FXML private Button btnOpcionB;
    @FXML private Button btnOpcionC;

    private final String IP_SERVIDOR = "127.0.0.1";
    private final int PUERTO = 5000;
    private int idPreguntaActual = 0;

    public String enviarUDP(String mensaje) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress direccion = InetAddress.getByName(IP_SERVIDOR);

        byte[] buferS = mensaje.getBytes();
        DatagramPacket salida = new DatagramPacket(buferS, buferS.length, direccion, PUERTO);
        socket.send(salida);

        byte[] bufferE = new byte[1024];
        DatagramPacket entrada = new DatagramPacket(bufferE, bufferE.length);

        socket.setSoTimeout(3000); // 3 segundos de espera máxima

        try {
            socket.receive(entrada);
            return new String(entrada.getData(), 0, entrada.getLength()).trim();
        } finally {
            socket.close();
        }
    }

    @FXML
    public void pedirNuevaPregunta(ActionEvent event) {
        try {
            String respuesta = enviarUDP("NUEVA_PREGUNTA");
            String[] partes = respuesta.split("\\|");

            if (partes[0].equals("PREGUNTA")) {
                idPreguntaActual = Integer.parseInt(partes[1]);
                lblPregunta.setText(partes[2]);
                btnOpcionA.setText(partes[3]);
                btnOpcionB.setText(partes[4]);
                btnOpcionC.setText(partes[5]);

                lblResultado.setText("");

                btnOpcionA.setDisable(false);
                btnOpcionB.setDisable(false);
                btnOpcionC.setDisable(false);
            }
        } catch (Exception e) {
            lblResultado.setText("Error: Servidor no responde o no está encendido.");
        }
    }

    private void enviarRespuesta(String opcionElegida) {
        try {
            String resultado = enviarUDP("RESPUESTA|" + idPreguntaActual + "|" + opcionElegida);
            String[] partes = resultado.split("\\|");

            if (partes[0].equals("RESULTADO")) {
                lblResultado.setText(partes[1]);

                btnOpcionA.setDisable(true);
                btnOpcionB.setDisable(true);
                btnOpcionC.setDisable(true);
            }
        } catch (Exception e) {
            lblResultado.setText("Error al enviar la respuesta.");
        }
    }

    @FXML public void responderA(ActionEvent event) { enviarRespuesta("A"); }
    @FXML public void responderB(ActionEvent event) { enviarRespuesta("B"); }
    @FXML public void responderC(ActionEvent event) { enviarRespuesta("C"); }
}