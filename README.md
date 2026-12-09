# Guia das Ervas

O Guia das Ervas é um sistema informativo sobre ervas medicinais e saberes ancestrais, com o objetivo de fornecer as informações de forma rápida e detalhada.

## Como rodar

Precisa do Java 17 ou mais novo e do Maven.
    mvn compile exec:java

Ou abra `Principal.java` no VS Code e clique em Run. Rode sempre a partir da pasta do projeto,
para ele achar as pastas `config` e `imagens`.

Na primeira execução o programa cria o administrador de exemplo e algumas ervas de teste:
`admin@guiadaservas.com` / `123456`. Qualquer pessoa também pode criar uma conta de visitante.
Se o MySQL não estiver disponível, o programa avisa o motivo e roda só com dados em memória
(eles somem ao fechar).

## Testes

    mvn test

Os testes de BO rodam sem banco. Os testes de DAO usam o banco `guiadaservas_teste` e apagam
tudo dele a cada execução; se o MySQL não estiver configurado, eles são pulados.

## O que dá para fazer

Visitante: pesquisar por erva ou por sintoma, ver a ficha completa (função, preparo, uso,
contraindicações, foto e referência científica) e ser levado ao fornecedor da erva.

Administrador: possui todas as permissões do visitante, mais cadastrar, listar, editar e excluir ervas, sintomas, fornecedores e usuários (menu "Administração").

## Divisão das Camadas

- `visao`: telas do terminal (`Principal` inicia tudo)
- `bo`: regras de negócio (ErvaBO, SintomaBO, FornecedorBO, UsuarioBO)
- `vo`: objetos de dados (Erva, Sintoma, Fornecedor, Usuario...)
- `dao`: acesso aos dados. Cada DAO é uma interface com duas versões: `...Jdbc` (MySQL) e
  `...Memoria` (lista). `ConexaoBanco` é o Singleton que cuida da conexão
- `estrategia`: pesquisa por erva e por sintoma (padrão Strategy)
- `excecao`: exceções próprias do negócio e `ErroPersistenciaException` (falha de banco)
- `util`: ajudas pequenas (ex.: tirar acento e maiúscula nas buscas)