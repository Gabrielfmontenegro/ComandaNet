# Segurança da API ComandaNet

## 1. Perfis do sistema

O ComandaNet possui dois perfis de usuários:

- **ADM (Administrador):** possui permissões administrativas para gerenciar usuários, cadastrar, atualizar e excluir produtos e administrar comandas.
- **UC (Usuário Comum):** pode acessar as funcionalidades destinadas aos usuários autenticados, como consultar produtos e criar comandas. Não possui permissões administrativas.

No Spring Security, esses perfis são convertidos nas autoridades `ROLE_ADMIN` e `ROLE_USER`, respectivamente.

## 2. Regras de autorização por endpoint

| Método HTTP | Endpoint | ADM | UC | Regra de acesso |
|---|---|---|---|---|
| POST | `/auth/login` | Sim | Sim | Público |
| POST | `/auth/registrar` | Não se aplica | Sim | Público; cadastro cria UC |
| GET | `/auth/me` | Sim | Sim | Autenticado |
| Outros | `/auth/**` | Sim | Sim | Autenticado |
| Todos | `/usuarios/**` | Sim | Não | Apenas ADM |
| GET | `/produtos` | Sim | Sim | Autenticado |
| GET | `/produtos/{id}` | Sim | Sim | Autenticado |
| POST | `/produtos/**` | Sim | Não | Apenas ADM |
| PUT | `/produtos/**` | Sim | Não | Apenas ADM |
| PATCH | `/produtos/**` | Sim | Não | Apenas ADM |
| DELETE | `/produtos/**` | Sim | Não | Apenas ADM |
| POST | `/comandas` | Sim | Sim | Autenticado |
| PUT | `/comandas/**` | Sim | Não | Apenas ADM |
| PATCH | `/comandas/**` | Sim | Não | Apenas ADM |
| DELETE | `/comandas/**` | Sim | Não | Apenas ADM |
| POST | `/comandas/*/fechar` | Sim | Não | Apenas ADM |

As rotas que não possuem uma regra específica exigem autenticação, conforme a regra geral `anyRequest().authenticated()`.

## 3. Autenticação com JWT

A API utiliza Spring Security com autenticação stateless baseada em tokens JWT.

O fluxo de autenticação funciona da seguinte forma:

1. O usuário envia username e senha para `POST /auth/login`.
2. O sistema valida as credenciais por meio do `AuthenticationManager`.
3. Após a autenticação, a API gera um token JWT.
4. O cliente utiliza o token nas próximas requisições por meio do cabeçalho:

`Authorization: Bearer <token>`

5. O `SecurityFilter` valida o token e identifica o usuário.
6. O Spring Security verifica as permissões antes de liberar o endpoint.

## 4. Proteção das senhas

As senhas são armazenadas utilizando BCrypt por meio da implementação `ComandaPasswordEncoder`.

O sistema também mantém compatibilidade com hashes PBKDF2 armazenados anteriormente.

## 5. Respostas de segurança

A API utiliza os seguintes códigos HTTP para os controles de segurança:

- **401 Unauthorized:** requisição sem autenticação válida, com token ausente, inválido ou expirado.
- **403 Forbidden:** usuário autenticado, mas sem permissão para acessar determinado recurso.

## 6. Configuração de sessão

A aplicação utiliza `SessionCreationPolicy.STATELESS`, ou seja, não mantém sessões de autenticação no servidor.

Cada requisição protegida precisa apresentar um token JWT válido.