# Protocolo de Comunicação — GesKitInfo

## Objetivo
Definir o protocolo para:
- **F1. Registar utilizador**
- **F2. Log in/out**
- **F3. Emprestar equipamento(s)**
  - Registo de pedido
  - Levantamento do pedido

---

## 1. Visão geral

### 1.1 Atores
| Ator | Sigla | Papel |
|---|---|---|
| Utilizador | `U` | Cliente/app que se regista, autentica e solicita empréstimos |
| Sistema | `S` | API + base de dados (valida, persiste, controla estados) |
| Funcionário | `F` | Confirma identidade e executa o levantamento |

### 1.2 Formato de mensagens
- Pedido: `TIPO_REQ(campo1, campo2, ...)`
- Sucesso: `TIPO_OK(campos...)`
- Erro: `TIPO_ERR(codigo, motivo)`

### 1.3 Premissas e regras gerais
- Canal: pedido-resposta confiável (ex.: HTTPS).
- Dados sensíveis (senha, token) não são registados em claro.
- Operações protegidas exigem token/sessão válida.
- Códigos de erro comuns: `E_VALIDACAO`, `E_AUTH`, `E_PERMISSAO`, `E_DUPLICADO`, `E_INDISPONIVEL`, `E_ESTADO_INVALIDO`, `E_NAO_ENCONTRADO`, `E_SERVIDOR`.

---

## 2. F1 — Registar utilizador

### 2.1 Diagrama espaço-tempo (sequência)
```mermaid
sequenceDiagram
    autonumber
    participant U as U: Utilizador
    participant S as S: Sistema
    U->>S: REGISTAR_REQ(nome, email, senha)
    S->>S: Validar campos + verificar duplicado(email)
    alt dados válidos e email livre
        S->>S: Criar utilizador (hash da senha), estado=Ativo
        S-->>U: REGISTAR_OK(userId)
    else inválido ou duplicado
        S-->>U: REGISTAR_ERR(codigo, motivo)
    end
```

### 2.2 Regras (complemento textual)
- **Pré-condições:** email único; senha cumpre política; campos obrigatórios preenchidos.
- **Pós-condição (sucesso):** utilizador persistido com `userId` único; senha armazenada como hash; nenhuma sessão é criada automaticamente.
- **Validações:** formato de email, tamanho mínimo da senha, campos não vazios.
- **Idempotência:** repetir `REGISTAR_REQ` com o mesmo email não cria segundo registo; retorna `E_DUPLICADO`.
- **Erros típicos:** `E_VALIDACAO` (dados inválidos), `E_DUPLICADO` (email já registado).

---

## 3. F2 — Log in/out

### 3.1 Diagrama espaço-tempo (sequência)
```mermaid
sequenceDiagram
    autonumber
    participant U as U: Utilizador
    participant S as S: Sistema

    U->>S: LOGIN_REQ(email, senha)
    S->>S: Autenticar credenciais
    alt credenciais válidas
        S->>S: Criar sessão/token (com expiração)
        S-->>U: LOGIN_OK(token, expiraEm)
    else credenciais inválidas
        S-->>U: LOGIN_ERR(E_AUTH, "credenciais inválidas")
    end

    U->>S: LOGOUT_REQ(token)
    S->>S: Invalidar sessão/token
    alt token válido
        S-->>U: LOGOUT_OK()
    else token inválido ou expirado
        S-->>U: LOGOUT_ERR(E_AUTH, "sessão inválida")
    end
```

### 3.2 Máquina de estados finitos (sessão)
```mermaid
stateDiagram-v2
    [*] --> SemSessao
    SemSessao --> Autenticado: LOGIN_OK / emitir token
    SemSessao --> SemSessao: LOGIN_ERR
    Autenticado --> SemSessao: LOGOUT_OK / invalidar token
    Autenticado --> SemSessao: timeout ou expiração
    Autenticado --> Autenticado: pedido com token válido
    Autenticado --> SemSessao: LOGOUT_ERR (token já inválido)
```

### 3.3 Regras (complemento textual)
- **Pré-condição (login):** utilizador existe e está no estado `Ativo`.
- **Pós-condição (login):** sessão/token criado com tempo de expiração (`expiraEm`).
- **Pós-condição (logout):** token invalidado; pedidos subsequentes com o mesmo token retornam `E_AUTH`.
- **Idempotência:** `LOGOUT_REQ` sobre sessão já inválida pode retornar `E_AUTH` (ou `LOGOUT_OK`, conforme política); no cliente, o efeito é o mesmo: sem sessão.
- **Segurança:** limitar tentativas de login; não revelar se o email existe na mensagem de erro.

---

## 4. F3 — Emprestar equipamento(s)

### 4.1 Registo de pedido (sequência)
```mermaid
sequenceDiagram
    autonumber
    participant U as U: Utilizador
    participant S as S: Sistema
    U->>S: PEDIDO_EMP_REQ(token, listaEquipamentos, dataPrevista)
    S->>S: Validar token/sessão
    S->>S: Validar pedido (lista não vazia, itens existem)
    S->>S: Verificar disponibilidade dos itens
    alt sessão válida e itens disponíveis
        S->>S: Criar Pedido(estado=Pendente) + reservar itens (atómico)
        S-->>U: PEDIDO_EMP_OK(pedidoId, estado=Pendente)
    else falha
        S-->>U: PEDIDO_EMP_ERR(codigo, motivo)
    end
```

### 4.2 Levantamento do pedido (sequência)
```mermaid
sequenceDiagram
    autonumber
    participant U as U: Utilizador
    participant F as F: Funcionário
    participant S as S: Sistema
    U->>F: Apresenta pedidoId e identificação
    F->>S: LEVANTAR_REQ(tokenF, pedidoId, userId)
    S->>S: Validar permissão(F) + sessão
    S->>S: Validar pedido (estado=Pendente, dono=userId, reserva válida)
    alt pedido válido
        S->>S: Atualizar Pedido=Levantado; itens=Emprestado
        S->>S: Registar dataHoraLevantamento, responsavel, prazoDevolucao
        S-->>F: LEVANTAR_OK(pedidoId, estado=Levantado)
        F-->>U: Entrega equipamento(s)
    else inválido
        S-->>F: LEVANTAR_ERR(codigo, motivo)
    end
```

### 4.3 Máquina de estados finitos (Pedido)
```mermaid
stateDiagram-v2
    [*] --> Pendente: PEDIDO_EMP_OK
    Pendente --> Levantado: LEVANTAR_OK
    Pendente --> Cancelado: CANCELAR_OK / timeout da reserva
    Pendente --> Rejeitado: validação administrativa falha
    Levantado --> Devolvido: DEVOLVER_OK (fora do escopo detalhado)
    Cancelado --> [*]
    Rejeitado --> [*]
    Devolvido --> [*]
```

### 4.4 Máquina de estados finitos (Equipamento / item)
```mermaid
stateDiagram-v2
    [*] --> Disponivel
    Disponivel --> Reservado: incluído em pedido pendente
    Reservado --> Emprestado: LEVANTAR_OK
    Reservado --> Disponivel: cancelado / rejeitado / expirado
    Emprestado --> Disponivel: devolução confirmada
```

### 4.5 Regras (complemento textual)
- **Pré-condições (registo de pedido):** utilizador autenticado; `listaEquipamentos` não vazia; cada item existe; data prevista válida.
- **Atomicidade:** criação do pedido e reserva dos itens são atómicas (tudo-ou-nada), evitando dupla reserva.
- **Concorrência:** verificação de disponibilidade com transação/bloqueio otimista; em conflito retorna `E_INDISPONIVEL`.
- **Pré-condições (levantamento):** executado por funcionário autorizado (`tokenF`); pedido em `Pendente`; itens reservados para esse pedido; `userId` corresponde ao dono do pedido.
- **Pós-condições (levantamento):** pedido passa a `Levantado`; itens passam a `Emprestado`; registados responsável, data/hora e prazo de devolução.
- **Erros típicos:**
  - `E_AUTH` / `E_PERMISSAO`: token inválido ou sem permissão.
  - `E_INDISPONIVEL`: item indisponível no momento da reserva.
  - `E_ESTADO_INVALIDO`: pedido não está em `Pendente` no levantamento.
  - `E_NAO_ENCONTRADO`: pedido/item/utilizador inexistente.

---

## 5. Resumo das mensagens

| Funcionalidade | Mensagens principais |
|---|---|
| F1. Registo | `REGISTAR_REQ`, `REGISTAR_OK`, `REGISTAR_ERR` |
| F2. Login | `LOGIN_REQ`, `LOGIN_OK`, `LOGIN_ERR` |
| F2. Logout | `LOGOUT_REQ`, `LOGOUT_OK`, `LOGOUT_ERR` |
| F3. Pedido | `PEDIDO_EMP_REQ`, `PEDIDO_EMP_OK`, `PEDIDO_EMP_ERR` |
| F3. Levantamento | `LEVANTAR_REQ`, `LEVANTAR_OK`, `LEVANTAR_ERR` |

---

## 6. Observações para implementação
- O diagrama espaço-tempo modela a troca de mensagens; as MEF modelam os estados válidos de sessão, pedido e equipamento.
- Regras de atomicidade, concorrência, segurança e idempotência são complementadas textualmente por não serem totalmente expressáveis no diagrama.
- Para apresentação, os diagramas Mermaid podem ser renderizados no VS Code, GitHub, Marp ou Mermaid Live Editor.
