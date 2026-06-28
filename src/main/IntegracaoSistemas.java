import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class IntegracaoSistemas {

    // URL do sistema do Financeiro (usando um serviço de testes que simula uma API real)
    private static final String URL_FINANCEIRO = "https://jsonplaceholder.typicode.com/posts";

    public static void main(String[] args) {
        System.out.println("🔄 Iniciando sincronização com o sistema Financeiro...");

        // 1. Simulando os dados de uma venda que aconteceram no seu sistema
        String idVenda = "VND-2026-894";
        double valorTotal = 1550.75;
        String cliente = "Empresa Parceira LTDA";

        // 2. Montando o JSON (formato padrão para os sistemas conversarem)
        String jsonPayload = String.format(
            "{\"idVenda\":\"%s\", \"valor\":%.2f, \"cliente\":\"%s\"}",
            idVenda, valorTotal, cliente
        );

        // 3. Criando o cliente HTTP com timeout (tempo limite para o outro sistema responder)
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        // 4. Construindo a requisição POST (enviando dados para o outro sistema)
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_FINANCEIRO))
                .header("Content-Type", "application/json") // Avisa que estamos enviando um JSON
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        try {
            // 5. Enviando os dados de fato e aguardando a resposta do outro sistema
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 6. Verificando o código de status HTTP (201 significa "Criado com sucesso")
            if (response.statusCode() == 201 || response.statusCode() == 200) {
                System.out.println("\n✅ Sincronização realizada com sucesso!");
                System.out.println("Código de Status: " + response.statusCode());
                System.out.println("Resposta do Sistema Financeiro: " + response.body());
            } else {
                System.out.println("\n❌ Falha na integração. O sistema respondeu com o código: " + response.statusCode());
            }

        } catch (Exception e) {
            System.err.println("\n🚨 Erro crítico ao conectar com o sistema parceiro: " + e.getMessage());
            // Aqui em produção você salvaria esse erro em um banco para tentar reenviar depois (mecanismo de Retry)
        }
    }
}