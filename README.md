# Gerenciador de Estoque

Sistema de **controle de estoque para lojas pequenas**, feito em **Java** com **MySQL**, que roda no terminal (interface de texto). Permite cadastrar produtos e categorias, registrar entradas e saídas, fazer vendas com carrinho, acompanhar o estoque baixo e, para o gerente, analisar faturamento e lucro.

> Projeto de estudo/portfólio. Veja a seção [Limitações](#limitações) antes de usar em um negócio real.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Instalação e execução](#instalação-e-execução)
- [Primeiro acesso](#primeiro-acesso)
- [Exemplos de uso](#exemplos-de-uso)
- [Cargos e permissões](#cargos-e-permissões)
- [Como funciona por dentro](#como-funciona-por-dentro)
- [Limitações](#limitações)
- [Segurança](#segurança)
- [Ideias para o futuro](#ideias-para-o-futuro)
- [Licença](#licença)

## Funcionalidades

**Produtos**
- Cadastrar produto (código opcional, nome, categoria, preço de custo, preço de venda, estoque mínimo)
- Listar, buscar por nome (parcial) e por código
- Atualizar nome, preços e estoque mínimo
- Desativar produto (o histórico é preservado; nada é apagado)
- Listar produtos com **estoque baixo** (saldo menor ou igual ao mínimo)
- Listar por categoria e ver o **resumo do estoque** (unidades, valor a custo e valor de venda)

**Categorias**
- Cadastrar, renomear, remover e listar (nomes únicos)

**Movimentações**
- **Venda** com carrinho de vários itens e confirmação
- Entrada de mercadoria e saída avulsa (perda, ajuste, uso interno...)
- Histórico por produto, movimentações recentes e por período

**Administração (somente gerente)**
- Criar usuários (subgerente ou funcionário)
- Análise geral por período: unidades, faturamento, custo, lucro/prejuízo e quebra por categoria

**Segurança**
- Login obrigatório, senhas com hash PBKDF2 + salt, credenciais do banco fora do código

## Tecnologias

- Java 17 ou superior (usa `record`, *text blocks* e `switch` com setas)
- MySQL 8+ (testado também com MariaDB 10.11)
- JDBC com [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)
- Padrão em camadas: `model` → `dao` → `service` → interface de console

## Estrutura do projeto

```
gerenciador-estoque/
├── src/
│   ├── Main.java            # interface de texto (menus)
│   ├── model/               # entidades e registros (Produto, Usuario, Movimentacao...)
│   ├── dao/                 # acesso ao banco (SQL com PreparedStatement)
│   ├── service/             # regras de negócio e permissões
│   └── util/                # conexão com o banco e hash de senha
├── sql/
│   ├── schema.sql           # criação do banco e das tabelas
│   └── migrations/          # ajustes para bancos criados em versões antigas
├── lib/                     # coloque aqui o driver do MySQL (não versionado)
├── .env.example             # modelo de configuração
├── run.sh / run.bat         # compilam e executam (Linux/macOS / Windows)
└── README.md
```

## Instalação e execução

### 1. Pré-requisitos

- JDK 17+ (`javac -version` deve funcionar)
- MySQL (ou MariaDB) em execução

### 2. Baixe o driver JDBC

Baixe o **MySQL Connector/J** (arquivo `.jar`, opção "Platform Independent") em
<https://dev.mysql.com/downloads/connector/j/> ou no
[Maven Central](https://central.sonatype.com/artifact/com.mysql/mysql-connector-j) e coloque o arquivo na pasta `lib/`:

```
lib/mysql-connector-j-<versão>.jar
```

### 3. Crie o banco

```bash
mysql -u root -p < sql/schema.sql
```

Isso cria o banco `estoque_loja` e as tabelas. Opcionalmente crie um usuário dedicado (recomendado, em vez de usar o `root`):

```sql
CREATE USER 'estoque'@'localhost' IDENTIFIED BY 'uma_senha_forte';
GRANT ALL PRIVILEGES ON estoque_loja.* TO 'estoque'@'localhost';
```

### 4. Configure as credenciais

```bash
cp .env.example .env      # no Windows: copy .env.example .env
```

Edite o `.env`:

```
DB_URL=jdbc:mysql://localhost:3306/estoque_loja
DB_USER=estoque
DB_PASSWORD=uma_senha_forte
```

O programa lê **variáveis de ambiente** (`DB_URL`, `DB_USER`, `DB_PASSWORD`). Os scripts `run.sh`/`run.bat` carregam o `.env` para você. O `.env` está no `.gitignore` e **não deve ser enviado ao GitHub**.

### 5. Execute

```bash
./run.sh        # Linux / macOS
run.bat         # Windows
```

<details>
<summary>Compilar e executar manualmente</summary>

```bash
mkdir -p out
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j-<versão>.jar $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-<versão>.jar" Main      # no Windows troque ":" por ";"
```

Defina antes as variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD` no terminal.
</details>

### Atualizando um banco criado com versão antiga

Se você já tinha criado o banco com uma versão anterior do `schema.sql`, rode:

```bash
mysql -u root -p < sql/migrations/001_codigo_opcional.sql
mysql -u root -p < sql/migrations/002_categoria_set_null.sql
```

## Primeiro acesso

Na primeira execução, com a tabela de usuários vazia, o programa pede para criar o **gerente**:

```
=== PRIMEIRO ACESSO: criação do gerente ===
Usuário do gerente: admin
Senha (mín. 8 caracteres): ********
Gerente criado. Faça login para continuar.
```

Depois disso, faça login normalmente. Não existe usuário nem senha padrão no projeto. Essa tela só aparece enquanto não houver nenhum usuário.

## Exemplos de uso

Os trechos abaixo são saídas reais do programa (os menus foram resumidos).

### Cadastrar categoria e produto

Preços aceitam vírgula ou ponto (`4,50` ou `4.50`). O código é opcional.

```
Opção: 10
Nome da categoria: Bebidas
Criada: [1] Bebidas

Opção: 1
Código (opcional, enter p/ pular):
Nome: Refrigerante 2L
ID da categoria (vazio = sem categoria): 1
Preço de custo: 4,50
Preço de venda: 8,90
Estoque mínimo: 5
Cadastrado: [1] Refrigerante 2L | custo R$ 4.50 | venda R$ 8.90 | saldo 0 (mín. 5)  <-- ESTOQUE BAIXO
```

### Registrar entrada de mercadoria

```
Opção: 15
ID do produto: 1
Quantidade: 20
Observação (opcional): Compra inicial
OK. Novo saldo: 20
```

### Fazer uma venda

```
Opção: 14

--- VENDA --- (itens no carrinho: 0)
Opção: 3
ID do produto: 1
Quantidade: 3
Adicionado: 3x Refrigerante 2L

Opção: 4

--- RESUMO DA VENDA ---
3x Refrigerante 2L - R$ 26.70
TOTAL: R$ 26.70
Confirmar venda? (s/n): s
Venda concluída. Baixas registradas:
  Refrigerante 2L: -3 (novo saldo: 17)
```

### Ver estoque baixo e resumo

```
Opção: 7
[2] LIM-001 - Detergente | Limpeza | custo R$ 1.20 | venda R$ 2.99 | saldo 8 (mín. 10)  <-- ESTOQUE BAIXO

Opção: 9
Produtos: 2 | Unidades: 25 | Custo total: R$ 86.10 | Venda total: R$ 175.22
```

### Análise do gerente

```
=== ANÁLISE GERAL (2000-01-01 a 2026-12-19) ===
Unidades que entraram: 28
Unidades que saíram: 3
Faturamento (vendas ao preço atual): R$ 26.70
Custo das saídas: R$ 13.50
Custo investido em entradas (reposição): R$ 99.60
Resultado (faturamento - custo das saídas): R$ 13.20 (lucro)

--- POR CATEGORIA ---
Bebidas | entrou: 20 | saiu: 3 | faturamento: R$ 26.70 | resultado: R$ 13.20 (lucro)
Limpeza | entrou: 8 | saiu: 0 | faturamento: R$ 0.00 | resultado: R$ 0.00 (lucro)
```

### Histórico de movimentações

```
Opção: 18
Quantas? 5
19/12/2026 14:47 | SAIDA   | -3 | Refrigerante 2L | Venda
19/12/2026 14:47 | ENTRADA | +8 | Detergente
19/12/2026 14:47 | ENTRADA | +20 | Refrigerante 2L | Compra inicial
```

### Permissões e erros

```
Bem-vindo, maria!            (cargo: funcionário)
Opção: 21
[Erro de regra] Apenas o gerente pode acessar a análise.
```

## Cargos e permissões

| Recurso                                   | Funcionário | Subgerente | Gerente |
|-------------------------------------------|:-----------:|:----------:|:-------:|
| Produtos, categorias, vendas, movimentações | ✅ | ✅ | ✅ |
| Criar usuários                            | ❌ | ❌ | ✅ |
| Análise (faturamento/lucro)               | ❌ | ❌ | ✅ |

> Hoje **funcionário e subgerente têm as mesmas permissões**; o cargo de subgerente existe no banco para futura diferenciação.

## Como funciona por dentro

- **Saldo seguro:** a atualização do saldo e o registro da movimentação acontecem na **mesma transação**. A saída só é aplicada se `quantidade_atual >= quantidade`, evitando estoque negativo mesmo com dois usuários ao mesmo tempo.
- **Nada é apagado:** produtos são **desativados**, não excluídos, para manter o histórico. O código de um produto desativado continua reservado.
- **Categorias:** ao remover uma categoria, os produtos dela não são apagados: ficam "sem categoria" (`ON DELETE SET NULL`).
- **Lucro** = faturamento das saídas − custo dessas saídas. O custo das entradas é mostrado à parte, como informação de reposição.
- **Permissões** são verificadas na camada de serviço, não só escondidas no menu.

## Limitações

Este projeto é simples de propósito. Conheça o que ele **não** faz:

- **Interface só de terminal.** Não há tela gráfica nem versão web/mobile.
- **Faturamento usa o preço atual do produto.** O preço de venda não é gravado em cada movimentação; se você alterar o preço depois, o faturamento e o lucro de **vendas antigas mudam**. Os relatórios são aproximados, não contábeis.
- **Venda não é atômica.** Cada item do carrinho é baixado em uma transação própria. Se ocorrer um erro de banco no meio de uma venda com vários itens, parte dela pode ter sido registrada.
- **Não há registro de venda/cupom.** A venda vira movimentações de saída com a observação "Venda". Não existem nota fiscal, cliente, forma de pagamento, desconto, troco ou devolução.
- **Não emite documentos fiscais** (NF-e, cupom fiscal etc.) e não deve ser usado como sistema fiscal.
- **Sem lotes ou validade, múltiplos depósitos, fornecedores ou código de barras com leitor.** O "código" é só um texto único.
- **Não é possível mudar a categoria ou o código** de um produto pelo menu de atualização, apenas nome, preços e estoque mínimo.
- **Usuários:** não há troca de senha, exclusão, bloqueio por tentativas erradas nem recuperação de senha pelo programa. Sem usuário, só é possível mexer direto no banco.
- **Uma conexão nova por operação**, sem *pool*. Funciona bem para uso pequeno, mas não escala.
- **Sem testes automatizados** e sem *log* de auditoria de quem fez cada operação.
- **Moeda e fuso:** valores em reais, sem suporte a outras moedas. A data/hora das movimentações vem do relógio do servidor MySQL.
- **Dados enviados pela rede:** a conexão padrão (`jdbc:mysql://localhost`) é local. Para um banco remoto, configure SSL/TLS por conta própria.

## Segurança

- As credenciais do banco **nunca ficam no código**: vêm de variáveis de ambiente.
- O `.env` está no `.gitignore`. Confira com `git status` antes do primeiro commit.
- As consultas usam `PreparedStatement` (protege contra SQL injection).
- Senhas são guardadas com **PBKDF2-HMAC-SHA256** (210 mil iterações) e salt aleatório. Hashes antigos (SHA-256) ainda são aceitos para compatibilidade.
- Use um usuário de banco com acesso **somente** ao banco `estoque_loja`, não o `root`.
- Se você já enviou alguma senha ao GitHub no passado, **troque-a**: remover o arquivo em um commit novo não apaga o histórico.

## Ideias para o futuro

- Gravar o preço (e custo) no momento da venda
- Venda em uma única transação e tabela própria de vendas
- Troca de senha e gerenciamento de usuários
- Exportar relatórios para CSV/PDF
- Interface gráfica (JavaFX) ou web
- Testes automatizados (JUnit) e *pool* de conexões

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
