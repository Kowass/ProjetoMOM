# Projeto MOM — Middleware Orientado a Mensagens (Pub/Sub IoT)

Simulação de uma rede de **sensores IoT** que trocam informações com **clientes** através
de um **Middleware Orientado a Mensagens** no modelo **Publish/Subscribe**.

- **Broker:** Apache ActiveMQ "Classic" (embarcado, sem instalação separada).
- **Sensores:** publicam leituras no broker quando um limite é atingido ou ultrapassado.
- **Clientes:** descobrem os tópicos disponíveis, assinam os que quiserem e exibem as
  mensagens recebidas indicando o sensor de origem e o valor lido.
- **UI:** Swing + FlatLaf (tema dark).
- **Java 21 · Maven Wrapper (sem instalação de Maven).**

Disciplina: Programação Paralela e Distribuída — IFCE (Prof. Cidcley T. de Souza).

---

## Pré-requisito

Apenas **JDK 21 ou superior** instalado. **Não é necessário instalar o Maven** — o projeto
inclui o Maven Wrapper (`mvnw.cmd`), que baixa e usa o Maven automaticamente.

---

## Como compilar

Abra um terminal na pasta raiz do projeto e execute:

```bat
.\mvnw.cmd clean package -q
```

> Na primeira execução o wrapper baixa o Maven (~10 MB). As dependências do projeto
> (ActiveMQ, FlatLaf) são baixadas uma única vez e ficam em cache.

Ao final, o executável é gerado em:

```
target\projeto-mom.jar
```

---

## Como executar

O `.jar` é um **fat-jar** único que contém todas as dependências. Um único arquivo serve
para os três papéis do sistema. Abra **3 terminais** na pasta do projeto e execute na
ordem abaixo (o broker deve estar no ar antes dos demais).

### Terminal 1 — Broker

```bat
java -jar target\projeto-mom.jar broker
```

Aguarde a mensagem:

```
Broker MOM ativo em tcp://localhost:61616
```

### Terminal 2 — Sensores

```bat
java -jar target\projeto-mom.jar sensor
```

### Terminal 3 — Cliente

```bat
java -jar target\projeto-mom.jar client
```

> Pode abrir quantas janelas de cliente quiser, cada uma em seu próprio terminal.

### Atalhos (clique-duplo)

Os scripts em `scripts\` fazem o mesmo:

| Arquivo | Papel |
|---|---|
| `scripts\run-broker.bat` | inicia o broker |
| `scripts\run-sensor.bat` | abre a aplicação de Sensores |
| `scripts\run-client.bat` | abre um Cliente |

---

## Estratégia de tópicos

Um **tópico por sensor**, com nomenclatura hierárquica:

```
sensor.<tipo>.<id>      ex.: sensor.temperatura.1
```

O cliente pode assinar no nível desejado usando os wildcards do ActiveMQ:

| Padrão | Resultado |
|---|---|
| `sensor.temperatura.1` | um sensor específico |
| `sensor.temperatura.>` | todas as temperaturas |
| `sensor.>` | todos os sensores de todos os tipos |

---

## Alertas de limite

| Cor do painel | Evento | Descrição |
|---|---|---|
| Verde | — | Leitura dentro dos limites |
| Âmbar | `NO_LIMITE_MIN` / `NO_LIMITE_MAX` | Leitura exatamente no limite |
| Vermelho | `ABAIXO_MIN` / `ACIMA_MAX` | Limite ultrapassado |

---

## Estrutura do código

```
src/main/java/br/edu/ifce/mom/
├── Main.java                  dispatcher: broker | sensor | client
├── broker/BrokerLauncher      broker ActiveMQ embarcado
├── common/
│   ├── MeasureType            enum dos tipos (temperatura/umidade/velocidade)
│   ├── Topics                 nomenclatura sensor.<tipo>.<id> e wildcards
│   ├── SensorReading          leitura (sensorId, tipo, valor, evento, momento)
│   ├── ReadingCodec           (de)serialização via propriedades JMS
│   └── JmsSupport             URL e ConnectionFactory do broker
├── sensor/
│   ├── model/Sensor           estado + detecção de violação de limites
│   ├── jms/SensorPublisher    publica no tópico do sensor
│   └── ui/SensorFrame, SensorPanel
└── client/
    ├── jms/TopicBrowser       descoberta dinâmica (DestinationSource)
    ├── jms/TopicSubscriber    assinatura de tópico/wildcard
    └── ui/ClientFrame
```

---
Felipe de Sousa Alves