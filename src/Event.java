import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Event {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private String nome;
    private String endereco;
    private EventCategory categoria;
    private LocalDateTime horario;
    private String descricao;
    private Set<String> participantesEmails = new LinkedHashSet<>(); // armazena e-mail

    public Event(int id, String nome, String endereco, EventCategory categoria, LocalDateTime horario, String descricao) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public EventCategory getCategoria() { return categoria; }
    public LocalDateTime getHorario() { return horario; }
    public String getDescricao() { return descricao; }
    public Set<String> getParticipantesEmails() { return participantesEmails; }

    public boolean isPassado(LocalDateTime agora) {
        return horario.isBefore(agora);
    }

    public boolean isEmAndamento(LocalDateTime agora) {
        // Considera "em andamento" se mesma hora exata (janela de 2h)
        LocalDateTime fimEstimado = horario.plusHours(2);
        return (horario.isBefore(agora) || horario.isEqual(agora)) && fimEstimado.isAfter(agora);
    }

    public String toHumanString() {
        return String.format("#%d • %s\nCategoria: %s\nQuando: %s\nEndereço: %s\nDescrição: %s\nParticipantes: %d",
                id, nome,
                categoria != null ? categoria.getDescricao() : "N/D",
                horario.format(FMT),
                endereco,
                descricao,
                participantesEmails.size());
    }

    // Serialização simples para arquivo texto
    public String serialize() {
        // campos separados por | ; participantes por , ; quebra de linha vira <br>
        String safeDesc = descricao.replace("\n", "<br>").replace("|", "/");
        String part = participantesEmails.stream().collect(Collectors.joining(","));
        return String.join("|",
                Integer.toString(id),
                escape(nome),
                escape(endereco),
                categoria != null ? categoria.name() : "NULO",
                horario.format(FMT),
                escape(safeDesc),
                escape(part)
        );
    }

    public static Event deserialize(String line) {
        try {
            String[] p = line.split("\\|", -1);
            int id = Integer.parseInt(p[0]);
            String nome = unescape(p[1]);
            String endereco = unescape(p[2]);
            EventCategory cat = EventCategory.valueOf(p[3]);
            LocalDateTime dt = LocalDateTime.parse(p[4], FMT);
            String desc = unescape(p[5]).replace("<br>", "\n");
            Event e = new Event(id, nome, endereco, cat, dt, desc);
            if (p.length > 6 && !p[6].isEmpty()) {
                for (String email : unescape(p[6]).split(",")) {
                    if (!email.trim().isEmpty()) e.participantesEmails.add(email.trim());
                }
            }
            return e;
        } catch (Exception ex) {
            System.out.println("Linha inválida em events.data: " + line);
            return null;
        }
    }

    private static String escape(String s) {
        return s.replace("|", "/").replace("\n", "<br>");
    }
    private static String unescape(String s) {
        return s.replace("<br>", "\n");
    }
}