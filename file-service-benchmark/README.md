# Exercício de um serviço de leitura de arquivo com três modelos de concorrência

O cliente envia uma linha no formato:

```text
READ <numero-da-linha>
```

O servidor responde:

```text
OK <conteudo-da-linha>
```

ou

```text
ERR <mensagem>
```

## Versões implementadas

1. `SingleThreadedFileServer`: aceita uma conexão e processa a requisição antes de aceitar a próxima.
2. `ThreadPerRequestFileServer`: cria uma nova thread para cada conexão/requisição.
3. `ThreadPoolFileServer`: usa ExecutorService com Executors.newFixedThreadPool(poolSize).

## Compilar

```bash
javac -d out src/*.java
```

## Gerar arquivo de dados

```bash
./scripts/generate-data.sh 10000 data.txt
```

## Executar servidores

Em terminais separados:

```bash
java -cp out SingleThreadedFileServer 9001 data.txt
java -cp out ThreadPerRequestFileServer 9002 data.txt
java -cp out ThreadPoolFileServer 9003 data.txt 8
```

## Testar manualmente

```bash
printf 'READ 10\n' | nc 127.0.0.1 9001
```

## Medir vazão

```bash
java -cp out BenchmarkClient 127.0.0.1 9001 64 10 10000
java -cp out BenchmarkClient 127.0.0.1 9002 64 10 10000
java -cp out BenchmarkClient 127.0.0.1 9003 64 10 10000
```

Parâmetros do benchmark:

```text
<host> <porta> <concorrencia> <duracao-segundos> <maior-numero-de-linha>
```

## Observação sobre thread safety

O serviço de leitura usa apenas o caminho do arquivo como estado compartilhado. Cada chamada abre seu próprio fluxo de leitura e usa variáveis locais confinadas à thread. Como o servidor apenas lê o arquivo, e não o modifica, não há variável mutável compartilhada a ser protegida no fluxo principal de atendimento.
