package br.umc.caronas.controller;

import br.umc.caronas.dto.PainelResumo;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.service.CaronaService;
import br.umc.caronas.service.ReservaService;
import br.umc.caronas.service.UsuarioService;
import br.umc.caronas.service.VeiculoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UsuarioService usuarioService;
    private final VeiculoService veiculoService;
    private final CaronaService caronaService;
    private final ReservaService reservaService;

    public HomeController(UsuarioService usuarioService,
                          VeiculoService veiculoService,
                          CaronaService caronaService,
                          ReservaService reservaService) {
        this.usuarioService = usuarioService;
        this.veiculoService = veiculoService;
        this.caronaService = caronaService;
        this.reservaService = reservaService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }

    @GetMapping("/painel")
    public String painel(Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        int reservasAtivas = reservaService.listarDoPassageiro(usuario).size();
        PainelResumo resumo = new PainelResumo(
                veiculoService.listarDo(usuario).size(),
                caronaService.listarDoMotorista(usuario).size(),
                reservasAtivas);
        model.addAttribute("menuAtivo", "inicio");
        model.addAttribute("usuario", usuario);
        model.addAttribute("resumo", resumo);
        return "painel";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() {
        return "acesso-negado";
    }
}