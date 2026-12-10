# Chamadas recebidas

Atividade Prática 04 de Programação para Dispositivos Móveis, ministrada pelo professor Lucas Marques da Cunha no curso de Ciência da Computação da UNIR. O aplicativo amplia o projeto `ChamadasRecebidas` construído na videoaula.

Cada telefone aparece uma vez na lista, com nome e total de ligações recebidas. A primeira ligação cadastra o telefone como **Desconhecido**. As próximas incrementam o total. O usuário pode editar o nome ou excluir o registro. Os dados ficam salvos no SQLite.

## Código

- `NumberReceiver` recebe o evento de telefonia e registra a chamada durante o toque.
- `DbContract` define a tabela e suas colunas. `DbHelper` cria, consulta e atualiza o banco SQLite por meio de `SQLiteOpenHelper`, `ContentValues` e `Cursor`.
- `IncomingNumber` guarda os dados de uma linha. `RecyclerAdapter` exibe a lista em `RecyclerView`.
- `MainActivity` solicita permissões, atualiza a lista e abre os diálogos de edição e exclusão. A tela e as linhas estão em `activity_main.xml` e `item_view.xml`.

## Executar

1. Abra a pasta `ChamadasRecebidas` no Android Studio. Use JDK 17 ou 21 e instale o Android SDK 35 e o Build Tools 35.0.0.
2. Sincronize o Gradle. O projeto inclui o Gradle Wrapper 8.9 e usa o Android Gradle Plugin 8.7.3.
3. Execute em um dispositivo com telefonia ou no Android Emulator. O SDK mínimo é 24. Um AVD de telefone com Android 11 (API 30) ou Android 15 (API 35) serve para a demonstração.
4. Na tela inicial, toque em **Conceder permissões** e autorize **Telefone** e **Registro de chamadas**. `READ_PHONE_STATE` recebe os estados e `READ_CALL_LOG` permite que o Android inclua o número. Use a instalação pelo Android Studio ou pelo ADB, que permite conceder essas permissões no AVD.

Para compilar e instalar pelo terminal no Linux ou macOS, com o emulador ligado:

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

No Windows, execute `gradlew.bat :app:assembleDebug`. Abra o app pelo menos uma vez antes de chamar. Se usar **Forçar parada**, abra-o novamente antes da próxima ligação.

## Testar chamadas no emulador

Abra **Extended controls → Phone** no Android Emulator ou use os comandos abaixo. O Android gera o evento de telefonia usado pelo aplicativo. Volte à lista entre chamadas para conferir o resultado.

```bash
adb emu gsm call 69999990001
adb emu gsm cancel 69999990001

adb emu gsm call 69999990002
adb emu gsm cancel 69999990002
```

1. Confira dois registros **Desconhecido**, cada um com **1 ligação**.
2. Edite o primeiro e salve **Ana**. Use os comandos abaixo, conferindo o resultado após encerrar a chamada.
3. O primeiro telefone deve aparecer uma vez, com **Ana** e **2 ligações**. Mude para **Ana Souza** e confira que o número e o total foram preservados.
4. Exclua o segundo registro e reabra o app. Só **Ana Souza** deve aparecer, com **2 ligações**.
5. Ligue novamente do segundo telefone. Ele deve voltar como **Desconhecido**, com **1 ligação**. Também é possível salvar o mesmo nome nos dois números e verificar que as contagens continuam independentes.

```bash
adb emu gsm call 69999990001
adb emu gsm accept 69999990001
adb emu gsm cancel 69999990001
```

Com mais de um emulador conectado, selecione o dispositivo com `adb -s emulator-5554 emu ...`, ajustando o serial exibido por `adb devices`. A opção de telefonia está documentada no [console do Android Emulator](https://developer.android.com/studio/run/emulator-console?hl=pt-BR).

## Alterações em relação à aula

O banco `chamadas.db` passou para a versão 2. A migração combina as linhas de um mesmo número e usa a quantidade de linhas antigas como contagem inicial. O número é único no SQLite. O receptor só soma em `RINGING` com número disponível. Uma tabela registra os números já contabilizados no ciclo atual e é limpa em `IDLE`. A lista é relida após cada alteração e ao retornar para a tela.

A recuperação do código e os testes executados estão registrados em [RECONSTRUCAO.md](RECONSTRUCAO.md).
