# Questão 2 — Backup e restauração com Command

Controle remoto universal em Java 17, usando somente a biblioteca padrão. O backup é um histórico de comandos: restaurar significa reconstruir as ações e executá-las em receptores novos, na ordem original.

## Compilar e demonstrar no PowerShell

Execute na raiz deste repositório com JDK 17 ou superior. `--release 17` mantém a compatibilidade com Java 17. O argumento de encoding da JVM mantém os acentos da saída em UTF-8.

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 -d out src/*.java
if ($LASTEXITCODE -ne 0) { throw 'Falha na compilação' }

# Um nome novo a cada demonstração; reutilize o mesmo arquivo nos dois modos.
$arquivo = "out/demo-$([guid]::NewGuid().ToString('N')).txt"
java '-Dfile.encoding=UTF-8' -cp out Main gravar $arquivo
if ($LASTEXITCODE -ne 0) { throw 'Falha ao gravar' }
Get-Content -LiteralPath $arquivo
$antes = (Get-FileHash -Algorithm SHA256 -LiteralPath $arquivo).Hash

# Esta chamada inicia outra JVM, com novos dispositivos no estado padrão.
java '-Dfile.encoding=UTF-8' -cp out Main restaurar $arquivo
if ($LASTEXITCODE -ne 0) { throw 'Falha ao restaurar' }
$depois = (Get-FileHash -Algorithm SHA256 -LiteralPath $arquivo).Hash
$antes -eq $depois   # True: o histórico foi preservado.
```

`gravar <arquivo>` cria exclusivamente um arquivo novo e executa 15 ações nos sete receptores. Um destino existente é rejeitado, com pedido para escolher outro caminho. O diretório de destino deve existir; os exemplos usam `out/`, já criado na compilação.

`restaurar <arquivo>` imprime os estados iniciais, lê e valida o histórico inteiro, reexecuta as ações e imprime o estado restaurado. Não abre o histórico para escrita. Qualquer erro de uso, leitura, escrita ou validação encerra o processo com código 1; sucesso retorna 0. Uma linha inválida informa seu número e impede toda a reexecução.

O estado final dos dois modos é:

```text
Light: ligada=true
CeilingFan: velocidade=HIGH
GarageDoor: movimento=STOPPED
TV: ligada=true, canal=3, volume=25
Sound: ligado=true, fonte=CD, volume=30
Hottub: circulando=true, jatos=true, temperatura=38
SecurityControl: armado=true
```

A TV recebe volume 10 na sétima ação e volume 25 na última. A segunda atribuição prevalece, demonstrando por que a ordem do histórico importa.

## Onde está o padrão

| Papel | Arquivo e responsabilidade |
| --- | --- |
| Command | `src/Command.java`: contrato `execute()` e metadados para persistência. |
| Comandos concretos | `src/LightCommand.java`, `src/CeilingFanCommand.java`, `src/GarageDoorCommand.java`, `src/TVCommand.java`, `src/SoundCommand.java`, `src/HottubCommand.java`, `src/SecurityControlCommand.java`: um comando parametrizado por receptor, com enum de operações e delegação em `execute()`. |
| Invocador | `src/RemoteControl.java`: `press()` executa e chama `store()`; `replay()` apenas executa a lista validada, sem regravar. |
| Receptores | `src/Light.java`, `src/CeilingFan.java`, `src/GarageDoor.java`, `src/TV.java`, `src/Sound.java`, `src/Hottub.java`, `src/SecurityControl.java`: mantêm o estado e realizam as ações. |
| Criação dos receptores | `src/Devices.java`: cada instância cria os sete dispositivos no estado padrão e fornece seus estados para impressão. |
| Backup e leitura | `src/CommandHistory.java`: **`store(Command)`** e **`load(Path, Devices)`**. `load()` reconstrói todos os comandos; a execução acontece depois, em `RemoteControl.replay()`. |
| Formato e reconstrução | `src/CommandCodec.java`: converte texto em comandos associados aos receptores fornecidos, sem executar ações. |
| Demonstração | `src/Main.java`: seleciona o modo e monta a sequência de comandos. |

Os comandos são records imutáveis. `CommandChecks` e seus construtores rejeitam parâmetros inválidos antes da execução. As operações que alteram estado no programa passam por comandos; `CeilingFan.getSpeed()` é somente consulta.

## Operações e estados

| Receptor / ID | Operações do receptor | Estado inicial |
| --- | --- | --- |
| Light / `light` | `on()`, `off()` | Desligada. |
| CeilingFan / `fan` | `high()`, `medium()`, `low()`, `off()`, consulta `getSpeed()` | Velocidade OFF. |
| GarageDoor / `garage` | `up()`, `down()`, `stop()` | Movimento STOPPED. |
| TV / `tv` | `on()`, `off()`, `setInputChannel(int)`, `setVolume(int)` | Desligada, canal 1, volume 0. |
| Sound / `sound` | `on()`, `off()`, `setCd()`, `setDvd()`, `setRadio()`, `setVolume(int)` | Desligado, RADIO, volume 0. |
| Hottub / `hottub` | `circulate()`, `jetsOn()`, `jetsOff()`, `setTemperature(int)` | Sem circulação, jatos desligados, 20 graus. |
| SecurityControl / `security` | `arm()`, `disarm()` | Desarmado. |

A garagem representa somente movimento, sem simular posição ou passagem do tempo. `circulate()` ativa a circulação. Canal deve ser positivo, volume fica entre 0 e 100 e temperatura entre 10 e 40 graus; limites escolhidos para esta simulação. Os campos são independentes: ajustar volume não liga automaticamente o aparelho.

## Formato do histórico

Texto UTF-8, sem cabeçalho, com uma ação por linha. Os IDs e operações diferenciam maiúsculas de minúsculas. Não há espaços ao redor dos campos.

```text
light|ON
tv|SET_INPUT_CHANNEL|3
tv|SET_VOLUME|10
tv|SET_VOLUME|25
```

As operações usam os nomes dos enums de cada comando: `ON`, `OFF`, `HIGH`, `MEDIUM`, `LOW`, `UP`, `DOWN`, `STOP`, `SET_INPUT_CHANNEL`, `SET_VOLUME`, `SET_CD`, `SET_DVD`, `SET_RADIO`, `CIRCULATE`, `JETS_ON`, `JETS_OFF`, `SET_TEMPERATURE`, `ARM` e `DISARM`, conforme o receptor. Somente canal, volume e temperatura recebem um parâmetro inteiro.

`store()` escreve e descarrega o buffer após cada ação. `load()` rejeita IDs e operações desconhecidos, quantidade incorreta de campos, parâmetros ausentes, extras, não inteiros ou fora dos limites e linhas vazias. Um arquivo vazio é um histórico válido de zero ações. A lista só é disponibilizada para reexecução após a validação integral.

## Executar os testes

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac --release 17 -encoding UTF-8 -d out src/*.java tests/*.java
if ($LASTEXITCODE -ne 0) { throw 'Falha na compilação' }
java '-Dfile.encoding=UTF-8' -cp out Verification
if ($LASTEXITCODE -ne 0) { throw 'Falha nos testes de comandos e histórico' }
java '-Dfile.encoding=UTF-8' -cp out ConsoleVerification
if ($LASTEXITCODE -ne 0) { throw 'Falha nos testes de console' }
```

`Verification` exercita todas as 25 operações, estados, limites e persistência; verifica novos receptores, ordem e bytes preservados, arquivo existente e ausente e 19 registros inválidos sem execução parcial. `ConsoleVerification` inicia JVMs separadas para cada chamada do Main, compara os sete estados finais, a sequência completa e os bytes do histórico; verifica mensagens e códigos de saída. Os logs e arquivos de teste ficam em diretórios novos dentro de `out/`, ignorada pelo Git.

Para mostrar os erros manualmente após a demonstração:

```powershell
# O arquivo da demonstração já existe: deve recusar a sobrescrita.
java '-Dfile.encoding=UTF-8' -cp out Main gravar $arquivo
$LASTEXITCODE  # 1

$ausente = "out/ausente-$([guid]::NewGuid().ToString('N')).txt"
java '-Dfile.encoding=UTF-8' -cp out Main restaurar $ausente
$LASTEXITCODE  # 1

$invalido = "out/invalido-$([guid]::NewGuid().ToString('N')).txt"
@('light|ON', 'tv|SET_VOLUME|abc') | Set-Content -Encoding ASCII -LiteralPath $invalido
java '-Dfile.encoding=UTF-8' -cp out Main restaurar $invalido
$LASTEXITCODE  # 1; linha 2 inválida, sem reexecutar sequer a linha 1.
```

## Roteiro de vídeo de até um minuto

Abra `src/Command.java`, `src/TVCommand.java`, `src/RemoteControl.java`, `src/CommandHistory.java` e `src/Main.java`. Mostre o histórico gerado em `out/` e rode os dois modos.

> Este projeto simula um controle remoto universal usando Command. A interface define execute, e cada comando guarda o receptor, a operação e os parâmetros. No TVCommand, execute delega ao método correspondente da TV. O RemoteControl é o invocador: executa e chama store para registrar cada ação. No modo gravar, os sete dispositivos participam, e o volume da TV muda de 10 para 25. Em outro processo, restaurar cria receptores novos e mostra seus estados iniciais. load valida todo o arquivo e reconstrói os comandos. Depois, replay executa na ordem original, sem gravar novamente. Os sete estados finais coincidem, a TV termina em 25 e o hash confirma que o histórico permaneceu igual.

O prompt integral, a autoria, as decisões, os testes realmente executados e as correções estão em `docs/uso-ia.md`.
