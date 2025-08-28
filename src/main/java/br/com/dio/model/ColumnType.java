package br.com.dio.model;

public enum ColumnType {
    INICIAL,    // A primeira coluna do board, onde os cards são criados.
    PENDENTE,   // Colunas intermediárias para tarefas em andamento.
    FINAL,      // A penúltima coluna, para tarefas concluídas.
    CANCELAMENTO // A última coluna, para tarefas canceladas.
}
