# Pass absolute paths to the old/new Mixin jars and a classpath for ASM + ASM tree.
param([Parameter(Mandatory)] [string] $OldMixin, [Parameter(Mandatory)] [string] $NewMixin,
      [Parameter(Mandatory)] [string] $AsmClasspath)
$ErrorActionPreference = "Stop"
$classes = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid()))
$sep = [IO.Path]::PathSeparator
$helper = Join-Path $PSScriptRoot "../../../src/faster-mixin/main/java/settingdust/lazyyyyy/faster_mixin/util/ClassNodeReader.java"
try {
    javac --release 17 -proc:none -cp "$OldMixin$sep$AsmClasspath" -d $classes.FullName (Join-Path $PSScriptRoot "LegacyProvider.java")
    if ($LASTEXITCODE) { throw "Legacy fixture compilation failed" }
    $cp = "$NewMixin$sep$AsmClasspath$sep$($classes.FullName)"
    javac --release 17 -proc:none -cp $cp -d $classes.FullName $helper (Join-Path $PSScriptRoot "ReaderFlagsTest.java")
    if ($LASTEXITCODE) { throw "Fixture compilation failed" }
    java -cp $cp ReaderFlagsTest
    if ($LASTEXITCODE) { throw "Fixture failed" }
} finally {
    Remove-Item -LiteralPath $classes.FullName -Recurse -Force
}
