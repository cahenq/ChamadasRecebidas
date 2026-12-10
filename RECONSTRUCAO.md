# Reconstrução e validação

O ponto de partida foi o projeto `ChamadasRecebidas`, visível nas duas gravações. A primeira parte também tem um exercício anterior de recebimento de SMS. O histórico Git inclui um commit com a reconstrução funcional da base da aula e um commit com a atividade.

## Elementos recuperados

Os tempos abaixo são relativos aos dois arquivos de vídeo fornecidos.

| Arquivo ou elemento | Trecho da gravação | Identificação |
|---|---|---|
| Projeto e Gradle | Parte 1, 24:50–25:00 | `ChamadasRecebidas`, pacote `com.unir.chamadasrecebidas`, Java, SDK mínimo 24 e scripts `.gradle.kts` no projeto da aula |
| `activity_main.xml` e `item_view.xml` | Parte 1, 25:30–28:30. Parte 2, 12:30 e 33:45 | Tela única com `RecyclerView`, área de mensagem e item de lista. IDs `main`, `recyclerView`, `text_message`, `txt_id` e `txt_number` |
| `DbContract.java` | Parte 1, 29:10. Parte 2, 19:44 | Tabela `incomingInfo`, coluna `incomingNumber` e ação interna `UPDATE_UI_FILTER` |
| `DbHelper.java` | Parte 1, 31:40–35:20. Parte 2, 00:20 e 35:15 | `SQLiteOpenHelper`, banco `chamadas.db` versão 1, coluna `id`, `addNumber`, `readNumber`, `ContentValues` e `Cursor` |
| `IncomingNumber.java` e `RecyclerAdapter.java` | Parte 2, 07:50–11:10 | Modelo com ID e número, `ArrayList`, `RecyclerView.Adapter` e `MyViewHolder` |
| `MainActivity.java` | Parte 2, 12:30–20:30 | `AppCompatActivity`, `LinearLayoutManager`, `readFromDB`, `BroadcastReceiver` interno e `IntentFilter` para atualizar a lista |
| `NumberReceiver.java` e `AndroidManifest.xml` | Parte 2, 21:40–27:30, 31:15 e 35:15 | `BroadcastReceiver` com `TelephonyManager` e `Intent`, ação `PHONE_STATE`, permissões de telefone e registro de chamadas, receptor declarado com `android:exported` |

## Trechos reconstruídos

Os vídeos mostram o código aos poucos. Foram completados os imports, a hierarquia e as dimensões dos XMLs, os recursos de tema, o fechamento do banco após consumir o cursor e o ciclo de registro do receptor interno. A base reproduz a lista de IDs e números e a inserção de uma linha por evento com número. A versão, o tema e os arquivos do Gradle foram montados para permitir importar e compilar o projeto. Os scripts foram escritos em Groovy, com AGP 8.7.3, Gradle 8.9 e SDK 35. O alinhamento das dependências transitivas do AndroidX é feito no Gradle. Todo o código-fonte do aplicativo é Java.

## Modificações da atividade

- Mantive a Activity, os dois layouts e as classes de banco, modelo, adaptador e recepção. O ID do banco virou um dado interno. A linha passou a exibir nome, número, contagem e as ações de editar e excluir.
- A migração do SQLite combina registros antigos pelo número e usa a quantidade de linhas como contagem inicial. O banco aplica `UNIQUE` ao telefone e o registro passa a aceitar um nome editável.
- Em `RINGING`, um número válido é marcado na tabela de controle e contabilizado na mesma transação. Um toque repetido encontra a marca existente. `OFFHOOK` deixa a contagem intacta. `IDLE` limpa o controle para o próximo ciclo.
- A Activity escuta a atualização interna enquanto a tela está ativa. Ao reabrir ou voltar à tela, ela consulta o banco de novo. Os diálogos alteram ou excluem pelo ID, preservando a independência de números com o mesmo nome.
- A leitura do telefone usa o broadcast de telefonia da aula e depende de o Android informar o número. Uma ligação com número oculto ou indisponível fica fora da lista. O mesmo broadcast pode ser entregue com e sem o extra que contém o telefone. [Referência do Android](https://developer.android.com/reference/android/telephony/TelephonyManager#ACTION_PHONE_STATE_CHANGED)

## Validação

- As duas versões compilaram com `:app:assembleDebug`. A versão final passou por `:app:lintDebug` sem erros.
- Em um emulador Android 11 (API 30), instalei a versão inicial, preparei um banco v1 no formato exibido em aula e atualizei o app para a versão 2. Verifiquei a migração de duas linhas do primeiro número e uma do segundo, as contagens 2 e 1, o nome inicial e a restrição de unicidade.
- Um teste instrumentado acionou `NumberReceiver.onReceive` no emulador com eventos controlados. Confirmei a filtragem de toques sem número, dois toques seguidos com o mesmo telefone, repetições de `OFFHOOK` e `IDLE` e a contagem de um novo ciclo.
- Na versão final instalada do zero no mesmo AVD, concedi as permissões na interface e usei o modem do emulador. Verifiquei o cadastro de dois números, a identificação como Ana, a segunda chamada com atendimento e encerramento, a edição para Ana Souza, nomes iguais com contagens independentes, a exclusão individual e a persistência ao fechar e reabrir.
- Também confirmei o recadastro do número excluído como Desconhecido, com 1 ligação, depois de recebê-la com o app em segundo plano. Uma chamada efetuada pelo emulador deixou a lista e as contagens intactas.
