package br.mainpass.acesso.chat;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Lado do morador. Na resposta, from="guest" = mensagem do proprio morador, "host" = do convidado. Apenas o morador do par acessa. */
@RestController
@RequestMapping("/api/morador/chat/{convidadoId}")
public class MoradorChatController {
    private final ChatService chat;

    public MoradorChatController(ChatService chat) {
        this.chat = chat;
    }

    @GetMapping
    public List<ChatMensagemResponse> listar(Authentication auth, @PathVariable Long convidadoId) {
        return chat.listarMorador(auth.getName(), convidadoId);
    }

    @PostMapping
    public ResponseEntity<ChatMensagemResponse> enviar(Authentication auth, @PathVariable Long convidadoId,
                                                       @Valid @RequestBody ChatRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chat.enviarMorador(auth.getName(), convidadoId, req.texto()));
    }

    @PutMapping("/lidas")
    public ResponseEntity<Void> lidas(Authentication auth, @PathVariable Long convidadoId) {
        chat.lidasMorador(auth.getName(), convidadoId);
        return ResponseEntity.noContent().build();
    }
}
