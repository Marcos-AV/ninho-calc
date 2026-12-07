<p align="center"><img src="docs/img/icone.png" alt="Ícone do Ninho Calc" width="120"></p>

# Ninho Calc

App Android que calcula a **proporção de tropas** para os rallies de **Ninho do Demônio** no jogo [Age of Spirits](https://play.google.com/store/apps/details?id=leyi.ageofspirits) (LeyiGames), a partir do print do relatório de espionagem.

Você tira o print, compartilha com o app e a proporção pronta (`Brigão Patrulheiro Atirador`) vai para a área de transferência. Depois é só colar no chat do clã ou usar para ajustar os controles de proporção do rally.

[![Compilar APK](https://github.com/Marcos-AV/ninho-calc/actions/workflows/build.yml/badge.svg)](https://github.com/Marcos-AV/ninho-calc/actions/workflows/build.yml)
[![Downloads](https://img.shields.io/github/downloads/Marcos-AV/ninho-calc/total?label=downloads&color=2E6B6B)](https://github.com/Marcos-AV/ninho-calc/releases)
[![Versão](https://img.shields.io/github/v/release/Marcos-AV/ninho-calc?label=vers%C3%A3o&color=FFD54F)](https://github.com/Marcos-AV/ninho-calc/releases/latest)

**[⬇ Baixar NinhoCalc.apk](https://github.com/Marcos-AV/ninho-calc/releases/latest/download/NinhoCalc.apk)** · [Novidades](CHANGELOG.md)

---

## Sumário

- [Por que este app existe](#por-que-este-app-existe)
- [A regra de restrição entre tropas](#a-regra-de-restrição-entre-tropas)
- [Como calcular a proporção](#como-calcular-a-proporção)
- [Exemplos com relatórios reais](#exemplos-com-relatórios-reais)
- [Instalação](#instalação)
- [Como usar](#como-usar)
- [Como o app lê o print](#como-o-app-lê-o-print)
- [Mensagens e erros](#mensagens-e-erros)
- [Privacidade e permissões](#privacidade-e-permissões)
- [Para desenvolvedores](#para-desenvolvedores)
- [Limitações conhecidas](#limitações-conhecidas)
- [Novidades](#novidades)
- [Aviso](#aviso)

---

## Por que este app existe

Os **Ninhos do Demônio** são alvos do mapa atacados em rally pelo clã. Existem seis níveis de ninho, e cada um é defendido por uma mistura diferente dos três tipos de tropa do jogo. Essa mistura só é conhecida depois de enviar um espião, que volta com um **Relatório de Espionagem**.

Para o rally render o máximo, a proporção de tropas enviada precisa "espelhar" a defesa do ninho usando a tropa que leva vantagem sobre cada tipo. Fazer essa conta de cabeça a cada ninho é chato e sujeito a erro, principalmente quando os números vêm em milhares (`136.0k`, `408.0k`) e o puxador precisa passar a proporção rápido para os seguidores.

O Ninho Calc faz essa conta em menos de um segundo, direto do print.

---

## A regra de restrição entre tropas

O jogo tem três tipos de tropa que funcionam como **pedra, papel e tesoura**. A tela de **Restrição** do jogo mostra o ciclo:

<p align="center">
  <img src="docs/img/restricao.png" alt="Tela de Restrição do jogo: Brigão, Atirador e Patrulheiro em ciclo" width="360">
</p>

> Ao lutar contra tropas contra as quais seu tipo de tropa é fraco, suas tropas causarão menos dano e receberão mais.

Em resumo:

```mermaid
flowchart LR
    B["🛡️ Brigão"] -- vence --> P["🗡️ Patrulheiro"]
    P -- vence --> A["🏹 Atirador"]
    A -- vence --> B
```

| Tropa        | É forte contra | É fraca contra |
|--------------|----------------|----------------|
| Brigão       | Patrulheiro    | Atirador       |
| Patrulheiro  | Atirador       | Brigão         |
| Atirador     | Brigão         | Patrulheiro    |

---

## Como calcular a proporção

A regra usada pelo clã é: **para cada tipo de tropa do ninho, envie a mesma porcentagem da tropa que vence aquele tipo.**

| Se o ninho tem...       | ...envie a mesma % de |
|-------------------------|-----------------------|
| X% de **Brigão**        | **Atirador**          |
| Y% de **Patrulheiro**   | **Brigão**            |
| Z% de **Atirador**      | **Patrulheiro**       |

Reorganizando na ordem em que o jogo mostra os controles (Brigão, Patrulheiro, Atirador):

```
Brigão enviado      = % de Patrulheiro no ninho
Patrulheiro enviado = % de Atirador no ninho
Atirador enviado    = % de Brigão no ninho
```

As porcentagens são arredondadas para números inteiros pelo **método do maior resto**, que garante que a soma dê sempre exatamente **100%**. Exemplo: 33,3 / 33,3 / 33,4 vira 33 / 33 / 34, e não 33 / 33 / 33.

O resultado é entregue no formato `X Y Z`, na mesma ordem dos controles da tela **Proporção de Tropas** do jogo:

<p align="center">
  <img src="docs/img/proporcao-jogo.png" alt="Tela Proporção de Tropas do jogo com Brigão 20%, Patrulheiro 60% e Atirador 20%" width="360">
</p>

---

## Exemplos com relatórios reais

### Exemplo 1: ninho com os três tipos

<p align="center">
  <img src="docs/img/relatorio-1.png" alt="Relatório de espionagem de um Ninho do Demônio Nv. 3 com 680.000 tropas" width="360">
</p>

O app lê a linha **Quantidade de Tropa**, que já soma todos os níveis de cada tipo:

| Tipo no ninho | Quantidade | % do ninho | Tropa que vence | Enviar |
|---------------|-----------:|-----------:|-----------------|-------:|
| Brigão        | 136.000    | 20%        | Atirador        | 20% de Atirador |
| Patrulheiro   | 136.000    | 20%        | Brigão          | 20% de Brigão |
| Atirador      | 408.000    | 60%        | Patrulheiro     | 60% de Patrulheiro |
| **Total**     | **680.000** | **100%**  |                 |        |

Resultado copiado:

```
20 60 20
```

### Exemplo 2: ninho sem Atiradores

<p align="center">
  <img src="docs/img/relatorio-2.png" alt="Relatório de espionagem de um Ninho do Demônio Nv. 3 com 500.000 tropas, sem atiradores" width="360">
</p>

| Tipo no ninho | Quantidade | % do ninho | Enviar |
|---------------|-----------:|-----------:|-------:|
| Brigão        | 150.000    | 30%        | 30% de Atirador |
| Patrulheiro   | 350.000    | 70%        | 70% de Brigão |
| Atirador      | 0          | 0%         | 0% de Patrulheiro |

Resultado copiado:

```
70 0 30
```

Repare que, neste relatório, os cartões de tropa continuam numa segunda página (a seta `>` à direita). Isso não atrapalha, porque o app lê só a linha de resumo **Quantidade de Tropa**.

---

## Instalação

O app não está na Play Store. A instalação é feita pelo APK, gerado automaticamente a cada atualização do código.

1. No celular, abra o link **[NinhoCalc.apk](https://github.com/Marcos-AV/ninho-calc/releases/latest/download/NinhoCalc.apk)** (ou a página de [Releases](https://github.com/Marcos-AV/ninho-calc/releases/latest)).
2. Ao abrir o arquivo baixado, o Android vai pedir permissão para **instalar apps desconhecidos** a partir do navegador ou do gerenciador de arquivos. Permita só para essa instalação.
3. Toque em **Instalar**.

**Requisitos:** Android 8.0 ou superior.

**Se o download travar em 100%:**

- **Brave:** toque no ícone do leão na página do GitHub, desligue o **Shields** para o site e baixe de novo. O APK vem de um domínio de armazenamento do GitHub (`objects.githubusercontent.com`), e o bloqueio do Shields impede o download de terminar.
- **Outros navegadores:** confira a lista de downloads do navegador, porque pode haver uma confirmação pendente ("Baixar mesmo assim"), ou abra a pasta **Downloads** pelo app de arquivos.

**Celulares Samsung (Bloqueador automático):** a partir do One UI 6, a Samsung tem o **Bloqueador automático**, que impede instalar qualquer app fora da Play Store e da Galaxy Store e mostra a mensagem "Aplicativo desconhecido bloqueado". Para instalar:

1. Vá em **Configurações > Segurança e privacidade > Bloqueador automático** e desligue.
2. Abra o `NinhoCalc.apk` e instale.
3. Pronto. Nas versões mais recentes do One UI, o bloqueador **religa sozinho após 30 minutos**, então não é preciso fazer nada. Se no seu aparelho ele não religar, ligue de novo manualmente no mesmo menu. O app continua instalado e funcionando com o bloqueador ligado.

Cada atualização do Ninho Calc vai exigir repetir esses passos.

**Atualizações:** baixe o APK de novo pelo mesmo link e instale por cima. Todas as versões são assinadas com a mesma chave, então não é preciso desinstalar a anterior.

---

## Como usar

```mermaid
flowchart LR
    A["Espionar o ninho"] --> B["Abrir o relatório<br/>e tirar print"]
    B --> C["Compartilhar ➜<br/>Ninho Calc"]
    C --> D["Resultado copiado<br/>ex.: 20 60 20"]
    D --> E["Colar no chat do clã<br/>e ajustar o rally"]
```

1. **Espione o ninho** e abra o relatório em **Correio** ou na janela **Relatório de Espionagem**.
2. **Tire o print** da tela. A linha **Quantidade de Tropa** precisa estar visível.
3. Na notificação do print (ou na galeria), toque em **Compartilhar** e escolha **Ninho Calc**.
4. Aparece um aviso rápido, por exemplo:
   ```
   Copiado: 20 60 20
   Ninho: Brigão 136.000, Patrulheiro 136.000, Atirador 408.000
   ```
5. **Cole** o resultado no chat do clã e ajuste os controles **Brigão / Patrulheiro / Atirador** na tela **Proporção de Tropas** antes de abrir ou entrar no rally.

Também é possível tocar no ícone do **Ninho Calc** na gaveta de apps: ele abre o seletor de imagens para você escolher o print.

O app não tem tela própria. Ele faz a conta, copia e fecha sozinho, para você voltar ao jogo sem perder tempo.

---

## Como o app lê o print

O reconhecimento de texto é feito no próprio celular, sem internet, com o [Google ML Kit Text Recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android).

```mermaid
flowchart TD
    A["Print recebido"] --> B["OCR (ML Kit, offline)<br/>texto + posição de cada palavra"]
    B --> C{"Achou 'Quantidade de Tropa'?"}
    C -- não --> X["Mensagem de erro"]
    C -- sim --> D["Pega a primeira fileira de números abaixo<br/>e ordena da esquerda para a direita"]
    D --> E["Converte 136.0k ➜ 136000, 1.2M ➜ 1200000"]
    E --> F{"Soma bate com 'Tropa Total'?"}
    F -- sim --> G["Calcula a proporção<br/>e copia X Y Z"]
    F -- não --> H["Mostra os valores lidos<br/>e pergunta se copia mesmo assim"]
```

Detalhes da leitura:

- **Ordem dos tipos:** na linha de resumo o jogo sempre mostra Brigão, Patrulheiro e Atirador, nessa ordem. Por isso o app usa a posição horizontal dos números e não precisa reconhecer os ícones.
- **Sufixos:** `k` (mil), `M` (milhão) e `B` (bilhão) são convertidos. Números sem sufixo, como `680,000`, têm a vírgula tratada como separador de milhar.
- **Correção de OCR:** confusões comuns em números são corrigidas (letra `O` vira `0`, `l` vira `1`, `S` vira `5`).
- **Ícones lidos como letras:** às vezes o OCR lê os ícones das tropas como `O` ou `D`. O app descarta esses falsos números quando consegue identificar os três valores verdadeiros.
- **Número não lido:** um `0` sozinho na linha às vezes passa despercebido pelo OCR. Nesse caso o app descobre pela posição qual coluna ficou vazia (a linha é dividida em terços) e deduz o valor pelo **Tropa Total**. O aviso de resultado informa quando isso acontece, por exemplo `(Brigão deduzido pelo total)`.
- **Conferência:** a soma lida é comparada com o **Tropa Total** do relatório, com tolerância de 0,5% por causa do arredondamento dos valores em `k`.

---

## Mensagens e erros

| Mensagem | O que significa | O que fazer |
|----------|-----------------|-------------|
| `Copiado: X Y Z` | Tudo certo. | Colar onde precisar. |
| **Confira a leitura** | A soma dos três números não bateu com o Tropa Total. Algum número pode ter sido lido errado. | Comparar os valores mostrados com o print. Se estiverem certos, tocar em **Copiar mesmo assim**. |
| `Não achei "Quantidade de Tropa" no print` | O print não é de um relatório de espionagem, ou a linha ficou cortada. | Tirar outro print com a linha de resumo visível. |
| `(Brigão deduzido pelo total)` no aviso | O OCR não leu um dos números, e o app deduziu o valor pelo Tropa Total. | Nada, é só informativo. |
| `Esperava 3 números na fileira...` | O OCR leu algo inesperado na linha de resumo. | Tentar outro print. Se repetir, abrir uma [issue](https://github.com/Marcos-AV/ninho-calc/issues) com o print. |
| **Copiar diagnóstico** (botão) | Copia o texto que o OCR leu do print. | Ao relatar um problema, mande o print e cole o diagnóstico. |
| `Ninho sem tropas` | Os três valores lidos são zero. | Conferir o print. |

---

## Privacidade e permissões

- O app **não pede nenhuma permissão** do Android.
- O print é lido **só no aparelho**. Nada é enviado para a internet.
- O app só tem acesso à imagem que você compartilha com ele.
- A única coisa que ele grava é o texto `X Y Z` na área de transferência.

---

## Para desenvolvedores

### Tecnologias

- Kotlin, Android Gradle Plugin 8.5, `compileSdk` 34, `minSdk` 26
- Google ML Kit Text Recognition (modelo latino embutido no APK)
- JUnit para os testes da lógica de cálculo e leitura
- GitHub Actions para testar, compilar e publicar o APK

### Estrutura

```
ninho-calc/
├── .github/workflows/build.yml      # CI: testes, compilação e release "latest"
├── app/
│   ├── build.gradle.kts             # dependências e assinatura
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml  # entrada pelo menu Compartilhar (image/*) e pelo ícone
│       │   └── java/br/marcos/ninhocalc/
│       │       ├── MainActivity.kt  # recebe a imagem, roda o OCR, copia e fecha
│       │       └── Calculadora.kt   # regra, arredondamento e leitura do texto (Kotlin puro)
│       └── test/java/br/marcos/ninhocalc/
│           └── CalculadoraTest.kt   # testes com os dois relatórios de exemplo
├── docs/img/                        # imagens deste README
└── keystore/ninhocalc.jks           # chave fixa para atualizar o app por cima
```

A lógica fica toda em `Calculadora.kt`, sem dependência do Android, para poder ser testada com JUnit comum. A `MainActivity` só faz a ponte entre o Android (imagem, OCR, área de transferência) e essa lógica.

### Compilar localmente

Com Android Studio ou com JDK 17, Android SDK e Gradle 8.9 instalados:

```bash
gradle testDebugUnitTest   # roda os testes
gradle assembleRelease     # gera app/build/outputs/apk/release/app-release.apk
```

### Integração contínua

A cada `push` na branch `main`, o workflow [`build.yml`](.github/workflows/build.yml):

1. roda os testes unitários;
2. compila o APK assinado;
3. publica o arquivo como `NinhoCalc.apk` numa release nova (`v1.0.N`), marcada como a mais recente. Cada versão fica guardada com o seu próprio contador de downloads;
4. atualiza também a release com a tag `latest`, para o link antigo continuar funcionando.

Ao publicar uma versão de código nova, adicione a seção `## [1.0.N]` no `CHANGELOG.md` com o número da próxima compilação; o workflow usa esse trecho como notas da release.

O link de download sempre atual é `https://github.com/Marcos-AV/ninho-calc/releases/latest/download/NinhoCalc.apk`. O selo **downloads** no topo soma todas as versões.

Também dá para disparar manualmente pela aba **Actions**, em **Compilar APK** ➜ **Run workflow**.

### Sobre a chave de assinatura

A chave em `keystore/` está no repositório de propósito. Assim, toda compilação gera um APK com a mesma assinatura e as atualizações instalam por cima. Ela serve só para instalação manual (sideload). Se um dia o app for para a Play Store, troque por uma chave guardada em *secrets* do GitHub.

---

## Limitações conhecidas

- **Idioma do jogo:** a leitura procura o texto "Quantidade de Tropa", então o jogo precisa estar em português.
- **Layout do relatório:** se uma atualização do jogo mudar a tela do relatório de espionagem, a leitura pode precisar de ajuste.
- **Tamanho do APK:** cerca de 25 MB, porque o modelo de OCR vai embutido. Só há suporte a processadores ARM (praticamente todos os celulares); emuladores x86 no PC não são suportados.
- **Regra fixa:** o app aplica só a regra de espelhamento descrita acima. Bônus de heróis, níveis de tropa e outros fatores não entram na conta.

---

## Novidades

O histórico de mudanças de cada versão está no **[CHANGELOG](CHANGELOG.md)**. As notas de cada versão também aparecem na página de [Releases](https://github.com/Marcos-AV/ninho-calc/releases).

---

## Aviso

Projeto pessoal e não oficial, sem vínculo com a LeyiGames. *Age of Spirits* e os elementos visuais que aparecem nos prints pertencem aos seus respectivos donos. As capturas de tela deste README foram feitas pelo autor durante o jogo e servem só para ilustrar o uso do app.
