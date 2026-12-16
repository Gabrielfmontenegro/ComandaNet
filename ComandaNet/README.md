# ComandaNet

Sistema web acadêmico para controle de produtos e emissão de comandas de restaurante, desenvolvido com Java 17, Spring Boot e interface HTML/CSS/JavaScript.

## Funcionalidades

- Tela de login antes de acessar o sistema.
- Perfil **ADM**: pode consultar e cadastrar produtos, emitir comandas e renomear, editar ou fechar comandas abertas.
- Perfil **UC** (usuário comum): pode consultar produtos e emitir/consultar comandas, mas não pode alterar produtos nem editar/fechar comandas existentes.
- Comandas com nome personalizado (ex.: Mesa 04 ou nome do cliente).
- Edição do nome e dos produtos de comandas abertas (ADM).
- Fechamento de comandas, com bloqueio de novas edições após o fechamento (ADM).
- Validação e ajuste do estoque ao emitir ou editar uma comanda.
- Cálculo automático dos subtotais e total da comanda.
- Sessão de login e botão para sair.

## Contas iniciais para teste

| Perfil | Usuário | Senha |
|---|---|---|
| Administrador (ADM) | `admin` | `Admin@12345` |
| Usuário comum (UC) | `usuario` | `Usuario@12345` |

**Importante:** essas são credenciais iniciais de demonstração. Altere-as antes de utilizar o sistema em um ambiente real.

## Como executar no IntelliJ IDEA

1. Extraia o arquivo ZIP.
2. Abra a pasta `comanda-net` no IntelliJ IDEA como projeto Maven.
3. Configure o projeto para usar o JDK 17 (ou superior compatível).
4. Aguarde o Maven baixar as dependências.
5. Execute a classe `com.example.demo.DemoApplication`.
6. Acesse [http://localhost:8080](http://localhost:8080) no navegador.

Também é possível executar no terminal, na pasta do projeto:

- Windows: `mvnw.cmd spring-boot:run`
- Linux/macOS: `./mvnw spring-boot:run`

## Observações

- Os produtos e comandas ficam em repositórios em memória e são apagados quando a aplicação é encerrada.
- As comandas são registros internos do restaurante; o sistema não emite documento fiscal autorizado pela SEFAZ.
- O controle de permissões é validado no backend, além de ocultar as funções administrativas na interface.

  # ComandaNet — Histórias de Usuário e Endpoints HTTP

> Documento conferido com os controllers e o `SecurityConfig.java` enviados no arquivo `codigo-java.zip`.

## HU1 — Autenticação e controle de acesso

### Realizar login
`POST /auth/login`

### Registrar usuário comum
`POST /auth/registrar`

### Consultar usuário autenticado
`GET /auth/me`

### Realizar logout
`POST /auth/logout`

**Autorização:**
- `POST /auth/login`: público.
- `POST /auth/registrar`: público.
- `GET /auth/me`: exige autenticação.
- `POST /auth/logout`: exige autenticação.

**Observação:** o logout retorna HTTP 204, mas não revoga o JWT no servidor. A remoção do token também é realizada no frontend.

## HU2 — Consultar produtos

### Listar produtos
`GET /produtos`

### Consultar produto por ID
`GET /produtos/{id}`

**Autorização:** ADM e UC autenticados.

## HU3 — Gerenciar produtos

### Cadastrar produto
`POST /produtos`

### Atualizar produto
`PUT /produtos/{id}`

### Excluir produto
`DELETE /produtos/{id}`

**Autorização:** somente ADM.

## HU4 — Emitir e consultar comandas

### Emitir comanda
`POST /comandas`

### Listar comandas
`GET /comandas`

### Consultar comanda por ID
`GET /comandas/{id}`

**Autorização:** ADM e UC autenticados.

## HU5 — Gerenciar comandas abertas

### Atualizar comanda
`PUT /comandas/{id}`

### Renomear comanda
`PATCH /comandas/{id}/nome`

**Autorização:** somente ADM.

**Regras identificadas no serviço:**
- A comanda precisa estar aberta para ser editada.
- O nome é obrigatório e tem limite de 80 caracteres.
- A edição recalcula os subtotais e o total.
- O estoque é ajustado considerando os produtos anteriores e os novos.

## HU6 — Fechar comandas

### Fechar comanda
`POST /comandas/{id}/fechar`

**Autorização:** somente ADM.

**Regra identificada no serviço:** uma comanda fechada não pode ser editada ou renomeada.

---

## Matriz de autorização

| Operação | ADM | UC |
|---|---|---|
| Consultar produtos | Sim | Sim |
| Cadastrar produtos | Sim | Não |
| Atualizar produtos | Sim | Não |
| Excluir produtos | Sim | Não |
| Emitir comandas | Sim | Sim |
| Consultar comandas | Sim | Sim |
| Atualizar comandas | Sim | Não |
| Renomear comandas | Sim | Não |
| Fechar comandas | Sim | Não |

## Observações técnicas da conferência

1. O perfil `ADM` é convertido para `ROLE_ADMIN` e o perfil `UC` para `ROLE_USER` em `UsuarioSistema.java`.
2. O `SecurityConfig.java` utiliza `hasRole("ADMIN")` para restringir operações administrativas.
3. Requisições sem autenticação ou com autenticação inválida recebem HTTP 401.
4. Requisições autenticadas sem autorização recebem HTTP 403.
5. O cadastro público de usuários comuns está implementado em `POST /auth/registrar`.
6. O controller de usuários também possui `GET /usuarios` e `POST /usuarios`, ambos restritos ao ADM.
7. O `SecurityConfig.java` permite `PATCH /produtos/**` para ADM, mas não foi encontrado método `@PatchMapping` no `ProdutoController.java`.
8. O `SecurityConfig.java` permite `DELETE /comandas/**` para ADM, mas não foi encontrado método `@DeleteMapping` no `ComandaController.java`.
9. Não foi encontrado endpoint de exclusão de comandas no controller.

**Importante:** os itens 7 e 8 são permissões configuradas na segurança, mas não representam endpoints implementados nos controllers enviados.
