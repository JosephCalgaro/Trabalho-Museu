# Módulo de Notícias – Museu Treze de Maio.

Trabalho final da disciplina **Laboratório de Desenvolvimento de Software (2026/2) – UFN**.

O Museu Treze de Maio, em Santa Maria, preserva e valoriza a cultura afro-brasileira. Este projeto é um **módulo de notícias** para o sistema do museu: a equipe cadastra e publica notícias e os usuários cadastrados acompanham as publicações em um **feed**.

## Sumário

1. [Escopo](#escopo)
2. [Tecnologias](#tecnologias)
3. [Pré-requisitos](#pré-requisitos)
4. [Configuração e execução](#configuração-e-execução)
5. [Estrutura do projeto](#estrutura-do-projeto)
6. [Banco de dados](#banco-de-dados)
7. [Regras do trabalho (leia antes de contribuir)](#regras-do-trabalho-leia-antes-de-contribuir)
8. [Convenções de código](#convenções-de-código)
9. [Fluxo de trabalho com Git](#fluxo-de-trabalho-com-git)
10. [Estado atual e pendências](#estado-atual-e-pendências)
11. [Cronograma](#cronograma)

## Escopo

Funcionalidades mínimas exigidas:

- **Usuários:** cadastro (nome, e-mail, senha, perfil), login/logout, senha com **hash** (nunca texto puro), edição dos próprios dados e ativação/desativação pelo administrador. Um administrador inicial pode ser criado via código.
- **Perfis de acesso:**
  - `ADMINISTRADOR`: gerencia usuários e categorias.
  - `EDITOR`: equipe do museu; cadastra e publica notícias.
  - `LEITOR`: comunidade; acompanha o feed.
- **Notícias:** título, resumo, texto, imagem de capa, categoria, autor e data de publicação. Situações: `RASCUNHO`, `PUBLICADA`, `ARQUIVADA` (**só publicadas aparecem no feed**).
- **Categorias:** cadastro (ex.: exposições, eventos, acervo, comunidade, oficinas).
- **Feed:** da mais recente para a mais antiga, filtro por categoria, busca por palavra-chave, visualização completa e **notícias em destaque no topo**.

Funcionalidades extras (comentários, curtidas, agenda etc.) são opcionais e não substituem as obrigatórias.

## Tecnologias

| Item | Tecnologia |
|---|---|
| Linguagem | Java (exclusivamente) |
| Interface | JavaFX 21.0.6 (telas em `.fxml`, Scene Builder recomendado) |
| Build | Maven (wrapper incluso: `mvnw` / `mvnw.cmd`) |
| Banco | MySQL, acesso via JDBC (`mysql-connector-j` 9.3.0) com `PreparedStatement` |
| Estilo | BootstrapFX 0.4.0 |

## Pré-requisitos

- **JDK compatível com o `pom.xml`**: o projeto está configurado com `source`/`target` **26**. Se o seu JDK for outro, alinhem a versão no `pom.xml` com o grupo antes de alterar.
- **MySQL 8+** em execução.
- **Git**.
- **IntelliJ IDEA** (o projeto contém configurações `.idea`) – opcional.
- **Scene Builder** – opcional, para editar os `.fxml`.

Não é necessário instalar o Maven: use o wrapper (`mvnw`).

## Configuração e execução

### 1. Clonar o repositório

```bash
git clone <URL-DO-REPOSITORIO>
cd TrabalhoImprementacao
```

### 2. Criar o banco de dados

Execute o script `database/BdCriar.sql` no MySQL (ele cria o banco `TrabalhoImplementacao` e as tabelas):

```bash
mysql -u <usuario> -p < database/BdCriar.sql
```

Ou abra o arquivo no MySQL Workbench e execute-o.

### 3. Configurar as credenciais (`.env`)

As credenciais ficam **fora do código**, em um arquivo `.env` na **raiz do projeto**. Esse arquivo **não é versionado** (está no `.gitignore`). Copie o modelo e preencha:

```bash
# Linux/macOS
cp .env.example .env

# Windows (PowerShell)
Copy-Item .env.example .env
```

Conteúdo esperado:

```properties
DB_HOST=localhost
DB_PORT=3306
DB_NAME=TrabalhoImplementacao
DB_USER=seu_usuario
DB_PASSWORD=sua_senha
```

> A classe `Conexao` lê o `.env` a partir do **diretório de trabalho**. Execute sempre a partir da raiz do projeto (no IntelliJ, defina *Working directory* como a raiz em *Run Configuration*). **Nunca** faça commit do `.env`.

### 4. Executar

```bash
# Windows
mvnw.cmd clean javafx:run

# Linux/macOS
./mvnw clean javafx:run
```

No IntelliJ, também é possível executar a classe `Launcher` (`me.implementacao.trabalhoimplementacao.Launcher`).

### 5. Gerar o build

```bash
./mvnw clean package
```

## Estrutura do projeto

```
TrabalhoImprementacao/
├── database/
│   └── BdCriar.sql                  # criação do banco e das tabelas
├── src/main/java/
│   ├── module-info.java             # módulo Java (JPMS)
│   └── me/implementacao/trabalhoimplementacao/
│       ├── conexao/Conexao.java     # conexão JDBC (lê o .env)
│       ├── dao/
            ├──UsuarioDAO.java      # acesso a dados de usuário
            └── CategoriaDAO.java   # acesso a dados de categoria
│       ├── model/                   # classes de domínio
│       │   ├── Categoria.java
│       │   ├── Noticia.java
│       │   └── Usuario.java
│       ├── controller/              # controllers das telas (a implementar)
│       ├── HelloApplication.java    # classe JavaFX Application
│       ├── HelloController.java    # controller de exemplo (template)
│       └── Launcher.java            # ponto de entrada
├── src/main/resources/me/implementacao/trabalhoimplementacao/
│   └── hello-view.fxml              # telas FXML (hoje só o template)
├── .env.example                     # modelo de configuração do banco
├── pom.xml
└── mvnw / mvnw.cmd                  # Maven Wrapper
```

Organização em camadas (exigida pelo enunciado): `model` (domínio) → `dao` (dados) → `controller` (telas) → `view` (`.fxml`). Controllers **não** devem conter SQL; DAOs **não** devem conhecer a interface.

## Banco de dados

Banco: `TrabalhoImplementacao` (MySQL, `utf8mb4`, InnoDB).

| Tabela | Campos principais |
|---|---|
| `usuario` | `id`, `nome`, `email` (único), `senha_hash`, `perfil` (`ADMINISTRADOR`/`EDITOR`/`LEITOR`), `ativo`, `criado_em` |
| `categoria` | `id`, `nome` (único) |
| `noticia` | `id`, `titulo`, `resumo`, `texto`, `imagem_capa`, `status` (`RASCUNHO`/`PUBLICADA`/`ARQUIVADA`), `destaque`, `criada_em`, `publicada_em`, `atualizada_em`, `categoria_id` (FK), `usuario_id` (FK, autor) |

Relacionamentos: uma categoria possui várias notícias; um usuário (autor) possui várias notícias. As FKs usam `ON DELETE RESTRICT`. O índice `idx_noticia_feed (status, destaque, publicada_em)` apoia a consulta do feed.

## Regras do trabalho (leia antes de contribuir)

- **Somente Java**, com POO aplicada de verdade (encapsulamento, herança, polimorfismo, classes abstratas e interfaces quando fizer sentido).
- **JDBC com `PreparedStatement`**: nunca concatenar valores digitados pelo usuário no SQL.
- **Senhas com hash**: nunca em texto puro (ex.: BCrypt ou outro algoritmo adequado).
- **Credenciais fora do código** (`.env`), com `.env.example` no repositório.
- **Uso de IA:** **não é permitido** usar IA para gerar a aplicação (classes de domínio, controllers, acesso a dados, regras de negócio, integração com o banco). IA só como apoio na **interface gráfica** (layout, `.fxml`, estilos).
- **Todos os integrantes** devem dominar o código na apresentação e podem ser questionados sobre qualquer parte.
- O repositório deve ser **público** e conter: código-fonte, `pom.xml`, telas `.fxml`, scripts SQL (criação **e carga inicial**) e este README.

## Convenções de código

- Pacotes em minúsculas, classes em `PascalCase`, métodos e atributos em `camelCase`.
- Uma classe por arquivo, no pacote da sua camada.
- Telas: um `.fxml` por tela, com seu controller correspondente em `controller/`.
- Fechar recursos JDBC com *try-with-resources*.
- Evitar `printStackTrace()` como tratamento final de erro: propagar ou exibir mensagem ao usuário.

## Fluxo de trabalho com Git

1. `git pull` na `main` antes de começar.
2. Criar uma branch por tarefa: `git checkout -b feature/nome-da-tarefa`.
3. Commits frequentes; abrir Pull Request e pedir revisão de pelo menos um colega.
4. Nunca commitar `.env`, `target/` ou arquivos de IDE pessoais.             

## Estado atual e pendências

Já existe: esquema do banco, classes `Usuario`, `Categoria` e `Noticia`, `Conexao` e `UsuarioDAO`. Pontos a resolver (conhecidos na revisão do código):

**Bugs / inconsistências**

- [ ] `Conexao` abre uma nova conexão a cada chamada e relê o `.env` toda vez; considerar carregar a configuração uma única vez.
- [ ] `HelloApplication`/`hello-view.fxml`/`HelloController` ainda são o template do JavaFX.

**A desenvolver**

- [ ] Hash de senha (cadastro/login) e criação do administrador inicial via código.
- [ ] Login/logout e controle de acesso por perfil.
- [ ] `NoticiaDAO` (incluindo filtro por categoria, busca por palavra-chave, feed ordenado e destaques).
- [ ] Telas FXML e controllers: login, cadastro de usuário, gerenciamento de usuários/categorias, cadastro/edição de notícias, feed e visualização completa.
- [ ] Script de **carga inicial** (usuários de teste, categorias e notícias de exemplo) – ainda não existe.
- [ ] ERS, diagrama ER e modelo lógico (Fase 1) e relatório final.

## Cronograma

- **Apresentação em sala: 09/12.**                                                                                          

**Pontuação (total 8,0):** ERS, modelo do banco e protótipo (1,0) · módulo funcional e repositório (4,5) · relatório final (0,5) · apresentação (2,0).                                                          

**Relatório final** deve conter: identificação do grupo, atividades de cada integrante, link do GitHub, conclusões e dificuldades.                                                                                                  
## Equipe

| Integrante | Atividades |
|---|---|
| _(preencher)_ | _(preencher)_ |
