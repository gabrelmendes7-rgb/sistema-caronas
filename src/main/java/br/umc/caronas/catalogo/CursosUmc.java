package br.umc.caronas.catalogo;

import java.util.List;

/** Cursos de graduação oferecidos na UMC, para o cadastro e o perfil. */
public final class CursosUmc {

    public static final List<String> LISTA = List.of(
            "Administração",
            "Análise e Desenvolvimento de Sistemas",
            "Arquitetura e Urbanismo",
            "Biomedicina",
            "Ciência da Computação",
            "Ciências Biológicas",
            "Ciências Contábeis",
            "Direito",
            "Educação Física",
            "Enfermagem",
            "Engenharia Civil",
            "Engenharia de Computação",
            "Engenharia de Produção",
            "Engenharia Elétrica",
            "Engenharia Mecânica",
            "Engenharia Química",
            "Farmácia",
            "Fisioterapia",
            "Jornalismo",
            "Medicina",
            "Medicina Veterinária",
            "Nutrição",
            "Odontologia",
            "Pedagogia",
            "Psicologia",
            "Publicidade e Propaganda",
            "Sistemas de Informação"
    );

    private CursosUmc() {
    }

    public static boolean contem(String curso) {
        if (curso == null) {
            return false;
        }
        return LISTA.contains(curso.trim());
    }
}
