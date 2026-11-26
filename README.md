# Guia das Ervas - Projeto Final PROO

O Guia das Ervas é um sistema informativo sobre ervas medicinais e saberes ancestrais, com o objetivo de fornecer as informações de forma rápida e detalhada.

Obs: Por enquanto sem banco de dados: o `ErvaDAO` guarda tudo em memória.

## Como rodar

Demonstração em console (com Java 17+):

    mvn compile
    java -cp target/classes guiadaservas.visao.Principal

Testes unitários (JUnit 5):

    mvn test

## Divisão das Camadas

- `visao`: telas (por enquanto, só um console de teste)
- `bo`: regras de negócio
- `vo`: objetos de dados (Erva, Sintoma, Fornecedor, Usuario...)
- `dao`: acesso aos dados (em memória, depois MySQL)
- `estrategia`: pesquisa por erva e por sintoma (padrão Strategy)
- `excecao`: exceções próprias do negócio
