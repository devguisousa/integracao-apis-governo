# Integração

Módulo de integração para um sistema de gestão de corretora de seguros. Ele consulta APIs públicas oficiais do governo e devolve os dados já no formato do nosso sistema. Não tem banco de dados: quem guarda ou usa as informações é o sistema que chama este módulo.

Feito em Java 21 com Spring Boot 4.1.1 e Maven.

## Como rodar

```
./mvnw spring-boot:run
```

Sobe na porta 8080. Para rodar os testes:

```
./mvnw test
```

## Endpoints

### Municípios por UF (IBGE)

```
GET /integracoes/ibge/estados/{uf}/municipios
```

```
GET /integracoes/ibge/estados/sp/municipios
[{"codigoIbge":3500105,"nome":"Adamantina","uf":"SP"}, ...]
```

### Índices econômicos (Banco Central, SGS)

```
GET /integracoes/bcb/indices/{indice}?quantidade=12
```

Índices aceitos: `ipca`, `igpm` e `selic`. A quantidade vai de 1 a 20 (padrão 12) e retorna os últimos valores da série.

```
GET /integracoes/bcb/indices/ipca?quantidade=3
[{"indice":"IPCA","data":"2026-08-01","valor":-0.32}, ...]
```

### Cotação do dólar (Banco Central, PTAX)

```
GET /integracoes/bcb/dolar?data=2026-12-04
```

Sem o parâmetro `data`, devolve a última cotação disponível (volta até 7 dias, por causa de fins de semana e feriados).

```
{"data":"2026-12-04","compra":5.69280,"venda":5.69340}
```

## Erros

Todos vêm no mesmo formato:

```
{"status":404,"erro":"UF não encontrada: XX","data":"2026-12-06T09:02:42"}
```

| Status | Quando |
|---|---|
| 400 | UF, índice, quantidade ou data inválidos |
| 404 | Consulta válida, mas sem resultado (UF que não existe, dia sem cotação) |
| 502 | A fonte externa está fora do ar, demorou demais ou recusou a consulta |
| 500 | Erro inesperado nosso |

## Configuração

Em `src/main/resources/application.properties` ficam a URL base e os timeouts de cada API:

```
ibge.url-base=https://servicodados.ibge.gov.br/api/v1/localidades
ibge.timeout-conexao=3s
ibge.timeout-leitura=10s
```

O mesmo vale para `bcbsgs.*` e `bcbptax.*`.

## Como o código está organizado

```
br.com.corretora.integracao
├── ibge        IbgeClient, IbgeService, IbgeController e os DTOs
├── bcbsgs      índices econômicos (IPCA, IGP-M, Selic)
├── bcbptax     cotação do dólar
└── excecao     exceções e o tratador de erros
```

Cada API fica no seu pacote, e só o `Client` daquele pacote conhece a API externa. Cada integração tem dois DTOs: um com o formato que a API devolve e outro com o formato que o nosso sistema entrega. O `Service` faz a conversão e as validações. Para chamar as APIs é usado o `RestClient`.

Se o sistema que vai usar este módulo preferir não chamar por HTTP, dá para copiar o pacote da integração junto com o pacote `excecao`. O `Controller` é opcional.

## Fontes

Todas são oficiais, abertas e não pedem chave de acesso.

| Fonte | Documentação |
|---|---|
| IBGE, API de Localidades | https://servicodados.ibge.gov.br/api/docs/localidades |
| Banco Central, SGS | https://dadosabertos.bcb.gov.br (série 433 IPCA, 189 IGP-M, 432 meta Selic) |
| Banco Central, PTAX | https://olinda.bcb.gov.br/olinda/servico/PTAX/versao/v1/documentacao |

O Banco Central limita a consulta dos últimos valores de uma série a 20 registros. Não encontrei limite de requisições documentado nas três fontes.

## O que ficou de fora

- **ANS (operadoras de planos de saúde):** não achei uma API aberta e documentada. O que existe é um CSV, e ele traz nomes de pessoas físicas.
- **SUSEP (corretores):** a API é só para seguradoras autorizadas e consulta por CPF.
- **Portal da Transparência (seguro-desemprego e seguro-defeso):** exige chave e traz dados de pessoas físicas.
- **Tabela FIPE, CNPJ e CEP:** não têm API oficial gratuita.

## Ideias para depois

- Cache para os municípios, que quase não mudam.
- Teste do timeout de leitura com um servidor lento.
