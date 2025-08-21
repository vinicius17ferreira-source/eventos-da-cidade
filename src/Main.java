import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Eventos da Cidade ===");

        // Cadastro de usuário (fictício permitido)
        System.out.print("Informe seu nome: ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) nome = "Usuário Exemplo";
        System.out.print("Informe seu e-mail: ");
        String email = sc.nextLine().trim();
        if (email.isEmpty()) email = "exemplo@teste.com";
        System.out.print("Informe seu telefone: ");
        String tel = sc.nextLine().trim();
        if (tel.isEmpty()) tel = "(00) 00000-0000";

        User usuario = new User(nome, email, tel);
        System.out.println("Bem-vindo, " + usuario.getNome() + "!");
        EventManager manager = new EventManager();

        while (true) {
            System.out.println("\n--- Menu ---");
            System.out.println("1) Cadastrar evento");
            System.out.println("2) Listar todos os eventos (ordenados por data/hora)");
            System.out.println("3) Ver eventos em andamento agora");
            System.out.println("4) Ver eventos que já ocorreram");
            System.out.println("5) Participar de um evento");
            System.out.println("6) Cancelar participação");
            System.out.println("7) Meus eventos confirmados");
            System.out.println("8) Salvar e sair");
            System.out.print("Escolha: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1":
                    cadastrarEvento(sc, manager);
                    break;
                case "2":
                    listarOrdenados(manager);
                    break;
                case "3":
                    listarEmAndamento(manager);
                    break;
                case "4":
                    listarPassados(manager);
                    break;
                case "5":
                    participar(sc, manager, usuario);
                    break;
                case "6":
                    cancelar(sc, manager, usuario);
                    break;
                case "7":
                    meusEventos(manager, usuario);
                    break;
                case "8":
                    manager.salvar();
                    System.out.println("Dados salvos em events.data. Até logo!");
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    private static void cadastrarEvento(Scanner sc, EventManager manager) {
        System.out.println("\n== Novo Evento ==");
        System.out.print("Nome: ");
        String nome = sc.nextLine();
        System.out.print("Endereço: ");
        String end = sc.nextLine();

        System.out.println("Categorias: ");
        System.out.println("1) " + EventCategory.FESTA_ANIVERSARIO.getDescricao());
        System.out.println("2) " + EventCategory.SHOW.getDescricao());
        System.out.print("Escolha (1-2): ");
        String c = sc.nextLine().trim();
        EventCategory cat = "2".equals(c) ? EventCategory.SHOW : EventCategory.FESTA_ANIVERSARIO;

        System.out.print("Data e hora (dd/MM/yyyy HH:mm): ");
        var dt = EventManager.lerDataHora(sc);

        System.out.print("Descrição: ");
        String desc = sc.nextLine();

        Event e = manager.criarEvento(nome, end, cat, dt, desc);
        System.out.println("Evento criado com ID #" + e.getId());
    }

    private static void listarOrdenados(EventManager manager) {
        System.out.println("\n== Eventos (por data/hora) ==");
        List<Event> list = manager.ordenadosPorHorario();
        if (list.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        LocalDateTime agora = LocalDateTime.now();
        for (Event e : list) {
            String status = e.isEmAndamento(agora) ? " (EM ANDAMENTO)" : (e.isPassado(agora) ? " (JÁ OCORREU)" : " (PRÓXIMO)");
            System.out.println(e.toHumanString());
            System.out.println("Status: " + status);
            System.out.println("----------------------------");
        }
    }

    private static void listarEmAndamento(EventManager manager) {
        System.out.println("\n== Em andamento agora ==");
        var lista = manager.emAndamento(LocalDateTime.now());
        if (lista.isEmpty()) {
            System.out.println("Nenhum evento em andamento.");
        } else {
            for (Event e : lista) {
                System.out.println(e.toHumanString());
                System.out.println("----------------------------");
            }
        }
    }

    private static void listarPassados(EventManager manager) {
        System.out.println("\n== Já ocorreram ==");
        var lista = manager.passados(LocalDateTime.now());
        if (lista.isEmpty()) {
            System.out.println("Nenhum evento passado.");
        } else {
            for (Event e : lista) {
                System.out.println(e.toHumanString());
                System.out.println("----------------------------");
            }
        }
    }

    private static void participar(Scanner sc, EventManager manager, User u) {
        System.out.print("Informe o ID do evento: ");
        String s = sc.nextLine().trim();
        try {
            int id = Integer.parseInt(s);
            Optional<Event> opt = manager.buscarPorId(id);
            if (opt.isPresent()) {
                boolean ok = manager.participar(opt.get(), u);
                System.out.println(ok ? "Participação confirmada." : "Você já estava participando.");
            } else {
                System.out.println("Evento não encontrado.");
            }
        } catch (NumberFormatException ex) {
            System.out.println("ID inválido.");
        }
    }

    private static void cancelar(Scanner sc, EventManager manager, User u) {
        System.out.print("Informe o ID do evento: ");
        String s = sc.nextLine().trim();
        try {
            int id = Integer.parseInt(s);
            Optional<Event> opt = manager.buscarPorId(id);
            if (opt.isPresent()) {
                boolean ok = manager.cancelar(opt.get(), u);
                System.out.println(ok ? "Participação cancelada." : "Você não estava participando.");
            } else {
                System.out.println("Evento não encontrado.");
            }
        } catch (NumberFormatException ex) {
            System.out.println("ID inválido.");
        }
    }

    private static void meusEventos(EventManager manager, User u) {
        System.out.println("\n== Meus eventos ==");
        var lista = manager.doUsuario(u);
        if (lista.isEmpty()) {
            System.out.println("Você não confirmou presença em nenhum evento.");
        } else {
            for (Event e : lista) {
                System.out.println(e.toHumanString());
                System.out.println("----------------------------");
            }
        }
    }
}