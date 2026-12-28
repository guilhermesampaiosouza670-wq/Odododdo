# Estado da entrega

## Implementado no código-fonte
- Cinco blocos independentes: Tier I, II, III, IV e V.
- Registro dos blocos e respectivos ItemBlocks.
- Abertura da GUI por clique direito.
- GUI com busca, catálogo paginado, grade de ingredientes 4x4, saída e inventário do jogador.
- Seleção de receita sincronizada do cliente para o servidor.
- Consumo dos ingredientes no servidor e devolução dos itens restantes ao fechar a interface.
- 493 receitas importadas do pacote de origem e separadas por tier: 18 / 213 / 173 / 64 / 25.
- Texturas de blocos, texturas das GUIs, blockstates, modelos, receitas de fabricação e traduções PT-BR/EN.
- Progressão de fabricação obrigatória: cada bancada superior exige a anterior.

## Validação feita nesta entrega
- Os cinco JSONs de receitas foram lidos.
- As 493 receitas possuem saída e ingredientes com namespace e quantidades inteiras positivas.
- Foram encontrados 493 IDs de saída únicos.
- Os modelos de bloco referenciam texturas que existem.
- Os arquivos de blockstate, modelo de item, receita de bancada e GUI dos cinco tiers estão presentes.
- O script `tools/validate_project.py` reproduz essas verificações.

## Ainda não verificado
- Compilação ForgeGradle 2.3 com JDK 8.
- Carregamento com DFHeroes/LucraftCore no perfil real.
- Registro final dos itens de saída do addon pack durante a inicialização.
- Funcionamento da interface, sincronização e crafting dentro do Minecraft.

Não apresentar esta fonte como JAR pronto. Os JARs originais permanecem fora deste projeto e não foram modificados.
