package ma.enset.ebankchatbotservice.mcp;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class CreditMcpClient {

    private final String secret;

    public CreditMcpClient(@Value("${chatbot.client-secret}") String secret) {
        this.secret = secret;
    }

    public String call(String tool, Map<String, Object> arguments) {
        String bearer = "Bearer " + token();
        var transport = HttpClientStreamableHttpTransport.builder("http://localhost:8084")
                .endpoint("/mcp")
                .httpRequestCustomizer((request, method, uri, body, context) ->
                        request.header("Authorization", bearer))
                .build();
        try (McpSyncClient client = McpClient.sync(transport).build()) {
            client.initialize();
            var result = client.callTool(McpSchema.CallToolRequest.builder(tool)
                    .arguments(arguments).build());
            if (Boolean.TRUE.equals(result.isError())) {
                throw new IllegalStateException("Outil MCP en erreur : " + tool);
            }
            return ((McpSchema.TextContent) result.content().get(0)).text();
        }
    }

    // Token du chatbot lui-meme (client credentials)
    private String token() {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", "ebank-chatbot");
        form.add("client_secret", secret);
        Map<?, ?> response = RestClient.create().post()
                .uri("http://localhost:8180/realms/ebank/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);
        return (String) response.get("access_token");
    }
}
