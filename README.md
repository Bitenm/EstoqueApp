# EstoqueApp — Consultor de Produtos (Projeto de Demonstração)

Aplicativo Android **nativo em Java**, criado como projeto de demonstração de arquitetura, boas práticas e consumo de API REST para portfólio.

> O código-fonte dos aplicativos que mantenho profissionalmente (Prioriza Tec) é confidencial. Este projeto foi criado para demonstrar, de forma aberta, como organizo código, consumo APIs e estruturo um app Android do zero.

## Screenshots

| Login | Lista de Produtos | Detalhes do Produto |
|---|---|---|
| ![Tela de login](docs/screenshots/login.png) | ![Lista de produtos](docs/screenshots/lista_produtos.png) | ![Detalhes do produto](docs/screenshots/detalhe_produto.png) |

## Funcionalidades

- **Cadastro** — cria uma conta local (nome, e-mail, senha) com validação de e-mail, tamanho mínimo de senha e confirmação de senha.
- **Login** — autentica contra o banco local (Room/SQLite), comparando o hash da senha digitada com o hash salvo (nunca compara/guarda senha em texto puro).
- **Listagem de produtos** — consome a [FakeStore API](https://fakestoreapi.com) via Retrofit e exibe os produtos em uma lista (RecyclerView + CardView), com busca em tempo real por título e pull-to-refresh (arrastar para atualizar) para forçar uma nova chamada à API.
- **Detalhes do produto** — ao tocar em um item da lista, exibe imagem, preço, categoria, avaliação e descrição completa, com navegação de volta pela seta na barra superior.
- **Logout** — com diálogo de confirmação antes de encerrar a sessão.

## Tecnologias

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java |
| Consumo de API | Retrofit2 + Gson Converter |
| HTTP Client | OkHttp (com Logging Interceptor) |
| Persistência local | Room (SQLite) |
| Segurança | Hash de senha SHA-256 + salt aleatório por usuário |
| Listas | RecyclerView + CardView |
| Imagens | Glide |
| Layout | Material Components (TextInputLayout, MaterialCardView, MaterialButton) |
| Build | Gradle (Android Gradle Plugin 8.2) |

## Arquitetura

O projeto é organizado em camadas por responsabilidade:

```
com.gabriel.estoqueapp
├── LoginActivity.java            -> tela de login (autentica contra o Room)
├── RegisterActivity.java         -> tela de cadastro de usuário
├── ProductListActivity.java      -> lista de produtos
├── ProductDetailActivity.java    -> detalhes do produto
├── adapter/
│   └── ProductAdapter.java       -> adapter do RecyclerView (padrão ViewHolder)
├── model/
│   ├── User.java                 -> entidade Room (usuário)
│   ├── Product.java               -> modelo de dados (espelha o JSON da API)
│   └── Rating.java
├── db/
│   ├── AppDatabase.java          -> configuração do banco Room (singleton)
│   └── UserDao.java              -> queries de usuário (inserir, buscar por e-mail)
├── util/
│   └── PasswordUtils.java        -> geração de salt e hash SHA-256 da senha
└── network/
    ├── ApiService.java           -> contrato das chamadas REST (interface Retrofit)
    └── RetrofitClient.java       -> configuração única (singleton) do client HTTP
```

A ideia é manter cada Activity com uma única responsabilidade e isolar toda a comunicação com a API/banco de dados nas camadas `network` e `db`, facilitando manutenção e futura evolução (ex: migrar para MVVM com ViewModel/LiveData).

### Sobre a segurança do login

A senha nunca é armazenada em texto puro: no cadastro, é gerado um `salt` aleatório (`SecureRandom`) por usuário, e a senha é transformada em hash SHA-256 (`salt + senha`) antes de ser salva no banco local. No login, a senha digitada passa pelo mesmo processo e apenas os hashes são comparados. As consultas ao banco rodam em uma thread separada (`ExecutorService`), evitando travar a UI. Em um cenário de produção com backend, o ideal seria usar um algoritmo mais robusto (BCrypt/Argon2) no servidor — ponto que fica registrado como evolução futura.

## Como rodar

1. Abra a pasta do projeto no **Android Studio** (`File > Open`).
2. Aguarde o Gradle Sync automático — o Android Studio baixa todas as dependências necessárias.
3. Rode em um emulador ou dispositivo físico (`Run > Run 'app'`).

Não é necessário nenhuma configuração adicional: o app consome uma API pública gratuita (FakeStore API), sem necessidade de chaves ou autenticação.

## API utilizada

[https://fakestoreapi.com/products](https://fakestoreapi.com/products) — API pública gratuita, usada apenas para fins de teste e demonstração.

## Próximos passos (evolução futura)

- Migrar para arquitetura MVVM com ViewModel/LiveData.
- Manter sessão do usuário logado (ex: SharedPreferences/DataStore) em vez de exigir login a cada abertura.
- Usar BCrypt/Argon2 caso a autenticação migre para um backend real.
- Migrar gradualmente telas para Kotlin.
