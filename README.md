# Sistema de Folha de Pagamento — Mercadinho Fapa

Trabalho Integrador (A1/A3) da disciplina **Garantia da Qualidade de Software** — Centro Universitário Ritter dos Reis (Campus Fapa).

Aplicação web para cadastro de funcionários, cálculo da remuneração por categoria e geração/consulta da folha de pagamento mensal.

**Equipe:** Guilherme Belotto, Kauã Garcia e Leonardo Trinca.

## Funcionalidades

- Login com perfil **RH** ou **Funcionário** (senhas com BCrypt).
- RH: cadastro, consulta, edição, alteração de salário-base e parâmetros, ativação e inativação de funcionários.
- RH: geração da folha por mês/ano (somente funcionários ativos, sem duplicar o período), com confirmação das vendas e da quantidade produzida do período, e consulta das folhas anteriores.
- Funcionário: consulta do próprio salário, dos demonstrativos e do histórico de pagamentos.
- A folha guarda os parâmetros e valores usados no cálculo; alterações futuras de salário não modificam folhas anteriores.

### Categorias de remuneração

| Categoria | Fórmula |
|---|---|
| Padrão | Salário-base |
| Comissionado | Salário-base + (Total de vendas × Percentual de comissão ÷ 100) |
| Por produção | Salário-base + (Quantidade produzida × Valor unitário) |

Cargos: Gerente, Caixa, Repositor e RH (o cargo RH recebe o perfil RH). O sistema não calcula impostos, contribuições ou descontos.

## O que precisa estar instalado

| Programa | Versão | Para que serve | Como conferir |
|---|---|---|---|
| **JDK (Java)** | 17 ou superior (testado com Java 22) | compilar e executar o sistema | `java -version` |
| **Apache Maven** | 3.9 ou superior | baixar dependências, compilar e testar | `mvn -v` |
| **PostgreSQL** | 14 ou superior (usamos a 16) | banco de dados | `psql --version` |
| **Git** | qualquer versão recente | baixar o projeto do GitHub | `git --version` |
| Navegador | Chrome, Edge ou Firefox | acessar o sistema | — |

Observações:
- O Maven baixa as bibliotecas (Spring Boot, JPA etc.) da internet na primeira execução.
- Quando não é possível instalar programas, o PostgreSQL e o Maven têm versões em `.zip` que não precisam de instalador nem de administrador (veja "Sem permissão de administrador").
- Os testes automáticos (`mvn test`) usam um banco em memória (H2) e **não precisam** do PostgreSQL.

## Como rodar (cmd do Windows)

Execute um comando por vez.

### 1. Baixar o projeto
```cmd
git clone https://github.com/1belotto/Projeto_FolhaPagamento-main.git
cd Projeto_FolhaPagamento-main\05_Codigo_Fonte
```

### 2. Criar o banco de dados
Com o PostgreSQL instalado e em execução, abra o cmd e crie um banco vazio chamado `folha_fapa` (informe a senha do usuário `postgres` quando solicitado):
```cmd
"C:\Program Files\PostgreSQL\16\bin\createdb.exe" -U postgres folha_fapa
```
Ajuste `16` para a versão instalada. Se o `psql` estiver no PATH, basta `createdb -U postgres folha_fapa`.

As tabelas são criadas pela própria aplicação na primeira execução (Hibernate, `ddl-auto=update`). O arquivo `06_Banco_Dados/schema.sql` é apenas uma referência do modelo.

### 3. Conferir a conexão com o banco
A aplicação usa, por padrão, o arquivo `05_Codigo_Fonte/src/main/resources/application.properties`:

| Configuração | Valor padrão |
|---|---|
| URL | `jdbc:postgresql://localhost:5432/folha_fapa` |
| Usuário | `postgres` |
| Senha | `postgres` |

Se o seu PostgreSQL tiver outra senha, porta ou banco, **não edite o arquivo para não enviar senha ao GitHub**. Defina variáveis de ambiente antes de executar (valem somente para a janela do cmd aberta):
```cmd
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/folha_fapa
set SPRING_DATASOURCE_USERNAME=postgres
set SPRING_DATASOURCE_PASSWORD=sua_senha
```

### 4. Executar o sistema

Achar a pasta do projeto:
dir /s /b C:\Users\GUILHERME\pom.xml

Ativar o Java 17 nesta janela:
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot

set PATH=%JAVA_HOME%\bin;%PATH%

set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8

Entrar na pasta e conferir:
cd /d C:\Users\GUILHERME\Downloads\Projeto_FolhaPagamento\Projeto_FolhaPagamento

dir pom.xml
(O dir precisa listar o pom.xml. Se não listar, você está na pasta errada.)

Rodar:
mvn spring-boot:run

Aguarde a mensagem `Started FolhaApplication` e acesse **http://localhost:8080**. Para encerrar, use `Ctrl + C`.

Na primeira execução, com o banco vazio, o sistema cria dados fictícios de exemplo.

### Usuários de exemplo
Senha de todos: `Fapa@2026`

| Usuário | Perfil | Funcionário | Categoria |
|---|---|---|---|
| `rh` | RH | Maria Souza (MF001) | Padrão |
| `joao` | Funcionário | João da Silva (MF002) | Padrão |
| `ana` | Funcionário | Ana Pereira (MF003) | Comissionado |
| `pedro` | Funcionário | Pedro Lima (MF004) | Por produção |

Use dados fictícios; não use senhas reais.

Caso você já tenha o sistema instalado, para iniciar basta dar os seguintes comandos: 
"%PGBIN%\pg_ctl.exe" -D %USERPROFILE%\pg-fapa\data -o "-p 5433" -l %USERPROFILE%\pg-fapa\log.txt start
para ligar o banco.
java -jar "C:\Users\1292512144\Downloads\Projeto_FolhaPagamento\Projeto_FolhaPagamento\target\folha-1.0.0.jar" --spring.datasource.url=jdbc:postgresql://localhost:5433/folha_fapa --spring.datasource.password=postgres
para ligar o sistema.

### 5. Executar os testes automáticos
```cmd
mvn clean test
```
Os testes cobrem o cálculo da remuneração, as regras do cadastro, a geração da folha e o controle de acesso. O relatório de cobertura (JaCoCo) é gerado em `target\site\jacoco\index.html`.

### Sem permissão de administrador
- **PostgreSQL em `.zip`:** baixe os binários do PostgreSQL 16 para Windows (EDB), extraia e use:
  ```cmd
  set PGB=%USERPROFILE%\pg16\pgsql\bin
  "%PGB%\initdb.exe" -D "%USERPROFILE%\pgdata" -U postgres -A trust -E UTF8
  "%PGB%\pg_ctl.exe" -D "%USERPROFILE%\pgdata" -o "-p 5433" -l "%USERPROFILE%\pg.log" start
  "%PGB%\createdb.exe" -U postgres -p 5433 folha_fapa
  set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/folha_fapa
  ```
  Esse banco local usa a porta 5433 e dispensa senha (apenas para estudo). Para parar: `"%PGB%\pg_ctl.exe" -D "%USERPROFILE%\pgdata" stop`.
- **Maven em `.zip`:** extraia o Apache Maven e execute `<pasta>\bin\mvn.cmd` no lugar de `mvn`.

### Problemas comuns
| Mensagem | Causa e solução |
|---|---|
| `'mvn' não é reconhecido` | Maven não instalado ou fora do PATH; use o caminho completo do `mvn.cmd`. |
| `autenticação do tipo senha falhou` | Senha do PostgreSQL diferente da configurada; defina `SPRING_DATASOURCE_PASSWORD`. |
| `Connection refused` / `Connection to localhost:5432 refused` | PostgreSQL parado ou em outra porta; inicie o serviço ou ajuste `SPRING_DATASOURCE_URL`. |
| `database "folha_fapa" does not exist` | Crie o banco (passo 2). |
| `Port 8080 was already in use` | Outra aplicação usa a porta 8080; encerre-a ou execute com `-Dspring-boot.run.arguments=--server.port=8081`. |

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem e backend | Java 17 e Spring Boot 3.3 |
| Interface web | HTML5, CSS3 e Thymeleaf |
| Segurança | Spring Security (BCrypt) |
| Persistência | Spring Data JPA e PostgreSQL |
| Dependências e build | Maven |
| Testes | JUnit 5, Mockito, H2 (em memória) e JaCoCo |
| Versionamento | Git e GitHub |

## Estrutura do repositório

```
01_Requisitos/      Documento de Visão, ERS e matriz de rastreabilidade
02_Analise/         Diagramas UML e fontes editáveis
03_Projeto/         Documento de Arquitetura
04_Testes/          Plano de Testes e casos de teste
05_Codigo_Fonte/    Aplicação Spring Boot (pom.xml e src/)
06_Banco_Dados/     schema.sql (modelo atual) e modelo_A1_referencia/ (scripts do modelo da A1)
10_Qualidade/       PGQ, EAP, registro de defeitos e decisões
```

Pacotes Java (`05_Codigo_Fonte/src/main/java/com/fapa/folha`): `config`, `controller`, `model`, `repository` e `service` (com `service/calculo` para as três categorias).

## Situação do projeto

- A1 (documentação): entregue; versão corrigida após a avaliação do professor.
- A3: aplicação implementada (login, cadastro, cálculo, folha e telas). A execução formal dos casos de teste, o registro de defeitos, os manuais e o relatório final estão em andamento. Nenhum resultado de teste é registrado sem execução.
- Pontos a alinhar entre código e documentação da A1: matrícula numérica, nome com pelo menos duas palavras e salário-base maior que zero.

## Histórico de alterações

### 26/11/2026
- Adicionada a aplicação Spring Boot em `05_Codigo_Fonte`: entidades (`Funcionario`, `Usuario`, `FolhaPagamento`, `ItemFolha`), cálculo das três categorias, regras de cadastro e de geração da folha, telas Thymeleaf, segurança por perfil e testes automatizados.
- `06_Banco_Dados/schema.sql` passa a refletir o modelo da aplicação; os scripts do modelo da A1 foram movidos para `06_Banco_Dados/modelo_A1_referencia/`.
- README atualizado com requisitos de instalação e instruções de execução.

### 04/11/2026
- Remoção do protótipo antigo de cadastro e dos arquivos gerados por ferramentas; `.gitignore` atualizado.

## Decisões de projeto

- O perfil é definido pelo cargo: RH recebe o perfil RH; os demais cargos recebem o perfil Funcionário, que só consulta os próprios dados.
- A folha gerada preserva um registro dos dados usados no cálculo e não é alterada por mudanças posteriores.
- Funcionários são ativados ou inativados, não excluídos.

Consulte `10_Qualidade/Registro_Decisoes_Projeto.docx` e `01_Requisitos/Matriz_Rastreabilidade_Revisada.xlsx`.
