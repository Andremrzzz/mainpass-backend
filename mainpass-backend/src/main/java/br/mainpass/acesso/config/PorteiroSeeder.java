package br.mainpass.acesso.config;

import br.mainpass.acesso.usuario.Perfil;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cria/atualiza o usuario PORTEIRO (Perfil.OPERADOR) no MySQL a cada subida, com o PasswordEncoder da aplicacao.
 * Credenciais por propriedade/variavel de ambiente (PORTEIRO_EMAIL, PORTEIRO_CPF, PORTEIRO_SENHA); trocar e reiniciar atualiza a conta.
 * Desligue em producao com mainpass.seed.porteiro.enabled=false.
 */
@Component
public class PorteiroSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(PorteiroSeeder.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final boolean ativo;
    private final String email, cpf, senha, nome, telefone;

    public PorteiroSeeder(UsuarioRepository usuarios, PasswordEncoder encoder,
                          @Value("${mainpass.seed.porteiro.enabled:true}") boolean ativo,
                          @Value("${mainpass.seed.porteiro.email:portaria@mainpass.com}") String email,
                          @Value("${mainpass.seed.porteiro.cpf:22222222222}") String cpf,
                          @Value("${mainpass.seed.porteiro.senha:Portaria@2026!}") String senha,
                          @Value("${mainpass.seed.porteiro.nome:Portaria MainPass}") String nome,
                          @Value("${mainpass.seed.porteiro.telefone:11999990000}") String telefone) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.ativo = ativo;
        this.email = email.trim().toLowerCase();
        this.cpf = cpf.replaceAll("\\D", "");
        this.senha = senha;
        this.nome = nome;
        this.telefone = telefone.replaceAll("\\D", "");
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!ativo) return;
        Usuario u = usuarios.findByEmail(email).orElseGet(Usuario::new);
        u.setNome(nome);
        u.setEmail(email);
        u.setCpf(cpf);
        u.setTelefone(telefone);
        u.setSenhaHash(encoder.encode(senha));
        u.setPerfil(Perfil.OPERADOR); // porteiro
        u.setAtivo(true);
        try {
            usuarios.saveAndFlush(u);
            log.info("Usuario porteiro garantido: {} (perfil OPERADOR)", email);
        } catch (RuntimeException e) {
            log.error("Nao foi possivel criar/atualizar o porteiro (CPF {} ja usado por outro usuario?): {}", cpf, e.getMessage());
        }
    }
}
