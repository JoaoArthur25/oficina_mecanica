# Sistema de Controle de Oficina Mecânica

Trabalho prático da disciplina **Programação Orientada a Objetos** (UDESC).

Sistema para gerenciar uma oficina mecânica: clientes e seus veículos, mecânicos,
catálogo de serviços, estoque de peças, fornecedores, pedidos de peças, ordens de
serviço, orçamentos, pagamentos parcelados e garantias.

---

## Arquitetura (3 camadas)

```
src/
├── dados/                 # Camada de DADOS (entidades de domínio)
│   ├── cliente/           #   Cliente, Veiculo, Mecanico
│   ├── catalogo/          #   Servico, Peca
│   ├── atendimento/       #   OrdemServico, ItemServico, ItemPeca, Garantia
│   ├── estoque/           #   Fornecedor, PedidoPeca, MovimentoEstoque
│   ├── financeiro/        #   Orcamento, Pagamento, Parcela
│   └── enums/             #   TipoCliente, Especialidade, StatusOS, StatusPedido, TipoMovimento
│
├── negocio/               # Camada de NEGÓCIO
│   ├── Sistema.java       #   Fachada: regras, validações e operações do sistema
│   └── Main.java          #   Demo opcional via console (não é o entry point da aplicação)
│
├── apresentacao/          # Camada de APRESENTAÇÃO (interface gráfica Swing)
│   ├── OficinaApp.java        # Ponto de entrada da aplicação (main)
│   ├── JanelaPrincipal.java   # Janela com abas (JTabbedPane)
│   ├── PainelBase.java        # Base comum aos painéis (utilitários de UI)
│   └── Painel*.java           # Um painel por funcionalidade
│
└── persistencia/          # Camada de PERSISTÊNCIA (banco de dados + DAOs)
    ├── ConexaoBD.java         #   Conexão JDBC e criação do schema (SQLite)
    ├── schema.sql             #   Modelo relacional (DDL), para referência
    ├── *DAO.java              #   Um DAO por entidade (inserir/atualizar/listar)
    └── PersistenciaException  #   Exceção da camada de persistência

lib/sqlite-jdbc.jar        # Driver JDBC do SQLite (necessário para compilar/rodar)
oficina.db                 # Banco de dados (criado automaticamente na 1ª execução)
```

**Princípio de separação:** a camada de negócio (`Sistema`) **não conhece** a interface
nem detalhes de SQL. Ela retorna objetos/valores ou lança exceções
(`IllegalArgumentException`, `IllegalStateException`) com mensagens claras — cabe à
apresentação capturar e exibir. O acesso ao banco fica isolado na camada de persistência
(`Sistema` fala apenas com os DAOs). Não há `System.out` na camada de negócio.

---

## Funcionalidades (uma aba por área)

| Aba | O que faz |
|-----|-----------|
| **Clientes** | Cadastro de pessoa física/jurídica, telefones e histórico de OS |
| **Veículos** | Cadastro vinculado a um cliente proprietário |
| **Mecânicos** | Cadastro com especialidade e percentual de comissão |
| **Serviços** | Catálogo de serviços (código, valor de mão de obra, garantia) |
| **Peças & Estoque** | Cadastro de peças, entradas/saídas e histórico de movimentações |
| **Fornecedores** | Cadastro de fornecedores de peças |
| **Pedidos** | Encomenda de peças e registro de entrega (dá entrada no estoque) |
| **Ordens de Serviço** | Abrir OS, adicionar serviços/peças, alterar status, concluir e gerar orçamento |
| **Financeiro** | Pagamento parcelado, recebimento de parcelas e parcelas atrasadas |
| **Garantias** | Registro e verificação de garantia de serviços e peças |
| **Relatórios** | Resumo geral, OS por status, estoque baixo, comissões e faturamento |

---

## Como compilar e executar

Requisito: **Java 17** ou superior (verifique com `java -version`).

### Modo mais fácil (sem compilar)

Já existe um JAR executável pronto. Basta ter o Java 17+ instalado e, na pasta do projeto:

- **Windows:** dê duplo-clique em `executar.bat` (ou rode `java -jar oficina.jar`).
- **Linux/macOS:** `sh executar.sh` (ou `java -jar oficina.jar`).

O arquivo `lib/sqlite-jdbc.jar` precisa estar na pasta `lib/` ao lado do `oficina.jar`
(já vem assim no .zip). O banco `oficina.db` é criado na primeira execução.

### Compilando a partir do código-fonte

O driver JDBC (`lib/sqlite-jdbc.jar`) precisa estar no *classpath*. No Windows o separador
de classpath é `;`; no Linux/macOS é `:`.

### Windows (PowerShell)

```powershell
cd C:\Udesc\POO\oficina

# Compilar (todas as camadas)
javac -encoding UTF-8 -cp lib/sqlite-jdbc.jar -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

# Executar a aplicação gráfica
java -cp "out;lib/sqlite-jdbc.jar" apresentacao.OficinaApp
```

### Linux / macOS / Git Bash

```bash
cd caminho/para/oficina

# Compilar
javac -encoding UTF-8 -cp lib/sqlite-jdbc.jar -d out $(find src -name "*.java")

# Executar a aplicação gráfica
java -cp "out:lib/sqlite-jdbc.jar" apresentacao.OficinaApp
```

Na **primeira execução** o banco `oficina.db` é criado e populado com dados de exemplo.
Nas execuções seguintes os dados gravados são recarregados do banco (a persistência é
demonstrada fechando e reabrindo a aplicação).

---

## Persistência (banco de dados)

- **SGBD:** SQLite (banco em arquivo único `oficina.db`, sem servidor).
- **Driver:** `org.xerial:sqlite-jdbc` (em `lib/sqlite-jdbc.jar`).
- **Schema:** criado automaticamente por `ConexaoBD.inicializar()`; o DDL também está em
  `src/persistencia/schema.sql` para referência. Datas são gravadas como inteiros (epoch ms).
- **DAOs:** um por entidade, com operações de inserir/atualizar/listar e resolução das
  chaves estrangeiras na leitura.
- **Estratégia:** o `Sistema` carrega todo o estado do banco ao iniciar (reconstruindo o
  grafo de objetos) e grava no banco a cada operação (*write-through*).

---

## Demo de console (opcional)

A classe `negocio.Main` é uma demonstração da camada de negócio sem interface gráfica:

```bash
java -cp "out;lib/sqlite-jdbc.jar" negocio.Main
```

---
