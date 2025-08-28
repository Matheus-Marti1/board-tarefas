# Task Board de Console em Java

Este é um sistema de quadro de tarefas (task board) baseado em console, desenvolvido em Java. Ele permite a criação e gerenciamento de múltiplos quadros, colunas customizáveis e cartões de tarefas, com persistência de dados em um banco de dados MySQL.

Esse projeto foi criado para o desafio de projeto "Criando seu Board de Tarefas com Java" da plataforma DIO. A descrição do desafio se encontra [aqui](https://github.com/digitalinnovationone/exercicios-java-basico/blob/main/projetos/4%20-%20T%C3%A9cnicas%20Avan%C3%A7adas%2C%20Padr%C3%B5es%20e%20Persist%C3%AAncia%20(Literalmente).md).

---

## Tecnologias Utilizadas

* **Java 21:** Linguagem de programação principal.
* **Maven:** Gerenciador de dependências e build do projeto.
* **Hibernate ORM:** Framework para mapeamento objeto-relacional e persistência de dados.
* **MySQL:** Sistema de gerenciamento de banco de dados relacional.
* **Lombok:** Biblioteca para reduzir código boilerplate (getters, setters, etc.).

---

## Como Executar

1.  **Configurar o Banco de Dados:**
    * Abra o arquivo `src/main/resources/META-INF/persistence.xml`.
    * Altere as propriedades `jakarta.persistence.jdbc.url`, `jakarta.persistence.jdbc.user` e `jakarta.persistence.jdbc.password` com as credenciais do seu banco de dados MySQL.

2.  **Compilar o Projeto:**
    * Execute o comando Maven para baixar as dependências e compilar o código:
        ```bash
        mvn clean install
        ```

3.  **Executar a Aplicação:**
    * Execute a classe `Main.java` a partir da sua IDE ou via linha de comando. A aplicação iniciará no console.

---

## Funcionalidades

* **Gerenciamento de Boards:** Crie, selecione e exclua múltiplos quadros de tarefas.
* **Colunas Customizáveis:** Cada board inicia com colunas padrão ("A Fazer", "Concluído", "Cancelado") e permite a adição de colunas de status pendente (ex: "Em Andamento").
* **Gerenciamento de Cards:**
    * Crie cards com título e descrição.
    * Mova cards entre as colunas seguindo a ordem do fluxo.
    * Cancele cards a qualquer momento (exceto se já concluídos).
* **Bloqueio de Cards:**
    * Bloqueie e desbloqueie cards com justificativas.
    * Cards bloqueados não podem ser movidos ou cancelados.
* **Relatórios Avançados:**
    * **Relatório de Tempo de Conclusão:** Analisa o tempo total que cada card concluído levou, detalhando a duração em cada coluna.
    * **Relatório de Bloqueios:** Exibe um histórico completo de todos os bloqueios, incluindo motivos, datas e a duração total de cada impedimento.
