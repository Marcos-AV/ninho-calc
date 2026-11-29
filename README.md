# Ninho Calc

Calcula a proporção de tropas para rallies de **Ninho do Demônio** no Age of Spirits a partir do print do relatório de espionagem.

## Uso

1. Tire o print do relatório de espionagem (linha "Quantidade de Tropa" visível).
2. Toque em **Compartilhar** e escolha **Ninho Calc** (ou abra o app e escolha o print).
3. O app copia `X Y Z` para a área de transferência (Brigão, Patrulheiro, Atirador, em %).

Se a soma lida não bater com o "Tropa Total", o app mostra os valores para conferência antes de copiar.

## Regra

Brigão vence Patrulheiro, Patrulheiro vence Atirador, Atirador vence Brigão.
Para cada tropa do ninho, envia-se a mesma % da tropa que a vence:

- Brigão enviado = % de Patrulheiro no ninho
- Patrulheiro enviado = % de Atirador no ninho
- Atirador enviado = % de Brigão no ninho

## Instalação

A cada push na `main`, o GitHub Actions roda os testes, compila e publica o APK na release **latest**.
No celular, abra a página de Releases do repositório e baixe `NinhoCalc.apk`.

OCR: Google ML Kit Text Recognition (offline, no aparelho).
