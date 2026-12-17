package ma.enset.ebankchatbotservice.bot;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import ma.enset.ebankchatbotservice.mcp.CreditMcpClient;
import org.springframework.stereotype.Component;

// Dialogue gere en Java : aucune demande sans un OUI explicite
@Component
public class CreditConversation {

    private record Draft(Double amount, Integer months, Instant updated) {}

    private final Map<String, Draft> drafts = new ConcurrentHashMap<>();
    private final CreditMcpClient mcp;

    public CreditConversation(CreditMcpClient mcp) {
        this.mcp = mcp;
    }

    /** Retourne null si le message ne concerne pas le credit. */
    public String handle(String chatId, String text) {
        try {
            if (text.startsWith("/lier")) {
                drafts.remove(chatId);
                String code = text.substring(5).trim();
                if (code.isEmpty()) return "Usage : /lier CODE";
                return mcp.call("link_account", Map.of("chatId", chatId, "code", code));
            }
            if (text.equalsIgnoreCase("/annuler")) {
                drafts.remove(chatId);
                return "Saisie annulee. Aucune demande creee.";
            }
            if (text.equalsIgnoreCase("/statut")) {
                if (!linked(chatId)) return notLinked();
                return mcp.call("list_my_requests", Map.of("chatId", chatId));
            }
            if (text.equalsIgnoreCase("/credit")) {
                if (!linked(chatId)) return notLinked();
                drafts.put(chatId, new Draft(null, null, Instant.now()));
                return "Quel montant ? (1000 a 1000000)";
            }
            Draft draft = drafts.get(chatId);
            if (draft != null && draft.updated().isBefore(Instant.now().minusSeconds(600))) {
                drafts.remove(chatId);
                return "Saisie expiree. Recommencez avec /credit.";
            }
            if (draft != null) return next(chatId, draft, text);
            if (text.equals("/start") || text.toLowerCase().matches("(?s).*cr[eé]dit.*")) {
                return "Commandes : /lier CODE, /credit, /statut, /annuler";
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return "Service indisponible. Verifiez /statut avant de reessayer.";
        }
    }

    private String next(String chatId, Draft draft, String text) {
        if (draft.amount() == null) {
            double amount;
            try {
                amount = Double.parseDouble(text.replace(" ", "").replace(',', '.'));
            } catch (NumberFormatException e) {
                return "Montant invalide. Entrez un nombre, ou /annuler.";
            }
            if (!(amount >= 1000 && amount <= 1_000_000)) return "Montant entre 1000 et 1000000.";
            drafts.put(chatId, new Draft(amount, null, Instant.now()));
            return "Sur combien de mois ? (6 a 360)";
        }
        if (draft.months() == null) {
            if (!text.matches("\\d{1,3}")) return "Entrez un nombre de mois, ou /annuler.";
            int months = Integer.parseInt(text);
            if (months < 6 || months > 360) return "Duree entre 6 et 360 mois.";
            drafts.put(chatId, new Draft(draft.amount(), months, Instant.now()));
            return String.format("Recapitulatif : %.2f sur %d mois. Confirmer ? (OUI / NON)",
                    draft.amount(), months);
        }
        if (text.equalsIgnoreCase("NON")) {
            drafts.remove(chatId);
            return "Demande abandonnee. Aucune demande creee.";
        }
        if (!text.equalsIgnoreCase("OUI")) return "Repondez OUI ou NON.";
        drafts.remove(chatId);
        return mcp.call("create_credit_request", Map.of(
                "chatId", chatId, "amount", draft.amount(), "durationMonths", draft.months()));
    }

    private boolean linked(String chatId) {
        return "OUI".equals(mcp.call("check_link", Map.of("chatId", chatId)));
    }

    private String notLinked() {
        return "Liez d'abord votre compte : generez un code dans E-Bank puis envoyez /lier CODE";
    }
}
