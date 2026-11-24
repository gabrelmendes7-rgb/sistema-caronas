package br.umc.caronas.controller;

import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.service.ReservaService;
import br.umc.caronas.service.UsuarioService;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservaController {

    private static final String CONFLITO =
            "A carona foi alterada por outra pessoa ao mesmo tempo. Tente novamente.";

    private final ReservaService reservaService;
    private final UsuarioService usuarioService;

    public ReservaController(ReservaService reservaService, UsuarioService usuarioService) {
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/caronas/{caronaId}/reservas")
    public String solicitar(@PathVariable Long caronaId, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        try {
            reservaService.solicitar(caronaId, usuario);
            redirect.addFlashAttribute("sucesso", "Solicitação enviada. Aguarde a resposta do motorista.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/caronas/" + caronaId;
    }

    @GetMapping("/reservas/minhas")
    public String minhas(Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        model.addAttribute("menuAtivo", "reservas");
        model.addAttribute("reservas", reservaService.listarDoPassageiro(usuario));
        return "reserva/minhas";
    }

    @PostMapping("/reservas/{id}/aceitar")
    public String aceitar(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        return decidir(id, redirect, () -> reservaService.aceitar(id, usuario), "Solicitação aceita.");
    }

    @PostMapping("/reservas/{id}/recusar")
    public String recusar(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        return decidir(id, redirect, () -> reservaService.recusar(id, usuario), "Solicitação recusada.");
    }

    @PostMapping("/reservas/{id}/avaliar")
    public String avaliar(@PathVariable Long id,
                          @RequestParam int nota,
                          RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        try {
            reservaService.avaliarMotorista(id, usuario, nota);
            redirect.addFlashAttribute("sucesso", "Obrigado pela avaliação.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        Long caronaId = reservaService.caronaIdDa(id);
        return "redirect:/caronas/" + caronaId;
    }

    @PostMapping("/reservas/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        try {
            reservaService.cancelar(id, usuario);
            redirect.addFlashAttribute("sucesso", "Reserva cancelada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        } catch (OptimisticLockingFailureException e) {
            redirect.addFlashAttribute("erro", CONFLITO);
        }
        return "redirect:/reservas/minhas";
    }

    /** Aceitar e recusar voltam para a tela da carona, onde o motorista vê as solicitações. */
    private String decidir(Long reservaId, RedirectAttributes redirect, Runnable acao, String sucesso) {
        try {
            acao.run();
            redirect.addFlashAttribute("sucesso", sucesso);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        } catch (OptimisticLockingFailureException e) {
            redirect.addFlashAttribute("erro", CONFLITO);
        }
        return "redirect:/caronas/" + reservaService.caronaIdDa(reservaId);
    }
}
