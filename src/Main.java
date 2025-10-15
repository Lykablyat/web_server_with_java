import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Main {

    private static final int PORT = 1989;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println(">>> Basit Web Sunucusu başlatıldı. Dinleniyor: http://localhost:" + PORT);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Yeni bağlantı kabul edildi: " + clientSocket.getInetAddress().getHostAddress());
                handleConnection(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Sunucu başlatılamadı veya çalışma sırasında hata oluştu: " + e.getMessage());
        }
    }

    private static String getHtmlContent(String name, String id, String bio) {
        String styledBio = "<p style='color: #004d99; font-family: Georgia, serif; font-size: 16px; line-height: 1.4; border-left: 3px solid #004d99; padding-left: 10px; margin-top: 20px;'>" + bio + "</p>";

        return "<html>" +
                "<head>" +
                "<meta charset=\"UTF-8\">" +
                "<title>Java Soket Sunucusu Ödevi</title>" +
                "</head>" +
                "<body>" +
                "<div style='width: 80%; margin: 0 auto; padding: 20px; border: 1px solid #ccc; box-shadow: 2px 2px 10px #aaa;'>" +
                "<h1>" + name + "</h1>" +
                "<h2>Öğrenci No: " + id + "</h2>" +
                "<hr/>" +
                styledBio +
                "</div>" +
                "</body>" +
                "</html>";
    }

    private static void handleConnection(Socket clientSocket) {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.isEmpty()) {
                    break;
                }
            }

            String name = "Emre Düzcan";
            String id = "1210505808";
            String bio = "Antalya'da doğdum, Zonguldak'ta büyüdüm, Zonguldak Fen Lisesinde okudum, şu an Kırklareli Üniversitesi Yazılım Mühendisliği bölümünde ikinci sınıf öğrencisiyim.";

            String htmlBody = getHtmlContent(name, id, bio);
            int contentLength = htmlBody.getBytes(StandardCharsets.UTF_8).length;

            out.println("HTTP/1.1 200 OK");
            out.println("Content-Type: text/html; charset=utf-8");
            out.println("Content-Length: " + contentLength);
            out.println("Connection: close");
            out.println();
            out.print(htmlBody);

            System.out.println("Yanıt gönderildi ve bağlantı kapatılıyor.");
        } catch (IOException e) {
            System.err.println("Bağlantı işlenirken hata oluştu: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                System.err.println("Soket kapatılırken hata: " + e.getMessage());
            }
        }
    }
}