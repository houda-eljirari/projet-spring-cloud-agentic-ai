package ma.enset.creditservice.telegram;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.stream.Collectors;
import ma.enset.creditservice.Channel;
import ma.enset.creditservice.CreditRequest;
import ma.enset.creditservice.CreditService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CreditMcpTools {

    private final CreditService credits;
    private final LinkCodeRepository codes;
    private final TelegramLinkRepository links;

    public CreditMcpTools(CreditService credits, LinkCodeRepository codes, TelegramLinkRepository links) {
        this.credits = credits;
        this.codes = codes;
        this.links = links;
    }

    @McpTool(name = "link_account", description = "Associer un chat Telegram a un client avec un code")
    public String link(@McpToolParam(description = "chatId") String chatId,
                       @McpToolParam(description = "code") String code) {
        LinkCode found = codes.findById(code).orElse(null);
        if (found == null || found.getExpiresAt().isBefore(Instant.now())) {
            return "Code invalide ou expire.";
        }
        links.save(new TelegramLink(chatId, found.getClientId(), found.getUsername()));
        codes.delete(found);
        return "Compte lie : " + found.getUsername();
    }

    @McpTool(name = "check_link", description = "Verifier si un chat est lie")
    public String check(@McpToolParam(description = "chatId") String chatId) {
        return links.existsById(chatId) ? "OUI" : "NON";
    }

    @McpTool(name = "create_credit_request", description = "Deposer une demande de credit confirmee")
    public String create(@McpToolParam(description = "chatId") String chatId,
                         @McpToolParam(description = "montant") double amount,
                         @McpToolParam(description = "duree en mois") int durationMonths) {
        TelegramLink link = linked(chatId);
        CreditRequest c = credits.create(link.getClientId(), link.getUsername(),
                BigDecimal.valueOf(amount), durationMonths, Channel.TELEGRAM);
        return "Demande enregistree. Reference : " + c.getReference();
    }

    @McpTool(name = "list_my_requests", description = "Lister les demandes du client lie au chat")
    public String list(@McpToolParam(description = "chatId") String chatId) {
        String text = credits.ofClient(linked(chatId).getClientId()).stream()
                .limit(10)
                .map(c -> c.getReference() + " | " + c.getAmount().toPlainString() + " | "
                        + c.getDurationMonths() + " mois | " + c.getStatus())
                .collect(Collectors.joining("\n"));
        return text.isEmpty() ? "Aucune demande." : text;
    }

    private TelegramLink linked(String chatId) {
        return links.findById(chatId)
                .orElseThrow(() -> new IllegalStateException("Compte Telegram non lie"));
    }
}
