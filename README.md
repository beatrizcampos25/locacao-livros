# Sistema de Locação de Livros

API REST em **Java 17 + Spring Boot 3**, com **JPA/Hibernate** e banco **H2** salvo em arquivo. Não tem interface gráfica: os testes são feitos pelo **Postman**.

---

## 1. Como rodar

**Requisito:** Java 17 ou mais novo (`java -version` no terminal).

**No Spring Tool Suite (STS):**
1. Vá em `File > Import > Maven > Existing Maven Projects` e clique em *Next*.
2. Em *Root Directory*, selecione a pasta `locacao-livros` e clique em *Finish*.
3. Espere baixar as dependências (barra de progresso no canto inferior direito). Na primeira vez pode levar alguns minutos.
4. Clique com o botão direito no projeto e escolha `Run As > Spring Boot App`. Outra opção é o painel **Boot Dashboard**: selecione `locacao-livros` e clique em ▶.
5. Quando aparecer `Started LocacaoLivrosApplication` no console, a API está no ar em **http://localhost:8080**.

> Se o projeto aparecer com um **X vermelho**, clique com o botão direito no projeto, vá em `Maven > Update Project` e confira se o JDK é 17 ou mais novo (`Properties > Java Build Path > Libraries`).

**Pelo terminal** (dispensa ter Maven instalado): `mvnw spring-boot:run` no Windows ou `./mvnw spring-boot:run` no Linux/Mac.

## 2. Como testar no Postman

1. No Postman, use `Import` e selecione o arquivo **`Locacao-de-Livros.postman_collection.json`**.
2. Execute as requisições **na ordem das pastas** (1 → 5).

**Como funciona o login (por id):**
1. `POST /auth/login` com o e-mail e a senha no **Body**:
   ```json
   { "email": "maria@email.com", "senha": "maria123" }
   ```
2. Se estiverem certos, a API devolve os dados do usuário, incluindo o **`id`**. Se estiverem errados, devolve **401**.
3. Nas próximas requisições, esse id vai **na URL**. **Nada é enviado pelo header.** São duas formas:
   - no caminho, para os dados do próprio usuário: `GET /usuarios/4`, `PUT /usuarios/4`, `GET /usuarios/4/historico`;
   - como parâmetro, nas outras ações: `POST /locacoes?usuarioId=3`, `GET /relatorios/inadimplencia?usuarioId=1`.

   A collection já vem preenchida: admin = `1`, operador = `2`, Maria = `3`, João = `4`.
4. Em cada requisição protegida, o controller chama `cadUsuario.autenticar(usuarioId)` para descobrir quem é o usuário e, quando precisa, `cadUsuario.exigirPerfil(...)` para conferir a permissão.

Sem `usuarioId`, ou com um id que não existe, a resposta é **401**. Com um id válido mas sem permissão, é **403**.

**O banco começa vazio**: nenhum usuário nem livro é criado automaticamente. Tudo é cadastrado pelo Postman.

- **O primeiro usuário cadastrado vira ADMIN automaticamente.** Todos os outros nascem CLIENTE.
- Depois, o ADMIN pode promover alguém a OPERADOR (ou ADMIN) em `PUT /usuarios/{id}/permissao`.
- Os livros e exemplares são cadastrados pelo ADMIN em `POST /livros`.

A pasta 1 da collection cadastra estes usuários, nesta ordem:

| Ordem | E-mail | Senha | Perfil |
|---|---|---|---|
| 1º | admin@biblioteca.com | admin123 | ADMIN (por ser o primeiro) |
| 2º | operador@biblioteca.com | operador123 | CLIENTE → promovido a OPERADOR |
| 3º | maria@email.com | maria123 | CLIENTE |
| 4º | joao@email.com | joao123 | CLIENTE |

A pasta 2 cadastra *Dom Casmurro* (3 exemplares), *O Hobbit* (1 exemplar, bom para testar a fila de reserva), *Código Limpo* (2 exemplares) e *1984*.

> Para **zerar o banco**, feche a aplicação e apague a pasta `dados/`.

## 3. Ver o banco (console do H2)

Acesse http://localhost:8080/h2-console e preencha:
- JDBC URL: `jdbc:h2:file:./dados/biblioteca`
- User: `sa`
- Senha: deixe vazio

**Para testar a multa** sem esperar 14 dias, rode no console um comando que coloca a data de devolução no passado:
```sql
UPDATE LOCACAO SET DATA_PREVISTA_DEVOLUCAO = DATE '2026-11-25' WHERE ID = 2;
```
Depois chame `Relatórios > Inadimplência` ou `Verificar prazos`. A multa aparece calculada (R$ 1,00 por dia de atraso).

---

## 4. Estrutura do projeto (camadas)

Segue o mesmo padrão de pacotes usado em aula (Model / Dal / BLL / UI):

```
Model/       Classes do domínio (Usuario, Livro, Exemplar, Locacao...), que viram tabelas (@Entity)
Dal/         DaoUsuario, DaoLivro...: acesso ao banco. São interfaces JpaRepository, e o
             Spring/Hibernate cria os métodos Create/Recover/Update/Delete (save, findById, delete, findAll)
BLL/         CadUsuario, CadLivro, CadLocacao...: regras de negócio
Controller/  Faz o papel da UI: recebe as requisições do Postman e chama a BLL
dto/         Dados de entrada/saída da API (records)
exception/   Erros personalizados, convertidos em JSON (404, 409, 400)
```

**Diferença para o projeto em memória:** lá o `DaoCliente` guardava os dados numa `ArrayList`. Aqui o `DaoCliente` virou uma interface JPA, e o Hibernate grava tudo no banco H2.

O caminho de uma requisição é **Postman → Controller → BLL (Cad...) → Dal (Dao...) → Banco (H2)**.

## 5. Para que serve cada arquivo

### Arquivos da raiz
| Arquivo | Para que serve |
|---|---|
| `pom.xml` | Configuração do Maven: diz qual versão do Spring Boot e do Java usar e quais bibliotecas baixar (Web, JPA/Hibernate, Validation, H2 e a criptografia de senha BCrypt). |
| `mvnw` / `mvnw.cmd` / `.mvn/` | Maven Wrapper: permitem rodar o projeto pelo terminal sem ter o Maven instalado (`mvnw.cmd` no Windows). O STS não precisa deles. |
| `.gitignore` | Lista o que **não** vai para o GitHub (pasta `target` compilada, pasta `dados` do banco, arquivos do STS/Eclipse). |
| `Locacao-de-Livros.postman_collection.json` | Collection do Postman com as 49 requisições de teste, já com o `usuarioId` preenchido na URL (nenhuma usa header). |
| `README.md` | Este guia. |
| `src/main/resources/application.properties` | Configurações: porta 8080, endereço do banco H2, console do H2 ligado, Hibernate criando as tabelas sozinho. |
| `LocacaoLivrosApplication.java` | Classe principal com o `main`. É ela que se roda para subir a API. Também liga as tarefas agendadas (`@EnableScheduling`). |

### Model/ (classes do domínio, que viram tabelas)
| Arquivo | Para que serve |
|---|---|
| `EntidadeBase.java` | Classe **abstrata** mãe de todas as entidades. Guarda o `id` (herança). |
| `Usuario.java` | Usuário do sistema: nome, e-mail, senha criptografada, telefone, perfil e endereço. |
| `Endereco.java` | Endereço do usuário (rua, número, cidade, estado, CEP). Fica dentro da tabela de usuário (composição). |
| `Perfil.java` | Enum com os perfis de acesso: `CLIENTE`, `OPERADOR` e `ADMIN`. |
| `Livro.java` | A obra: título, autor, editora, ano, ISBN, sinopse, capa, categoria e formato (físico/digital). |
| `Exemplar.java` | Cada cópia física do livro, com código único (`LIV1-001`) e status (`DISPONIVEL`, `ALUGADO`, `RESERVADO`). |
| `Locacao.java` | O empréstimo. Tem as regras de prazo, atraso, multa, renovação e devolução. |
| `Reserva.java` | Lugar na fila de espera de um livro. Guarda o exemplar separado quando chega a vez do usuário. |
| `Notificacao.java` | Alerta que aparece no painel do usuário (confirmação, prazo próximo, atraso, reserva disponível). |

### Dal/ (acesso ao banco)
| Arquivo | Para que serve |
|---|---|
| `DaoUsuario.java` | Salva, busca e lista usuários. Inclui busca por e-mail (usada no login). |
| `DaoLivro.java` | Salva e busca livros. Inclui busca por título e por categoria. |
| `DaoExemplar.java` | Busca exemplares de um livro, acha um disponível e conta por status. |
| `DaoLocacao.java` | Salva e busca locações, além das consultas JPQL dos relatórios (mais alugados, usuários ativos, inadimplência). |
| `DaoReserva.java` | Monta a fila de reservas de cada livro, em ordem de chegada. |
| `DaoNotificacao.java` | Lista as notificações de um usuário. |

### BLL/ (regras de negócio)
| Arquivo | Para que serve |
|---|---|
| `CadUsuario.java` | Cadastro (com senha criptografada, sem e-mail repetido e o 1º usuário virando ADMIN), login (confere a senha), `autenticar` (descobre quem é pelo `usuarioId`), `exigirPerfil` (**controle de permissões**), atualização de perfil e mudança de permissão. |
| `CadLivro.java` | Cadastro e edição de livros, criação de exemplares com código automático e busca no catálogo. |
| `CadLocacao.java` | Aluguel online (retirada ou envio) e presencial, renovação (bloqueada se houver fila), devolução, pagamento e verificação diária de prazos. |
| `CadReserva.java` | Entrar na fila, cancelar e liberar o exemplar devolvido para o próximo da fila. |
| `CadNotificacao.java` | Dispara os alertas usando todos os notificadores, lista e marca notificações como lidas. |
| `GerarRelatorio.java` | Monta os 4 relatórios gerenciais. |
| `Notificador.java` | **Interface** que define "enviar um alerta" (abstração). |
| `NotificadorPainel.java` | Implementação que grava o alerta no banco para aparecer no painel (polimorfismo). |
| `NotificadorEmailSimulado.java` | Implementação que simula o envio de e-mail mostrando a mensagem no console (polimorfismo). |

### Controller/ (endpoints chamados pelo Postman)
| Arquivo | Para que serve |
|---|---|
| `AuthController.java` | `/auth`: cadastro e login. |
| `UsuarioController.java` | `/usuarios`: meu perfil, editar perfil, histórico e, para o ADMIN, listar usuários e mudar permissões. |
| `LivroController.java` | `/livros`: catálogo, busca, exemplares e cadastro de livros. |
| `LocacaoController.java` | `/locacoes`: alugar, retirada presencial, renovar, devolver, pagar e listar locações ativas. |
| `ReservaController.java` | `/reservas`: entrar na fila, ver minhas reservas e cancelar. |
| `NotificacaoController.java` | `/notificacoes`: painel de alertas, marcar como lida e disparar a verificação de prazos. |
| `RelatorioController.java` | `/relatorios`: os relatórios gerenciais (só ADMIN). |

### dto/ (dados que entram e saem da API)
| Arquivo | Para que serve |
|---|---|
| `CadastroUsuarioRequest.java` | Dados do cadastro (nome, e-mail, senha, telefone), com validação. |
| `AtualizarPerfilRequest.java` | Dados para editar o perfil e o endereço. |
| `AlterarPermissaoRequest.java` | Novo perfil escolhido pelo ADMIN. |
| `LivroRequest.java` | Dados para cadastrar ou editar um livro e quantos exemplares criar. |
| `LivroResponse.java` | Resposta com o livro, o total de exemplares e quantos estão disponíveis. |
| `LocacaoRequest.java` | Pedido de locação online: qual livro e se é retirada ou envio. |
| `LocacaoPresencialRequest.java` | Retirada no balcão: qual livro e qual cliente (`clienteId`) vai levar. |
| `ReservaRequest.java` | Qual livro reservar. |
| `ReservaResponse.java` | Resposta com a reserva e a posição na fila. |
| `ItemRelatorio.java` | Uma linha de relatório: descrição e quantidade. |
| `LoginRequest.java` | E-mail e senha enviados no Body do login. |

### exception/ (erros personalizados)
| Arquivo | Para que serve |
|---|---|
| `RegraNegocioException.java` | Erro de regra quebrada (ex.: renovar com fila). Vira resposta 409. |
| `NaoEncontradoException.java` | Erro de item inexistente (ex.: livro 999). Vira resposta 404. |
| `NaoAutenticadoException.java` | Login errado, ou requisição sem `usuarioId` válido. Vira resposta 401. |
| `SemPermissaoException.java` | O perfil do usuário não pode fazer essa ação. Vira resposta 403. |
| `TratadorDeErros.java` | Converte os erros em JSON simples, como `{"erro": "mensagem"}`, incluindo os erros de validação (400). |

---

## 6. Onde está cada requisito

| RF | O que faz | Onde está |
|---|---|---|
| RF01 | Cadastro e login | `AuthController`, `CadUsuario.cadastrar`, `CadUsuario.login`, `CadUsuario.autenticar` |
| RF02 | Perfil, endereço e histórico | `UsuarioController` (`/usuarios/{id}`, `/usuarios/{id}/historico`) |
| RF03 | Permissões por perfil (CLIENTE / OPERADOR / ADMIN) | `Perfil` (enum), `CadUsuario.exigirPerfil` e as chamadas nos controllers |
| RF04 | Cadastro de livros | `Livro`, `CadLivro.cadastrar` |
| RF05 | Controle de exemplares (código `LIV1-001`, status) | `Exemplar`, `CadLivro.adicionarExemplares` |
| RF06 | Busca por título e por categoria | `DaoLivro.findByTituloContainingIgnoreCase` |
| RF07 | Locação online (retirada ou envio) e presencial | `CadLocacao.alugar` e `alugarPresencial` |
| RF08 | Fila de reservas | `Reserva`, `CadReserva.reservar` |
| RF09 | Renovação (bloqueada se houver fila) | `CadLocacao.renovar`, `Locacao.podeRenovar` |
| RF10 | Devolução com liberação para o próximo da fila | `CadLocacao.devolver`, `CadReserva.liberarExemplar` |
| RF11 | Valor da locação (R$ 5,00) e multa (R$ 1,00/dia) | `Locacao.calcularMulta` (constantes no topo da classe) |
| RF12 | Notificações no painel + e-mail simulado | `Notificador` (interface), `CadNotificacao`, `CadLocacao.verificarPrazos` |
| RF13 | Relatórios gerenciais | `GerarRelatorio`, consultas JPQL no `DaoLocacao` |

### Regras de negócio implementadas
- Só é possível alugar quando há exemplar `DISPONIVEL`. Se não houver, a API devolve 409 e orienta a reservar.
- Só é possível reservar quando **todos** os exemplares estão emprestados, e cada usuário entra uma única vez na fila do mesmo livro.
- Na devolução, se existe fila, o exemplar fica `RESERVADO` para o primeiro da fila, que recebe uma notificação. Se não existe, o exemplar volta a `DISPONIVEL`.
- A renovação acrescenta mais 14 dias e é limitada a 2 vezes. É negada se a locação estiver atrasada ou se houver alguém na fila.
- A locação por ENVIO exige endereço cadastrado.
- A retirada presencial é registrada pelo OPERADOR ou ADMIN em `POST /locacoes/presencial`, informando o `clienteId` de quem vai levar o livro.
- A verificação de prazos roda sozinha **todo dia às 8h** (`@Scheduled`), e o ADMIN pode dispará-la na hora para demonstrar.

---

## 7. Conceitos de POO aplicados (para explicar ao professor)

| Conceito | Onde aparece |
|---|---|
| **Encapsulamento** | Todos os atributos são `private`. O status de um exemplar só muda por métodos com significado (`alugar()`, `liberar()`, `separarParaReserva()`), nunca por um `setStatus` solto. A senha nunca sai na resposta (`@JsonIgnore`). |
| **Herança** | `EntidadeBase` (com o `id`) é a classe mãe de `Usuario`, `Livro`, `Exemplar`, `Locacao`, `Reserva` e `Notificacao`. As exceções herdam de `RuntimeException`. |
| **Abstração** | `EntidadeBase` é `abstract`. A interface `Notificador` define *o que* fazer (enviar alerta) sem dizer *como*. Os Dao também são interfaces (veja abaixo). |
| **Polimorfismo** | `NotificadorPainel` e `NotificadorEmailSimulado` implementam `Notificador`. O `CadNotificacao` chama `enviar()` em uma lista de notificadores, e cada um se comporta de um jeito. |
| **Associação** | `Exemplar` → `Livro`, `Locacao` → `Usuario` e `Exemplar`, `Reserva` → `Usuario` e `Livro` (`@ManyToOne`). |
| **Composição** | `Endereco` faz parte de `Usuario` (`@Embeddable`) e não existe sozinho. |
| **Responsabilidade única** | Cada camada tem uma função só: o controller recebe, a BLL decide e a DAL acessa o banco. |
| **Baixo acoplamento / injeção de dependência** | As classes recebem suas dependências pelo construtor, e o Spring cria e entrega os objetos. |

### Onde o projeto usa `interface` do Java

Uma `interface` diz **o que** uma classe deve fazer, sem dizer **como**. O projeto usa interfaces em dois lugares.

**1. Dal: os Dao (obrigatório para o JPA/Hibernate)**

| Interface | Arquivo |
|---|---|
| `DaoUsuario` | `Dal/DaoUsuario.java` |
| `DaoLivro` | `Dal/DaoLivro.java` |
| `DaoExemplar` | `Dal/DaoExemplar.java` |
| `DaoLocacao` | `Dal/DaoLocacao.java` |
| `DaoReserva` | `Dal/DaoReserva.java` |
| `DaoNotificacao` | `Dal/DaoNotificacao.java` |

```java
public interface DaoLivro extends JpaRepository<Livro, Long> {
    List<Livro> findByTituloContainingIgnoreCase(String titulo);
}
```

Ninguém escreve a classe que implementa essas interfaces: o Spring Data JPA cria a implementação sozinho. A interface herda de `JpaRepository` os métodos `save`, `findById`, `findAll` e `delete` (o Create/Recover/Update/Delete do projeto em memória). Os métodos extras, como `findByTituloContainingIgnoreCase`, viram consultas SQL a partir do **nome** do método.

**2. BLL: o `Notificador` (abstração e polimorfismo)**

| Arquivo | Papel |
|---|---|
| `BLL/Notificador.java` | A **interface**: define o método `enviar(usuario, tipo, mensagem)`. |
| `BLL/NotificadorPainel.java` | **Implementa** a interface gravando o alerta no banco (aparece em `GET /notificacoes`). |
| `BLL/NotificadorEmailSimulado.java` | **Implementa** a interface mostrando um "e-mail" no console. |
| `BLL/CadNotificacao.java` | **Usa** a interface: recebe uma lista de `Notificador` e chama `enviar()` em cada um. |

```java
public interface Notificador {
    void enviar(Usuario usuario, Notificacao.Tipo tipo, String mensagem);
}

public class NotificadorPainel implements Notificador { ... }        // grava no banco
public class NotificadorEmailSimulado implements Notificador { ... } // mostra no console

// CadNotificacao: a MESMA chamada, comportamentos diferentes (polimorfismo)
for (Notificador notificador : notificadores) {
    notificador.enviar(usuario, tipo, mensagem);
}
```

O `CadNotificacao` não sabe quais classes existem: só conhece a interface. Para mandar alertas por SMS, bastaria criar uma classe `NotificadorSms implements Notificador`, sem mudar nenhuma outra linha.

## 8. Lista de endpoints

Nas rotas com `?usuarioId=`, o número é o id de quem está fazendo a ação (ex.: `?usuarioId=1` é o admin).

| Método | Caminho | Quem pode |
|---|---|---|
| POST | `/auth/cadastro` | público |
| POST | `/auth/login` | público (e-mail e senha no Body) |
| GET / PUT | `/usuarios/{id}` | o próprio usuário (perfil e endereço) |
| GET | `/usuarios/{id}/historico` | o próprio usuário |
| GET | `/usuarios?usuarioId=` | ADMIN |
| PUT | `/usuarios/{id}/permissao?usuarioId=` | ADMIN |
| GET | `/livros?titulo=&categoria=` | público |
| GET | `/livros/{id}` e `/livros/{id}/exemplares` | público |
| POST / PUT | `/livros?usuarioId=`, `/livros/{id}?usuarioId=` | ADMIN |
| POST | `/livros/{id}/exemplares?quantidade=&usuarioId=` | ADMIN |
| POST | `/locacoes?usuarioId=` | logado (retirada ou envio) |
| POST | `/locacoes/presencial?usuarioId=` | OPERADOR / ADMIN (Body com `livroId` e `clienteId`) |
| GET | `/locacoes/ativas?usuarioId=` | OPERADOR / ADMIN |
| PUT | `/locacoes/{id}/renovacao?usuarioId=` | dono da locação |
| PUT | `/locacoes/{id}/devolucao?usuarioId=` | OPERADOR / ADMIN |
| PUT | `/locacoes/{id}/pagamento?usuarioId=` | OPERADOR / ADMIN |
| POST / GET | `/reservas?usuarioId=` | logado |
| DELETE | `/reservas/{id}?usuarioId=` | dono da reserva |
| GET | `/notificacoes?usuarioId=` | logado |
| PUT | `/notificacoes/{id}/lida?usuarioId=` | logado |
| POST | `/notificacoes/verificar-prazos?usuarioId=` | ADMIN |
| GET | `/relatorios/...?usuarioId=` (mais-alugados, usuarios-ativos, inadimplencia, movimentacao) | ADMIN |
