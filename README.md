# Gerenciador de Senhas Android

## Visão Geral

Aplicativo Android para **armazenamento local de credenciais** (senhas, logins, sites e observações). Desenvolvido para permitir o cadastro, edição, exclusão e consulta de registros de senhas de forma simples e direta, com autenticação via senha mestra.

---

## Stack Técnica

| Componente | Tecnologia/Versão |
|------------|-------------------|
| **Linguagem** | Java |
| **JDK** | 17 (compatibilidade com Java 8 no build) |
| **IDE** | AndroidIDE |
| **Banco de Dados** | SQLite (nativo Android) |
| **Build System** | Gradle 4.0.0 |
| **Min SDK** | 23 (Android 6.0) |
| **Target SDK** | 29 (Android 10) |
| **Compile SDK** | 29 |

---

## Arquitetura do Banco de Dados

O aplicativo utiliza um banco de dados SQLite local denominado `GerenciadorSenhas.db`.

### Tabela: `senhas`

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `_id` | INTEGER PRIMARY KEY AUTOINCREMENT | Identificador único do registro |
| `nome` | TEXT | Nome/título da credencial |
| `site` | TEXT | URL ou nome do site associado |
| `login` | TEXT | Nome de usuário/login |
| `email` | TEXT | E-mail associado à conta |
| `senha` | TEXT | Senha armazenada (texto puro) |
| `obs` | TEXT | Observações adicionais (opcional) |

### Schema SQL

```sql
CREATE TABLE senhas (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT,
    site TEXT,
    login TEXT,
    email TEXT,
    senha TEXT,
    obs TEXT
);
```

### Classe Responsável

**`DatabaseHelper.java`** - Extende `SQLiteOpenHelper` e gerencia:
- Criação e upgrade do banco de dados
- Operações CRUD: `inserir()`, `atualizar()`, `excluir()`, `getRegistro()`, `listarTudo()`

---

## Regras de Segurança

### 1. Autenticação via SharedPreferences

- A **senha mestra** do aplicativo é armazenada em `SharedPreferences` com o nome `login_prefs`.
- A palavra-chave de autorização para definir/alterar a senha mestra é: **`"Laura"`**.
- Localização no código (`ActivityLogin.java`):

```java
prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
// ...
if (editMaster.getText().toString().equals("Laura")) {
    prefs.edit().putString("senha", editSenha.getText().toString()).apply();
}
```

### 2. Gerenciamento de Recursos SQLite

- **Obrigatoriedade de fechar `Cursor` e conexões** após o uso para evitar vazamentos de memória.
- Exemplo de boas práticas implementadas (`MainActivity.java`):

```java
Cursor c = db.getRegistro(idSelecionado);
if (c != null && c.moveToFirst()) {
    // leitura dos dados...
    c.close();  // Fecha o Cursor explicitamente
}
```

```java
// No método atualizarLista()
Cursor c = db.listarTudo(busca, tipo);
// ... iteração sobre os dados ...
c.close();  // Fecha o Cursor após uso
```

---

## Fluxo de Telas

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│ SplashActivity  │ ──► │ ActivityLogin   │ ──► │ MainActivity    │
│   (Vídeo de     │     │   (Autenticação │     │   (Listagem e   │
│    abertura)    │     │    senha mestre)│     │    Cadastro)    │
└─────────────────┘     └─────────────────┘     └─────────────────┘
```

### Descrição do Fluxo

| Tela | Classe | Função |
|------|--------|--------|
| **Splash** | `SplashActivity` | Exibe vídeo de abertura (`res/raw/abertura.mp4`). Ao finalizar ou ao tocar na tela, navega para o Login. |
| **Login** | `ActivityLogin` | Valida senha mestra armazenada em `SharedPreferences`. Permite redefinir senha usando palavra-chave "Laura". |
| **Principal** | `MainActivity` | Lista todas as senhas cadastradas com busca filtrada (por nome ou site). Permite CRUD completo de credenciais. |

### Navegação

- **Splash → Login**: Automática (ao término do vídeo ou toque na tela).
- **Login → MainActivity**: Após validação bem-sucedida da senha.
- **MainActivity → Login**: Via menu "Mudar Senha do App".

---

## Guia de Build

### Pré-requisitos

- JDK 17 instalado e configurado no `JAVA_HOME`
- Android SDK com API 29 instalada
- Permissão de execução no `gradlew`

### Comandos

#### Build de Debug

Gera o APK na pasta `app/build/outputs/apk/debug/`:

```bash
./gradlew assembleDebug
```

#### Limpeza do Projeto

Remove diretórios `build/` e artefatos compilados:

```bash
./gradlew clean
```

#### Build Completo (Clean + Debug)

```bash
./gradlew clean assembleDebug
```

### Estrutura de Saída

```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Estrutura do Projeto

```
app/
├── src/main/
│   ├── java/com/meuapp/senhas3/
│   │   ├── DatabaseHelper.java      # SQLiteOpenHelper e CRUD
│   │   ├── SplashActivity.java      # Tela de abertura (vídeo)
│   │   ├── ActivityLogin.java       # Autenticação
│   │   └── MainActivity.java        # Listagem e cadastro
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_splash.xml  # Layout com VideoView
│   │   │   └── activity_main.xml    # Formulário e ListView
│   │   └── raw/
│   │       └── abertura.mp4         # Vídeo de splash screen
│   └── AndroidManifest.xml
└── build.gradle
```

---

## Dependências Principais

```gradle
implementation 'androidx.appcompat:appcompat:1.2.0'
implementation 'com.google.android.material:material:1.2.1'
implementation 'androidx.constraintlayout:constraintlayout:2.0.4'
```

---

## Considerações Técnicas

1. **Armazenamento**: Dados persistidos localmente sem criptografia. Não recomendado para ambientes de produção com dados sensíveis.
2. **Cursor Management**: Todos os `Cursor` são fechados explicitamente após uso.
3. **SharedPreferences**: Utilizado para armazenamento simples da senha mestra (sem hash).
4. **Compatibilidade**: Projeto configurado para Java 8 (`sourceCompatibility` / `targetCompatibility`).

---

## Pacote

```
Package: com.meuapp.senhas3
Application ID: com.meuapp.senhas3
Version: 1.0 (versionCode: 1)
```

---

*Documentação gerada para fins de contextualização do projeto para equipes de desenvolvimento e ferramentas de IA.*

## Arquivos pesados (Google Drive + rclone)

Codigo e controle de versoes ficam aqui no GitHub; arquivo pesado
(ZIP, APK, video, banco) fica no Google Drive, em
`Projetos/senhas3/arquivos-pesados`, sincronizado com rclone.

Primeira vez (Termux): `pkg install rclone git`, depois `rclone config`
criando o remoto com o nome `gdrive`, e nesta pasta `chmod +x pesados.sh .githooks/pre-push && ./pesados.sh instalar`
para ativar o hook que sobe os pesados antes de cada push.

- `./pesados.sh baixar` — traz os pesados do Drive e coloca cada um no lugar
- `./pesados.sh subir` — manda os pesados novos/alterados para o Drive
- `./pesados.sh status` — lista o que esta em `arquivos-pesados/`

A lista do que esta no Drive fica em `pesados-manifest.txt` (esse arquivo
vai para o GitHub). Nada e apagado automaticamente de nenhum lado.
