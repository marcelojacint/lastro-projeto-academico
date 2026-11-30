# Lastro

Sistema web que transforma as tabelas de preço em PDF dos fornecedores em histórico rastreável e compara cada novo preço com o último preço válido conhecido.

Projeto Integrador da disciplina de DevOps.

## Problema

Uma loja de produtos naturais recebe tabelas de preço em PDF de vários fornecedores. A conferência manual não mostra aumentos, reduções, valores antigos nem quais itens correspondem a quais produtos da loja.

O Lastro importa o PDF, permite conferir os itens extraídos, associa cada item a um produto da loja, grava o histórico sem sobrescrever nada e classifica cada preço como aumentou, diminuiu, sem alteração, novo ou pendente.

## Backlog

- Quadro: [GitHub Projects · Lastro](https://github.com/users/marcelojacint/projects/1)
- Cards: [issues do repositório](https://github.com/marcelojacint/lastro-projeto-academico/issues)
- Detalhamento, decisões e definições de pronto: [docs/backlog.md](docs/backlog.md)

Cada card corresponde a um Pull Request. Histórias que usam a mesma tela foram unidas num card só e mantêm os dois códigos no título.

| Marco | Entrega | Tag planejada |
| --- | --- | --- |
| E0 | Backlog e quadro | — |
| E1 | Git, estrutura e cadastros | v0.1.0 |
| E2 | Núcleo funcional: envio, leitura, conferência e associação | v0.2.0 |
| E3 | Comparação, histórico, testes e CI | v0.3.0 |
| E4 | Containers | v0.4.0 |
| E5 | Operação e apresentação | v1.0.0 |

Os marcos E1 a E4 foram fechados na `develop` sem release na `main`, então as tags v0.1.0 a v0.4.0 não existem. A primeira release é a v1.0.0, com o MVP completo. As histórias da evolução (US-19 a US-21) começam depois dela.

## Histórias de usuário

Perfil único: administrador da loja.

| Código | História | Como, quero, para | Épico | Marco | Pontos |
| --- | --- | --- | --- | --- | --- |
| US-01 e US-03 | [Cadastrar e editar produtos](https://github.com/marcelojacint/lastro-projeto-academico/issues/4) | Como administrador, quero cadastrar produtos com nome, categoria, preços e estoques e depois editar esses dados, para manter o catálogo organizado e correto. | Produtos | E1 | 5 |
| US-02 | [Consultar produtos](https://github.com/marcelojacint/lastro-projeto-academico/issues/6) | Como administrador, quero buscar produtos por nome, categoria e status, para encontrar um item rapidamente. | Produtos | E1 | 2 |
| US-04 e US-05 | [Cadastrar e consultar fornecedores](https://github.com/marcelojacint/lastro-projeto-academico/issues/5) | Como administrador, quero cadastrar, listar e editar fornecedores com o layout do PDF que cada um envia, para importar as tabelas deles e manter os dados atualizados. | Fornecedores | E1 | 3 |
| US-06 | [Enviar PDF do fornecedor](https://github.com/marcelojacint/lastro-projeto-academico/issues/8) | Como administrador, quero enviar o PDF escolhendo o fornecedor, para iniciar uma importação. | Importação | E2 | 5 |
| US-07 | [Bloquear reimportação duplicada](https://github.com/marcelojacint/lastro-projeto-academico/issues/16) | Como administrador, quero ser avisado quando enviar o mesmo arquivo de novo, para não duplicar histórico. | Importação | E3 | 2 |
| US-08 | [Ler PDF do layout Fornecedor 1](https://github.com/marcelojacint/lastro-projeto-academico/issues/11) | Como administrador, quero que o sistema leia referência, produto, unidade e os dois preços, para não digitar a tabela. | Importação | E2 | 5 |
| US-09 | [Ler PDF do layout Fornecedor 2](https://github.com/marcelojacint/lastro-projeto-academico/issues/12) | Como administrador, quero que o sistema leia descrição, atacado e varejo, para importar fornecedores sem referência. | Importação | E2 | 3 |
| US-10 | [Conferir itens extraídos](https://github.com/marcelojacint/lastro-projeto-academico/issues/13) | Como administrador, quero ver e corrigir os itens antes de concluir, para não gravar preço errado. | Importação | E2 | 5 |
| US-11 | [Sinalizar itens inválidos](https://github.com/marcelojacint/lastro-projeto-academico/issues/9) | Como administrador, quero ver por que um item ficou pendente, para corrigir. | Importação | E2 | 3 |
| US-12 | [Associar automaticamente quando seguro](https://github.com/marcelojacint/lastro-projeto-academico/issues/10) | Como administrador, quero que itens já conhecidos sejam associados sozinhos, para ganhar tempo. | Associação | E2 | 3 |
| US-13 | [Associar manualmente e lembrar](https://github.com/marcelojacint/lastro-projeto-academico/issues/14) | Como administrador, quero associar um item a um produto e que o sistema lembre disso, para não repetir o trabalho. | Associação | E2 | 5 |
| US-14 | [Concluir importação e gravar histórico](https://github.com/marcelojacint/lastro-projeto-academico/issues/15) | Como administrador, quero concluir ou descartar a importação, para guardar os preços sem apagar os antigos. | Histórico | E2 | 5 |
| US-15 e US-16 | [Comparar com o último preço válido e ver o resultado classificado](https://github.com/marcelojacint/lastro-projeto-academico/issues/17) | Como administrador, quero comparar cada preço com o último válido da mesma apresentação e ver aumentou, diminuiu, sem alteração, novo e pendente com diferença e percentual, para decidir a compra. | Precificação | E3 | 8 |
| US-17 | [Consultar histórico de preços](https://github.com/marcelojacint/lastro-projeto-academico/issues/18) | Como administrador, quero consultar preços por produto, fornecedor e importação, para ver valores antigos. | Histórico | E3 | 3 |
| US-18 | [Registrar item ausente](https://github.com/marcelojacint/lastro-projeto-academico/issues/19) | Como administrador, quero saber quando um item não veio no PDF novo, sem que ele seja dado como descontinuado. | Histórico | E3 | 2 |

Total do MVP: 59 pontos em histórias de usuário, mais 2 pontos do contrato técnico TS-07.

## Histórias técnicas

| Código | Card | Objetivo | Marco |
| --- | --- | --- | --- |
| TS-01 | [Criar repositório e Git flow](https://github.com/marcelojacint/lastro-projeto-academico/issues/1) | Branches, proteção, templates, labels, marcos e quadro | E1 |
| TS-02 | [Estrutura inicial back e front](https://github.com/marcelojacint/lastro-projeto-academico/issues/2) | Spring Boot, Angular e banco local prontos para as histórias | E1 |
| TS-03 | [CI mínimo no GitHub Actions](https://github.com/marcelojacint/lastro-projeto-academico/issues/3) | Build e testes em todo push e PR, bloqueando o merge quando falham | E1 |
| TS-07 | [Contrato entre importação, conferência e histórico](https://github.com/marcelojacint/lastro-projeto-academico/issues/7) | Esquema e interfaces compartilhadas para o trabalho em paralelo no E2 | E2 |
| TS-04 | [CI completo e testes das regras críticas](https://github.com/marcelojacint/lastro-projeto-academico/issues/20) | Casos críticos cobertos, verificação de padrões e build das imagens | E3 |
| TS-05 | [Dockerfiles e Compose](https://github.com/marcelojacint/lastro-projeto-academico/issues/21) | Sistema completo com um `docker compose up --build` | E4 |
| TS-06 | [Logs de importação e README](https://github.com/marcelojacint/lastro-projeto-academico/issues/22) | Importações rastreáveis no log e roteiro da demonstração | E5 |

## Evolução depois do MVP

| Código | História | Como, quero, para | Pontos |
| --- | --- | --- | --- |
| US-19 | [Sinalizar reposição](https://github.com/marcelojacint/lastro-projeto-academico/issues/23) | Como administrador, quero ver quais produtos estão com estoque atual menor ou igual ao mínimo, para repor a tempo. | 2 |
| US-20 | [Sugerir revisão de preço de venda](https://github.com/marcelojacint/lastro-projeto-academico/issues/24) | Como administrador, quero ver um preço de venda sugerido pela margem configurada, para revisar o preço sem alterar o cadastro. | 3 |
| US-21 | [Gráfico de evolução de preço](https://github.com/marcelojacint/lastro-projeto-academico/issues/25) | Como administrador, quero ver a evolução do preço de cada item ao longo das importações, para identificar tendências. | 5 |

## Como trabalhamos

- Nenhum commit direto em `main` ou `develop`: todo código entra por Pull Request revisado pelo outro integrante e com o CI verde.
- Cards sem responsável fixo: quem puxa o card para Em andamento se atribui a ele.
- Um card só sai do Backlog com critérios de aceitação, tarefas e dependências definidos.
- Commits em Conventional Commits, em português.

## Desenvolvimento local

### Requisitos

| Ferramenta | Versão |
| --- | --- |
| Java | 21 |
| Maven | 3.9 ou mais nova (ou o `./mvnw` da pasta `backend`) |
| Node.js | 22.22.3 ou mais nova (a pasta `frontend` tem `.nvmrc`; com nvm, rode `nvm use`) |
| Docker | com Compose v2, usuário no grupo `docker` |

### Estrutura

| Pasta | Conteúdo |
| --- | --- |
| `backend/` | API Spring Boot 4.1 (Java 21, Maven) |
| `frontend/` | Aplicação Angular 22 com Angular Material |
| `docs/` | PRD, backlog detalhado e PDFs da demonstração (`docs/pdfs`) |

### Subir o ambiente

1. Copiar as variáveis de ambiente e ajustar a senha do banco:

   ```
   cp .env.example .env
   ```

2. Subir o PostgreSQL 16 em `localhost:5433` (porta definida por `DB_PORTA`):

   ```
   docker compose up -d db
   ```

3. Subir a API em `http://localhost:8081`, com o perfil `local`:

   ```
   cd backend
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

   A API lê o `.env` da raiz. Health em `http://localhost:8081/actuator/health` e Swagger em `http://localhost:8081/api/swagger-ui.html`.

4. Subir o front em `http://localhost:4200`, que repassa `/api` para a API:

   ```
   cd frontend
   npm ci
   npm start
   ```

### Rodar o sistema completo com Docker

Com o `.env` criado no passo 1, um comando constrói as imagens e sobe banco, API e front:

```
docker compose up --build
```

O sistema abre em `http://localhost:8080` (porta definida por `WEB_PORTA`). O Nginx do front serve o Angular e repassa `/api/` para a API, que fica só na rede interna do Compose. Para começar com o banco vazio, rode `docker compose down -v` antes.

### Testes e verificações

| Onde | Comando | O que faz |
| --- | --- | --- |
| `backend/` | `mvn verify` | Testes com Testcontainers (precisa do Docker) e checagem de formatação do Spotless |
| `backend/` | `mvn spotless:apply` | Formata o código Java |
| `frontend/` | `npm run lint` | ESLint e checagem do Prettier |
| `frontend/` | `npm run format` | Formata o código do front |
| `frontend/` | `npm run test:ci` | Testes do front uma vez, sem modo observação |
| `frontend/` | `npm run build` | Build de produção em `frontend/dist/lastro-web` |

O código não tem comentários, TODO, `System.out` nem `console.log`. As três buscas abaixo precisam voltar vazias, e o CI roda as mesmas:

```
git grep -nE '^\s*(//|/\*|\*)' -- '*.java' '*.ts' '*.scss'
git grep -n '<!--' -- '*.html'
git grep -nE 'TODO|FIXME|System\.out|console\.log' -- backend/src frontend/src
```

## Pipeline

O workflow `ci` roda em todo push para `main`, `develop`, `feature/**`, `fix/**`, `chore/**`, `release/**` e `hotfix/**`, e em todo PR para `main` e `develop`.

| Job | O que faz | Falha quando |
| --- | --- | --- |
| `backend` | `mvn -B verify` e publica os relatórios do Surefire no artefato `relatorios-backend` | um teste quebra ou o Java não está formatado |
| `frontend` | `npm ci`, `npm run lint`, `npm run test:ci` e `npm run build` | o lint, um teste ou o build falha |
| `padroes` | as três buscas da seção anterior | alguma busca encontra resultado |
| `docker` | `docker compose build` com o `.env.example`, depois de `backend` e `frontend` | uma das imagens não constrói |

A regra `protecao-main-develop` do repositório vale para `main` e `develop`. Código só entra por PR, com uma aprovação, conversas resolvidas e os quatro jobs verdes, e essas branches não aceitam force push nem exclusão.

O workflow `release` roda quando uma tag `v*` é criada e publica no GitHub Container Registry as imagens `ghcr.io/marcelojacint/lastro-api` e `ghcr.io/marcelojacint/lastro-web`, com a tag da versão.

## Implantação

O Lastro roda em qualquer máquina com Docker e Compose v2. Deploy em nuvem está fora do escopo do projeto.

1. Baixar a versão e criar o `.env`:

   ```
   git clone https://github.com/marcelojacint/lastro-projeto-academico.git
   cd lastro-projeto-academico
   git checkout v1.0.0
   cp .env.example .env
   ```

2. Trocar `POSTGRES_PASSWORD` no `.env`. Se quiser outra margem para a sugestão de preço de venda, ajustar `MARGEM_SUGESTAO`, que é o percentual aplicado sobre o preço de compra (30 por padrão). Depois subir em segundo plano:

   ```
   docker compose up -d --build
   ```

3. Conferir com `docker compose ps`: `db`, `api` e `web` precisam aparecer como `healthy`. O sistema abre na porta `WEB_PORTA`, 8080 por padrão.

Para atualizar, trocar a tag e subir de novo:

```
git fetch --tags
git checkout <nova tag>
docker compose up -d --build
```

O banco fica no volume `dados-db` e continua lá depois de `docker compose down`. Só `docker compose down -v` apaga os dados.

## Logs de importação

Toda linha do log da API segue o padrão `data hora nível [importacao=<id>] logger - mensagem`. O id da importação entra no MDC quando o processamento começa e sai quando termina, então as linhas de uma importação podem ser filtradas pelo id:

```
docker compose logs api | grep "importacao=<id>"
docker compose logs -f api
```

O id está na URL da conferência (`/importacoes/<id>/conferencia`). Quando a importação falha, ele aparece na linha `IMPORTACAO_FALHOU`. O horário do log é o do container, em UTC.

| Evento | Nível | Quando sai | Campos |
| --- | --- | --- | --- |
| `IMPORTACAO_INICIADA` | INFO | o PDF foi aceito e a importação registrada | importacaoId, fornecedorId, arquivo, tamanhoBytes, hash |
| `IMPORTACAO_DUPLICADA` | WARN | o mesmo arquivo foi reenviado para o mesmo fornecedor; a linha leva o id da importação original | importacaoOriginal, fornecedorId, hash |
| `EXTRACAO_CONCLUIDA` | INFO | a leitura terminou e a importação foi para a conferência | importacaoId, totalItens, validos, pendentes, invalidos, duracaoMs |
| `IMPORTACAO_CONCLUIDA` | INFO | a importação foi concluída e os preços válidos foram gravados | importacaoId, status, precosGravados, aumentos, reducoes, novos |
| `IMPORTACAO_FALHOU` | ERROR | o PDF não pôde ser lido | importacaoId, motivo (`LAYOUT_NAO_RECONHECIDO`, `PDF_ILEGIVEL` ou `ERRO_INTERNO`), mensagem |
| `IMPORTACAO_DESCARTADA` | INFO | a importação foi descartada na conferência | importacaoId |

Exemplo de uma importação que falhou: o `Fornecedor_2.pdf` enviado para um fornecedor cadastrado com o layout do Fornecedor 1.

```
$ docker compose logs api | grep "importacao=1a8d7d8c-9a1e-4e6d-9032-261c1d3e1c44"
api-1  | 2026-11-29 21:24:03 INFO  [importacao=1a8d7d8c-9a1e-4e6d-9032-261c1d3e1c44] b.e.u.l.i.a.EventosImportacao - IMPORTACAO_INICIADA importacaoId=1a8d7d8c-9a1e-4e6d-9032-261c1d3e1c44 fornecedorId=1 arquivo="Fornecedor_2.pdf" tamanhoBytes=19733 hash=19b219f10eccb1a4b96fdb5bfe023074ad413a46a395e4e88ace2e89eeb99dba
api-1  | 2026-11-29 21:24:03 ERROR [importacao=1a8d7d8c-9a1e-4e6d-9032-261c1d3e1c44] b.e.u.l.i.a.EventosImportacao - IMPORTACAO_FALHOU importacaoId=1a8d7d8c-9a1e-4e6d-9032-261c1d3e1c44 motivo=LAYOUT_NAO_RECONHECIDO mensagem="Cabeçalho do layout TABELA_REFERENCIA não encontrado"
```

A mesma falha fica gravada na tabela `importacao`, com `status` igual a `FALHOU` e `motivo_falha` igual a `LAYOUT_NAO_RECONHECIDO`, e aparece na tela de importações como Falhou.

## Roteiro da demonstração

Os PDFs estão em `docs/pdfs`. `Fornecedor_1.pdf` e `Fornecedor_2.pdf` são os arquivos do professor. `Fornecedor_1_v2.pdf` e `Fornecedor_1_v3.pdf` seguem o layout do Fornecedor 1 e mudam os preços para mostrar cada resultado da comparação.

| Ref. | Produto | `Fornecedor_1.pdf` | `Fornecedor_1_v2.pdf` | `Fornecedor_1_v3.pdf` |
| --- | --- | --- | --- | --- |
| 1076 | ACUCAR DE COCO | KG 32, fardo 32 | KG 35, fardo 32 | KG 35, fardo 32 |
| 1077 | DOCANTE STEVIA COLOR ANDINA 40G | UN 78, fardo 78 | UN 74, fardo 0 | fora do arquivo |
| 1078 | CHA DE HIBISCO 100G | fora do arquivo | UN 20, fardo 18 | UN 20, fardo 18 |

1. Subir do zero e deixar os logs abertos num segundo terminal:

   ```
   cp .env.example .env
   docker compose down -v
   docker compose up -d --build
   docker compose logs -f api
   ```

2. Abrir `http://localhost:8080`. Em Produtos, cadastrar "Açúcar de coco", "Adoçante stevia 40 g" e "Chá de hibisco 100 g", cada um com um preço de venda.
3. Em Fornecedores, cadastrar o "Fornecedor 1" com o layout "Tabela com referência".
4. Em Importações, enviar o `Fornecedor_1.pdf` para o Fornecedor 1. Na conferência, o 1076 já vem associado ao "Açúcar de coco", porque o nome do produto é igual à descrição do PDF, e o 1077 fica pendente. Associar as duas linhas do 1077 ao "Adoçante stevia 40 g" e concluir. A comparação mostra os quatro preços como novos.
5. Enviar o `Fornecedor_1_v2.pdf`. O 1076 e o 1077 já vêm associados pelo vínculo da primeira importação. O fardo do 1077 fica inválido por preço zero e o 1078 fica pendente. Associar as duas linhas do 1078 ao "Chá de hibisco 100 g" e concluir. A comparação mostra:
   - 1076 KG aumentou de R$ 32,00 para R$ 35,00 (R$ 3,00, 9,38%);
   - 1076 fardo sem alteração;
   - 1077 UN diminuiu de R$ 78,00 para R$ 74,00 (R$ 4,00, 5,13%);
   - 1077 fardo pendente, sem entrar no histórico;
   - 1078 UN e fardo novos.
6. Enviar o `Fornecedor_1_v2.pdf` de novo. A tela recusa com "Este arquivo já foi importado para este fornecedor" e o log registra `IMPORTACAO_DUPLICADA`.
7. Enviar o `Fornecedor_1_v3.pdf` e concluir. O 1076 e o 1078 ficam sem alteração. O 1077 aparece como ausente, com o último preço válido de cada modalidade (R$ 74,00 na unidade e R$ 78,00 no fardo), e continua associado e ativo.
8. Em Histórico, filtrar pelo "Açúcar de coco". Os preços das três importações estão lá, sem que um tenha sobrescrito o outro.
9. Enviar o `Fornecedor_2.pdf` para o Fornecedor 1. A tela avisa que o PDF não segue o layout do fornecedor e a importação aparece como Falhou. Pegar o id na linha `IMPORTACAO_FALHOU` do terminal de logs e filtrar:

   ```
   docker compose logs api | grep "importacao=<id>"
   ```

## Equipe

Marcelo e Thiago.
