# Novidades (changelog)

Todas as mudanças do Ninho Calc, da mais recente para a mais antiga.
O número da versão é o número da compilação no GitHub Actions (`1.0.N`).
Versões até a 1.0.6 foram publicadas no link antigo (tag `latest`) e não têm release própria.

## [1.0.9] - 07/12/2026

### Corrigido
- Erro `Os números lidos passam do Tropa Total` em ninho com um tipo zerado (ex.: 450k / 0 / 450k em 900k). Causas tratadas:
  - **Tropa Total com letra no lugar de número** (ex.: `9O0,000`): a leitura do total agora corrige as mesmas confusões que a leitura das tropas (`O` → `0`, `l` → `1`...).
  - **Ponto decimal perdido** (ex.: `4500k` em vez de `450.0k`): números com 4 ou mais dígitos antes do `k` recebem o ponto de volta, e um valor que sozinho passa do total é reparado quando a divisão por 10 faz a soma bater.

### Mudou
- Quando a soma não bate com o total, o app não trava mais com erro: mostra os valores lidos e o resultado para conferência, com a opção de copiar mesmo assim.
- Novo botão **Copiar diagnóstico** nas telas de erro e de conferência. Ele copia o texto que o OCR leu; mande junto com o print ao relatar um problema.

## [1.0.8] - 30/11/2026

### Corrigido
- Resultado trocado (ex.: `30 70 0` em vez de `70 0 30`) quando o OCR lia o ícone do Brigão como a letra "O" e, ao mesmo tempo, não lia o `0` do Atirador. Os números iam parar uma coluna à direita.
- Agora a coluna de cada número é sempre decidida pela posição na tela, e ícones lidos como letra são ignorados. Colunas vazias continuam sendo deduzidas pelo **Tropa Total**.

## [1.0.7] - 29/11/2026

### Mudou
- Cada versão agora é publicada numa release própria (`v1.0.N`), com contador de downloads preservado.
- Novo link de download, sempre apontando para a versão mais recente: `releases/latest/download/NinhoCalc.apk`. O link antigo continua funcionando.

### Documentação
- Selos de **downloads** (total de todas as versões) e de **versão** no topo do README.
- Este changelog.

## [1.0.6] - 29/11/2026

### Corrigido
- Erro `Achei só 2 número(s) abaixo de "Quantidade de Tropa"` em ninhos com um tipo de tropa zerado. O OCR às vezes não lê um `0` sozinho na linha; agora o app descobre pela posição qual coluna ficou vazia e deduz o valor pelo **Tropa Total**.

### Adicionado
- Suporte a ninhos com **um só tipo de tropa** (dois números não lidos).
- O aviso de resultado informa quando algum valor foi deduzido, por exemplo `(Brigão deduzido pelo total)`.
- Se nem o Tropa Total puder ser lido, o app pede confirmação antes de copiar.

## [1.0.5] - 29/11/2026

### Mudou
- Novo ícone: Brigão (escudo), Atirador (arco) e Patrulheiro (lança) em triângulo, com setas mostrando quem vence quem.
- Suporte a ícones temáticos do Android 13 ou mais novo.

### Documentação
- Instalação em celulares **Samsung** com o Bloqueador automático ligado.
- Solução para o download travado em 100% no navegador **Brave** (desligar o Shields para o GitHub).
- Termo "aliança" trocado por "clã", o usado pelo jogo.

## [1.0.4] - 29/11/2026

### Mudou
- APK com metade do tamanho (de 45 MB para 22 MB), incluindo só os processadores de celular (ARM).

## [1.0.3] - 29/11/2026

### Documentação
- README completo: regra de restrição, cálculo, exemplos com relatórios reais, instalação, uso, mensagens de erro e privacidade.

## [1.0.2] - 29/11/2026

Primeira versão publicada.

### Adicionado
- Leitura do print do relatório de espionagem do Ninho do Demônio por OCR no próprio celular (sem internet).
- Cálculo da proporção pela regra de restrição: Brigão = % de Patrulheiro do ninho, Patrulheiro = % de Atirador, Atirador = % de Brigão, com arredondamento que sempre soma 100%.
- Resultado `X Y Z` (Brigão, Patrulheiro, Atirador) copiado para a área de transferência.
- Entrada pelo menu **Compartilhar** ou pelo ícone do app (seletor de imagem).
- Conferência da soma lida com o **Tropa Total**, com pedido de confirmação se não bater.
- Correção de leituras comuns do OCR (`O` → `0`, ícones lidos como letras).

[1.0.9]: https://github.com/Marcos-AV/ninho-calc/releases/tag/v1.0.9
[1.0.8]: https://github.com/Marcos-AV/ninho-calc/releases/tag/v1.0.8
[1.0.7]: https://github.com/Marcos-AV/ninho-calc/releases/tag/v1.0.7
