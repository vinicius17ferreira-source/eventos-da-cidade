
# Eventos da Cidade (Console, Java)

Sistema de cadastro e notificação de eventos, em console, orientado a objetos.

## Requisitos atendidos
- Paradigma OO e console
- Categorias fixas: Festas de aniversário da cidade, Shows
- Usuário (mín. 3 atributos): nome, e-mail, telefone
- Eventos com: nome, endereço, categoria, horário, descrição
- Participar/cancelar participação; listar por data/hora; indicar em andamento/já ocorreu
- Persistência em arquivo **`events.data`** (carrega no início e salva nas alterações)
- Formato de data/hora: **dd/MM/yyyy HH:mm**

## Como compilar e executar
No diretório `src`:

```bash
javac *.java
java Main
```

O arquivo `events.data` será criado/atualizado no mesmo diretório de execução.

## Diagrama de classes (Mermaid)
```mermaid
classDiagram
    class User {
        -String nome
        -String email
        -String telefone
        +User(nome, email, telefone)
        +getNome()
        +getEmail()
        +getTelefone()
    }

    class EventCategory {
        <<enum>>
        FESTA_ANIVERSARIO
        SHOW
        +getDescricao()
        +fromString(text)
    }

    class Event {
        -int id
        -String nome
        -String endereco
        -EventCategory categoria
        -LocalDateTime horario
        -String descricao
        -Set<String> participantesEmails
        +isPassado(agora)
        +isEmAndamento(agora)
        +serialize()
        +deserialize(line)$
        +toHumanString()
    }

    class EventManager {
        -List<Event> eventos
        -int nextId
        +criarEvento(...)
        +buscarPorId(id)
        +ordenadosPorHorario()
        +emAndamento(agora)
        +passados(agora)
        +participar(event, user)
        +cancelar(event, user)
        +doUsuario(user)
        +salvar()
        +carregar()
        +lerDataHora(sc)$
    }

    EventManager "1" o-- "*" Event
    Event "*" --> "1" EventCategory
    Event "*" --> "0..*" User : participantes (emails)
```

## Observações
- O critério de "em andamento" considera uma janela de 2 horas após o horário de início do evento (ajuste em `Event.isEmAndamento`). 
- O arquivo `events.data` usa `|` como separador de campos e vírgula para os e-mails dos participantes.
- Para simplificar, a presença é controlada por e-mail do usuário.
