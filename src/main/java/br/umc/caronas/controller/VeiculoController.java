package br.umc.caronas.controller;

import br.umc.caronas.catalogo.CoresVeiculo;
import br.umc.caronas.dto.VeiculoForm;
import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.model.Veiculo;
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

import java.util.List;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class VeiculoController {

    private final VeiculoService veiculoService;
    private final UsuarioService usuarioService;

    public VeiculoController(VeiculoService veiculoService, UsuarioService usuarioService) {
        this.veiculoService = veiculoService;
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("cores")
    public List<String> cores() {
        return CoresVeiculo.LISTA;
    }

    @GetMapping("/veiculos")
    public String listar(Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        model.addAttribute("menuAtivo", "veiculos");
        model.addAttribute("veiculos", veiculoService.listarDo(usuario));
        return "veiculo/lista";
    }

    @GetMapping("/veiculos/novo")
    public String novo(Model model) {
        usuarioService.usuarioLogado();
        model.addAttribute("menuAtivo", "veiculos");
        model.addAttribute("form", new VeiculoForm());
        model.addAttribute("titulo", "Novo veículo");
        return "veiculo/form";
    }

    @PostMapping("/veiculos")
    public String criar(@Valid @ModelAttribute("form") VeiculoForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        if (semErro(result, "cor") && !CoresVeiculo.contem(form.getCor())) {
            result.rejectValue("cor", "lista", "Selecione uma cor da lista");
        }
        if (result.hasErrors()) {
            model.addAttribute("menuAtivo", "veiculos");
            model.addAttribute("titulo", "Novo veículo");
            return "veiculo/form";
        }
        try {
            veiculoService.cadastrar(form, usuario);
        } catch (RegraNegocioException e) {
            result.rejectValue("placa", "duplicada", e.getMessage());
            model.addAttribute("menuAtivo", "veiculos");
            model.addAttribute("titulo", "Novo veículo");
            return "veiculo/form";
        }
        redirect.addFlashAttribute("sucesso", "Veículo cadastrado.");
        return "redirect:/veiculos";
    }

    @GetMapping("/veiculos/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        Veiculo veiculo = veiculoService.buscarDoProprietario(id, usuario);
        model.addAttribute("menuAtivo", "veiculos");
        model.addAttribute("form", veiculoService.paraFormulario(veiculo));
        model.addAttribute("titulo", "Editar veículo");
        model.addAttribute("veiculoId", id);
        return "veiculo/form";
    }

    @PostMapping("/veiculos/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("form") VeiculoForm form,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        if (semErro(result, "cor") && !CoresVeiculo.contem(form.getCor())) {
            result.rejectValue("cor", "lista", "Selecione uma cor da lista");
        }
        if (result.hasErrors()) {
            model.addAttribute("menuAtivo", "veiculos");
            model.addAttribute("titulo", "Editar veículo");
            model.addAttribute("veiculoId", id);
            return "veiculo/form";
        }
        try {
            veiculoService.atualizar(id, form, usuario);
        } catch (RegraNegocioException e) {
            result.rejectValue("placa", "duplicada", e.getMessage());
            model.addAttribute("menuAtivo", "veiculos");
            model.addAttribute("titulo", "Editar veículo");
            model.addAttribute("veiculoId", id);
            return "veiculo/form";
        }
        redirect.addFlashAttribute("sucesso", "Veículo atualizado.");
        return "redirect:/veiculos";
    }

    @PostMapping("/veiculos/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        try {
            veiculoService.excluir(id, usuario);
            redirect.addFlashAttribute("sucesso", "Veículo excluído.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/veiculos";
    }

    private boolean semErro(BindingResult result, String campo) {
        return result.getFieldErrors().stream().noneMatch(erro -> campo.equals(erro.getField()));
    }
}
