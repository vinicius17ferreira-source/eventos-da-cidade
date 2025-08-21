import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class EventManager {
    private static final String DATA_FILE = "events.data";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final List<Event> eventos = new ArrayList<>();
    private int nextId = 1;

    public EventManager() {
        carregar();
        // ajusta nextId
        for (Event e : eventos) {
            nextId = Math.max(nextId, e.getId() + 1);
        }
    }

    public List<Event> getEventos() { return eventos; }

    public Event criarEvento(String nome, String endereco, EventCategory categoria, LocalDateTime horario, String descricao) {
        Event e = new Event(nextId++, nome, endereco, categoria, horario, descricao);
        eventos.add(e);
        salvar();
        return e;
    }

    public Optional<Event> buscarPorId(int id) {
        return eventos.stream().filter(e -> e.getId() == id).findFirst();
    }

    public List<Event> ordenadosPorHorario() {
        return eventos.stream()
                .sorted(Comparator.comparing(Event::getHorario))
                .collect(Collectors.toList());
    }

    public List<Event> emAndamento(LocalDateTime agora) {
        return eventos.stream().filter(e -> e.isEmAndamento(agora))
                .sorted(Comparator.comparing(Event::getHorario)).collect(Collectors.toList());
    }

    public List<Event> passados(LocalDateTime agora) {
        return eventos.stream().filter(e -> e.isPassado(agora))
                .sorted(Comparator.comparing(Event::getHorario)).collect(Collectors.toList());
    }

    public boolean participar(Event e, User u) {
        boolean added = e.getParticipantesEmails().add(u.getEmail());
        if (added) salvar();
        return added;
    }

    public boolean cancelar(Event e, User u) {
        boolean removed = e.getParticipantesEmails().remove(u.getEmail());
        if (removed) salvar();
        return removed;
    }

    public List<Event> doUsuario(User u) {
        return eventos.stream().filter(ev -> ev.getParticipantesEmails().contains(u.getEmail()))
                .sorted(Comparator.comparing(Event::getHorario)).collect(Collectors.toList());
    }

    public void salvar() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Event e : eventos) {
                bw.write(e.serialize());
                bw.newLine();
            }
        } catch (Exception ex) {
            System.out.println("Erro ao salvar: " + ex.getMessage());
        }
    }

    public void carregar() {
        eventos.clear();
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Event e = Event.deserialize(line);
                if (e != null) eventos.add(e);
            }
        } catch (Exception ex) {
            System.out.println("Erro ao carregar: " + ex.getMessage());
        }
    }

    // Utilitário de input seguro
    public static LocalDateTime lerDataHora(Scanner sc) {
        while (true) {
            try {
                String s = sc.nextLine().trim();
                return LocalDateTime.parse(s, FMT);
            } catch (Exception ex) {
                System.out.print("Formato inválido. Use dd/MM/yyyy HH:mm. Tente novamente: ");
            }
        }
    }
}