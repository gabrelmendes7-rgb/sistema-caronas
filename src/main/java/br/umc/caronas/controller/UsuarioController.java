package br.umc.caronas.controller;

import br.umc.caronas.dto.CadastroUsuarioForm;
import br.umc.caronas.dto.PerfilForm;
import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/cadastro")
    public String formulario(Model model) {
        model.addAttribute("form", new CadastroUsuarioForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("form") CadastroUsuarioForm form,
                            BindingResult result) {
        if (form.getSenha() != null && !form.getSenha().equals(form.getConfirmarSenha())) {
            result.rejectValue("confirmarSenha", "diferente", "A confirmação não confere com a senha");
        }
        if (semErro(result, "email") && usuarioService.emailEmUso(form.getEmail())) {
            result.rejectValue("email", "duplicado", "E-mail já cadastrado");
        }
        if (semErro(result, "cpf") && usuarioService.cpfEmUso(form.getCpf())) {
            result.rejectValue("cpf", "duplicado", "CPF já cadastrado");
        }
        if (semErro(result, "ra") && usuarioService.raEmUso(form.getRa())) {
            result.rejectValue("ra", "duplicado", "RA já cadastrado");
        }
        if (result.hasErrors()) {
            return "cadastro";
        }
        try {
            usuarioService.cadastrar(form);
        } catch (RegraNegocioException e) {
            result.reject("duplicado", e.getMessage());
            return "cadastro";
        }
        return "redirect:/login?cadastro";
    }

    @GetMapping("/perfil")
    public String perfil(Model model) {
        Usuario usuario = usuarioService.usuarioLogado();
        PerfilForm form = new PerfilForm();
        form.setNome(usuario.getNome());
        form.setCurso(usuario.getCurso());
        model.addAttribute("form", form);
        model.addAttribute("usuario", usuario);
        return "perfil";
    }

    @PostMapping("/perfil")
    public String atualizarPerfil(@Valid @ModelAttribute("form") PerfilForm form,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirect) {
        Usuario usuario = usuarioService.usuarioLogado();
        if (result.hasErrors()) {
            model.addAttribute("usuario", usuario);
            return "perfil";
        }
        usuarioService.atualizarPerfil(usuario, form);
        redirect.addFlashAttribute("sucesso", "Perfil atualizado.");
        return "redirect:/perfil";
    }

    private boolean semErro(BindingResult result, String campo) {
        return result.getFieldErrors().stream().noneMatch(erro -> campo.equals(erro.getField()));
    }
}
