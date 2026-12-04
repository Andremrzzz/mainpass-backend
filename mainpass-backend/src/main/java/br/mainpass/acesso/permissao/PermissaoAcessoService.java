package br.mainpass.acesso.permissao;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.mainpass.acesso.common.exception.BusinessException;
import br.mainpass.acesso.common.exception.ResourceNotFoundException;
import br.mainpass.acesso.permissao.dto.PermissaoRequest;
import br.mainpass.acesso.permissao.dto.PermissaoResponse;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;

@Service
public class PermissaoAcessoService {
 private final PermissaoAcessoRepository repo;
 private final UsuarioRepository usuarios;

 public PermissaoAcessoService(PermissaoAcessoRepository r, UsuarioRepository u) {
  repo = r;
  usuarios = u;
 }

 @Transactional(readOnly = true)
 public List<PermissaoResponse> listar() {
  return repo.findAll().stream().map(PermissaoResponse::from).toList();
 }

 @Transactional
 public PermissaoResponse conceder(PermissaoRequest req) {
  Usuario u = usuarios.findById(req.usuarioId())
          .orElseThrow(() -> new ResourceNotFoundException("Usuario", req.usuarioId()));

  Instant inicio = req.validoDe() == null ? Instant.now() : req.validoDe();
  if (req.validoAte() != null && req.validoAte().isBefore(inicio)) {
   throw BusinessException.badRequest("PERIODO_INVALIDO", "A data final deve ser posterior a inicial");
  }

  PermissaoAcesso p = new PermissaoAcesso();
  p.setUsuario(u);
  p.setValidoDe(inicio);
  p.setValidoAte(req.validoAte());
  return PermissaoResponse.from(repo.save(p));
 }

 @Transactional
 public void revogar(Long id) {
  if (!repo.existsById(id)) {
   throw new ResourceNotFoundException("Permissao", id);
  }
  repo.deleteById(id);
 }
}