# Monta la memoria en la plantilla del centro con Microsoft Word y la exporta a PDF.
#
# Uso, desde la carpeta del proyecto:
#   powershell -ExecutionPolicy Bypass -File docs\memoria\generar_memoria.ps1
#
# Lee el texto de docs\memoria (RESUMEN.md, MEMORIA.md y portada.txt), abre una copia de la plantilla,
# sustituye la portada, el encabezado, el pie y los textos de ejemplo, escribe el contenido con los estilos
# de la plantilla (títulos, viñetas, descripciones de figuras y tablas) y actualiza los índices.
# Resultado: entrega\Memoria LaLiga Stats.docx y .pdf (la carpeta entrega no se sube a GitHub).
param(
    [string]$Plantilla = "Plantilla Proyectos desarrollo DAM (3).docx",
    [string]$Salida = "entrega"
)
$ErrorActionPreference = "Stop"

$carpeta = Split-Path $PSCommandPath
$raiz = (Resolve-Path (Join-Path $carpeta "..\..")).Path
Set-Location $raiz

# Estilos integrados de Word por número (así no dependen del idioma de Word)
$NORMAL = -1; $TITULO1 = -2; $TITULO2 = -3; $TITULO3 = -4; $TITULO4 = -5
$ESTILO_DESCRIPCION = -35; $VINETAS = -49; $CUERPO = -67
$ANCHO_MAXIMO = 453   # 16 cm en puntos: el ancho útil de la página
$ALTO_MAXIMO = 560

# Datos de la portada (archivo UTF-8 clave=valor)
$portada = @{}
foreach ($linea in Get-Content (Join-Path $carpeta "portada.txt") -Encoding UTF8) {
    if ($linea -match '^([^=]+)=(.*)$') { $portada[$Matches[1]] = $Matches[2] }
}
$portada['frase_tutor'] = $portada['frase_tutor'].Replace('{tutor}', $portada['tutor'])

New-Item -ItemType Directory -Force $Salida | Out-Null
$docx = Join-Path (Resolve-Path $Salida).Path "Memoria LaLiga Stats.docx"
$pdf = [IO.Path]::ChangeExtension($docx, ".pdf")
Copy-Item $Plantilla $docx -Force

$script:figuras = 0
$script:tablas = 0
$script:ultimoTitulo = ""

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
    $doc = $word.Documents.Open($docx)
    $sel = $word.Selection

    # En la plantilla los subtítulos se parecen mucho al texto normal: se ponen en negrita
    $doc.Styles.Item($TITULO2).Font.Bold = 1
    $doc.Styles.Item($TITULO3).Font.Bold = 1
    $doc.Styles.Item($TITULO4).Font.Bold = 1
    $doc.Styles.Item($TITULO4).Font.Italic = 1

    # ---------- Escritura de texto con formato sencillo (**negrita**, *cursiva*, `código`, enlaces) ----------
    function Escribir-EnLinea([string]$texto) {
        # Enlaces: [texto](archivo.md) -> texto (anexo); [texto](url) -> texto (url); <url> -> url
        $texto = [regex]::Replace($texto, '\[([^\]]+)\]\(([^)]+)\)', {
            param($m)
            $destino = $m.Groups[2].Value
            if ($destino -match 'MANUAL_INSTALACION\.md$') { return $m.Groups[1].Value + ' (anexo A)' }
            if ($destino -match 'MANUAL_USUARIO\.md$') { return $m.Groups[1].Value + ' (anexo B)' }
            if ($destino -match '\.md$') { return $m.Groups[1].Value }
            return $m.Groups[1].Value + ' (' + $destino + ')'
        })
        $texto = [regex]::Replace($texto, '<(https?://[^>]+)>', '$1')
        $partes = [regex]::Split($texto, '(\*\*[^*]+\*\*|`[^`]+`|\*[^*\s][^*]*\*)')
        foreach ($p in $partes) {
            if ($p -eq '') { continue }
            if ($p.StartsWith('**') -and $p.EndsWith('**') -and $p.Length -gt 4) {
                $sel.Font.Bold = 1; $sel.TypeText($p.Substring(2, $p.Length - 4)); $sel.Font.Bold = 0
            } elseif ($p.StartsWith('`') -and $p.EndsWith('`') -and $p.Length -gt 2) {
                $fuente = $sel.Font.Name; $sel.Font.Name = 'Consolas'; $sel.TypeText($p.Substring(1, $p.Length - 2)); $sel.Font.Name = $fuente
            } elseif ($p.StartsWith('*') -and $p.EndsWith('*') -and $p.Length -gt 2) {
                $sel.Font.Italic = 1; $sel.TypeText($p.Substring(1, $p.Length - 2)); $sel.Font.Italic = 0
            } else {
                $sel.TypeText($p)
            }
        }
    }

    function Texto-Plano([string]$texto) {
        $texto = [regex]::Replace($texto, '\[([^\]]+)\]\(([^)]+)\)', '$1')
        $texto = [regex]::Replace($texto, '<(https?://[^>]+)>', '$1')
        return ($texto -replace '\*\*', '' -replace '`', '' -replace '(?<!\w)\*([^*]+)\*', '$1').Trim()
    }

    function Nuevo-Parrafo([int]$estilo) {
        $sel.Style = $doc.Styles.Item($estilo)
        $sel.ParagraphFormat.LeftIndent = 0
        $sel.ParagraphFormat.FirstLineIndent = 0
        $sel.ParagraphFormat.Alignment = 0
        $sel.ParagraphFormat.PageBreakBefore = 0
        $sel.ParagraphFormat.KeepWithNext = 0
        $sel.Font.Bold = 0; $sel.Font.Italic = 0
    }

    function Escribir-Parrafo([int]$estilo, [string]$texto) {
        Nuevo-Parrafo $estilo
        Escribir-EnLinea $texto
        $sel.TypeParagraph()
    }

    function Escribir-Descripcion([string]$etiqueta, [string]$texto) {
        Nuevo-Parrafo $ESTILO_DESCRIPCION
        $sel.ParagraphFormat.Alignment = 1
        $sel.TypeText("$etiqueta ")
        $sel.Fields.Add($sel.Range, -1, "SEQ $etiqueta \* ARABIC", $false) | Out-Null
        $sel.TypeText(". " + (Texto-Plano $texto))
        $sel.TypeParagraph()
    }

    function Escribir-Imagen([string]$ruta, [string]$descripcion) {
        Nuevo-Parrafo $NORMAL
        $sel.ParagraphFormat.Alignment = 1
        $sel.ParagraphFormat.KeepWithNext = -1
        $imagen = $sel.InlineShapes.AddPicture($ruta)
        $imagen.LockAspectRatio = -1
        if ($imagen.Width -gt $ANCHO_MAXIMO) { $imagen.Width = $ANCHO_MAXIMO }
        if ($imagen.Height -gt $ALTO_MAXIMO) { $imagen.Height = $ALTO_MAXIMO }
        $sel.TypeParagraph()
        $sel.ParagraphFormat.KeepWithNext = 0
        $script:figuras++
        Escribir-Descripcion "Figura" $descripcion
    }

    function Escribir-Tabla($filas, [string]$descripcion) {
        $celdas = @()
        foreach ($f in $filas) {
            $c = $f.Trim().Trim('|').Split('|') | ForEach-Object { Texto-Plano $_ }
            $celdas += , $c
        }
        $columnas = $celdas[0].Count
        Nuevo-Parrafo $NORMAL
        $tabla = $doc.Tables.Add($sel.Range, $celdas.Count, $columnas)
        $tabla.Borders.Enable = 1
        $tabla.Range.Font.Size = 9
        $tabla.Range.ParagraphFormat.SpaceAfter = 0
        $tabla.Range.ParagraphFormat.SpaceBefore = 0
        for ($r = 0; $r -lt $celdas.Count; $r++) {
            for ($k = 0; $k -lt $columnas; $k++) {
                $valor = ''
                if ($k -lt $celdas[$r].Count) { $valor = $celdas[$r][$k] }
                $tabla.Cell($r + 1, $k + 1).Range.Text = $valor
            }
        }
        $tabla.Rows.Item(1).Range.Font.Bold = 1
        $tabla.Rows.Item(1).Shading.BackgroundPatternColor = 14277081
        $tabla.Rows.Item(1).HeadingFormat = -1
        $tabla.AutoFitBehavior(1)
        $tabla.AutoFitBehavior(2)
        # Que la tabla no se separe de su descripción. Una tabla muy larga (más de 15 filas) no cabe entera en una
        # página y dejaba la anterior casi en blanco: se deja partir y solo su última fila va pegada a la descripción
        if ($celdas.Count -gt 15) {
            $tabla.Rows.Item($celdas.Count).Range.ParagraphFormat.KeepWithNext = -1
        } else {
            $tabla.Range.ParagraphFormat.KeepWithNext = -1
        }
        $sel.SetRange($tabla.Range.End, $tabla.Range.End)
        $script:tablas++
        if (-not $descripcion) { $descripcion = $script:ultimoTitulo }
        Escribir-Descripcion "Tabla" $descripcion
    }

    function Escribir-Titulo([int]$nivel, [string]$texto, [bool]$saltoPagina) {
        $estilo = switch ($nivel) { 1 { $TITULO1 } 2 { $TITULO2 } 3 { $TITULO3 } default { $TITULO4 } }
        Nuevo-Parrafo $estilo
        # «Salto de página anterior» en vez de un salto manual: nunca deja una página en blanco
        if ($saltoPagina) { $sel.ParagraphFormat.PageBreakBefore = -1 }
        # «Conservar con el siguiente»: un título no se queda solo al final de una página
        $sel.ParagraphFormat.KeepWithNext = -1
        $sel.TypeText((Texto-Plano $texto))
        $sel.TypeParagraph()
        $script:ultimoTitulo = (Texto-Plano $texto) -replace '^\d+\.\s*', ''
    }

    # Escribe un archivo Markdown. $desplazar sube el nivel de sus títulos (los manuales van dentro de un anexo)
    function Escribir-Markdown([string]$archivo, [int]$desplazar, [bool]$quitarTituloPrincipal, [bool]$primerTituloSinSalto) {
        $dir = Split-Path $archivo
        $originales = Get-Content $archivo -Encoding UTF8
        $baseFiguras = $script:figuras
        # Se preparan las líneas: las referencias «figura N» de un archivo incluido pasan a la numeración de la
        # memoria, y las líneas de continuación (sangradas o de cita) se unen a la viñeta, paso o cita anterior
        $lineas = New-Object System.Collections.Generic.List[string]
        $enCodigo = $false
        foreach ($orig in $originales) {
            $l = $orig
            if ($quitarTituloPrincipal) {
                $l = [regex]::Replace($l, '([Ff]igura) (\d+)', { param($m) $m.Groups[1].Value + ' ' + ($baseFiguras + [int]$m.Groups[2].Value) })
            }
            if ($l.TrimStart().StartsWith('```')) { $enCodigo = -not $enCodigo; $lineas.Add($l.TrimStart()); continue }
            if ($enCodigo) { $lineas.Add($l); continue }
            $anterior = $null; if ($lineas.Count -gt 0) { $anterior = $lineas[$lineas.Count - 1] }
            $esLista = $anterior -ne $null -and $anterior -match '^\s*([-*]|\d+\.) '
            if ($esLista -and $l -match '^\s{2,}\S' -and $l -notmatch '^\s*([-*]|\d+\.) ' -and -not $l.TrimStart().StartsWith('|')) {
                $lineas[$lineas.Count - 1] = $anterior + ' ' + $l.Trim(); continue
            }
            if ($anterior -ne $null -and $anterior.StartsWith('> ') -and $l.StartsWith('>')) {
                $lineas[$lineas.Count - 1] = $anterior + ' ' + $l.TrimStart('>').Trim(); continue
            }
            $lineas.Add($l)
        }
        $primerTitulo = $true
        $i = 0
        while ($i -lt $lineas.Count) {
            $l = $lineas[$i]
            if ($l -match '^\[\[INCLUIR (\S+)(?: (\d+))?\]\]$') {
                $sub = Join-Path $dir $Matches[1]
                $nivel = 0; if ($Matches[2]) { $nivel = [int]$Matches[2] }
                Escribir-Markdown (Resolve-Path $sub).Path $nivel $true $false
                $i++; continue
            }
            if ($l -match '^(#{1,4}) (.+)$') {
                $nivel = $Matches[1].Length
                if ($quitarTituloPrincipal -and $nivel -eq 1) { $i++; continue }
                $salto = ($nivel -eq 1) -and -not ($primerTituloSinSalto -and $primerTitulo)
                $primerTitulo = $false
                Escribir-Titulo ($nivel + $desplazar) $Matches[2] $salto
                $i++; continue
            }
            if ($l -match '^!\[([^\]]*)\]\(([^)]+)\)$') {
                Escribir-Imagen (Resolve-Path (Join-Path $dir $Matches[2])).Path $Matches[1]
                $i++; continue
            }
            if ($l -match '^\*Figura \d+\..*\*$') { $i++; continue }
            if ($l.StartsWith('|')) {
                $filas = @()
                while ($i -lt $lineas.Count -and $lineas[$i].StartsWith('|')) {
                    if ($lineas[$i] -notmatch '^\|[\s|:-]+\|$') { $filas += $lineas[$i] }
                    $i++
                }
                while ($i -lt $lineas.Count -and $lineas[$i].Trim() -eq '') { $i++ }
                $descripcion = $null
                if ($i -lt $lineas.Count -and $lineas[$i] -match '^Tabla: (.+)$') { $descripcion = $Matches[1]; $i++ }
                Escribir-Tabla $filas $descripcion
                continue
            }
            if ($l.StartsWith('```')) {
                $i++
                while ($i -lt $lineas.Count -and -not $lineas[$i].StartsWith('```')) {
                    Nuevo-Parrafo $NORMAL
                    $sel.ParagraphFormat.LeftIndent = 18
                    $sel.ParagraphFormat.SpaceAfter = 0
                    $sel.Font.Name = 'Consolas'; $sel.Font.Size = 9
                    $sel.TypeText($lineas[$i])
                    $sel.TypeParagraph()
                    $sel.Font.Reset()
                    $sel.ParagraphFormat.Reset()
                    $i++
                }
                $i++; continue
            }
            if ($l -match '^\s*[-*] (.+)$' -and -not ($l -match '^\*[^ ]')) {
                $sangria = ($l.Length - $l.TrimStart().Length)
                Nuevo-Parrafo $VINETAS
                # Viñeta dentro de un paso numerado: sangría francesa para que las líneas largas sigan alineadas
                if ($sangria -ge 2) { $sel.ParagraphFormat.LeftIndent = 54; $sel.ParagraphFormat.FirstLineIndent = -18 }
                Escribir-EnLinea $Matches[1]
                $sel.TypeParagraph()
                $i++; continue
            }
            if ($l -match '^\s*(\d+)\. (.+)$') {
                Nuevo-Parrafo $NORMAL
                $sel.ParagraphFormat.LeftIndent = 18
                $sel.ParagraphFormat.FirstLineIndent = -18
                $sel.TypeText($Matches[1] + ".`t")
                Escribir-EnLinea $Matches[2]
                $sel.TypeParagraph()
                $i++; continue
            }
            if ($l.StartsWith('> ')) {
                Nuevo-Parrafo $NORMAL
                $sel.ParagraphFormat.LeftIndent = 18
                $sel.Font.Italic = 1
                Escribir-EnLinea ($l.Substring(2).TrimStart('>').Trim())
                $sel.TypeParagraph()
                $i++; continue
            }
            if ($l.Trim() -eq '') { $i++; continue }
            # Párrafo normal: une las líneas seguidas
            $texto = $l
            $i++
            while ($i -lt $lineas.Count -and $lineas[$i].Trim() -ne '' -and $lineas[$i] -notmatch '^(#|!\[|\||```|\s*[-*] |\s*\d+\. |> |\[\[)') {
                $texto += ' ' + $lineas[$i].Trim(); $i++
            }
            Escribir-Parrafo $CUERPO $texto
        }
    }

    function Parrafo-Que-Empieza([string]$inicio) {
        foreach ($p in $doc.Paragraphs) { if ($p.Range.Text.StartsWith($inicio)) { return $p } }
        throw "No se encuentra en la plantilla el párrafo que empieza por: $inicio"
    }

    # ---------- 1. Cuerpo: se borra desde «Objetivos» hasta el final y se escribe la memoria ----------
    $objetivos = $null
    foreach ($p in $doc.Paragraphs) { if ($p.Range.Text.Trim() -eq 'Objetivos' -and $p.Style.NameLocal -eq $doc.Styles.Item($TITULO1).NameLocal) { $objetivos = $p; break } }
    if (-not $objetivos) { throw "No se encuentra el título Objetivos" }
    $doc.Range($objetivos.Range.Start, $doc.Content.End).Delete() | Out-Null
    $sel.SetRange($doc.Content.End - 1, $doc.Content.End - 1)
    Escribir-Markdown (Join-Path $carpeta "MEMORIA.md") 0 $false $true

    # ---------- 2. Índices de figuras y de tablas, detrás del índice de contenido ----------
    $finIndice = $doc.TablesOfContents.Item(1).Range.End
    $despuesIndice = $doc.Range($finIndice, $finIndice).Paragraphs.Item(1).Next()
    if (-not $despuesIndice) { throw "No se encuentra el final del índice de contenido" }
    $despuesIndice.Range.InsertParagraphBefore()
    $sel.SetRange($despuesIndice.Range.Start - 1, $despuesIndice.Range.Start - 1)
    Escribir-Titulo 1 "Índice de figuras" $true
    $sel.Fields.Add($sel.Range, -1, 'TOC \h \z \c "Figura"', $false) | Out-Null
    $sel.TypeParagraph()
    Escribir-Titulo 1 "Índice de tablas" $false
    $sel.Fields.Add($sel.Range, -1, 'TOC \h \z \c "Tabla"', $false) | Out-Null
    $sel.TypeParagraph()

    # ---------- 3. Resumen: se cambian las instrucciones de la plantilla por el texto ----------
    $inicio = Parrafo-Que-Empieza "Concretar en esta página"
    $fin = Parrafo-Que-Empieza "Máximo 1 página"
    $rango = $doc.Range($inicio.Range.Start, $fin.Range.End)
    $rango.Delete() | Out-Null
    # Párrafo nuevo para no pisar el siguiente, que lleva el salto de página antes del índice
    $rango.InsertParagraphBefore()
    $sel.SetRange($rango.Start, $rango.Start)
    Escribir-Markdown (Join-Path $carpeta "RESUMEN.md") 0 $false $false

    # ---------- 4. Página de presentación y firmas ----------
    function Cambiar-Parrafo($parrafo, [string]$texto) {
        $r = $parrafo.Range
        $r.MoveEnd(1, -1) | Out-Null
        $r.Text = $texto
    }
    Cambiar-Parrafo (Parrafo-Que-Empieza "El presente proyecto") $portada['frase_proyecto']
    Cambiar-Parrafo (Parrafo-Que-Empieza "La tutoría individual") $portada['frase_tutor']
    Cambiar-Parrafo (Parrafo-Que-Empieza "En Ciudad Rodrigo") $portada['fecha']

    # Firmas: tabla sin bordes de 4 columnas en lugar de las dos líneas con tabuladores
    $cabecera = Parrafo-Que-Empieza "Autor"
    $nombres = $cabecera.Next()
    $rangoFirmas = $doc.Range($cabecera.Range.Start, $nombres.Range.End)
    $rangoFirmas.Delete() | Out-Null
    $rangoFirmas = $doc.Range($rangoFirmas.Start, $rangoFirmas.Start)
    $rangoFirmas.InsertParagraphAfter()
    $firmas = $doc.Tables.Add($doc.Range($rangoFirmas.Start, $rangoFirmas.Start), 2, 4)
    $firmas.Borders.Enable = 0
    $textosFirma = @('Autor', 'Vº Bº Tutoría colectiva', 'Vº Bº Tutoría individual', 'Vº Bº Colaboración',
                     $portada['autor'], $portada['tutoria_colectiva'], $portada['tutor'], '')
    for ($k = 0; $k -lt 8; $k++) { $firmas.Cell([math]::Floor($k / 4) + 1, ($k % 4) + 1).Range.Text = $textosFirma[$k] }
    $firmas.Range.ParagraphFormat.Alignment = 1
    $firmas.Rows.Item(2).Range.Font.Bold = 1

    # ---------- 5. Portada, encabezado y pie ----------
    $grupo = $doc.Shapes.Item(1)
    foreach ($elemento in $grupo.GroupItems) {
        $marco = $null
        try { if ($elemento.TextFrame.HasText) { $marco = $elemento.TextFrame.TextRange } } catch {}
        if (-not $marco) { continue }
        foreach ($cc in $marco.ContentControls) {
            if ($cc.Range.Text -eq 'MICROSOFT') { $cc.Range.Text = $portada['centro'] }
            elseif ($cc.Range.Text -like 'Departamento de inform*') { $cc.Range.Text = $portada['autor'] + ' · ' + $cc.Range.Text }
            elseif ($cc.Range.Text -like '*DIRECCI*') { $cc.Range.Text = $portada['lugar'] }
        }
    }
    function Reemplazar-En-Todo([string]$buscar, [string]$nuevo) {
        foreach ($historia in $doc.StoryRanges) {
            $r = $historia
            while ($r -ne $null) {
                $f = $r.Find
                $f.ClearFormatting(); $f.Replacement.ClearFormatting()
                $f.Execute($buscar, $true, $false, $false, $false, $false, $true, 0, $false, $nuevo, 2) | Out-Null
                $r = $r.NextStoryRange
            }
        }
        foreach ($elemento in $grupo.GroupItems) {
            try {
                if ($elemento.TextFrame.HasText) {
                    $f = $elemento.TextFrame.TextRange.Find
                    $f.Execute($buscar, $true, $false, $false, $false, $false, $true, 0, $false, $nuevo, 2) | Out-Null
                }
            } catch {}
        }
    }
    Reemplazar-En-Todo '<nombre del proyecto>' $portada['titulo']
    Reemplazar-En-Todo '<Nombre del Ciclo Formativo>' $portada['ciclo']
    Reemplazar-En-Todo '20<año>-<año>' $portada['curso']
    Reemplazar-En-Todo 'NOMBRE DEL PROYECTO' $portada['titulo']
    Reemplazar-En-Todo 'NOMBRE DEL CICLO' $portada['ciclo']

    # ---------- 6. Índice de contenido hasta el nivel 3 y actualización de todos los campos ----------
    $indice = $doc.TablesOfContents.Item(1)
    $indice.UpperHeadingLevel = 1
    $indice.LowerHeadingLevel = 3
    $indice.UseFields = $false
    # Los estilos del índice de la plantilla dejan un hueco detrás de algunas líneas: se quita para que quede uniforme
    foreach ($estiloIndice in -20, -21, -22) {
        $doc.Styles.Item($estiloIndice).ParagraphFormat.SpaceBefore = 0
        $doc.Styles.Item($estiloIndice).ParagraphFormat.SpaceAfter = 0
        $doc.Styles.Item($estiloIndice).ParagraphFormat.LineSpacingRule = 0   # interlineado sencillo
    }
    for ($vuelta = 0; $vuelta -lt 2; $vuelta++) {
        $doc.Fields.Update() | Out-Null
        foreach ($t in $doc.TablesOfContents) { $t.Update() }
        foreach ($historia in $doc.StoryRanges) { $historia.Fields.Update() | Out-Null }
    }

    $doc.Save()
    $doc.ExportAsFixedFormat($pdf, 17, $false, 0, 0, 1, 1, 0, $true, $true, 1)   # 17 = PDF; 1 = marcadores de los títulos
    "Figuras: $script:figuras · tablas: $script:tablas · páginas: " + $doc.ComputeStatistics(2)
    $doc.Close($false)
} finally {
    $word.Quit()
}
"Listo: $docx y $pdf"
