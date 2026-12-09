# Simulación FarmVille Consola

Materia: Programación Orientada a Objetos | Periodo: 2026-2 | Estado: Completado (entrega académica)

## Equipo de trabajo

Confirma los nombres y perfiles de los participantes en el informe del curso antes de publicar créditos adicionales.

## Capturas / Demo

![Vista principal](docs/screenshots/partida-granja.png)

[Ver todas las capturas](docs/screenshots/)

## Funcionalidad

- [x] Siembra y cosecha por parcela. [Commit](https://github.com/ChristianG777/FarmVille-POO/commit/fcd763c4fe9f6b88c3edba68f50ed3b6ba151a33)
- [x] Administración de animales y productos. [Commit](https://github.com/ChristianG777/FarmVille-POO/commit/fcd763c4fe9f6b88c3edba68f50ed3b6ba151a33)
- [x] Guardado y carga de la partida. [Commit](https://github.com/ChristianG777/FarmVille-POO/commit/fcd763c4fe9f6b88c3edba68f50ed3b6ba151a33)

## Tecnologías

Java | JavaDoc

## Ejecución

Usa un JDK y PowerShell. La documentación generada está en [JavaDoc](Proyecto%20JavaDoc/index.html).

Clona el repositorio antes de ejecutar los pasos anteriores.

```powershell
git clone https://github.com/ChristianG777/FarmVille-POO.git
Set-Location "FarmVille-POO"
```

```powershell
$fuentes = Get-ChildItem "Proyecto Codigo/FarmVilleConsola/FarmVilleConsola/src/farmville" -Filter *.java
javac -d "$env:TEMP\farmville-clases" $fuentes.FullName
java -cp "$env:TEMP\farmville-clases" farmville.Main
```

## Métricas de Progreso

| Indicador | Valor |
| --- | --- |
| Commits totales en la rama de trabajo | 3, con esta actualización |
| Issues cerrados / PR fusionados | 0 / 0 |
| Cobertura de pruebas | Sin medir |
| Última actualización | 2026-12-09 |

El conteo parte del [historial de main](https://github.com/ChristianG777/FarmVille-POO/commits/dcdf2a663f193bccc362781b2b6164c6232769ab).

## Reflexión y Aprendizajes

El proyecto aplica encapsulación en Granja y Parcela, además de interfaces para comportamientos de venta y producción. Una mejora sería probar de forma automática el ciclo de guardado y recuperación y las transiciones inválidas de los cultivos.
