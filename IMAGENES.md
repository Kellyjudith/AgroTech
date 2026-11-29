# Imágenes de AgroTech: guía para agregarlas

La app ya busca cada imagen por su nombre. **No hay que tocar código**: solo copiar el archivo
en `app/src/main/res/drawable/` con el nombre exacto de la tabla. Si una imagen falta, la app
sigue mostrando el diseño actual (degradado, ícono o iniciales) y compila igual.

## Reglas de Android para los nombres

- Solo **minúsculas**, números y guion bajo `_`. Sin espacios, acentos, ñ ni guiones `-`.
- Formato **.webp** (recomendado) o **.jpg** / **.png**. No pongas dos archivos con el mismo
  nombre y distinta extensión (por ejemplo `home_camaras.jpg` y `home_camaras.webp`).
- Peso recomendado: **menos de 300 KB** por imagen. Para convertir y comprimir:
  en Android Studio, clic derecho sobre la imagen → *Convert to WebP*.
- Solo imágenes con permiso de uso (propias, de bancos gratuitos como Unsplash o Pexels, o generadas).

## Compañero A: pantallas generales

| Nombre del archivo | Dónde aparece | Tamaño sugerido (px) |
|---|---|---|
| `home_camaras` | Inicio, tarjeta "Cámaras de Seguridad" | 1080 × 520 |
| `home_ganado` | Inicio, tarjeta "Ganado RFID" | 1080 × 520 |
| `home_personal` | Inicio, tarjeta "Localización Personal" | 1080 × 520 |
| `onboarding_rfid` | Onboarding, diapositiva 1 | 1080 × 900 |
| `onboarding_camaras` | Onboarding, diapositiva 2 | 1080 × 900 |
| `onboarding_personal` | Onboarding, diapositiva 3 | 1080 × 900 |
| `contacto_header` | Contacto y soporte, encabezado | 1080 × 450 |
| `valorar_header` | Valorar aplicación, imagen superior | 1080 × 720 |
| `fondo_login` | Fondo de Login, Registro y Recuperar contraseña (se oscurece solo) | 1080 × 1920 |

## Compañero B: ganado y personal

**Ganado (una foto por raza, se usa en la lista RFID y en el detalle del animal), 800 × 800 px:**

| Archivo | Raza |
|---|---|
| `raza_angus_negro` | Angus Negro |
| `raza_hereford` | Hereford |
| `raza_brahman` | Brahman |
| `raza_holstein` | Holstein |
| `raza_charolais` | Charolais |
| `raza_criollo` | Criollo |

**Personal (foto de perfil cuadrada, se recorta en círculo), 400 × 400 px.**
El nombre es `trabajador_` + el nombre del trabajador en minúsculas, sin acentos y con `_`:

| Archivo | Trabajador |
|---|---|
| `trabajador_karol_mendoza` | Karol Mendoza |
| `trabajador_elena_rodriguez` | Elena Rodríguez |
| `trabajador_miguel_angel` | Miguel Ángel |
| `trabajador_ana_martinez` | Ana Martínez |
| `trabajador_roberto_gomez` | Roberto Gómez |
| `trabajador_luis_ramirez` | Luis Ramírez |
| `trabajador_sofia_herrera` | Sofía Herrera |
| `trabajador_andres_gomez` | Andrés Gómez |
| `trabajador_carlos_mendez` | Carlos Méndez |
| `trabajador_pedro_salas` | Pedro Salas |
| `trabajador_elena_rios` | Elena Rios |

Si se agrega un trabajador nuevo desde la app, su foto sigue la misma regla
(por ejemplo "José Pérez" → `trabajador_jose_perez`).

## Cómo subirlas a GitHub sin afectar a los demás

1. En Android Studio: **Git → Pull** para tener la última versión.
2. Crea tu rama: **Git → New Branch** → `imagenes-tu-nombre`.
3. Copia las imágenes en `app/src/main/res/drawable/` (desde el explorador de archivos o arrastrándolas al panel *Project*).
4. Ejecuta la app y revisa que se vean bien.
5. **Ctrl+K** → marca las imágenes (están en *Unversioned Files*) → mensaje, por ejemplo
   `Imágenes de razas de ganado` → **Commit and Push**.
6. En GitHub abre un **Pull Request** de tu rama hacia `main` para que lo revisen y lo unan.

No modifiques archivos `.kt`, `.kts` ni `google-services.json`.
