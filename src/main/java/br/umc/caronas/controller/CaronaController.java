package br.umc.caronas.controller;

import br.umc.caronas.dto.CaronaForm;
import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Carona;
import br.umc.caronas.model.SentidoCarona;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.service.CampusService;
import br.umc.caronas.service.CaronaService;
import br.umc.caronas.service.MogiAreaService;
import br.umc.caronas.service.ReservaService;
import br.umc.caronas.service.UsuarioService;
import br.umc.caronas.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class CaronaController {

    private final CaronaService caronaService;
    private final ReservaService reservaService;
    private final UsuarioService usuarioService;
    private final VeiculoService veiculoService;
    private final CampusService campusService;
    private final MogiAreaService mogiAreaService;

    public CaronaController(CaronaService caronaService,
                            ReservaService reservaService,
                            UsuarioService usuarioService,
                            VeiculoService veiculoService,
                            CampusService campusService,
                            MogiAreaService mogiAreaService) {
        this.caronaService = caronaService;
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
        this.veiculoService = veiculoService;
        this.campusService = campusService;
        this.mogiAreaService = mogiAreaService;
    }

    @GetMapping("/caronas")
    public String buscar(@RequestParam(required = false) String destino, Model model) {
        usuarioService.usuarioLogado();
        model.addAttribute("menuAtivo", "caronas");
        model.addAttribute("caronas", caronaService.buscarDisponiveis(destino));
        model.addAttribute("destino", destino);
        return "carona/lista";
    }

    @GetMapping("/caronas/nova")
    public String nova(Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        CaronaForm form = new CaronaForm();
        form.setSentido(SentidoCarona.PARA_UMC);
        form.setVagasTotais(3);
        form.setLatitudePartida(-23.52);
        form.setLongitudePartida(-46.20);
        prepararFormulario(model, usuario);
        model.addAttribute("menuAtivo", "oferecer");
        model.addAttribute("form", form);
        return "carona/form";
    }

    @PostMapping("/caronas")
    public String criar(@Valid @ModelAttribute("form") CaronaForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        if (!result.hasErrors()) {
            try {
                Carona carona = caronaService.criar(form, usuario);
                redirect.addFlashAttribute("sucesso", "Carona publicada.");
                return "redirect:/caronas/" + carona.getId();
            } catch (RegraNegocioException e) {
                result.reject("regra", e.getMessage());
            }
        }
        prepararFormulario(model, usuario);
        model.addAttribute("menuAtivo", "oferecer");
        return "carona/form";
    }

    @GetMapping("/caronas/minhas")
    public String minhas(Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        model.addAttribute("menuAtivo", "minhas-caronas");
        model.addAttribute("caronas", caronaService.listarDoMotorista(usuario));
        return "carona/minhas";
    }

    @GetMapping("/caronas/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        Carona carona = caronaService.buscar(id);
        boolean ehMotorista = carona.getMotorista().getId().equals(usuario.getId());
        model.addAttribute("menuAtivo", ehMotorista ? "minhas-caronas" : "caronas");
        model.addAttribute("campus", campusService.getCampus());
        model.addAttribute("mogi", mogiAreaService.getArea());
        model.addAttribute("carona", carona);
        model.addAttribute("podeIniciar", caronaService.podeIniciar(carona));
        model.addAttribute("ehMotorista", ehMotorista);
        if (ehMotorista) {
            model.addAttribute("reservas", reservaService.listarDaCarona(carona));
        } else {
            model.addAttribute("jaReservou", reservaService.temReservaAtiva(carona, usuario));
            var minhaReserva = reservaService.buscarReservaDoPassageiro(carona, usuario);
            model.addAttribute("minhaReserva", minhaReserva);
            model.addAttribute("podeAvaliar", reservaService.podeAvaliarMotorista(minhaReserva));
        }
        return "carona/detalhe";
    }

    @PostMapping("/caronas/{id}/iniciar")
    public String iniciar(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        return executar(id, redirect, () -> caronaService.iniciar(id, usuario), "Carona iniciada.");
    }

    @PostMapping("/caronas/{id}/concluir")
    public String concluir(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        return executar(id, redirect, () -> caronaService.concluir(id, usuario), "Carona concluída.");
    }

    @PostMapping("/caronas/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        return executar(id, redirect, () -> caronaService.cancelar(id, usuario), "Carona cancelada.");
    }

    private String executar(Long id, RedirectAttributes redirect, Runnable acao, String sucesso) {
        try {
            acao.run();
            redirect.addFlashAttribute("sucesso", sucesso);
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/caronas/" + id;
    }

    private void prepararFormulario(Model model, Usuario usuario) {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(15);
        model.addAttribute("anoAtual", hoje.getYear());
        model.addAttribute("anoMaximo", limite.getYear());
        model.addAttribute("dataLimiteSaida", limite);
        model.addAttribute("veiculos", veiculoService.listarDo(usuario));
        model.addAttribute("sentidos", SentidoCarona.values());
        model.addAttribute("campus", campusService.getCampus());
        model.addAttribute("mogi", mogiAreaService.getArea());
    }
}
