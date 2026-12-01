package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.model.enums.TipoAtividade;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Carga inicial de dados de teste (RT04/RS07). Idempotente: cada registro só é criado se ainda não existir.
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    public static final String ROLE_PARTICIPANTE = "ROLE_PARTICIPANTE";
    public static final String ROLE_ORGANIZADOR = "ROLE_ORGANIZADOR";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    // Credenciais de teste apenas para ambiente local de desenvolvimento (a senha é gravada em BCrypt)
    private static final String SENHA_PADRAO = "123456";

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PerfilRepository perfilRepository,
                      UsuarioRepository usuarioRepository,
                      CategoriaRepository categoriaRepository,
                      EventoRepository eventoRepository,
                      PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Uma única transação: entidades permanecem gerenciadas e as coleções LAZY (perfis) podem ser alteradas com segurança
    @Override
    @Transactional
    public void run(String... args) {
        Perfil participante = buscarOuCriarPerfil(ROLE_PARTICIPANTE);
        Perfil organizadorPerfil = buscarOuCriarPerfil(ROLE_ORGANIZADOR);
        Perfil admin = buscarOuCriarPerfil(ROLE_ADMIN);

        buscarOuCriarUsuario("Administrador EventIF", "admin@eventif.edu.br", admin);
        Usuario organizador = buscarOuCriarUsuario("Organizador EventIF", "organizador@eventif.edu.br", organizadorPerfil);
        Usuario organizador2 = buscarOuCriarUsuario("Organizador Secundário", "organizador2@eventif.edu.br", organizadorPerfil);
        buscarOuCriarUsuario("Participante EventIF", "participante@eventif.edu.br", participante);

        Categoria tecnologia = buscarOuCriarCategoria("Tecnologia");
        Categoria gestao = buscarOuCriarCategoria("Gestão e Inovação");

        // Datas relativas a hoje: os eventos PUBLICADO sempre terão atividades futuras (inscrição liberada)
        LocalDate hoje = LocalDate.now();

        criarEventoSeNaoExistir("Semana de Tecnologia do IFCE",
                "Evento com palestras, minicursos e oficinas sobre desenvolvimento de software, nuvem e inteligência artificial.",
                "Auditório Principal - Campus Fortaleza",
                hoje.plusDays(10), hoje.plusDays(12), StatusEvento.PUBLICADO, tecnologia, organizador,
                new AtividadeSeed("Abertura: O Futuro do Desenvolvimento com IA", TipoAtividade.PALESTRA,
                        "Profa. Dra. Helena Albuquerque", hoje.plusDays(10), LocalTime.of(9, 0), LocalTime.of(11, 0), 2, 100),
                new AtividadeSeed("Minicurso de Spring Boot e Thymeleaf", TipoAtividade.MINICURSO,
                        "Prof. Carlos Menezes", hoje.plusDays(10), LocalTime.of(14, 0), LocalTime.of(18, 0), 4, 30),
                new AtividadeSeed("Oficina de Docker na Prática", TipoAtividade.OFICINA,
                        "Eng. Rafael Nogueira", hoje.plusDays(11), LocalTime.of(9, 0), LocalTime.of(12, 0), 3, 20));

        criarEventoSeNaoExistir("Fórum de Gestão e Inovação",
                "Debates sobre empreendedorismo, gestão de projetos e inovação no setor público e privado.",
                "Centro de Convenções - Campus Maracanaú",
                hoje.plusDays(30), hoje.plusDays(31), StatusEvento.PUBLICADO, gestao, organizador,
                new AtividadeSeed("Palestra: Inovação Aberta nas Organizações", TipoAtividade.PALESTRA,
                        "Prof. Marcos Vinícius Teixeira", hoje.plusDays(30), LocalTime.of(10, 0), LocalTime.of(12, 0), 2, 150),
                new AtividadeSeed("Oficina de Metodologias Ágeis", TipoAtividade.OFICINA,
                        "Msc. Juliana Prado", hoje.plusDays(31), LocalTime.of(14, 0), LocalTime.of(17, 0), 3, 25));

        // Evento encerrado (passado): útil para testar o filtro do catálogo e o fluxo de certificado
        criarEventoSeNaoExistir("Encontro de Extensão e Cultura (edição anterior)",
                "Edição passada do encontro de extensão, mantida para consulta e emissão de certificados.",
                "Biblioteca Central - Campus Fortaleza",
                hoje.minusDays(60), hoje.minusDays(59), StatusEvento.ENCERRADO, gestao, organizador,
                new AtividadeSeed("Palestra: Extensão Universitária e Sociedade", TipoAtividade.PALESTRA,
                        "Profa. Ana Beatriz Lima", hoje.minusDays(60), LocalTime.of(9, 0), LocalTime.of(11, 0), 2, 80));

        // Evento do 2º organizador: permite demonstrar e validar RS05 (HTTP 403 ao tentar alterar evento de terceiros)
        criarEventoSeNaoExistir("Mostra de Projetos Integradores",
                "Apresentação de projetos acadêmicos, protótipos e soluções desenvolvidas pelos estudantes do IFCE.",
                "Laboratório de Inovação - Campus Fortaleza",
                hoje.plusDays(20), hoje.plusDays(21), StatusEvento.PUBLICADO, tecnologia, organizador2,
                new AtividadeSeed("Sessão de Prototipagem e Pitch", TipoAtividade.OFICINA,
                        "Prof. Lucas Fernandes", hoje.plusDays(20), LocalTime.of(14, 0), LocalTime.of(17, 0), 3, 40));

        log.info("DataLoader concluído: perfis, usuários, categorias, eventos e atividades verificados/criados.");
    }

    // Busca o perfil pelo nome; se não existir, cria e persiste
    private Perfil buscarOuCriarPerfil(String nome) {
        return perfilRepository.findByNome(nome).orElseGet(() -> {
            log.info("Criando perfil {}", nome);
            return perfilRepository.save(new Perfil(nome));
        });
    }

    // Busca o usuário pelo e-mail (único); se não existir, cria ativo, com senha em BCrypt e o perfil informado
    private Usuario buscarOuCriarUsuario(String nome, String email, Perfil perfil) {
        return usuarioRepository.findByEmail(email).orElseGet(() -> {
            log.info("Criando usuário {}", email);
            Usuario usuario = new Usuario(nome, email, passwordEncoder.encode(SENHA_PADRAO), true);
            usuario.getPerfis().add(perfil);
            return usuarioRepository.save(usuario);
        });
    }

    // Busca a categoria pelo nome ignorando maiúsculas/minúsculas; se não existir, cria
    private Categoria buscarOuCriarCategoria(String nome) {
        return categoriaRepository.findByNomeIgnoreCase(nome).orElseGet(() -> {
            log.info("Criando categoria {}", nome);
            return categoriaRepository.save(new Categoria(nome));
        });
    }

    // Cria o evento (com atividades via cascade) somente se não houver outro com o mesmo título
    private void criarEventoSeNaoExistir(String titulo, String descricao, String local,
                                         LocalDate dataInicio, LocalDate dataFim, StatusEvento status,
                                         Categoria categoria, Usuario organizador, AtividadeSeed... atividades) {
        boolean existe = eventoRepository.findAll().stream()
                .anyMatch(e -> e.getTitulo().equalsIgnoreCase(titulo));
        if (existe) {
            return;
        }

        // RN02: o evento não pode terminar antes de começar
        if (dataFim.isBefore(dataInicio)) {
            throw new IllegalStateException("RN02: dataFim anterior a dataInicio no evento '" + titulo + "'");
        }

        Evento evento = new Evento();
        evento.setTitulo(titulo);
        evento.setDescricao(descricao);
        evento.setLocal(local);
        evento.setDataInicio(dataInicio);
        evento.setDataFim(dataFim);
        evento.setStatus(status);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);

        for (AtividadeSeed seed : atividades) {
            LocalDateTime inicio = LocalDateTime.of(seed.dia(), seed.horaInicio());
            LocalDateTime fim = LocalDateTime.of(seed.dia(), seed.horaFim());

            // RN02: fim > inicio e atividade dentro do período do evento
            if (!fim.isAfter(inicio) || seed.dia().isBefore(dataInicio) || seed.dia().isAfter(dataFim)) {
                throw new IllegalStateException("RN02: horários inválidos na atividade '" + seed.titulo() + "'");
            }

            Atividade atividade = new Atividade();
            atividade.setTitulo(seed.titulo());
            atividade.setTipo(seed.tipo());
            atividade.setMinistrante(seed.ministrante());
            atividade.setInicio(inicio);
            atividade.setFim(fim);
            atividade.setCargaHoraria(seed.cargaHoraria());
            atividade.setVagas(seed.vagas());
            atividade.setEvento(evento);
            evento.getAtividades().add(atividade);
        }

        eventoRepository.save(evento);
        log.info("Criado evento '{}' ({}) com {} atividade(s)", titulo, status, atividades.length);
    }

    // Dados de uma atividade de teste (record interno apenas para deixar a carga legível)
    private record AtividadeSeed(String titulo, TipoAtividade tipo, String ministrante, LocalDate dia,
                                 LocalTime horaInicio, LocalTime horaFim, int cargaHoraria, int vagas) {
    }
}
