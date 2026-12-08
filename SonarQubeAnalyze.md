# Analyse SonarQube for IDE

## Impact faible

- Remplacer l'utilisation de `System.out` par un logger SLF4J.
- Retirer les blocs inutiles autour d'instructions simples lorsque le linter le recommande.

## Impact moyen

- Renommer les beans qui ne respectent pas la convention de nommage Java.
- Ajouter au moins une assertion dans chaque test unitaire.
- Réduire les lambdas d'`assertThrows` à l'unique appel susceptible de lever l'exception.

## Impact important

- Utiliser des DTO plutôt que d'exposer directement les entités persistantes dans l'API.
