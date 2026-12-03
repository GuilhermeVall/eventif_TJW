package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.model.enums.StatusEvento;
import br.edu.ifce.eventif.model.enums.TipoAtividade;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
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

// Carga inicial de dados de teste (RT04/RS07) com cenários completos para demonstração de RN02–RN07 e RS05–RS06.
// Totalmente idempotente: cada registro só é criado se ainda não existir, evitando duplicidade em reinicializações.
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    public static final String ROLE_PARTICIPANTE = "ROLE_PARTICIPANTE";
    public static final String ROLE_ORGANIZADOR = "ROLE_ORGANIZADOR";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    // Credenciais de teste apenas para ambiente local de desenvolvimento (gravadas em BCrypt conforme RS03)
    private static final String SENHA_PADRAO = "123456";

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PerfilRepository perfilRepository,
                      UsuarioRepository usuarioRepository,
                      CategoriaRepository categoriaRepository,
                      EventoRepository eventoRepository,
                      AtividadeRepository atividadeRepository,
                      InscricaoRepository inscricaoRepository,
                      PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Uma única transação: entidades permanecem gerenciadas e as coleções LAZY podem ser manipuladas com segurança
    @Override
    @Transactional
    public void run(String... args) {
        Perfil perfilParticipante = buscarOuCriarPerfil(ROLE_PARTICIPANTE);
        Perfil perfilOrganizador = buscarOuCriarPerfil(ROLE_ORGANIZADOR);
        Perfil perfilAdmin = buscarOuCriarPerfil(ROLE_ADMIN);

        buscarOuCriarUsuario("Administrador EventIF", "admin@eventif.edu.br", perfilAdmin);
        Usuario organizador = buscarOuCriarUsuario("Organizador EventIF", "organizador@eventif.edu.br", perfilOrganizador);
        Usuario organizador2 = buscarOuCriarUsuario("Organizador Secundário", "organizador2@eventif.edu.br", perfilOrganizador);
        Usuario participante = buscarOuCriarUsuario("Participante EventIF", "participante@eventif.edu.br", perfilParticipante);
        Usuario participante2 = buscarOuCriarUsuario("Participante Secundário", "participante2@eventif.edu.br", perfilParticipante);

        Categoria tecnologia = buscarOuCriarCategoria("Tecnologia");
        Categoria gestao = buscarOuCriarCategoria("Gestão e Inovação");
        Categoria cienciaPesquisa = buscarOuCriarCategoria("Ciência e Pesquisa");

        // Datas relativas a hoje: eventos PUBLICADO sempre terão atividades futuras (inscrição/cancelamento liberados)
        LocalDate hoje = LocalDate.now();

        // 1) Evento PUBLICADO principal: atividades com vagas abertas (RN04/RN06) + 1 atividade lotada (RN05)
        Evento semanaTech = buscarOuCriarEvento(
                "Semana de Tecnologia do IFCE",
                "Evento com palestras, minicursos e oficinas sobre desenvolvimento de software, nuvem e inteligência artificial.",
                "Auditório Principal - Campus Fortaleza",
                hoje.plusDays(10), hoje.plusDays(12), StatusEvento.PUBLICADO, tecnologia, organizador
        );
        buscarOuCriarAtividade(semanaTech, new AtividadeSeed(
                "Abertura: O Futuro do Desenvolvimento com IA", TipoAtividade.PALESTRA,
                "Prof. Dr. Otávio Alcântara de Lima Júnior", hoje.plusDays(10), LocalTime.of(9, 0), LocalTime.of(11, 0), 2, 100));
        // Sobrepõe o horário da Abertura (10h–12h vs 09h–11h no mesmo dia) para demonstrar EX02
        buscarOuCriarAtividade(semanaTech, new AtividadeSeed(
                "Mesa-Redonda: Boas Práticas em APIs REST (Horário Concorrente)", TipoAtividade.PALESTRA,
                "Prof. Carlos Henrique Leitão", hoje.plusDays(10), LocalTime.of(10, 0), LocalTime.of(12, 0), 2, 50));
        buscarOuCriarAtividade(semanaTech, new AtividadeSeed(
                "Minicurso de Spring Boot e Thymeleaf", TipoAtividade.MINICURSO,
                "Prof. Esp. Corneli Gomes Furtado Júnior", hoje.plusDays(10), LocalTime.of(14, 0), LocalTime.of(18, 0), 4, 30));
        buscarOuCriarAtividade(semanaTech, new AtividadeSeed(
                "Oficina de Docker na Prática", TipoAtividade.OFICINA,
                "Prof. Dr. Igor Rafael Silva Valente", hoje.plusDays(11), LocalTime.of(9, 0), LocalTime.of(12, 0), 3, 20));
        // Atividade com 1 vaga já ocupada por participante2 -> exibe "Esgotada" (0/1) para demonstrar RN05
        Atividade oficinaLotada = buscarOuCriarAtividade(semanaTech, new AtividadeSeed(
                "Oficina Exclusiva de Arquitetura em Nuvem", TipoAtividade.OFICINA,
                "Prof. Me. Hélio Lopes Alves", hoje.plusDays(11), LocalTime.of(14, 0), LocalTime.of(16, 0), 2, 1));
        garantirInscricao(participante2, oficinaLotada, false);

        // 2) Segundo evento PUBLICADO (outra categoria para demonstrar filtro do catálogo RF09)
        Evento forumGestao = buscarOuCriarEvento(
                "Fórum de Gestão e Inovação",
                "Debates sobre empreendedorismo, gestão de projetos e inovação no setor público e privado.",
                "Centro de Convenções - Campus Maracanaú",
                hoje.plusDays(30), hoje.plusDays(31), StatusEvento.PUBLICADO, gestao, organizador
        );
        buscarOuCriarAtividade(forumGestao, new AtividadeSeed(
                "Palestra: Inovação Aberta nas Organizações", TipoAtividade.PALESTRA,
                "Prof. Amauri", hoje.plusDays(30), LocalTime.of(10, 0), LocalTime.of(12, 0), 2, 150));
        buscarOuCriarAtividade(forumGestao, new AtividadeSeed(
                "Oficina de Metodologias Ágeis", TipoAtividade.OFICINA,
                "Profa. Fabiana", hoje.plusDays(31), LocalTime.of(14, 0), LocalTime.of(17, 0), 3, 25));

        // 3) Evento ENCERRADO com 2 atividades e inscrições do participante (1 presente=true, 1 presente=false)
        // Demonstra RF13 ("Minhas inscrições") e RF14/RN07 (certificado soma apenas a carga horária com presença: 2h)
        Evento encontroExtensao = buscarOuCriarEvento(
                "Encontro de Extensão e Cultura (edição anterior)",
                "Edição passada do encontro de extensão, mantida para consulta e emissão de certificados.",
                "Biblioteca Central - Campus Fortaleza",
                hoje.minusDays(60), hoje.minusDays(59), StatusEvento.ENCERRADO, gestao, organizador
        );
        Atividade palestraExtensao = buscarOuCriarAtividade(encontroExtensao, new AtividadeSeed(
                "Palestra: Extensão Universitária e Sociedade", TipoAtividade.PALESTRA,
                "Profa. Fabiana", hoje.minusDays(60), LocalTime.of(9, 0), LocalTime.of(11, 0), 2, 80));
        Atividade oficinaExtensao = buscarOuCriarAtividade(encontroExtensao, new AtividadeSeed(
                "Oficina: Elaboração de Projetos de Extensão", TipoAtividade.OFICINA,
                "Prof. Carlos Henrique Leitão", hoje.minusDays(59), LocalTime.of(14, 0), LocalTime.of(18, 0), 4, 40));
        garantirInscricao(participante, palestraExtensao, true);
        garantirInscricao(participante, oficinaExtensao, false);
        // Participante secundário inscrito sem presença no evento encerrado (demonstra bloqueio RN07)
        garantirInscricao(participante2, palestraExtensao, false);

        // 4) Segundo evento ENCERRADO com 4 atividades (3 com presença = 9h, 1 sem presença ignorada na soma)
        Evento congressoEs = buscarOuCriarEvento(
                "Congresso de Engenharia de Software do IFCE 2025",
                "Congresso anual reunindo palestras, minicursos e oficinas sobre arquitetura, testes e DevOps.",
                "Auditório Central - Campus Fortaleza",
                hoje.minusDays(90), hoje.minusDays(88), StatusEvento.ENCERRADO, tecnologia, organizador
        );
        Atividade keynoteArq = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Keynote: Arquitetura Limpa em Aplicações Java", TipoAtividade.PALESTRA,
                "Prof. Esp. Corneli Gomes Furtado Júnior", hoje.minusDays(90), LocalTime.of(9, 0), LocalTime.of(11, 0), 2, 120));
        Atividade minicursoJunit = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Minicurso: Testes Automatizados com JUnit 5 e Mockito", TipoAtividade.MINICURSO,
                "Prof. Esp. Jean Marcelo da Silva Maciel", hoje.minusDays(90), LocalTime.of(14, 0), LocalTime.of(18, 0), 4, 40));
        Atividade oficinaDocker = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Oficina: Containers com Docker e PostgreSQL", TipoAtividade.OFICINA,
                "Prof. Me. Hélio Lopes Alves", hoje.minusDays(89), LocalTime.of(9, 0), LocalTime.of(12, 0), 3, 30));
        Atividade palestraLogistica = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Logística e Gestão para Computação", TipoAtividade.PALESTRA,
                "Prof. Dr. Jean Mari Felizardo", hoje.minusDays(89), LocalTime.of(14, 0), LocalTime.of(16, 0), 2, 100));
        Atividade palestraTaekwondo = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Palestra e Treino Prático de Taekwondo", TipoAtividade.PALESTRA,
                "Prof. Guilherme Vall Felizardo", hoje.minusDays(88), LocalTime.of(10, 0), LocalTime.of(11, 0), 1, 60));
        Atividade palestraDinosauria = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Origem e evolução do hábito herbívoro em Dinosauria", TipoAtividade.PALESTRA,
                "MSc. Theo Ribeiro", hoje.minusDays(88), LocalTime.of(13, 0), LocalTime.of(15, 0), 2, 100));
        Atividade palestraCarreira = buscarOuCriarAtividade(congressoEs, new AtividadeSeed(
                "Palestra de Encerramento: Carreira em Engenharia de Software", TipoAtividade.PALESTRA,
                "Prof. Amauri", hoje.minusDays(88), LocalTime.of(16, 0), LocalTime.of(18, 0), 2, 150));
        garantirInscricao(participante, keynoteArq, true);
        garantirInscricao(participante, minicursoJunit, true);
        garantirInscricao(participante, oficinaDocker, true);
        garantirInscricao(participante, palestraLogistica, true);
        garantirInscricao(participante, palestraTaekwondo, true);
        garantirInscricao(participante, palestraDinosauria, true);
        garantirInscricao(participante, palestraCarreira, false);

        // 5) Terceiro evento ENCERRADO (outra categoria e 2º organizador) com 100% de presença em 3 atividades (9h)
        Evento jornadaIa = buscarOuCriarEvento(
                "Jornada de Ciência de Dados e IA 2025",
                "Encontros práticos e palestras sobre aprendizado de máquina, análise exploratória e visualização de dados.",
                "Bloco de Pesquisa - Campus Fortaleza",
                hoje.minusDays(120), hoje.minusDays(119), StatusEvento.ENCERRADO, cienciaPesquisa, organizador2
        );
        Atividade palestraMl = buscarOuCriarAtividade(jornadaIa, new AtividadeSeed(
                "Palestra: Introdução ao Aprendizado de Máquina", TipoAtividade.PALESTRA,
                "Prof. Dr. Otávio Alcântara de Lima Júnior", hoje.minusDays(120), LocalTime.of(9, 0), LocalTime.of(11, 0), 2, 100));
        Atividade minicursoPython = buscarOuCriarAtividade(jornadaIa, new AtividadeSeed(
                "Minicurso: Análise Exploratória com Python", TipoAtividade.MINICURSO,
                "Prof. Dr. Igor Rafael Silva Valente", hoje.minusDays(120), LocalTime.of(14, 0), LocalTime.of(18, 0), 4, 35));
        Atividade oficinaDataviz = buscarOuCriarAtividade(jornadaIa, new AtividadeSeed(
                "Oficina: Visualização de Dados na Prática", TipoAtividade.OFICINA,
                "Prof. Adriano Tavares", hoje.minusDays(119), LocalTime.of(9, 0), LocalTime.of(12, 0), 3, 30));
        garantirInscricao(participante, palestraMl, true);
        garantirInscricao(participante, minicursoPython, true);
        garantirInscricao(participante, oficinaDataviz, true);

        // 6) Evento do 2º organizador: permite demonstrar e validar RS05 (HTTP 403 ao tentar alterar evento de terceiros)
        Evento mostraProjetos = buscarOuCriarEvento(
                "Mostra de Projetos Integradores",
                "Apresentação de projetos acadêmicos, protótipos e soluções desenvolvidas pelos estudantes do IFCE.",
                "Laboratório de Inovação - Campus Fortaleza",
                hoje.plusDays(20), hoje.plusDays(21), StatusEvento.PUBLICADO, tecnologia, organizador2
        );
        buscarOuCriarAtividade(mostraProjetos, new AtividadeSeed(
                "Sessão de Prototipagem e Pitch", TipoAtividade.OFICINA,
                "Prof. Adriano Tavares", hoje.plusDays(20), LocalTime.of(14, 0), LocalTime.of(17, 0), 3, 40));

        // 7) Evento em RASCUNHO: oculto do catálogo público (RF09), pronto para testar publicação (RF06) e bloqueio RN03
        Evento simposioRascunho = buscarOuCriarEvento(
                "Simpósio de Segurança da Informação (Rascunho)",
                "Evento em preparação sobre segurança em aplicações web, autenticação e boas práticas.",
                "Sala de Seminários - Campus Fortaleza",
                hoje.plusDays(45), hoje.plusDays(46), StatusEvento.RASCUNHO, tecnologia, organizador
        );
        buscarOuCriarAtividade(simposioRascunho, new AtividadeSeed(
                "Palestra: Fundamentos de Spring Security", TipoAtividade.PALESTRA,
                "Prof. Esp. Jean Marcelo da Silva Maciel", hoje.plusDays(45), LocalTime.of(10, 0), LocalTime.of(12, 0), 2, 50));

        log.info("DataLoader concluído: perfis, usuários, categorias, eventos, atividades e inscrições de demonstração verificados/criados.");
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

    // Busca o evento pelo título ignorando maiúsculas/minúsculas; se não existir, valida RN02 e persiste
    private Evento buscarOuCriarEvento(String titulo, String descricao, String local,
                                       LocalDate dataInicio, LocalDate dataFim, StatusEvento status,
                                       Categoria categoria, Usuario organizador) {
        return eventoRepository.findAll().stream()
                .filter(e -> e.getTitulo().equalsIgnoreCase(titulo))
                .findFirst()
                .orElseGet(() -> {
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

                    Evento salvo = eventoRepository.save(evento);
                    log.info("Criado evento '{}' ({})", titulo, status);
                    return salvo;
                });
    }

    // Busca atividade pelo título dentro do evento; se não existir, valida RN02 e persiste
    private Atividade buscarOuCriarAtividade(Evento evento, AtividadeSeed seed) {
        return atividadeRepository.findByEventoIdOrderByInicioAsc(evento.getId()).stream()
                .filter(a -> a.getTitulo().equalsIgnoreCase(seed.titulo()))
                .findFirst()
                .orElseGet(() -> {
                    LocalDateTime inicio = LocalDateTime.of(seed.dia(), seed.horaInicio());
                    LocalDateTime fim = LocalDateTime.of(seed.dia(), seed.horaFim());

                    // RN02: fim > inicio e atividade dentro do período do evento
                    if (!fim.isAfter(inicio)
                            || seed.dia().isBefore(evento.getDataInicio())
                            || seed.dia().isAfter(evento.getDataFim())) {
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

                    Atividade salva = atividadeRepository.save(atividade);
                    log.info("Criada atividade '{}' no evento '{}'", seed.titulo(), evento.getTitulo());
                    return salva;
                });
    }

    // Cria inscrição de demonstração apenas se ainda não existir o par (usuario_id, atividade_id)
    private void garantirInscricao(Usuario usuario, Atividade atividade, boolean presente) {
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(usuario.getId(), atividade.getId())) {
            return;
        }
        Inscricao inscricao = new Inscricao(usuario, atividade);
        inscricao.setPresente(presente);
        inscricaoRepository.save(inscricao);
        log.info("Criada inscrição de demonstração para '{}' na atividade '{}' (presente={})",
                usuario.getEmail(), atividade.getTitulo(), presente);
    }

    // Dados de uma atividade de teste (record interno apenas para deixar a carga legível)
    private record AtividadeSeed(String titulo, TipoAtividade tipo, String ministrante, LocalDate dia,
                                 LocalTime horaInicio, LocalTime horaFim, int cargaHoraria, int vagas) {
    }
}
