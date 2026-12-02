# Exporta un diagrama Mermaid (.mmd) a PNG con Microsoft Edge sin ventana (headless).
# Uso: .\docs\diagramas\exportar.ps1 -Mmd docs\diagramas\casos_de_uso.mmd -Png docs\diagramas\casos_de_uso.png
# 1) Edge abre una página que dibuja el diagrama con Mermaid (cargado de cdn.jsdelivr.net, versión fija)
#    y pone el tamaño del dibujo en el título de la página.
# 2) Se vuelve a abrir la página con la ventana de ese tamaño y se guarda la captura (al doble de resolución).
param([string]$Mmd, [string]$Png)

$edge = "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe"
$carpetaTemporal = Join-Path $env:TEMP 'laliga-diagramas'
New-Item -ItemType Directory -Force $carpetaTemporal | Out-Null

# HtmlEncode: el texto del diagrama lleva "<br/>" y no debe interpretarse como HTML
$texto = [System.Net.WebUtility]::HtmlEncode((Get-Content $Mmd -Raw -Encoding UTF8))
$html = @"
<!doctype html><html><head><meta charset="utf-8">
<style>html,body{margin:0;background:#fff}#d{padding:20px;display:inline-block}</style>
<script src="https://cdn.jsdelivr.net/npm/mermaid@10.9.1/dist/mermaid.min.js"></script></head>
<body><pre id="src" style="display:none">$texto</pre><div id="d"></div>
<script>
mermaid.initialize({startOnLoad:false, theme:'neutral', fontFamily:'Arial', flowchart:{htmlLabels:false, curve:'basis'}});
mermaid.render('g', document.getElementById('src').textContent).then(function(r){
  var d=document.getElementById('d'); d.innerHTML=r.svg;
  var s=d.querySelector('svg'); var vb=s.viewBox.baseVal;
  s.setAttribute('width', Math.ceil(vb.width)); s.setAttribute('height', Math.ceil(vb.height)); s.style.maxWidth='none';
  document.title='OK '+Math.ceil(vb.width)+'x'+Math.ceil(vb.height);
}).catch(function(e){document.title='ERROR '+e.message;});
</script></body></html>
"@
$pagina = Join-Path $carpetaTemporal ([IO.Path]::GetFileNameWithoutExtension($Mmd) + '.html')
Set-Content -Path $pagina -Value $html -Encoding UTF8
$url = 'file:///' + $pagina.Replace('\', '/')
$perfil = Join-Path $carpetaTemporal 'perfil-edge'

$dom = & $edge --headless=new --disable-gpu --user-data-dir="$perfil" --virtual-time-budget=15000 --dump-dom $url 2>$null | Out-String
if ($dom -notmatch '<title>OK (\d+)x(\d+)</title>') {
    Write-Output "No se ha podido dibujar $Mmd (revisa la sintaxis o la conexión)"
    exit 1
}
# Margen de sobra: Mermaid calcula un poco corto el alto de algunas formas (el cilindro de MySQL)
$ancho = [int]$Matches[1] + 40
$alto = [int]$Matches[2] + 100
& $edge --headless=new --disable-gpu --user-data-dir="$perfil" --hide-scrollbars --force-device-scale-factor=2 `
    --virtual-time-budget=15000 --window-size="$ancho,$alto" --screenshot="$((Resolve-Path -LiteralPath (Split-Path $Png)).Path)\$(Split-Path $Png -Leaf)" $url 2>$null | Out-Null
Write-Output "$Png ($ancho x $alto)"
