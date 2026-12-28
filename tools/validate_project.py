#!/usr/bin/env python3
"""Static checks for the DFHeroes Tier Stations addon source."""
from __future__ import annotations
import json
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/dfheroestiers"
EXPECTED = {1: 18, 2: 213, 3: 173, 4: 64, 5: 25}
errors: list[str] = []


def read_json(path: Path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        errors.append(f"JSON inválido {path.relative_to(ROOT)}: {exc}")
        return None


all_outputs: list[str] = []
for tier, expected_count in EXPECTED.items():
    path = ASSETS / f"benchrecipes/tier{tier}.json"
    doc = read_json(path)
    if not isinstance(doc, dict) or not isinstance(doc.get("recipes"), list):
        errors.append(f"Tier {tier}: campo recipes ausente/inválido")
        continue
    recipes = doc["recipes"]
    if len(recipes) != expected_count:
        errors.append(f"Tier {tier}: esperadas {expected_count} receitas, encontradas {len(recipes)}")
    for n, recipe in enumerate(recipes, 1):
        where = f"Tier {tier}, receita {n}"
        output = recipe.get("output")
        if not isinstance(output, str) or ":" not in output:
            errors.append(f"{where}: output sem namespace")
        else:
            all_outputs.append(output)
        ingredients = recipe.get("ingredients")
        if not isinstance(ingredients, list) or not ingredients:
            errors.append(f"{where}: ingredients vazio/inválido")
            continue
        for ingredient in ingredients:
            item = ingredient.get("item")
            amount = ingredient.get("amount")
            if not isinstance(item, str) or ":" not in item:
                errors.append(f"{where}: item sem namespace")
            if not isinstance(amount, int) or amount < 1:
                errors.append(f"{where}: amount deve ser inteiro positivo")

if len(all_outputs) != len(set(all_outputs)):
    errors.append("Existem outputs duplicados entre as receitas dos tiers")

# Confere blocos, modelos e texturas citadas.
for tier in range(1, 6):
    name = f"tier{tier}_fabricator"
    blockstate = read_json(ASSETS / f"blockstates/{name}.json")
    model = read_json(ASSETS / f"models/block/{name}.json")
    read_json(ASSETS / f"models/item/{name}.json")
    read_json(ASSETS / f"recipes/{name}.json")
    if isinstance(blockstate, dict):
        variants = blockstate.get("variants", {})
        if "normal" not in variants:
            errors.append(f"Blockstate {name}: variante normal ausente")
    if isinstance(model, dict):
        for texture in model.get("textures", {}).values():
            if isinstance(texture, str) and texture.startswith("dfheroestiers:"):
                rel = texture.split(":", 1)[1] + ".png"
                if not (ASSETS / "textures" / rel).is_file():
                    errors.append(f"Textura referenciada ausente: {rel}")
    for face in ("front", "side", "top", "bottom"):
        if not (ASSETS / f"textures/blocks/tier{tier}_{face}.png").is_file():
            errors.append(f"Textura de bloco ausente: tier{tier}_{face}.png")
    if not (ASSETS / f"textures/gui/{name}.png").is_file():
        errors.append(f"Textura de GUI ausente: {name}.png")

if len(all_outputs) != 493:
    errors.append(f"Total esperado: 493 receitas; encontrado: {len(all_outputs)}")

if errors:
    print("FALHAS DE VALIDAÇÃO:")
    for error in errors:
        print("-", error)
    sys.exit(1)

print("OK: 493 receitas, 493 outputs únicos, cinco tiers e assets referenciados presentes.")
