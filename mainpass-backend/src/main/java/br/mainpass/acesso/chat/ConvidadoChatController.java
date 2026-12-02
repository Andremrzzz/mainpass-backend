package br.mainpass.acesso.chat;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/convidado/mensagens")
@PreAuthorize("hasRole('CONVIDADO')")
public class ConvidadoChatController {
    private final ChatService chat;

    public ConvidadoChatController(ChatService chat) {
        this.chat = chat;
    }

    @GetMapping
    public List<ChatMensagemResponse> listar(Authentication auth) {
        return chat.listarConvidado(auth.getName());
    }

    @PostMapping
    public ResponseEntity<ChatMensagemResponse> enviar(Authentication auth, @Valid @RequestBody ChatRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chat.enviarConvidado(auth.getName(), req.texto()));
    }

    @PutMapping("/lidas")
    public ResponseEntity<Void> lidas(Authentication auth) {
        chat.lidasConvidado(auth.getName());
        return ResponseEntity.noContent().build();
    }
}
