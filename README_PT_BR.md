# DFHeroes Tier Stations — Forge 1.12.2 (fonte)

Este pacote contém o **projeto-fonte de um mod complementar** para adicionar cinco bancadas físicas e utilizáveis ao Minecraft Java 1.12.2 Forge.

## Bancadas incluídas

| Bancada | Função | Progressão |
|---|---|---|
| Tier I | Protótipos e armaduras básicas | Ferro, ouro, redstone e diamantes |
| Tier II | Fabricação avançada | Exige a bancada Tier I, circuitos, polímero técnico e placas de liga |
| Tier III | Fabricação de elite | Exige a Tier II, vibranium, capacitores e Nether Star |
| Tier IV | Fabricação suprema | Exige a Tier III, uru, liga de estrela anã e Nether Stars |
| Tier V | Fabricação cósmica | Exige a Tier IV e grandes quantidades dos materiais mais raros |

## Receitas para fabricar as bancadas

- **Tier I:** 4 blocos de ferro, 1 bloco de ouro, 2 blocos de redstone, 1 mesa de trabalho e 1 diamante.
- **Tier II:** 1 bancada Tier I, 4 circuitos avançados, 2 placas de liga ouro-titânio, 1 polímero preto e 1 bloco de diamante.
- **Tier III:** 1 bancada Tier II, 2 circuitos avançados, 1 lingote de vibranium, 2 capacitores MV, 2 placas de vibranium e 1 Nether Star.
- **Tier IV:** 1 bancada Tier III, 2 placas de uru, 2 circuitos avançados, 1 capacitor MV, 2 blocos de liga de estrela anã e 1 Nether Star.
- **Tier V:** 1 bancada Tier IV, 2 lingotes de vibranium, 1 placa de uru, 1 bloco de liga de estrela anã, 1 circuito avançado, 2 Nether Stars e 1 capacitor MV.

Cada bancada de tier superior consome a bancada anterior, então não dá para pular a progressão.

## Como funciona dentro do jogo

- Cada bancada é um bloco separado, com textura e modelo próprios.
- Clique com o botão direito para abrir a interface daquela bancada.
- A interface tem catálogo pesquisável de armaduras, grade 4x4 de componentes, saída e inventário do jogador.
- A bancada só aceita as receitas do próprio tier. Quando várias armaduras compartilham os mesmos materiais, o jogador escolhe a peça no catálogo da interface antes de fabricar.
- Os requisitos e saídas foram copiados das 493 `instructionrecipes` presentes no ZIP DFHeroes enviado, classificados pelo `tier_catalog.json` original.
- A bancada produz os mesmos IDs de saída `dfheroes:*` definidos nas receitas do addon pack; as receitas originais não foram alteradas.
- Itens colocados na grade retornam ao inventário do jogador ao fechar a interface (ou caem no chão se o inventário estiver cheio).

## Instalação esperada depois de compilar

1. Compilar este projeto em Java 8 com ForgeGradle 2.3 e Forge `1.12.2-14.23.5.2860`.
2. Colocar o JAR resultante em `mods`.
3. Manter o ZIP DFHeroes original na pasta `addonpacks` do LucraftCore.
4. Manter LucraftCore 2.4.17 e os demais mods/dependências que seu perfil já usa.

**Este ZIP é o código-fonte, não um JAR pronto para colocar em `mods`.** O ambiente desta execução não tem Gradle/ForgeGradle configurado e eu não declarei uma compilação que não foi feita.

## Limitações importantes a validar no perfil real

- Os IDs dos itens de entrada vêm das próprias receitas DFHeroes e de LucraftCore. Alguns dependem de mods externos já presentes no seu perfil.
- Os itens de saída `dfheroes:*` precisam estar registrados quando o addon pack DFHeroes for carregado.
- A auditoria anterior do addon pack é estática; o mod complementar ainda precisa ser testado dentro do Minecraft com o `latest.log` para confirmar registro, sincronização e compatibilidade.
- O GPT Hub ainda não foi anexado nesta conversa. Nenhuma integração com esse plugin foi executada.

## Verificação estática

Execute `python3 tools/validate_project.py` para conferir as 493 receitas, IDs de saída, modelos e arquivos de textura. O estado de implementação e os testes pendentes estão descritos em `BUILD_STATUS.md`.

## Arquivos

- `src/main/java`: registro dos blocos, evento de clique, GUI, Container e lógica de receitas.
- `src/main/resources/assets/dfheroestiers`: modelos, texturas de blocos, texturas GUI, traduções e receitas agrupadas.
- `docs/`: especificação de integração e resumo dos dados utilizados.
