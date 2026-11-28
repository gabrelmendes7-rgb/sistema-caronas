package br.umc.caronas.controller;

import br.umc.caronas.catalogo.CursosUmc;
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

import java.util.List;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("cursos")
    public List<String> cursos() {
        return CursosUmc.LISTA;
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
        if (semErro(result, "curso") && !CursosUmc.contem(form.getCurso())) {
            result.rejectValue("curso", "lista", "Selecione um curso da lista");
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
        model.addAttribute("menuAtivo", "perfil");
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
        String novaSenha = form.getNovaSenha();
        boolean trocarSenha = novaSenha != null && !novaSenha.isBlank();
        if (trocarSenha && (novaSenha.length() < 8 || novaSenha.length() > 50)) {
            result.rejectValue("novaSenha", "tamanho", "A nova senha deve ter entre 8 e 50 caracteres");
        }
        if (trocarSenha && !usuarioService.senhaConfere(usuario, form.getSenhaAtual())) {
            result.rejectValue("senhaAtual", "incorreta", "Senha atual incorreta");
        }
        if (semErro(result, "curso") && !CursosUmc.contem(form.getCurso())
                && (usuario.getCurso() == null || !form.getCurso().trim().equals(usuario.getCurso()))) {
            result.rejectValue("curso", "lista", "Selecione um curso da lista");
        }
        if (result.hasErrors()) {
            model.addAttribute("menuAtivo", "perfil");
            model.addAttribute("usuario", usuario);
            return "perfil";
        }
        usuarioService.atualizarPerfil(usuario, form, trocarSenha ? novaSenha : null);
        redirect.addFlashAttribute("sucesso", "Perfil atualizado.");
        return "redirect:/perfil";
    }

    private boolean semErro(BindingResult result, String campo) {
        return result.getFieldErrors().stream().noneMatch(erro -> campo.equals(erro.getField()));
    }
}
