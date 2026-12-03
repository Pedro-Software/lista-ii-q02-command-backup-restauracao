# Registro de uso de IA

## Prompt integral recebido

Implemente a Questão 2 — Backup e Restauração com o padrão Command da Lista Avaliativa II. Trabalhe apenas no repositório aberto no VS Code, esperado como lista-ii-q02-command-backup-restauracao. Antes de editar, confira a pasta, o estado do Git e as instruções do projeto. Preserve alterações existentes. Se a pasta pertencer claramente a outra questão ou houver um conflito com alterações minhas, informe o problema e aguarde.

Comece mostrando um plano numerado com o objetivo e a forma de validar cada etapa. Depois implemente as etapas uma por vez, sem esperar uma nova mensagem entre elas. Ao concluir cada etapa, valide o que foi feito, registre o uso da IA e faça o commit local correspondente antes de seguir. Use Java 17, biblioteca padrão e um programa de console simples, fácil de apresentar em um minuto.

REQUISITOS DA QUESTÃO

Simule um controle remoto universal. Cada operação que altera o estado de um dispositivo deve ser representada por um objeto Command com execute(). O controle remoto deve ser o invocador, e os dispositivos devem ser os receptores. Implemente todos os dispositivos e as operações do diagrama:

- Light: on(), off().
- CeilingFan: high(), medium(), low(), off(), getSpeed().
- GarageDoor: up(), down(), stop().
- TV: on(), off(), setInputChannel(), setVolume().
- Sound: on(), off(), setCd(), setDvd(), setRadio(), setVolume().
- Hottub: circulate(), jetsOn(), jetsOff(), setTemperature().
- SecurityControl: arm(), disarm().

Use parâmetros quando necessário, como canal de entrada, volume e temperatura. Trate getSpeed() como consulta ao estado do ventilador. Mantenha o estado de cada dispositivo simples e visível no console. Faça os comandos delegarem as ações aos receptores. Evite criar uma classe para cada ação se um comando parametrizado por dispositivo mantiver o padrão fácil de identificar.

BACKUP E RESTAURAÇÃO

Implemente métodos com os nomes store() e load() e deixe claro no README onde eles ficam. Durante o uso normal, o controle executa cada comando e registra a ação no disco. Use um formato de texto simples com um registro por comando, contendo a identificação do receptor, a operação e os parâmetros necessários.

Na restauração, load() deve ler o arquivo na ordem original e reconstruir os objetos Command apontando para receptores recém-criados. Em seguida, execute os comandos na mesma ordem, sem gravá-los novamente no histórico. Valide os registros antes de iniciar a reexecução. Se o arquivo estiver ausente ou houver uma linha inválida, mostre uma mensagem clara e encerre com erro. Quando pertinente, indique a linha inválida.

DEMONSTRAÇÃO NO TERMINAL

Crie um Main com dois modos que possam ser executados em processos separados:

- gravar <arquivo>: inicia os dispositivos no estado padrão, executa uma sequência de comandos que envolve os sete receptores, grava cada ação em um novo arquivo e imprime o estado final. Inclua ações com parâmetros e duas mudanças diferentes no mesmo dispositivo, como volume da TV de 10 para 25, para demonstrar que a ordem importa. Se o arquivo de destino já existir, informe que é preciso escolher outro caminho.
- restaurar <arquivo>: cria novos dispositivos, imprime o estado inicial, lê o mesmo arquivo, reexecuta os comandos em ordem e imprime o estado restaurado. O estado final precisa corresponder ao do modo gravar, e o conteúdo do arquivo deve permanecer idêntico.

Use src/ para o código. Ignore out/ no Git e mantenha os arquivos gerados da demonstração dentro de out/. No README, escreva os comandos exatos de compilação e execução no PowerShell a partir da raiz do repositório. Inclua exemplos dos modos gravar e restaurar, com um nome de arquivo novo para cada demonstração.

COMMITS E REGISTRO DO USO DE IA

Organize o trabalho nestas etapas, ajustando os nomes dos commits ao que realmente for feito:

1. Criar os sete receptores e verificar suas operações e estados.
2. Implementar a interface Command, os comandos e o controle remoto como invocador.
3. Implementar store(), load() e a reexecução do histórico.
4. Integrar os modos no Main, validar a demonstração e documentar a execução.

Registre este prompt integral em docs/uso-ia.md. Em cada etapa, acrescente o que foi orientado, as decisões tomadas, os testes que foram realmente executados e as correções reais. Identifique com clareza as alterações que o Codex fez e eventuais ajustes que eu fizer. Se eu ainda não tiver feito ajustes, registre isso. Inclua a atualização do registro no commit da etapa correspondente.

Confira o diff antes de cada commit e adicione somente os arquivos da etapa. Faça os commits locais, sem push. Se o ambiente impedir o uso do terminal ou do Git, respeite as restrições, conclua o trabalho possível e informe o que ficou pendente.

VALIDAÇÃO FINAL

- Compile e execute com o JDK disponível, usando compatibilidade com Java 17.
- Execute gravar e restaurar em duas chamadas separadas à JVM.
- Compare o estado final dos sete dispositivos nas duas execuções.
- Confirme que a TV termina com o segundo volume e que o histórico preserva a ordem.
- Compare o conteúdo do arquivo antes e depois da restauração.
- Verifique o tratamento de histórico ausente e de uma linha inválida.
- Registre apenas resultados que você observou. Se algum teste ficar pendente, indique qual e por quê.

No final, mostre os comandos para eu repetir a demonstração, um trecho da saída observada, a lista dos commits e os arquivos exatos que devo abrir no vídeo para apontar Command, execute(), store() e load(). Inclua uma sugestão de fala de até um minuto baseada no código implementado.
## Autoria e situação inicial

- Implementação e documentação realizadas pelo Codex, a pedido do usuário.
- Até este registro, o usuário não realizou ajustes no código.
- Pasta confirmada: lista-ii-q02-command-backup-restauracao. Git inicialmente sem commits e sem arquivos de trabalho. Nenhum AGENTS.md encontrado na pasta ou nos diretórios ancestrais.
- Ambiente observado: java e javac 17.0.12. Commits somente locais, sem push.

## Etapa 1 — Receptores

- Orientação: criar os sete receptores e verificar todas as operações e estados.
- Codex criou Device, Devices e os sete receptores em src/, testes em tests/Verification.java e .gitignore para /out/.
- Decisões: booleanos e enums para estados; garagem representa movimento (UP/DOWN/STOPPED), sem simulação de tempo; canal positivo; volumes de 0 a 100; temperatura de 10 a 40 graus. Esses limites são decisões didáticas, não requisitos adicionais do enunciado. getSpeed() apenas consulta o estado.
- Validação executada: `javac --release 17 -encoding UTF-8 -d out src/*.java tests/Verification.java` e `java -cp out Verification`, usando o JDK 17.0.12.
- Resultado observado: compilação bem-sucedida; teste confirmou todas as operações dos sete receptores e rejeição de parâmetros fora dos limites.
- Correções: nenhuma foi necessária após essa validação.
- Ajustes do usuário até esta etapa: nenhum.

## Etapa 2 — Command e invocador

- Orientação: encapsular todas as operações que alteram estado em objetos Command, delegando aos receptores pelo controle remoto.
- Codex criou Command, sete comandos (um por receptor), CommandChecks e RemoteControl.press(). Os comandos são records imutáveis com enums de operações; somente TV, Sound e Hottub aceitam parâmetro inteiro quando necessário.
- Decisões: validar os comandos no construtor, antes de executar; expor metadados do comando para a persistência da próxima etapa. getSpeed() permanece uma consulta do receptor, sem comando.
- Validação executada: recompilação com `javac --release 17 -encoding UTF-8 -d out src/*.java tests/Verification.java` e execução de `java -cp out Verification`.
- Resultado observado: testes dos receptores continuam passando; todas as operações foram invocadas por comandos pelo RemoteControl; parâmetros ausentes, extras e fora dos limites foram rejeitados.
- Correções: nenhuma foi necessária após essa validação.
- Ajustes do usuário até esta etapa: nenhum.

## Etapa 3 — Persistência e reexecução

- Orientação: implementar store(), load(), validação integral do histórico e reexecução ordenada em receptores novos, sem regravar.
- Codex criou CommandCodec e CommandHistory. store(Command) grava e descarrega o buffer por ação; load(Path, Devices) abre apenas para leitura, reconstrói todos os objetos e só retorna se o arquivo inteiro for válido. RemoteControl.press() executa e registra; RemoteControl.replay() executa a lista sem acessar o escritor.
- Decisões: UTF-8 e formato `receptor|OPERACAO[|inteiro]`, identificação fixa dos sete receptores; CREATE_NEW para impedir sobrescrita. Arquivo vazio representa zero ações. Linhas em branco, operações/receptores desconhecidos e parâmetros inválidos são rejeitados com número da linha. Falta de arquivo gera mensagem específica.
- Validação executada: `javac --release 17 -encoding UTF-8 -d out src/*.java tests/Verification.java` e `java '-Dfile.encoding=UTF-8' -cp out Verification`.
- Resultados observados: as 25 operações de alteração de estado foram gravadas e reconstruídas; estados após reexecução iguais aos originais. Teste separado confirmou TV com volumes 10 e 25 nessa ordem, vínculo com receptores novos, load() sem execução, igualdade dos bytes antes/depois, rejeição de arquivo já existente e ausente. Dezenove registros inválidos na linha 2 foram rejeitados antes de alterar qualquer receptor. Arquivo vazio foi aceito.
- Correções reais: execução Java passou a usar `-Dfile.encoding=UTF-8` para exibir corretamente os acentos no terminal capturado; não houve falha funcional nos testes. A revisão do diff identificou finais CRLF após o ajuste de indentação do teste; foram normalizados para LF e `git diff --check` passou.
- Ajustes do usuário até esta etapa: nenhum.

## Etapa 4 — Console, documentação e validação final

- Orientação: integrar gravar/restaurar no Main, executar em JVMs separadas, comparar todos os estados e o arquivo e documentar a apresentação.
- Codex criou src/Main.java, tests/ConsoleVerification.java e README.md. O Main executa 15 comandos que envolvem os sete receptores, incluindo volumes 10 e 25 na TV. Restaurar cria Devices novos, imprime o estado inicial, chama load() e só depois replay(). Erros são tratados com mensagem e System.exit(1).
- Documentação: comandos exatos de PowerShell a partir da raiz, arquivo novo por demonstração usando GUID, comparação SHA-256, exemplos de erros, localização de Command/execute/store/load, estados e operações, testes e fala de até um minuto. Todos os arquivos gerados ficam em out/.
- Validação executada com JDK 17.0.12: `javac --release 17 -encoding UTF-8 -d out src/*.java tests/*.java`; `java '-Dfile.encoding=UTF-8' -cp out Verification`; `java '-Dfile.encoding=UTF-8' -cp out ConsoleVerification`. As três chamadas terminaram com código 0.
- Resultados observados: testes dos receptores, comandos e histórico passaram. O teste de console iniciou JVMs independentes para gravar e restaurar, confirmou os estados padrão antes da restauração, comparou os sete estados finais, confirmou a ordem exata das 15 ações e os volumes 10 e 25, com TV terminando em 25. Os bytes do histórico antes/depois foram idênticos.
- Casos de erro observados em JVMs independentes: destino existente, histórico ausente, linha 2 com `tv|SET_VOLUME|abc`, argumentos ausentes e modo desconhecido retornaram código 1 e mensagem correspondente. A linha inválida não produziu nenhuma reexecução e o destino existente não foi sobrescrito.
- Evidências locais: out/console-9844776966913751230/ contém demo.txt, gravar.log, restaurar.log, existente.log, ausente.log, invalido.txt, invalido.log, uso.log e modo.log. Esses arquivos foram inspecionados; git check-ignore confirmou que out/ é ignorada.
- Trecho observado nos dois estados finais: `TV: ligada=true, canal=3, volume=25`; `Hottub: circulando=true, jatos=true, temperatura=38`; `SecurityControl: armado=true`.
- Conferência adicional: o texto do prompt anexado foi comparado ao registro e sua presença integral foi confirmada, normalizando apenas as quebras de linha.
- Correções: nenhuma falha funcional foi encontrada na integração final.
- Ajustes do usuário até esta etapa: nenhum. Não há teste solicitado pendente. Diff revisado e registro incluído no commit local desta etapa; nenhum push realizado.
