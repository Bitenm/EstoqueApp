# EstoqueApp — Consultor de Produtos (Projeto de Demonstração)

Aplicativo Android **nativo em Java**, criado como projeto de demonstração de arquitetura, boas práticas e consumo de API REST para portfólio.

> O código-fonte dos aplicativos que mantenho profissionalmente (Prioriza Tec) é confidencial. Este projeto foi criado para demonstrar, de forma aberta, como organizo código, consumo APIs e estruturo um app Android do zero.

## Funcionalidades

- **Login** — tela inicial com validação simples de campos antes de liberar o acesso ao app.
- **Listagem de produtos** — consome a [FakeStore API](https://fakestoreapi.com) via Retrofit e exibe os produtos em uma lista (RecyclerView + CardView).
- **Detalhes do produto** — ao tocar em um item da lista, exibe imagem, preço, categoria, avaliação e descrição completa.

## Tecnologias

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java |
| Consumo de API | Retrofit2 + Gson Converter |
| HTTP Client | OkHttp (com Logging Interceptor) |
| Listas | RecyclerView + CardView |
| Imagens | Glide |
| Layout | ConstraintLayout / Material Components |
| Build | Gradle (Android Gradle Plugin 8.2) |

## Arquitetura

O projeto é organizado em camadas por responsabilidade:

```
com.gabriel.estoqueapp
├── LoginActivity.java            -> tela de login
├── ProductListActivity.java      -> lista de produtos
├── ProductDetailActivity.java    -> detalhes do produto
├── adapter/
│   └── ProductAdapter.java       -> adapter do RecyclerView (padrão ViewHolder)
├── model/
│   ├── Product.java              -> modelo de dados (espelha o JSON da API)
│   └── Rating.java
└── network/
    ├── ApiService.java           -> contrato das chamadas REST (interface Retrofit)
    └── RetrofitClient.java       -> configuração única (singleton) do client HTTP
```

A ideia é manter cada Activity com uma única responsabilidade e isolar toda a comunicação com a API na camada `network`, facilitando manutenção e futura evolução (ex: migrar para MVVM com ViewModel/LiveData).

## Como rodar

1. Abra a pasta do projeto no **Android Studio** (`File > Open`).
2. Aguarde o Gradle Sync automático — o Android Studio baixa todas as dependências necessárias.
3. Rode em um emulador ou dispositivo físico (`Run > Run 'app'`).

Não é necessário nenhuma configuração adicional: o app consome uma API pública gratuita (FakeStore API), sem necessidade de chaves ou autenticação.

## API utilizada

[https://fakestoreapi.com/products](https://fakestoreapi.com/products) — API pública gratuita, usada apenas para fins de teste e demonstração.

## Próximos passos (evolução futura)

- Migrar para arquitetura MVVM com ViewModel/LiveData.
- Persistir dados localmente com Room para uso offline.
- Migrar gradualmente telas para Kotlin.
